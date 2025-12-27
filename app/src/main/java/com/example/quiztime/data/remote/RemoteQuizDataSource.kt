package com.example.quiztime.data.remote

import com.example.quiztime.data.remote.dto.IssueReportDto
import com.example.quiztime.data.remote.dto.QuizQuestionDto
import com.example.quiztime.data.remote.dto.QuizTopicDto
import com.example.quiztime.domain.util.AppResult
import com.example.quiztime.domain.util.DataError

interface RemoteQuizDataSource {

    suspend fun getQuizTopics(): AppResult<List<QuizTopicDto>, DataError>

    suspend fun getQuizQuestions(topicCode:Int): AppResult<List<QuizQuestionDto>, DataError>

    suspend fun insertIssueReport(report: IssueReportDto): AppResult<Unit, DataError>
}