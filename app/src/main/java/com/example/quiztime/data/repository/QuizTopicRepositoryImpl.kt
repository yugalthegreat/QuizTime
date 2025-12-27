package com.example.quiztime.data.repository

import android.util.Log.e
import com.example.quiztime.data.local.dao.QuizTopicDao
import com.example.quiztime.data.mapper.entityToQuizTopic
import com.example.quiztime.data.mapper.entityToQuizTopics
import com.example.quiztime.data.mapper.toQuizTopicEntity
import com.example.quiztime.data.mapper.toQuizTopics
import com.example.quiztime.data.remote.RemoteQuizDataSource
import com.example.quiztime.domain.model.QuizTopic
import com.example.quiztime.domain.repository.QuizTopicRepository
import com.example.quiztime.domain.util.AppResult
import com.example.quiztime.domain.util.DataError

class QuizTopicRepositoryImpl(
    private val remoteQuizDataSource: RemoteQuizDataSource,
    private val topicDao: QuizTopicDao
) : QuizTopicRepository {

    override suspend fun getQuizTopics(): AppResult<List<QuizTopic>, DataError> {

        return when (val result = remoteQuizDataSource.getQuizTopics()) {
            is AppResult.Success -> {
                val quizTopicsDto = result.data
                topicDao.refreshTopics(quizTopicsDto.toQuizTopicEntity())
                AppResult.Success(quizTopicsDto.toQuizTopics())
            }

            is AppResult.Failure -> {
                val cachedTopic = topicDao.getAllQuizTopics()
                if (cachedTopic.isNotEmpty()) {
                    AppResult.Success(cachedTopic.entityToQuizTopics())
                } else {
                    result
                }
            }
        }
    }

    override suspend fun getQuizTopicByCode(topicCode: Int): AppResult<QuizTopic, DataError> {

        return try {
            val topicEntity = topicDao.getQuizTopicByCode(topicCode)

            if (topicEntity != null) {
                AppResult.Success(topicEntity.entityToQuizTopic())
            } else {
                AppResult.Failure(DataError.Unknown(errorMessage = "Quiz Topic Not Found"))
            }
        } catch (e: Exception) {
            AppResult.Failure(DataError.Unknown(errorMessage = e.message))
        }

    }
}
