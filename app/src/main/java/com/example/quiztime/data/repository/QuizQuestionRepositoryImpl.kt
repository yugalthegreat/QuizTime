package com.example.quiztime.data.repository

import com.example.quiztime.data.local.dao.QuizQuestionDao
import com.example.quiztime.data.local.dao.UserAnswerDao
import com.example.quiztime.data.mapper.entityToQuizQuestions
import com.example.quiztime.data.mapper.toQuizQuestion
import com.example.quiztime.data.mapper.toQuizQuestions
import com.example.quiztime.data.mapper.toQuizQuestionsEntity
import com.example.quiztime.data.mapper.toUserAnswers
import com.example.quiztime.data.mapper.toUserAnswersEntity
import com.example.quiztime.data.remote.RemoteQuizDataSource
import com.example.quiztime.domain.model.QuizQuestion
import com.example.quiztime.domain.model.UserAnswer
import com.example.quiztime.domain.repository.QuizQuestionRepository
import com.example.quiztime.domain.util.AppResult
import com.example.quiztime.domain.util.DataError

class QuizQuestionRepositoryImpl(
    private val remoteQuizDataSource: RemoteQuizDataSource,
    private val questionDao: QuizQuestionDao,
    private val userAnswerDao: UserAnswerDao
) : QuizQuestionRepository {

    override suspend fun fetchAndSaveQuizQuestions(topicCode: Int): AppResult<List<QuizQuestion>, DataError> {

        return when (val result = remoteQuizDataSource.getQuizQuestions(topicCode)) {

            is AppResult.Success -> {
                val questionsDto = result.data
                userAnswerDao.clearAllUserAnswers()
                questionDao.refreshQuestions(questionsDto.toQuizQuestionsEntity())
                AppResult.Success(questionsDto.toQuizQuestions())
            }

            is AppResult.Failure -> result
        }
    }

    override suspend fun getQuizQuestions(): AppResult<List<QuizQuestion>, DataError> {

        return try {
            val questionEntity = questionDao.getAllQuizQuestions()
            if (questionEntity.isNotEmpty()) {
                AppResult.Success(questionEntity.entityToQuizQuestions())
            } else {
                AppResult.Failure(DataError.Unknown(errorMessage = "No Quiz Questions Found"))
            }
        } catch (e: Exception) {
            AppResult.Failure(DataError.Unknown(errorMessage = e.message))
        }
    }

    override suspend fun getQuizQuestionById(questionId: String): AppResult<QuizQuestion, DataError> {

        return try {
            val questionEntity = questionDao.getQuizQuestionsById(questionId)
            if (questionEntity != null) {
                AppResult.Success(questionEntity.toQuizQuestion())
            } else {
                AppResult.Failure(DataError.Unknown(errorMessage = "No Quiz Question Found"))
            }
        } catch (e: Exception) {
            AppResult.Failure(DataError.Unknown(errorMessage = e.message))
        }

    }

    override suspend fun saveUserAnswers(useAnswer: List<UserAnswer>): AppResult<Unit, DataError> {
        return try {
            val userAnswersEntity = useAnswer.toUserAnswersEntity()
            userAnswerDao.insertUserAnswers(userAnswersEntity)
            AppResult.Success(Unit)

        } catch (e: Exception) {
            AppResult.Failure(DataError.Unknown(errorMessage = e.message))
        }
    }

    override suspend fun getUserAnswers(): AppResult<List<UserAnswer>, DataError> {
        return try {
            val userAnswerEntity = userAnswerDao.getAllUserAnswers()
            if (userAnswerEntity.isNotEmpty()) {
                AppResult.Success(userAnswerEntity.toUserAnswers())
            } else {
                AppResult.Failure(DataError.Unknown(errorMessage = "No User Answers Found"))
            }
        } catch (e: Exception) {
            AppResult.Failure(DataError.Unknown(errorMessage = e.message))
        }
    }
}