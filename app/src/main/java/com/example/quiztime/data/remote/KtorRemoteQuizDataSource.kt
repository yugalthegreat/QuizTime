package com.example.quiztime.data.remote

import com.example.quiztime.data.remote.dto.IssueReportDto
import com.example.quiztime.data.remote.dto.QuizQuestionDto
import com.example.quiztime.data.remote.dto.QuizTopicDto
import com.example.quiztime.data.util.Constant.BASE_URL
import com.example.quiztime.domain.util.AppResult
import com.example.quiztime.domain.util.DataError
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody

class KtorRemoteQuizDataSource(private val httpClient: HttpClient) : RemoteQuizDataSource {

    override suspend fun getQuizTopics(): AppResult<List<QuizTopicDto>, DataError> {
        return safeCall<List<QuizTopicDto>>(
            execute = {
                httpClient.get(urlString = "$BASE_URL/quiz/topics")
            }
        )
    }


    override suspend fun getQuizQuestions(topicCode: Int): AppResult<List<QuizQuestionDto>, DataError> {
        //aise bhi kar sakte hai kyuki hamare safeCall function me lambda hai
        return safeCall<List<QuizQuestionDto>> {
            httpClient.get(urlString = "$BASE_URL/quiz/questions/random") {
                parameter("topicCode", topicCode)
            }
        }
    }

    override suspend fun insertIssueReport(report: IssueReportDto): AppResult<Unit, DataError> {
        return safeCall<Unit> {
            httpClient.post(urlString = "$BASE_URL/report/issues") {
                setBody(report)
            }
        }
    }
}


