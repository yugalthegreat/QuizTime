package com.example.quiztime.data.local

import android.content.Context
import androidx.room.Room
import com.example.quiztime.data.util.Constant.QUIZ_DATABASE_NAME

object DatabaseFactory {

    fun create(context: Context): QuizDatabase {
        return Room.databaseBuilder(
                context = context.applicationContext,
                klass = QuizDatabase::class.java,
                name = QUIZ_DATABASE_NAME
            )
            .fallbackToDestructiveMigration(true)
            .build()
    }

}