package com.example.quiztime.presentation.result

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.quiztime.R
import com.example.quiztime.domain.model.QuizQuestion
import com.example.quiztime.domain.model.UserAnswer
import com.example.quiztime.presentation.theme.CustomGreen
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

@Composable
fun ResultScreen(
    state: ResultState,
    event: Flow<ResultEvent>,
    onReportIconClick: (String) -> Unit,
    onStartNewQuiz: () -> Unit
) {

    val context = LocalContext.current

    LaunchedEffect(key1 = Unit) {
        event.collect { event ->
            when (event) {
                is ResultEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(10.dp)
        ) {

            item {
                Scorecard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 80.dp, horizontal = 10.dp),
                    scorePercentage = state.scorePercentage,
                    correctAnswerCount = state.correctAnswerCount,
                    totalQuestions = state.totalQuestions
                )
            }

            item {
                Text(
                    text = "Quiz Questions",
                    style = MaterialTheme.typography.titleLarge,
                    textDecoration = TextDecoration.Underline
                )
            }

            items(state.quizQuestions) { question ->
                val userAnswers = state.userAnswers
                    .find { it.questionId == question.id }?.selectedOption
                QuestionItem(
                    modifier = Modifier.padding(vertical = 10.dp),
                    question = question,
                    userSelectedAnswer = userAnswers,
                    onReportIconClick = { onReportIconClick(question.id) }
                )
            }
        }
        Button(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(10.dp),
            onClick = onStartNewQuiz
        ) {
            Text(text = "Start New Quiz")
        }
    }
}

@Composable
private fun Scorecard(
    modifier: Modifier = Modifier,
    scorePercentage: Int,
    correctAnswerCount: Int,
    totalQuestions: Int
) {

    val resultText = when (scorePercentage) {
        in 71..100 -> "Congratulations! \nA Great performance!"
        in 41..70 -> "You did well, \nbut there's is a room for improvement."
        else -> "You may have struggled this time. \nMistakes are part of learning, keep learning!"
    }

    val resultIconResId = when (scorePercentage) {
        in 71..100 -> R.drawable.ic_emoji_laugh
        in 41..70 -> R.drawable.ic_emoji_smiley
        else -> R.drawable.ic_emoji_sad
    }

    Card(modifier = modifier) {
        Image(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(20.dp)
                .size(100.dp),
            painter = painterResource(id = resultIconResId),
            contentDescription = null
        )
        Text(
            modifier = Modifier
                .align(Alignment.CenterHorizontally),
            text = "You answered correctly $correctAnswerCount out of $totalQuestions.",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
        Text(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            text = resultText,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun QuestionItem(
    modifier: Modifier = Modifier,
    question: QuizQuestion,
    userSelectedAnswer: String?,
    onReportIconClick: () -> Unit
) {
    Column(modifier = modifier) {
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                modifier = Modifier.weight(1f),
                text = "Q: ${question.question}",
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = onReportIconClick) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = "Report"
                )

            }
        }

        question.allOptions.forEachIndexed { index, option ->
            val letter = when (index) {
                0 -> "(a) "
                1 -> "(b) "
                2 -> "(c) "
                3 -> "(d) "
                else -> ""
            }

            val optionColor = when (option) {
                question.correctAnswer -> CustomGreen
                userSelectedAnswer -> MaterialTheme.colorScheme.error
                else -> LocalContentColor.current
            }

            Text(
                text = letter + option,
                color = optionColor
            )
        }
        Text(
            modifier = Modifier.padding(vertical = 10.dp),
            text = question.explanation,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
        )
        HorizontalDivider()
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewResultScreen() {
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
        UserAnswer(questionId = "1", selectedOption = "hello"),
        UserAnswer(questionId = "3", selectedOption = "Kaise Ho?")
    )
    ResultScreen(
        state = ResultState(
            scorePercentage = 6 * 100 / 10,
            correctAnswerCount = 8,
            totalQuestions = 10,
            quizQuestions = dummyQuestionsList,
            userAnswers = dummyAnswersList
        ),
        onStartNewQuiz = {},
        onReportIconClick = {},
        event = emptyFlow()
    )
}