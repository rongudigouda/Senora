package com.example.carecircle.data

data class Elder(
    val name: String = "",
    val age: String = "",
    val phone: String = "",
    val notes: String = "",
    val emergencyName: String = "",
    val emergencyPhone: String = ""
)

data class CheckIn(
    val id: String = "",
    val whenMillis: Long = 0L,
    val note: String = "",
    val status: String = "scheduled",   // "scheduled" or "done"
    val mood: String = "",              // "good" or "attention"
    val logNote: String = "",
    val createdAt: Long = 0L,
    val completedAt: Long = 0L,
    val createdBy: String = "",
    val completedBy: String = ""
)

data class Member(
    val id: String = "",
    val name: String = ""
)