package com.example.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.database.DesignProjectEntity
import com.example.data.database.UserEntity
import com.example.data.repository.AuthRepository
import com.example.data.repository.ProjectRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface GenerateState {
    object Idle : GenerateState
    object Generating : GenerateState
    data class Success(val project: DesignProjectEntity) : GenerateState
    data class Error(val message: String) : GenerateState
}

class DashboardViewModel(
    private val authRepository: AuthRepository,
    private val projectRepository: ProjectRepository
) : ViewModel() {

    // Current Logged-in User Profile flow
    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    // Generation UI state
    private val _generateState = MutableStateFlow<GenerateState>(GenerateState.Idle)
    val generateState: StateFlow<GenerateState> = _generateState.asStateFlow()

    init {
        // Observe active session and fetch dynamic user profile
        viewModelScope.launch {
            authRepository.activeSessionFlow.collect { session ->
                if (session != null) {
                    val profile = authRepository.getUserProfile(session.userEmail)
                    _currentUser.value = profile
                } else {
                    _currentUser.value = null
                }
            }
        }
    }

    // Projects list streamed reactively using FlatMapLatest on active session
    @OptIn(ExperimentalCoroutinesApi::class)
    val userProjects: StateFlow<List<DesignProjectEntity>> = authRepository.activeSessionFlow
        .flatMapLatest { session ->
            if (session == null) {
                flowOf(emptyList())
            } else {
                projectRepository.getProjectsForUser(session.userEmail)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val totalCount: StateFlow<Int> = authRepository.activeSessionFlow
        .flatMapLatest { session ->
            if (session == null) flowOf(0) else projectRepository.getProjectCountForUser(session.userEmail)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    fun createDesign(prompt: String, category: String, stylePreset: String) {
        val userEmail = _currentUser.value?.email ?: return
        if (prompt.isBlank()) {
            _generateState.value = GenerateState.Error("Please enter a creative design prompt.")
            return
        }

        viewModelScope.launch {
            _generateState.value = GenerateState.Generating
            delay(1500) // Beautiful AI loader duration

            val colorHex = when (category) {
                "Logo" -> 0xFF3B82F6 // Cobalt
                "Web UI" -> 0xFF06B6D4 // Cyan
                "Poster" -> 0xFFEC4899 // Pink / Magenta
                "Illustration" -> 0xFFF59E0B // Amber / Orange
                else -> 0xFF8B5CF6 // Violet
            }

            // Capitalize first letter of prompt terms for title
            val cleanTitle = prompt.trim().split(" ")
                .take(3)
                .joinToString(" ") { it.replaceFirstChar { char -> char.uppercase() } }
                .ifEmpty { "Design Creation" }

            val project = DesignProjectEntity(
                userEmail = userEmail,
                prompt = prompt,
                title = cleanTitle,
                category = category,
                stylePreset = stylePreset,
                thumbnailColorHex = colorHex
            )

            projectRepository.createProject(
                email = userEmail,
                prompt = prompt,
                title = cleanTitle,
                category = category,
                stylePreset = stylePreset,
                thumbnailColorHex = colorHex
            )

            _generateState.value = GenerateState.Success(project)
        }
    }

    fun deleteProject(project: DesignProjectEntity) {
        viewModelScope.launch {
            projectRepository.deleteProject(project)
        }
    }

    fun updateProfile(fullName: String, avatarUrl: String) {
        val current = _currentUser.value ?: return
        viewModelScope.launch {
            val updated = current.copy(fullName = fullName.trim(), avatarUrl = avatarUrl.trim())
            authRepository.updateUserProfile(updated)
            _currentUser.value = updated
        }
    }

    fun clearAllProjects() {
        val userEmail = _currentUser.value?.email ?: return
        viewModelScope.launch {
            projectRepository.clearAllProjectsForUser(userEmail)
        }
    }

    fun resetGenerateState() {
        _generateState.value = GenerateState.Idle
    }

    class Factory(
        private val authRepository: AuthRepository,
        private val projectRepository: ProjectRepository
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return DashboardViewModel(authRepository, projectRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
