package com.example.quiztime.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.quiztime.data.util.Constant.CORRECT_ANSWERS_PREF_KEY
import com.example.quiztime.data.util.Constant.QUESTIONS_ATTEMPTED_PREF_KEY
import com.example.quiztime.data.util.Constant.USER_NAME_PREF_KEY
import com.example.quiztime.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UserPreferencesRepositoryImpl(
    private val prefs: DataStore<Preferences>
) : UserPreferencesRepository {

    companion object {
        private val QUESTIONS_ATTEMPTED_KEY = intPreferencesKey(name = QUESTIONS_ATTEMPTED_PREF_KEY)
        private val CORRECT_ANSWERS_KEY = intPreferencesKey(name = CORRECT_ANSWERS_PREF_KEY)
        private val USER_NAME__KEY = stringPreferencesKey(name = USER_NAME_PREF_KEY)
    }

    override fun getQuestionAttempted(): Flow<Int> {
        return prefs.data.map { preferences ->
            preferences[QUESTIONS_ATTEMPTED_KEY] ?: 0
        }
    }

    override fun getCorrectAnswers(): Flow<Int> {
        return prefs.data.map { preferences ->
            preferences[CORRECT_ANSWERS_KEY] ?: 0
        }
    }

    override suspend fun saveScore(
        questionAttempted: Int,
        correctAnswers: Int
    ) {
        prefs.edit { preferences ->
            preferences[QUESTIONS_ATTEMPTED_KEY] = questionAttempted
            preferences[CORRECT_ANSWERS_KEY] = correctAnswers
        }
    }

    override fun getUsername(): Flow<String> {
        return prefs.data.map { preferences ->
            preferences[USER_NAME__KEY] ?: "Android Developer"
        }
    }

    override suspend fun saveUsername(username: String) {
        prefs.edit { preferences ->
            preferences[USER_NAME__KEY] = username
        }
    }
}