package com.example.quiztime.data.mapper

import com.example.quiztime.data.local.entity.UserAnswerEntity
import com.example.quiztime.domain.model.UserAnswer

private fun UserAnswer.toUserAnswerEntity(): UserAnswerEntity = UserAnswerEntity(
    questionId = questionId,
    selectedOption = selectedOption
)

private fun UserAnswerEntity.toUserAnswer(): UserAnswer = UserAnswer(
    questionId = questionId,
    selectedOption = selectedOption
)

fun List<UserAnswer>.toUserAnswersEntity() = map { it.toUserAnswerEntity() }
fun List<UserAnswerEntity>.toUserAnswers() = map { it.toUserAnswer() }