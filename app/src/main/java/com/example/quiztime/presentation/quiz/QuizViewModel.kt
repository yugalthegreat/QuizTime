package com.example.quiztime.presentation.quiz

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.quiztime.domain.model.UserAnswer
import com.example.quiztime.domain.repository.QuizQuestionRepository
import com.example.quiztime.domain.repository.QuizTopicRepository
import com.example.quiztime.domain.repository.UserPreferencesRepository
import com.example.quiztime.domain.util.onFailure
import com.example.quiztime.domain.util.onSuccess
import com.example.quiztime.presentation.navigation.Route
import com.example.quiztime.presentation.util.getErrorMessage
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


class QuizViewModel(
    savedStateHandle: SavedStateHandle,
    private val questionRepository: QuizQuestionRepository,
    private val topicRepository: QuizTopicRepository,
    private val userReferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val topicCode = savedStateHandle.toRoute<Route.QuizScreenRoute>().topicCode

    private val _state = MutableStateFlow(QuizState())
    val state = _state.asStateFlow()

//    private val _event = MutableSharedFlow<QuizEvent>()
//    val event = _event.asSharedFlow()

    private val _event = Channel<QuizEvent>()
    val event = _event.receiveAsFlow()

    init {
        setupQuiz()
    }

    fun onAction(action: QuizAction) {
        when (action) {
            QuizAction.NextQuestionButtonClick -> {


                /* isme maine jo comment kiya hai wo isliye kiya hai kyuki hamne isme state ka use kiya hai,
                 aur hame direct state ki value ko modify nahi karna chahiye
                jyada jankari ke liye is code ko gemini me paste karke puch lo.. pta chal jayega.. */


//                val newIndex = (state.value.currentQuestionIndex + 1)
//                    .coerceAtMost(state.value.questions.lastIndex)

                _state.update {
                    val newIndex =
                        (it.currentQuestionIndex + 1).coerceAtMost(it.questions.lastIndex)
                    it.copy(currentQuestionIndex = newIndex)
                }
            }

            QuizAction.PrevQuestionButtonClick -> {

//                val newIndex = (state.value.currentQuestionIndex - 1)
//                    .coerceAtLeast(0)

                _state.update {
                    val newIndex = (it.currentQuestionIndex - 1).coerceAtLeast(0)
                    it.copy(currentQuestionIndex = newIndex)
                }
            }

            is QuizAction.JumpToQuestion -> {
                _state.update {
                    it.copy(currentQuestionIndex = action.index)
                }
            }

            is QuizAction.OnOptionSelected -> {

                // 1st Approach (3rd best)

                /*  _state.update { currentState ->

                     // Current list ki copy banayi (Mutable taaki edit kar sakein)
                     val currentAnswers = currentState.answers.toMutableList()
                    val newAnswer = UserAnswer(questionId = action.questionId, selectedOption = action.answer) // Parameter order check kar lena

                     //  Check kiya: Kya ye question pehle se list me hai?
                     val existingAnswerIndex = currentAnswers.indexOfFirst { it.questionId == action.questionId }

                     if (existingAnswerIndex != -1) {
                         // CASE A: Agar mil gaya, to wahi replace kar do (Update)
                         currentAnswers[existingAnswerIndex] = newAnswer
                     } else {
                         // CASE B: Agar nahi mila, to list ke end me add kar do (Insert)
                         currentAnswers.add(newAnswer)
                     }

                     // State update kar di
                     currentState.copy(answers = currentAnswers)
                 } */

                // 2nd Approach (2nd best)

                /*  _state.update { currentState ->
                      val newAnswer = UserAnswer(questionId = action.questionId, selectedOption = action.answer)

                    // 1. Check karein ki kya is questionId ka answer pehle se list me hai?
                    val doesAnswerExist = currentState.answers.any { it.questionId == action.questionId }

                    val updatedAnswersList = if (doesAnswerExist) {
                        // CASE A: Answer pehle se hai -> Purane ko Naye se REPLACE karein
                        currentState.answers.map { existingAnswer ->
                            if (existingAnswer.questionId == action.questionId) {
                                newAnswer // Purane ki jagah naya answer
                            } else {
                                existingAnswer // Baaki sab waisa hi rahega
                            }
                        }
                    } else {
                        // CASE B: Naya answer hai -> List me ADD karein
                        currentState.answers + newAnswer
                    }

                    // 2. State update karein
                    currentState.copy(answers = updatedAnswersList)
                } */

                // 3rd Approach (Best)

                _state.update { state ->
                    val newAnswer =
                        UserAnswer(questionId = action.questionId, selectedOption = action.answer)

                    state.copy(
                        answers = state.answers
                            .filterNot { it.questionId == action.questionId } + newAnswer
                    )
                }

            }

            QuizAction.ExitQuizButtonClick -> {
                _state.update { it.copy(isExitQuizDialogOpen = true) }
            }

            QuizAction.ExitQuizDialogDismiss -> {
                _state.update { it.copy(isExitQuizDialogOpen = false) }
            }

            QuizAction.ExitQuizConfirmButtonClick -> {
                _state.update { it.copy(isExitQuizDialogOpen = true) }
                _event.trySend(QuizEvent.NavigateToDashboardScreen)

            }

            QuizAction.SubmitQuizButtonClick -> {
                _state.update { it.copy(isSubmitQuizDialogOpen = true) }
            }

            QuizAction.SubmitQuizDialogDismiss -> {
                _state.update { it.copy(isSubmitQuizDialogOpen = false) }
            }

            QuizAction.SubmitQuizConfirmButtonClick -> {
                _state.update { it.copy(isSubmitQuizDialogOpen = false) }
                submitQuiz()
            }

            QuizAction.Refresh -> {
                setupQuiz()
            }
        }
    }

    fun setupQuiz() {
        viewModelScope.launch {

            _state.update {
                it.copy(isLoading = true, loadingMessage = "Setting up Quiz...")
            }

            getQuizTopicName(topicCode)
            getQuizQuestions(topicCode)

            _state.update {
                it.copy(isLoading = false, loadingMessage = null)
            }
        }
    }

    private suspend fun getQuizQuestions(topicCode: Int) {

        questionRepository.fetchAndSaveQuizQuestions(topicCode)
            .onSuccess { quizQuestions ->
                _state.update {
                    it.copy(
                        questions = quizQuestions,
                        errorMessage = null
                    )
                }
            }
            .onFailure { error ->
                _state.update {
                    it.copy(
                        questions = emptyList(),
                        errorMessage = error.getErrorMessage()
                    )
                }
            }
    }

    private suspend fun getQuizTopicName(topicCode: Int) {

        topicRepository.getQuizTopicByCode(topicCode)
            .onSuccess { quizTopic ->
                _state.update {
                    it.copy(topBarTitle = quizTopic.name + " Quiz")
                }
            }
            .onFailure { error ->
                _event.send(QuizEvent.ShowToast(message = error.getErrorMessage()))
            }
    }

    private fun submitQuiz() {
        viewModelScope.launch {
            _state.update {
                it.copy(isLoading = true, loadingMessage = "Submitting Quiz...")
            }
            saveUserAnswers()
            updateScore()
            _state.update {
                it.copy(isLoading = false, loadingMessage = null)
            }
            _event.send(QuizEvent.NavigateToResultScreen)
        }
    }

    private suspend fun saveUserAnswers() {

        questionRepository.saveUserAnswers(state.value.answers)
            .onFailure { error ->
                _event.send(QuizEvent.ShowToast(message = error.getErrorMessage()))
            }
    }

    private suspend fun updateScore() {

        val quizQuestions = state.value.questions
        val userAnswers = state.value.answers

        val correctAnswerCount = userAnswers.count { userAnswer ->
            val question = quizQuestions.find { it.id == userAnswer.questionId }
            question?.correctAnswer == userAnswer.selectedOption
        }

        val previousAttempted = userReferencesRepository.getQuestionAttempted().first()
        val previousAnswers = userReferencesRepository.getCorrectAnswers().first()

        val totalAttempted = previousAttempted + userAnswers.size
        val totalCorrect = previousAnswers + correctAnswerCount

        userReferencesRepository.saveScore(
            questionAttempted = totalAttempted,
            correctAnswers = totalCorrect
        )
    }
}