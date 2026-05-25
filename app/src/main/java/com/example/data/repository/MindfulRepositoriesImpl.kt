package com.example.data.repository

import com.example.BuildConfig
import com.example.data.database.ChatDao
import com.example.data.database.ExerciseDao
import com.example.data.database.MoodDao
import com.example.data.database.ReflectionDao
import com.example.data.entity.ChatMessageEntity
import com.example.data.entity.ExerciseEntity
import com.example.data.entity.MoodEntity
import com.example.data.entity.ReflectionEntity
import com.example.data.remote.GeminiContent
import com.example.data.remote.GeminiPart
import com.example.data.remote.GeminiRequest
import com.example.data.remote.GenerationConfig
import com.example.data.remote.RetrofitClient
import com.example.domain.model.ChatMessage
import com.example.domain.model.Exercise
import com.example.domain.model.MoodLog
import com.example.domain.model.Reflection
import com.example.domain.repository.ChatRepository
import com.example.domain.repository.ExerciseRepository
import com.example.domain.repository.MoodRepository
import com.example.domain.repository.ReflectionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import java.util.UUID

class MoodRepositoryImpl(private val moodDao: MoodDao) : MoodRepository {
    override fun getAllMoodLogs(): Flow<List<MoodLog>> {
        return moodDao.getAllMoodLogs().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun logMood(moodLog: MoodLog) {
        moodDao.insertMoodLog(MoodEntity.fromDomain(moodLog))
    }
}

object GeminiKeyManager {
    var customApiKey: String? = null
}

class ReflectionRepositoryImpl(private val reflectionDao: ReflectionDao) : ReflectionRepository {
    override fun getAllReflections(): Flow<List<Reflection>> {
        return reflectionDao.getAllReflections().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun saveReflection(reflection: Reflection) {
        reflectionDao.insertReflection(ReflectionEntity.fromDomain(reflection))
    }

    override suspend fun deleteReflection(reflection: Reflection) {
        reflectionDao.deleteReflection(ReflectionEntity.fromDomain(reflection))
    }

    override suspend fun updateReflection(reflection: Reflection) {
        reflectionDao.updateReflection(ReflectionEntity.fromDomain(reflection))
    }

    override suspend fun analyzeReflectionWithGemini(text: String): Reflection {
        val apiKey = GeminiKeyManager.customApiKey ?: BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // Safe fallback if API key is not configured
            return Reflection(
                text = text,
                sentiment = "Calm",
                aiResponse = "That sounds insightful. Thank you for expressing yourself. (Demo/No API Key mode)"
            )
        }

        val prompt = "Analyze the user's daily reflection and respond in the format: [SENTIMENT] | [EMPATHETIC_RESPONSE].\n" +
                "SENTIMENT: Only use one of these words: Happy, Calm, Sad, Stressed, Alone, Angry, Motivated, or Anxious.\n" +
                "EMPATHETIC_RESPONSE: 1 to 2 warm, validating sentences of support (no diagnosis).\n" +
                "User reflection text:\n" +
                "\"$text\""

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart(text = prompt)))
            ),
            systemInstruction = GeminiContent(
                parts = listOf(GeminiPart(text = "You are a compassionate mental health virtual assistant peer. Validate feelings."))
            ),
            generationConfig = GenerationConfig(temperature = 0.5f)
        )

        return try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            val fullText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
            
            if (fullText.isNotEmpty() && fullText.contains("|")) {
                val parts = fullText.split("|", limit = 2)
                val sentiment = parts[0].trim().replace("[", "").replace("]", "")
                val aiResponse = parts[1].trim()
                Reflection(text = text, sentiment = sentiment, aiResponse = aiResponse)
            } else {
                val cleanText = fullText.trim()
                Reflection(text = text, sentiment = "Calm", aiResponse = cleanText.ifEmpty { "Thank you for reflecting today." })
            }
        } catch (e: Exception) {
            Reflection(
                text = text,
                sentiment = "Reflective",
                aiResponse = "Writing your feelings down is a beautiful step. Take care of yourself."
            )
        }
    }
}

class ExerciseRepositoryImpl(private val exerciseDao: ExerciseDao) : ExerciseRepository {
    override fun getAllExercises(): Flow<List<Exercise>> {
        return exerciseDao.getAllExercises().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun insertDefaultExercises(exercises: List<Exercise>) {
        val entities = exercises.map { ExerciseEntity.fromDomain(it) }
        // Only insert if the database is currently empty
        val currentCount = exerciseDao.getAllExercises().firstOrNull()?.size ?: 0
        if (currentCount == 0) {
            exerciseDao.insertExercises(entities)
        }
    }

    override suspend fun toggleExerciseCompletion(id: Int, completed: Boolean) {
        exerciseDao.updateExerciseCompletion(id, completed)
    }

    override suspend fun addCustomExercise(exercise: Exercise) {
        exerciseDao.insertExercise(ExerciseEntity.fromDomain(exercise))
    }
}

class ChatRepositoryImpl(private val chatDao: ChatDao) : ChatRepository {
    override fun getChatHistory(): Flow<List<ChatMessage>> {
        return chatDao.getAllMessages().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun saveMessage(message: ChatMessage) {
        chatDao.insertMessage(ChatMessageEntity.fromDomain(message))
    }

    override suspend fun clearHistory() {
        chatDao.clearHistory()
    }

    override suspend fun getGeminiChatResponse(userPrompt: String, history: List<ChatMessage>): ChatMessage {
        val apiKey = GeminiKeyManager.customApiKey ?: BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return ChatMessage(
                id = UUID.randomUUID().toString(),
                role = "model",
                content = "I'm in demo mode because the API key is not configured in the Secrets panel. But I'm listening! Please declare your GEMINI_API_KEY."
            )
        }

        // Map chat history so Gemini has full conversational context
        val geminiContents = history.map { message ->
            GeminiContent(
                role = if (message.role == "model") "model" else "user",
                parts = listOf(GeminiPart(text = message.content))
            )
        }

        val request = GeminiRequest(
            contents = geminiContents,
            systemInstruction = GeminiContent(
                parts = listOf(GeminiPart(text = "You are Max/Arya, an empathetic virtual mental health companion. " +
                        "Avoid diagnosing, medical advice, or therapeutic intervention. " +
                        "Validate the user's emotions, offering kind words and wellness insights. Keep answers relatively short (1 to 3 paragraphs max) and very friendly."))
            ),
            generationConfig = GenerationConfig(temperature = 0.7f)
        )

        return try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            val replyText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
            ChatMessage(
                id = UUID.randomUUID().toString(),
                role = "model",
                content = replyText.ifEmpty { "Thank you for sharing your thoughts with me. I am here for you." }
            )
        } catch (e: Exception) {
            ChatMessage(
                id = UUID.randomUUID().toString(),
                role = "model",
                content = "That sounds really tough. Please remember that you aren't alone and I'm always here to listen. (Network Error: ${e.localizedMessage})"
            )
        }
    }
}
