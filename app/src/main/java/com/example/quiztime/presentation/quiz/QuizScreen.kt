package com.example.quiztime.presentation.quiz

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import com.example.quiztime.domain.model.QuizQuestion
import com.example.quiztime.domain.model.UserAnswer
import com.example.quiztime.presentation.common_component.ErrorScreen
import com.example.quiztime.presentation.quiz.component.ExitQuizDialog
import com.example.quiztime.presentation.quiz.component.QuizScreenLoadingContent
import com.example.quiztime.presentation.quiz.component.QuizScreenTopBar
import com.example.quiztime.presentation.quiz.component.QuizSubmitButtons
import com.example.quiztime.presentation.quiz.component.SubmitQuizDialog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

@Composable
fun QuizScreen(
    state: QuizState,
    event: Flow<QuizEvent>,
    navigateToDashboardScreen: () -> Unit,
    navigateToResultScreen: () -> Unit,
    onAction: (QuizAction) -> Unit
) {

    val context = LocalContext.current

    LaunchedEffect(key1 = Unit) {
        event.collect { event ->
            when (event) {
                is QuizEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                }

                QuizEvent.NavigateToDashboardScreen -> navigateToDashboardScreen()

                QuizEvent.NavigateToResultScreen -> navigateToResultScreen()

            }
        }
    }

    SubmitQuizDialog(
        isOpen = state.isSubmitQuizDialogOpen,
        onDialogDismiss = { onAction(QuizAction.SubmitQuizDialogDismiss) },
        onConfirmButtonClick = { onAction(QuizAction.SubmitQuizConfirmButtonClick) }
    )

    ExitQuizDialog(
        isOpen = state.isExitQuizDialogOpen,
        onDialogDismiss = { onAction(QuizAction.ExitQuizDialogDismiss) },
        onConfirmButtonClick = { onAction(QuizAction.ExitQuizConfirmButtonClick) }
    )

    Column(modifier = Modifier.fillMaxSize()) {
        QuizScreenTopBar(
            title = state.topBarTitle,
            onExitQuizButtonClick = { onAction(QuizAction.ExitQuizButtonClick) }
        )

        if (state.isLoading) {
            QuizScreenLoadingContent(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface),
                loadingMessage = state.loadingMessage
            )
        } else {
            when {
                state.errorMessage != null -> {
                    ErrorScreen(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.surface),
                        errorMessage = state.errorMessage,
                        onRefreshIconClick = { onAction(QuizAction.Refresh) }
                    )
                }

                state.questions.isEmpty() -> {
                    ErrorScreen(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.surface),
                        errorMessage = "No Quiz Question Available",
                        onRefreshIconClick = { onAction(QuizAction.Refresh) }
                    )
                }

                else -> {
                    QuizScreenContent(
                        state = state,
                        onAction = onAction
                    )
                }
            }
        }
    }
}

@Composable
private fun QuizScreenContent(
    modifier: Modifier = Modifier,
    state: QuizState,
    onAction: (QuizAction) -> Unit
) {

    val pagerState = rememberPagerState(
        pageCount = { state.questions.size }
    )

    LaunchedEffect(key1 = pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { pageIndex ->
            onAction(QuizAction.JumpToQuestion(pageIndex))
        }
    }

    LaunchedEffect(key1 = state.currentQuestionIndex) {
        pagerState.animateScrollToPage(state.currentQuestionIndex)
    }

    Column(modifier = modifier.fillMaxSize()) {
        QuestionNavigationRow(
            currentQuestionIndex = state.currentQuestionIndex,
            questions = state.questions,
            answers = state.answers,
            onTabSelected = { index ->
                onAction(QuizAction.JumpToQuestion(index))
            }
        )
        Spacer(modifier = Modifier.height(20.dp))

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
        ) { page ->
            QuestionItem(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(15.dp)
                    .verticalScroll(rememberScrollState()),
                questions = state.questions,
                currentQuestionIndex = page,
                answers = state.answers,
                onOptionSelected = { questionId, option ->
                    onAction(QuizAction.OnOptionSelected(questionId = questionId, answer = option))
                }
            )
        }

        QuizSubmitButtons(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            isPreviousButtonEnable = state.currentQuestionIndex != 0,
            isNextButtonEnable = state.currentQuestionIndex != state.questions.lastIndex,
            onPreviousButtonClick = { onAction(QuizAction.PrevQuestionButtonClick) },
            onNextButtonClick = { onAction(QuizAction.NextQuestionButtonClick) },
            onSubmitButtonClick = { onAction(QuizAction.SubmitQuizButtonClick) }
        )
    }
}

@Composable
private fun QuestionNavigationRow(
    modifier: Modifier = Modifier,
    currentQuestionIndex: Int,
    questions: List<QuizQuestion>,
    answers: List<UserAnswer>,
    onTabSelected: (Int) -> Unit
) {
    PrimaryScrollableTabRow(
        modifier = modifier,
        selectedTabIndex = currentQuestionIndex,
        edgePadding = 0.dp
    ) {
        questions.forEachIndexed { index, question ->
            val containerColor = when {
                answers.any { it.questionId == question.id } -> {
                    MaterialTheme.colorScheme.secondaryContainer
                }

                else -> MaterialTheme.colorScheme.surface

            }
            Tab(
                modifier = Modifier.background(containerColor),
                selected = currentQuestionIndex == index,
                onClick = { onTabSelected(index) }
            ) {
                Text(
                    modifier = Modifier.padding(vertical = 10.dp),
                    text = "${index + 1}"
                )
            }
        }
    }
}

@Composable
private fun QuestionItem(
    modifier: Modifier = Modifier,
    questions: List<QuizQuestion>,
    currentQuestionIndex: Int,
    answers: List<UserAnswer>,
    onOptionSelected: (String, String) -> Unit
) {
    Column(modifier = modifier) {
        val currentQuestion = questions[currentQuestionIndex]
        val selectedAnswer = answers.find { it.questionId == currentQuestion.id }?.selectedOption
        Text(
            text = currentQuestion.question,
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            currentQuestion.allOptions.forEach { option ->
                OptionItem(
                    modifier = Modifier
                        .widthIn(min = 400.dp)
                        .padding(vertical = 10.dp),
                    option = option,
                    isSelected = option == selectedAnswer,
                    onClick = { onOptionSelected(currentQuestion.id, option) }
                )
            }
        }
    }
}

@Composable
private fun OptionItem(
    modifier: Modifier = Modifier,
    isSelected: Boolean,
    option: String,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .clickable { onClick() }
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.primary,
                shape = MaterialTheme.shapes.small
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = isSelected,
                onClick = onClick
            )
            Text(
                text = option,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

//@Preview(showBackground = true)
@PreviewScreenSizes
@Composable
private fun PreviewQuizScreen() {
    val dummyQuestionsList = List(size = 10) { index ->
        QuizQuestion(
            id = "$index",
            topicCode = 1,
            question = "Kotlin में type inference किसके कारण possible है?",
            allOptions = listOf("hello", "Kaise ho", "Niklo Bahar", "Sorry Saar"),
            correctAnswer = "Kaise ho",
            explanation = "Kotlin compiler variable का type खुद पहचान सकता है।"
        )
    }

    val dummyAnswersList = listOf(
        UserAnswer(questionId = "1", selectedOption = "Hello"),
        UserAnswer(questionId = "3", selectedOption = "Kaise Ho?")
    )

    val state = QuizState(
        questions = dummyQuestionsList,
        answers = dummyAnswersList,
        //isSubmitQuizDialogOpen = true
    )
    QuizScreen(
        state = state,
        navigateToResultScreen = {},
        navigateToDashboardScreen = {},
        onAction = {},
        event = emptyFlow()
    )
}