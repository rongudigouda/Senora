package com.example.carecircle.data

data class Elder(
    val name: String = "Grandma Lakshmi",
    val age: String = "72",
    val phone: String = "",
    val notes: String = ""
)

data class CheckIn(
    val id: String = "",
    val whenMillis: Long = 0L,
    val note: String = "",
    val status: String = "scheduled",   // "scheduled" or "done"
    val mood: String = "",              // "good" or "attention"
    val logNote: String = "",
    val createdAt: Long = 0L,
    val completedAt: Long = 0L
)