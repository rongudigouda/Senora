package com.example.carecircle.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

object CareRepository {

    private const val CODE_CHARS = "ABCDEFGHJKMNPQRSTUVWXYZ23456789"
    private val db get() = FirebaseFirestore.getInstance()
    private val uid get() = FirebaseAuth.getInstance().currentUser?.uid

    // Remembers the circle so the app doesn't look it up (or create it) more than once
    private var cachedCircle: String? = null
    private var cachedFor: String? = null
    private var resolving = false
    private val waiting = mutableListOf<(String?) -> Unit>()

    fun myName(): String {
        val u = FirebaseAuth.getInstance().currentUser
        return u?.displayName?.takeIf { it.isNotBlank() }
            ?: u?.email?.substringBefore("@")
            ?: "Someone"
    }

    // Finds this user's circle, creating one on first use
    fun currentCircleId(onResult: (String?) -> Unit) {
        val me = uid ?: return onResult(null)
        if (cachedFor == me && cachedCircle != null) return onResult(cachedCircle)

        waiting.add(onResult)
        if (resolving) return
        resolving = true

        fun finish(id: String?) {
            resolving = false
            if (id != null) {
                cachedFor = me
                cachedCircle = id
            }
            val callbacks = waiting.toList()
            waiting.clear()
            callbacks.forEach { it(id) }
        }

        val userRef = db.collection("users").document(me)
        userRef.get().addOnCompleteListener { t ->
            if (!t.isSuccessful) {
                finish(null)
                return@addOnCompleteListener
            }
            val existing = t.result?.getString("circleId")
            if (existing != null) {
                finish(existing)
                return@addOnCompleteListener
            }
            val code = (1..6).map { CODE_CHARS.random() }.joinToString("")
            val circle = db.collection("circles").document(code)
            circle.set(
                mapOf(
                    "ownerId" to me,
                    "memberIds" to listOf(me),
                    "createdAt" to System.currentTimeMillis()
                )
            ).addOnCompleteListener { c ->
                if (!c.isSuccessful) {
                    finish(null)
                    return@addOnCompleteListener
                }
                circle.collection("members").document(me).set(mapOf("name" to myName()))
                userRef.set(mapOf("circleId" to code), SetOptions.merge())
                    .addOnCompleteListener { finish(if (it.isSuccessful) code else null) }
            }
        }
    }

    // Join someone else's circle by code. onResult(null) means success.
    fun joinCircle(rawCode: String, onResult: (String?) -> Unit) {
        val me = uid ?: return onResult("You're not signed in.")
        val id = rawCode.trim().uppercase()
        val ref = db.collection("circles").document(id)
        ref.get().addOnCompleteListener { t ->
            val snap = if (t.isSuccessful) t.result else null
            if (snap == null || !snap.exists()) {
                onResult("No circle found with that code.")
                return@addOnCompleteListener
            }
            ref.update("memberIds", FieldValue.arrayUnion(me)).addOnCompleteListener { u ->
                if (!u.isSuccessful) {
                    onResult("Couldn't join. Check the code and try again.")
                    return@addOnCompleteListener
                }
                ref.collection("members").document(me).set(mapOf("name" to myName()))
                db.collection("users").document(me)
                    .set(mapOf("circleId" to id), SetOptions.merge())
                    .addOnCompleteListener {
                        if (it.isSuccessful) {
                            cachedFor = me
                            cachedCircle = id
                            onResult(null)
                        } else {
                            onResult("Couldn't join. Try again.")
                        }
                    }
            }
        }
    }

    // Builds a live-updating flow on the user's circle
    private fun <T> circleFlow(
        empty: T,
        attach: (DocumentReference, (T) -> Unit) -> ListenerRegistration
    ): Flow<T> = callbackFlow {
        var reg: ListenerRegistration? = null
        var closed = false
        currentCircleId { id ->
            if (!closed) {
                if (id == null) {
                    trySend(empty)
                } else {
                    reg = attach(db.collection("circles").document(id)) { trySend(it) }
                }
            }
        }
        awaitClose {
            closed = true
            reg?.remove()
        }
    }

    fun elderFlow(): Flow<Elder> = circleFlow(Elder()) { circle, send ->
        circle.collection("elder").document("main").addSnapshotListener { snap, _ ->
            send(snap?.toObject(Elder::class.java) ?: Elder())
        }
    }

    fun checkInsFlow(): Flow<List<CheckIn>> = circleFlow(emptyList()) { circle, send ->
        circle.collection("checkins")
            .orderBy("whenMillis", Query.Direction.ASCENDING)
            .addSnapshotListener { snap, _ ->
                send(snap?.documents?.mapNotNull { d ->
                    d.toObject(CheckIn::class.java)?.copy(id = d.id)
                } ?: emptyList())
            }
    }

    fun membersFlow(): Flow<List<Member>> = circleFlow(emptyList()) { circle, send ->
        circle.collection("members").addSnapshotListener { snap, _ ->
            send(snap?.documents?.map { d -> Member(d.id, d.getString("name").orEmpty()) } ?: emptyList())
        }
    }

    private fun withCircle(onFail: () -> Unit, block: (DocumentReference) -> Unit) {
        currentCircleId { id ->
            if (id == null) onFail() else block(db.collection("circles").document(id))
        }
    }

    fun saveElder(elder: Elder, onResult: (Boolean) -> Unit) {
        withCircle({ onResult(false) }) { circle ->
            circle.collection("elder").document("main").set(
                mapOf(
                    "name" to elder.name,
                    "age" to elder.age,
                    "phone" to elder.phone,
                    "notes" to elder.notes,
                    "emergencyName" to elder.emergencyName,
                    "emergencyPhone" to elder.emergencyPhone
                )
            ).addOnCompleteListener { onResult(it.isSuccessful) }
        }
    }

    fun addCheckIn(whenMillis: Long, note: String, onResult: (Boolean) -> Unit) {
        withCircle({ onResult(false) }) { circle ->
            circle.collection("checkins").document().set(
                mapOf(
                    "whenMillis" to whenMillis,
                    "note" to note,
                    "status" to "scheduled",
                    "createdAt" to System.currentTimeMillis(),
                    "createdBy" to myName()
                )
            ).addOnCompleteListener { onResult(it.isSuccessful) }
        }
    }

    // If completeId is given, that scheduled check-in is marked done.
    // Otherwise a new completed check-in is created.
    fun logCheckIn(mood: String, logNote: String, completeId: String?, onResult: (Boolean) -> Unit) {
        withCircle({ onResult(false) }) { circle ->
            val col = circle.collection("checkins")
            val now = System.currentTimeMillis()
            val task = if (completeId != null) {
                col.document(completeId).update(
                    mapOf(
                        "status" to "done",
                        "mood" to mood,
                        "logNote" to logNote,
                        "completedAt" to now,
                        "completedBy" to myName()
                    )
                )
            } else {
                col.document().set(
                    mapOf(
                        "whenMillis" to now,
                        "status" to "done",
                        "mood" to mood,
                        "logNote" to logNote,
                        "createdAt" to now,
                        "createdBy" to myName(),
                        "completedAt" to now,
                        "completedBy" to myName()
                    )
                )
            }
            task.addOnCompleteListener { onResult(it.isSuccessful) }
        }
    }
}