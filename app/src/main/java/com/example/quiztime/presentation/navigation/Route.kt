package com.example.quiztime.presentation.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed interface Route {

    @Serializable
    data object DashboardRoute : Route

    @Serializable
    data class QuizScreenRoute(val topicCode: Int) : Route

    @Serializable
    data object ResultRoute : Route

    @Serializable
    data class IssueReportRoute(val questionId: String) : Route
}