package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.model.ChatMessage
import com.example.domain.model.Exercise
import com.example.domain.model.MoodLog
import com.example.domain.model.Reflection

@Entity(tableName = "mood_logs")
data class MoodEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val emoji: String,
    val label: String,
    val moodColor: String,
    val timestamp: Long
) {
    fun toDomain() = MoodLog(id, emoji, label, moodColor, timestamp)
    
    companion object {
        fun fromDomain(domain: MoodLog) = MoodEntity(
            id = domain.id,
            emoji = domain.emoji,
            label = domain.label,
            moodColor = domain.moodColor,
            timestamp = domain.timestamp
        )
    }
}

@Entity(tableName = "reflections")
data class ReflectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val text: String,
    val sentiment: String,
    val aiResponse: String,
    val timestamp: Long
) {
    fun toDomain() = Reflection(id, text, sentiment, aiResponse, timestamp)
    
    companion object {
        fun fromDomain(domain: Reflection) = ReflectionEntity(
            id = domain.id,
            text = domain.text,
            sentiment = domain.sentiment,
            aiResponse = domain.aiResponse,
            timestamp = domain.timestamp
        )
    }
}

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String,
    val description: String,
    val durationMinutes: Int,
    val completed: Boolean,
    val colorHex: String,
    val dateString: String = ""
) {
    fun toDomain() = Exercise(id, title, category, description, durationMinutes, completed, colorHex, dateString)
    
    companion object {
        fun fromDomain(domain: Exercise) = ExerciseEntity(
            id = domain.id,
            title = domain.title,
            category = domain.category,
            description = domain.description,
            durationMinutes = domain.durationMinutes,
            completed = domain.completed,
            colorHex = domain.colorHex,
            dateString = domain.dateString
        )
    }
}

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey val id: String,
    val role: String,
    val content: String,
    val timestamp: Long
) {
    fun toDomain() = ChatMessage(id, role, content, timestamp)
    
    companion object {
        fun fromDomain(domain: ChatMessage) = ChatMessageEntity(
            id = domain.id,
            role = domain.role,
            content = domain.content,
            timestamp = domain.timestamp
        )
    }
}
