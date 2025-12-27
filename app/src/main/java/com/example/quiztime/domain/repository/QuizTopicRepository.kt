package com.example.quiztime.domain.repository

import com.example.quiztime.domain.model.QuizTopic
import com.example.quiztime.domain.util.AppResult
import com.example.quiztime.domain.util.DataError

interface QuizTopicRepository {

    suspend fun getQuizTopics(): AppResult<List<QuizTopic>, DataError>

    suspend fun getQuizTopicByCode(topicCode: Int): AppResult<QuizTopic, DataError>
}