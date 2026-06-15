package com.example.ui.templates

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.database.SessionEntity
import com.example.data.database.TemplateEntity
import com.example.data.repository.AuthRepository
import com.example.data.repository.ProjectRepository
import com.example.data.repository.TemplateRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface UseTemplateState {
    object Idle : UseTemplateState
    object Processing : UseTemplateState
    data class Success(val title: String) : UseTemplateState
    data class Error(val error: String) : UseTemplateState
}

class TemplateViewModel(
    private val authRepository: AuthRepository,
    private val projectRepository: ProjectRepository,
    private val templateRepository: TemplateRepository
) : ViewModel() {

    // Seeding templates on ViewModel creation
    init {
        viewModelScope.launch {
            templateRepository.checkAndSeedTemplates()
        }
    }

    val activeSession: StateFlow<SessionEntity?> = authRepository.activeSessionFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

    private val _useTemplateState = MutableStateFlow<UseTemplateState>(UseTemplateState.Idle)
    val useTemplateState: StateFlow<UseTemplateState> = _useTemplateState.asStateFlow()

    // Combined query pipeline for search and category filtering
    val templates: StateFlow<List<TemplateEntity>> = combine(
        templateRepository.allTemplates,
        _searchQuery,
        _selectedCategory
    ) { all, query, category ->
        var list = all
        if (!category.isNullOrEmpty()) {
            list = list.filter { it.category.equals(category, ignoreCase = true) }
        }
        if (query.isNotEmpty()) {
            list = list.filter {
                it.title.contains(query, ignoreCase = true) ||
                it.category.contains(query, ignoreCase = true)
            }
        }
        list
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _selectedTemplateDetail = MutableStateFlow<TemplateEntity?>(null)
    val selectedTemplateDetail: StateFlow<TemplateEntity?> = _selectedTemplateDetail.asStateFlow()

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: String?) {
        _selectedCategory.value = category
    }

    fun fetchTemplateDetail(id: Int) {
        viewModelScope.launch {
            val detail = templateRepository.getTemplateById(id)
            _selectedTemplateDetail.value = detail
        }
    }

    fun resetTemplateDetail() {
        _selectedTemplateDetail.value = null
        _useTemplateState.value = UseTemplateState.Idle
    }

    fun useTemplate(template: TemplateEntity, customTitle: String) {
        val currentSession = activeSession.value
        if (currentSession == null) {
            _useTemplateState.value = UseTemplateState.Error("User is not signed in.")
            return
        }

        viewModelScope.launch {
            _useTemplateState.value = UseTemplateState.Processing
            try {
                // Parse thumbnail color to save
                // Extract badge color or background color for project preview
                val hexColor = try {
                    if (template.thumbnail.startsWith("0xFF")) {
                        template.thumbnail.substring(4).toLong(16) or 0xFF000000
                    } else {
                        0xFF4F46E5
                    }
                } catch (e: Exception) {
                    0xFF4F46E5
                }

                projectRepository.createProject(
                    email = currentSession.userEmail,
                    prompt = "Cloned from canvas template layout: ${template.title}",
                    title = customTitle.trim(),
                    category = template.category,
                    stylePreset = "Canva Template Preset",
                    thumbnailColorHex = hexColor
                )

                _useTemplateState.value = UseTemplateState.Success(customTitle)
            } catch (e: Exception) {
                _useTemplateState.value = UseTemplateState.Error(e.message ?: "Failed to replicate design.")
            }
        }
    }

    fun resetUseState() {
        _useTemplateState.value = UseTemplateState.Idle
    }

    // Factory pattern to inject standard dependencies safely
    class Factory(
        private val authRepository: AuthRepository,
        private val projectRepository: ProjectRepository,
        private val templateRepository: TemplateRepository
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(TemplateViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return TemplateViewModel(authRepository, projectRepository, templateRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
