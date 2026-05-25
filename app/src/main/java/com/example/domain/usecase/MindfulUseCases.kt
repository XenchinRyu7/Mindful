package com.example.domain.usecase

import com.example.domain.model.ChatMessage
import com.example.domain.model.Exercise
import com.example.domain.model.MoodLog
import com.example.domain.model.Reflection
import com.example.domain.repository.ChatRepository
import com.example.domain.repository.ExerciseRepository
import com.example.domain.repository.MoodRepository
import com.example.domain.repository.ReflectionRepository
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class TrackMoodUseCase(private val moodRepository: MoodRepository) {
    fun getMoodHistory(): Flow<List<MoodLog>> = moodRepository.getAllMoodLogs()
    
    suspend fun logMood(emoji: String, label: String, colorHex: String) {
        val log = MoodLog(emoji = emoji, label = label, moodColor = colorHex)
        moodRepository.logMood(log)
    }
}

class ManageReflectionUseCase(private val reflectionRepository: ReflectionRepository) {
    fun getReflectionHistory(): Flow<List<Reflection>> = reflectionRepository.getAllReflections()
    
    suspend fun submitDailyReflection(text: String): Reflection {
        // First analyze using Gemini AI
        val analyzed = reflectionRepository.analyzeReflectionWithGemini(text)
        // Then save to local DB
        reflectionRepository.saveReflection(analyzed)
        return analyzed
    }

    suspend fun deleteReflection(reflection: Reflection) {
        reflectionRepository.deleteReflection(reflection)
    }

    suspend fun updateReflection(reflection: Reflection, newText: String) {
        val analyzed = reflectionRepository.analyzeReflectionWithGemini(newText)
        val updated = reflection.copy(
            text = newText,
            sentiment = analyzed.sentiment,
            aiResponse = analyzed.aiResponse,
            timestamp = System.currentTimeMillis() // Optional update timestamp
        )
        reflectionRepository.updateReflection(updated)
    }
}

class ManageExercisesUseCase(private val exerciseRepository: ExerciseRepository) {
    fun getExercises(): Flow<List<Exercise>> = exerciseRepository.getAllExercises()
    
    suspend fun toggleExercise(id: Int, completed: Boolean) {
        exerciseRepository.toggleExerciseCompletion(id, completed)
    }

    suspend fun addCustomExercise(
        title: String,
        category: String,
        durationMinutes: Int,
        colorHex: String,
        dateString: String
    ) {
        val exercise = Exercise(
            id = 0, // 0 triggers Room primary key autogeneration
            title = title,
            category = category,
            description = "Custom self-care activity added for daily wellness.",
            durationMinutes = durationMinutes,
            completed = false,
            colorHex = colorHex,
            dateString = dateString
        )
        exerciseRepository.addCustomExercise(exercise)
    }

    suspend fun populateInitialExercises() {
        val defaults = listOf(
            Exercise(1, "My Strengths & Qualities", "Practices", "Reflect on accomplishments, personal key traits, and core strengths that keep you resilient.", 10, false, "#D1E4FF"),
            Exercise(2, "Build Confidence", "Practices", "Take action in step-by-step challenges to enhance self-esteem and build everyday trust.", 15, false, "#FBDDB2"),
            Exercise(3, "Diversity & Inclusion", "Practices", "Explore multicultural mindfulness practices, expanding limits of empathy and self-belonging.", 8, false, "#C2ECE4"),
            Exercise(4, "Behavioral Activation", "Practices", "Counteract anxiety or low moods by scheduling delightful, stress-busting creative activities.", 12, false, "#F9CFCF"),
            Exercise(5, "Breathe & Ground", "Breathing", "A five-minute dynamic rectangular breathing exercise to find deep relaxation and focus during busy days.", 5, false, "#D1E4FF")
        )
        exerciseRepository.insertDefaultExercises(defaults)
    }
}

class SupportChatUseCase(private val chatRepository: ChatRepository) {
    fun getChatMessages(): Flow<List<ChatMessage>> = chatRepository.getChatHistory()
    
    suspend fun sendUserMessage(content: String, history: List<ChatMessage>): ChatMessage {
        val userMessage = ChatMessage(id = UUID.randomUUID().toString(), role = "user", content = content)
        chatRepository.saveMessage(userMessage)
        
        // Fetch AI Response via Gemini
        val aiResponse = chatRepository.getGeminiChatResponse(content, history + userMessage)
        chatRepository.saveMessage(aiResponse)
        return aiResponse
    }

    suspend fun sendInitialGreeting() {
        val greeting = ChatMessage(
            id = "welcome",
            role = "model",
            content = "Hello there! I is your empathetic AI space. How are you feeling today? Feel free to vent or talk about anything that's on your mind. ❤️"
        )
        chatRepository.saveMessage(greeting)
    }

    suspend fun clearChat() {
        chatRepository.clearHistory()
        sendInitialGreeting()
    }
}
