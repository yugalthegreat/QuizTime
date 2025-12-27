package com.example.quiztime.domain.util

sealed interface DataError : Error {
    object RequestTimeout : DataError
    object TooManyRequests : DataError
    object NoInternet : DataError
    object Server : DataError
    object Serialization : DataError
    data class Unknown(val errorMessage: String? = null) : DataError
}
