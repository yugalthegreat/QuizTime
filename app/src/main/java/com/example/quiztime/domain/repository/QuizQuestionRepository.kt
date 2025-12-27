package com.example.quiztime.domain.repository

import com.example.quiztime.domain.model.QuizQuestion
import com.example.quiztime.domain.model.UserAnswer
import com.example.quiztime.domain.util.AppResult
import com.example.quiztime.domain.util.DataError

interface QuizQuestionRepository {

    suspend fun fetchAndSaveQuizQuestions(topicCode: Int): AppResult<List<QuizQuestion>, DataError>

    suspend fun getQuizQuestions(): AppResult<List<QuizQuestion>, DataError>

    suspend fun getQuizQuestionById(questionId: String): AppResult<QuizQuestion, DataError>

    suspend fun saveUserAnswers(useAnswer: List<UserAnswer>): AppResult<Unit, DataError>

    suspend fun getUserAnswers(): AppResult<List<UserAnswer>, DataError>

}

