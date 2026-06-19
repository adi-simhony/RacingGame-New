package com.example.racinggameadisimhony

data class ScoreEntry(
    val name: String,
    val score: Int,
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long = System.currentTimeMillis()
)