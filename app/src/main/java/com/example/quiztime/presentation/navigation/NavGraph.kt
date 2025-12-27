package com.example.quiztime.presentation.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.quiztime.presentation.dashboard.DashboardScreen
import com.example.quiztime.presentation.dashboard.DashboardViewModel
import com.example.quiztime.presentation.issue_report.IssueReportScreen
import com.example.quiztime.presentation.issue_report.IssueReportViewModel
import com.example.quiztime.presentation.quiz.QuizScreen
import com.example.quiztime.presentation.quiz.QuizViewModel
import com.example.quiztime.presentation.result.ResultScreen
import com.example.quiztime.presentation.result.ResultViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun NavGraph(
    navController: NavHostController,
    paddingValues: PaddingValues
) {

    NavHost(
        startDestination = Route.DashboardRoute,
        navController = navController,
        modifier = Modifier.padding(paddingValues)
    ) {

        composable<Route.DashboardRoute> {

            val viewModel = koinViewModel<DashboardViewModel>()
            val state by viewModel.state.collectAsStateWithLifecycle()
            DashboardScreen(
                state = state,
                onAction = viewModel::onAction,
                onTopicCardClick = { navController.navigate(Route.QuizScreenRoute(topicCode = it)) }
            )
        }

        composable<Route.QuizScreenRoute> {

            val viewModel = koinViewModel<QuizViewModel>()
            val state by viewModel.state.collectAsStateWithLifecycle()


            QuizScreen(
                state = state,
                navigateToResultScreen = {
                    navController.navigate(Route.ResultRoute) {
                        popUpTo<Route.QuizScreenRoute> { inclusive = true }
                    }
                },
                navigateToDashboardScreen = { navController.navigateUp() },
                onAction = viewModel::onAction,
                event = viewModel.event
            )
        }

        composable<Route.ResultRoute> {

            val viewModel = koinViewModel<ResultViewModel>()
            val state by viewModel.state.collectAsStateWithLifecycle()
            ResultScreen(
                state = state,
                event = viewModel.event,
                onReportIconClick = { questionId ->
                    navController.navigate(Route.IssueReportRoute(questionId = questionId))
                },
                onStartNewQuiz = {
                    navController.navigate(Route.DashboardRoute) {
                        popUpTo<Route.ResultRoute> { inclusive = true }
                    }
                }
            )
        }

        composable<Route.IssueReportRoute> {

            val viewModel = koinViewModel<IssueReportViewModel>()
            val state by viewModel.state.collectAsStateWithLifecycle()

            IssueReportScreen(
                state = state,
                event = viewModel.event,
                onAction = viewModel::onAction,
                navigateBack = { navController.navigateUp() }
            )
        }
    }
}