package com.example.quiztime.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quiztime.domain.repository.QuizTopicRepository
import com.example.quiztime.domain.repository.UserPreferencesRepository
import com.example.quiztime.domain.util.onFailure
import com.example.quiztime.domain.util.onSuccess
import com.example.quiztime.presentation.util.getErrorMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val topicRepository: QuizTopicRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _state = MutableStateFlow(DashboardState())
    val state = combine(
        _state,
        userPreferencesRepository.getQuestionAttempted(),
        userPreferencesRepository.getCorrectAnswers(),
        userPreferencesRepository.getUsername()
    ) { state, questionsAttempted, correctAnswers, username ->
        state.copy(
            questionsAttempted = questionsAttempted,
            correctAnswers = correctAnswers,
            userName = username
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = _state.value
    )

    init {
        getQuizTopics()
    }

    fun onAction(action: DashboardAction) {
        when (action) {

            DashboardAction.NameEditIconClick -> {
                _state.update {
                    it.copy(
                        userName = state.value.userName,
                        isNameEditDialogOpen = true
                    )
                }
            }

            DashboardAction.NameEditDialogConfirm -> {
                _state.update {
                    it.copy(isNameEditDialogOpen = false)
                }
                saveUsername(state.value.usernameTextFieldValue)
            }

            DashboardAction.NameEditDialogDismiss -> {
                _state.update {
                    it.copy(isNameEditDialogOpen = false)
                }
            }

            is DashboardAction.SetUserName -> {
                val usernameError = validateUserName(action.userName)
                _state.update {
                    it.copy(
                        usernameTextFieldValue = action.userName,
                        usernameError = usernameError
                    )
                }
            }

            DashboardAction.RefreshIconClick -> {
                getQuizTopics()
            }
        }
    }

    private fun getQuizTopics() {

        viewModelScope.launch {

            _state.update { it.copy(isLoading = true) }

            topicRepository.getQuizTopics()
                .onSuccess { quizTopics ->
                    _state.update {
                        it.copy(
                            quizTopics = quizTopics,
                            errorMessage = null,
                            isLoading = false
                        )
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            quizTopics = emptyList(),
                            errorMessage = error.getErrorMessage(),
                            isLoading = false
                        )
                    }
                }
        }
    }

    private fun saveUsername(username: String) {
        viewModelScope.launch {
            val trimmedUsername = username.trim()
            userPreferencesRepository.saveUsername(trimmedUsername)
        }
    }

    private fun validateUserName(userName: String): String? {
        return when {
            userName.isBlank() -> "Please enter Your Name"
            userName.length > 20 -> "Name is too long"
            userName.length < 3 -> "Name is too short"
            else -> null
        }
    }

}