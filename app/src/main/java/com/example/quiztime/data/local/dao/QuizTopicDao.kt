package com.example.quiztime.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.quiztime.data.local.entity.QuizTopicEntity

@Dao
interface QuizTopicDao {

    @Query("SELECT * FROM quiz_topics")
    suspend fun getAllQuizTopics(): List<QuizTopicEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizTopics(topics: List<QuizTopicEntity>)

    @Query("DELETE FROM quiz_topics")
    suspend fun clearAllQuizTopics()

    @Query("SELECT * FROM quiz_topics WHERE code = :topicCode")
    suspend fun getQuizTopicByCode(topicCode: Int): QuizTopicEntity?

    // ✅ MAGIC FUNCTION: Ye function Clear aur Insert ek hi jhatke me karega
    @Transaction
    suspend fun refreshTopics(topics: List<QuizTopicEntity>) {
        clearAllQuizTopics()
        insertQuizTopics(topics)
    }
}

