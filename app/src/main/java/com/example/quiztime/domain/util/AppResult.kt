package com.example.quiztime.domain.util

sealed interface AppResult<out D, out E: Error> {
    data class Success<out D>(val data: D) : AppResult<D, Nothing>
    data class Failure<out E: Error>(val error: E) : AppResult<Nothing, E>
}

inline fun <T, E: Error> AppResult<T, E>.onSuccess(action: (T) -> Unit): AppResult<T, E>{
    if (this is AppResult.Success) action(data)
    return this
}

inline fun <T, E: Error> AppResult<T, E>.onFailure(action: (E) -> Unit): AppResult<T, E>{
    if (this is AppResult.Failure) action(error)
    return this
}





