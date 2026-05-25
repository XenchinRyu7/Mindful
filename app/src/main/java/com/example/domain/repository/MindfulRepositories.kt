package com.example.domain.repository

import com.example.domain.model.ChatMessage
import com.example.domain.model.Exercise
import com.example.domain.model.MoodLog
import com.example.domain.model.Reflection
import kotlinx.coroutines.flow.Flow

interface MoodRepository {
    fun getAllMoodLogs(): Flow<List<MoodLog>>
    suspend fun logMood(moodLog: MoodLog)
}

interface ReflectionRepository {
    fun getAllReflections(): Flow<List<Reflection>>
    suspend fun saveReflection(reflection: Reflection)
    suspend fun analyzeReflectionWithGemini(text: String): Reflection
    suspend fun deleteReflection(reflection: Reflection)
    suspend fun updateReflection(reflection: Reflection)
}

interface ExerciseRepository {
    fun getAllExercises(): Flow<List<Exercise>>
    suspend fun insertDefaultExercises(exercises: List<Exercise>)
    suspend fun toggleExerciseCompletion(id: Int, completed: Boolean)
    suspend fun addCustomExercise(exercise: Exercise)
}

interface ChatRepository {
    fun getChatHistory(): Flow<List<ChatMessage>>
    suspend fun saveMessage(message: ChatMessage)
    suspend fun getGeminiChatResponse(userPrompt: String, history: List<ChatMessage>): ChatMessage
    suspend fun clearHistory()
}
