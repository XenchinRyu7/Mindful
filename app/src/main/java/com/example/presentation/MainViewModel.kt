package com.example.presentation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.MindfulDatabase
import com.example.data.repository.ChatRepositoryImpl
import com.example.data.repository.ExerciseRepositoryImpl
import com.example.data.repository.MoodRepositoryImpl
import com.example.data.repository.ReflectionRepositoryImpl
import com.example.domain.model.ChatMessage
import com.example.domain.model.Exercise
import com.example.domain.model.MoodLog
import com.example.domain.model.Reflection
import com.example.domain.usecase.ManageExercisesUseCase
import com.example.domain.usecase.ManageReflectionUseCase
import com.example.domain.usecase.SupportChatUseCase
import com.example.domain.usecase.TrackMoodUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    
    // Database and Repositories Initialization (Constructorless DI for MVVM clean framework)
    private val database = MindfulDatabase.getDatabase(application)
    
    private val moodRepository = MoodRepositoryImpl(database.moodDao())
    private val reflectionRepository = ReflectionRepositoryImpl(database.reflectionDao())
    private val exerciseRepository = ExerciseRepositoryImpl(database.exerciseDao())
    private val chatRepository = ChatRepositoryImpl(database.chatDao())
    
    // Use Cases Initialization
    private val trackMoodUseCase = TrackMoodUseCase(moodRepository)
    private val manageReflectionUseCase = ManageReflectionUseCase(reflectionRepository)
    private val manageExercisesUseCase = ManageExercisesUseCase(exerciseRepository)
    private val supportChatUseCase = SupportChatUseCase(chatRepository)
    
    // Reactive UI States
    val moodHistory: StateFlow<List<MoodLog>> = trackMoodUseCase.getMoodHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        
    val reflections: StateFlow<List<Reflection>> = manageReflectionUseCase.getReflectionHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        
    val exercises: StateFlow<List<Exercise>> = manageExercisesUseCase.getExercises()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        
    val chatMessages: StateFlow<List<ChatMessage>> = supportChatUseCase.getChatMessages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    // Dynamic Weekly progress calculations driven as reactive combining flows
    val progressPercentage: StateFlow<Int> = exercises.combine(moodHistory) { currentExercises, moods ->
        val totalItems = currentExercises.size + (if (moods.isNotEmpty()) 1 else 0)
        if (totalItems == 0) return@combine 0
        
        val completedExercises = currentExercises.count { it.completed }
        val loggedMoodToday = if (moods.isNotEmpty()) 1 else 0
        
        val earned = completedExercises + loggedMoodToday
        val percent = (earned.toDouble() / totalItems.toDouble() * 100).toInt()
        percent.coerceIn(0, 100)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val prefs = application.getSharedPreferences("mindful_prefs", android.content.Context.MODE_PRIVATE)

    private val _onboardingCompleted = MutableStateFlow(prefs.getBoolean("onboarding_completed", false))
    val onboardingCompleted: StateFlow<Boolean> = _onboardingCompleted.asStateFlow()

    private val _isLoggedInWithGoogle = MutableStateFlow(prefs.getBoolean("is_logged_in", false))
    val isLoggedInWithGoogle: StateFlow<Boolean> = _isLoggedInWithGoogle.asStateFlow()

    private val _googleEmail = MutableStateFlow(prefs.getString("user_email", "") ?: "")
    val googleEmail: StateFlow<String> = _googleEmail.asStateFlow()

    private val _isDarkMode = MutableStateFlow(prefs.getBoolean("is_dark_mode", true)) // Preset true for polished aesthetic dark mode focus
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _authorizedGeminiApiKey = MutableStateFlow(prefs.getString("custom_api_key", "") ?: "")
    val authorizedGeminiApiKey: StateFlow<String> = _authorizedGeminiApiKey.asStateFlow()

    // Interaction Inputs
    private val _selectedTab = MutableStateFlow(0) // 0: Home, 1: Exercises/Practices, 2: Shared Support Chat, 3: Profile Stats
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()
    
    private val _reflectionInput = MutableStateFlow("")
    val reflectionInput: StateFlow<String> = _reflectionInput.asStateFlow()
    
    private val _isAnalyzingReflection = MutableStateFlow(false)
    val isAnalyzingReflection: StateFlow<Boolean> = _isAnalyzingReflection.asStateFlow()
    
    private val _chatInput = MutableStateFlow("")
    val chatInput: StateFlow<String> = _chatInput.asStateFlow()
    
    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()
    
    // Static Stats customizable via Profile Tab
    private val _sleepScore = MutableStateFlow(84)
    val sleepScore: StateFlow<Int> = _sleepScore.asStateFlow()
    
    private val _userName = MutableStateFlow(prefs.getString("user_name", "Arya") ?: "Arya")
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _selectedDate = MutableStateFlow(
        java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
    )
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    init {
        val savedKey = prefs.getString("custom_api_key", "") ?: ""
        if (savedKey.isNotEmpty()) {
            com.example.data.repository.GeminiKeyManager.customApiKey = savedKey
        }
        viewModelScope.launch {
            // Seed base values for local database
            manageExercisesUseCase.populateInitialExercises()
            
            // Check if Chat needs initial greeting
            val currentMsgs = supportChatUseCase.getChatMessages().first()
            if (currentMsgs.isEmpty()) {
                supportChatUseCase.sendInitialGreeting()
            }
        }
    }

    fun onTabSelected(index: Int) {
        _selectedTab.value = index
    }

    fun updateReflectionInput(text: String) {
        _reflectionInput.value = text
    }

    fun updateChatInput(text: String) {
        _chatInput.value = text
    }

    fun setSleepScore(score: Int) {
        _sleepScore.value = score.coerceIn(0, 100)
    }

    fun updateUserName(name: String) {
        if (name.isNotBlank()) {
            _userName.value = name.trim()
        }
    }

    fun logMood(emoji: String, label: String, colorHex: String) {
        viewModelScope.launch {
            trackMoodUseCase.logMood(emoji, label, colorHex)
        }
    }

    fun submitReflection() {
        val text = _reflectionInput.value.trim()
        if (text.isEmpty()) return
        
        viewModelScope.launch {
            _isAnalyzingReflection.value = true
            _reflectionInput.value = "" // Clear field for responsiveness
            try {
                manageReflectionUseCase.submitDailyReflection(text)
            } catch (e: Exception) {
                // Handled gracefully inside UseCase via offline reflection fallback
            } finally {
                _isAnalyzingReflection.value = false
            }
        }
    }

    fun toggleExercise(id: Int, completed: Boolean) {
        viewModelScope.launch {
            manageExercisesUseCase.toggleExercise(id, completed)
        }
    }

    fun sendChatMessage() {
        val text = _chatInput.value.trim()
        if (text.isEmpty()) return
        
        viewModelScope.launch {
            _isChatLoading.value = true
            _chatInput.value = "" // Instantly clear input
            try {
                val currentHistory = chatMessages.value
                supportChatUseCase.sendUserMessage(text, currentHistory)
            } catch (e: Exception) {
                // Handled gracefully in Chat Repository via network-error fallback
            } finally {
                _isChatLoading.value = false
            }
        }
    }

    fun clearChatHistory() {
        viewModelScope.launch {
            supportChatUseCase.clearChat()
        }
    }

    fun selectDate(dateStr: String) {
        _selectedDate.value = dateStr
    }

    fun addCustomActivity(title: String, category: String, durationMinutes: Int, colorHex: String) {
        viewModelScope.launch {
            manageExercisesUseCase.addCustomExercise(
                title = title,
                category = category,
                durationMinutes = durationMinutes,
                colorHex = colorHex,
                dateString = _selectedDate.value
            )
        }
    }

    fun completeOnboarding() {
        prefs.edit().putBoolean("onboarding_completed", true).apply()
        _onboardingCompleted.value = true
    }

    fun loginWithGoogle(email: String, displayName: String, customApiKey: String) {
        prefs.edit()
            .putBoolean("is_logged_in", true)
            .putString("user_email", email)
            .putString("user_name", displayName)
            .putString("custom_api_key", customApiKey)
            .putBoolean("onboarding_completed", true)
            .apply()

        _isLoggedInWithGoogle.value = true
        _googleEmail.value = email
        _userName.value = displayName
        _authorizedGeminiApiKey.value = customApiKey
        _onboardingCompleted.value = true
        
        com.example.data.repository.GeminiKeyManager.customApiKey = customApiKey.ifEmpty { null }
    }

    fun logout() {
        prefs.edit()
            .putBoolean("is_logged_in", false)
            .putString("user_email", "")
            .putString("user_name", "Arya")
            .putString("custom_api_key", "")
            .putBoolean("onboarding_completed", false)
            .apply()

        _isLoggedInWithGoogle.value = false
        _googleEmail.value = ""
        _userName.value = "Arya"
        _authorizedGeminiApiKey.value = ""
        _onboardingCompleted.value = false
        _selectedTab.value = 0
        
        com.example.data.repository.GeminiKeyManager.customApiKey = null
    }

    fun updateGeminiApiKey(apiKey: String) {
        prefs.edit().putString("custom_api_key", apiKey).apply()
        _authorizedGeminiApiKey.value = apiKey
        com.example.data.repository.GeminiKeyManager.customApiKey = apiKey.ifEmpty { null }
    }

    fun toggleDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean("is_dark_mode", enabled).apply()
        _isDarkMode.value = enabled
    }

    fun deleteReflection(reflection: Reflection) {
        viewModelScope.launch {
            manageReflectionUseCase.deleteReflection(reflection)
        }
    }

    fun updateReflection(reflection: Reflection, newText: String) {
        viewModelScope.launch {
            _isAnalyzingReflection.value = true
            try {
                manageReflectionUseCase.updateReflection(reflection, newText)
            } finally {
                _isAnalyzingReflection.value = false
            }
        }
    }
}
