package com.example.domain.model

data class MoodLog(
    val id: Int = 0,
    val emoji: String,
    val label: String,
    val moodColor: String, // Hex string representation
    val timestamp: Long = System.currentTimeMillis()
)

data class Reflection(
    val id: Int = 0,
    val text: String,
    val sentiment: String = "Neutral",
    val aiResponse: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

data class Exercise(
    val id: Int,
    val title: String,
    val category: String,
    val description: String,
    val durationMinutes: Int,
    val completed: Boolean = false,
    val colorHex: String,
    val dateString: String = ""
)

data class ChatMessage(
    val id: String,
    val role: String, // "user" or "model"
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)
