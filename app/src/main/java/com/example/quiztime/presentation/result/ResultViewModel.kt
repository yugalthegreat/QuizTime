package com.example.quiztime.presentation.result

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quiztime.domain.repository.QuizQuestionRepository
import com.example.quiztime.domain.util.onFailure
import com.example.quiztime.domain.util.onSuccess
import com.example.quiztime.presentation.util.getErrorMessage
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ResultViewModel(
    private val questionRepository: QuizQuestionRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ResultState())
    val state = _state

    private val _event = Channel<ResultEvent>()
    val event = _event.receiveAsFlow()

    init {
        fetchData()
    }

    private fun fetchData(){
        viewModelScope.launch {
            getQuizQuestions()
            getUserAnswers()
            updateResult()
        }
    }

    private suspend fun getQuizQuestions() {
        questionRepository.getQuizQuestions()
            .onSuccess { quizQuestions ->
                _state.update {
                    it.copy(quizQuestions = quizQuestions)
                }
            }
            .onFailure { error ->
                _event.send(ResultEvent.ShowToast(error.getErrorMessage()))
            }
    }

    private suspend fun getUserAnswers() {
        questionRepository.getUserAnswers()
            .onSuccess { userAnswers ->
                _state.update {
                    it.copy(userAnswers = userAnswers)
                }
            }
            .onFailure { error ->
                _event.send(ResultEvent.ShowToast(error.getErrorMessage()))
            }
    }

    private fun updateResult() {
        val quizQuestions = state.value.quizQuestions
        val userAnswers = state.value.userAnswers

        val totalQuestions = quizQuestions.size
        val correctAnswerCount = userAnswers.count { userAnswer ->
            val question = quizQuestions.find { it.id == userAnswer.questionId }
            question?.correctAnswer == userAnswer.selectedOption
        }
        val scorePercentage = if (totalQuestions > 0) {
            (correctAnswerCount * 100) / totalQuestions
        } else 0

        _state.update {
            it.copy(
                totalQuestions = totalQuestions,
                correctAnswerCount = correctAnswerCount,
                scorePercentage = scorePercentage
            )
        }
    }

}