package com.example.quiztime.data.mapper

import com.example.quiztime.data.local.entity.QuizQuestionEntity
import com.example.quiztime.data.remote.dto.QuizQuestionDto
import com.example.quiztime.domain.model.QuizQuestion
import kotlin.collections.map

private fun QuizQuestionDto.toQuizQuestion(): QuizQuestion = QuizQuestion(
    id = id,
    topicCode = topicCode,
    question = question,
    correctAnswer = correctAnswer,
    allOptions = (incorrectAnswers + correctAnswer).shuffled(),
    explanation = explanation
)

private fun QuizQuestionDto.toQuizQuestionEntity(): QuizQuestionEntity = QuizQuestionEntity(
    id = id,
    topicCode = topicCode,
    question = question,
    correctAnswer = correctAnswer,
    incorrectAnswers = incorrectAnswers,
    explanation = explanation
)

fun QuizQuestionEntity.toQuizQuestion(): QuizQuestion = QuizQuestion(
    id = id,
    topicCode = topicCode,
    question = question,
    correctAnswer = correctAnswer,
    allOptions = (incorrectAnswers + correctAnswer).shuffled(),
    explanation = explanation
)

fun List<QuizQuestionDto>.toQuizQuestions() = map { it.toQuizQuestion() }
fun List<QuizQuestionDto>.toQuizQuestionsEntity() = map { it.toQuizQuestionEntity() }
fun List<QuizQuestionEntity>.entityToQuizQuestions() = map { it.toQuizQuestion() }
