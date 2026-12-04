package com.example.carecircle.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

object CareRepository {

    private fun userDoc() = FirebaseAuth.getInstance().currentUser?.uid?.let {
        FirebaseFirestore.getInstance().collection("users").document(it)
    }

    // Live updates of the elder profile
    fun elderFlow(): Flow<Elder> = callbackFlow {
        val doc = userDoc()?.collection("elder")?.document("main")
        val reg = doc?.addSnapshotListener { snap, _ ->
            trySend(snap?.toObject(Elder::class.java) ?: Elder())
        }
        if (doc == null) trySend(Elder())
        awaitClose { reg?.remove() }
    }

    // Live updates of all check-ins, earliest first
    fun checkInsFlow(): Flow<List<CheckIn>> = callbackFlow {
        val col = userDoc()?.collection("checkins")
        val reg = col?.orderBy("whenMillis", Query.Direction.ASCENDING)
            ?.addSnapshotListener { snap, _ ->
                val list = snap?.documents?.mapNotNull { d ->
                    d.toObject(CheckIn::class.java)?.copy(id = d.id)
                } ?: emptyList()
                trySend(list)
            }
        if (col == null) trySend(emptyList())
        awaitClose { reg?.remove() }
    }

    fun saveElder(elder: Elder, onResult: (Boolean) -> Unit) {
        val doc = userDoc()?.collection("elder")?.document("main") ?: return onResult(false)
        doc.set(
            mapOf(
                "name" to elder.name,
                "age" to elder.age,
                "phone" to elder.phone,
                "notes" to elder.notes
            )
        ).addOnCompleteListener { onResult(it.isSuccessful) }
    }

    fun addCheckIn(whenMillis: Long, note: String, onResult: (Boolean) -> Unit) {
        val col = userDoc()?.collection("checkins") ?: return onResult(false)
        col.document().set(
            mapOf(
                "whenMillis" to whenMillis,
                "note" to note,
                "status" to "scheduled",
                "createdAt" to System.currentTimeMillis()
            )
        ).addOnCompleteListener { onResult(it.isSuccessful) }
    }

    // If completeId is given, that scheduled check-in is marked done.
    // Otherwise a new completed check-in is created.
    fun logCheckIn(mood: String, logNote: String, completeId: String?, onResult: (Boolean) -> Unit) {
        val col = userDoc()?.collection("checkins") ?: return onResult(false)
        val now = System.currentTimeMillis()
        val task = if (completeId != null) {
            col.document(completeId).update(
                mapOf(
                    "status" to "done",
                    "mood" to mood,
                    "logNote" to logNote,
                    "completedAt" to now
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
                    "completedAt" to now
                )
            )
        }
        task.addOnCompleteListener { onResult(it.isSuccessful) }
    }
}