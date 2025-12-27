package com.example.quiztime.data.mapper

import com.example.quiztime.data.local.entity.QuizTopicEntity
import com.example.quiztime.data.remote.dto.QuizTopicDto
import com.example.quiztime.data.util.Constant.BASE_URL
import com.example.quiztime.domain.model.QuizTopic

private fun QuizTopicDto.toQuizTopic(): QuizTopic = QuizTopic(
    id = id,
    name = name,
    imgUrl = BASE_URL + imgUrl,
    code = code
)

private fun QuizTopicDto.toQuizTopicEntity(): QuizTopicEntity = QuizTopicEntity(
    id = id,
    name = name,
    imgUrl = BASE_URL + imgUrl,
    code = code
)

fun QuizTopicEntity.entityToQuizTopic(): QuizTopic = QuizTopic(
    id = id,
    name = name,
    imgUrl = imgUrl,
    code = code
)

fun List<QuizTopicDto>.toQuizTopics() = map { it.toQuizTopic() }
fun List<QuizTopicDto>.toQuizTopicEntity() = map { it.toQuizTopicEntity() }
fun List<QuizTopicEntity>.entityToQuizTopics() = map { it.entityToQuizTopic() }