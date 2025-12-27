package com.example.quiztime.presentation.util

import com.example.quiztime.domain.util.DataError

fun DataError.getErrorMessage(): String {
    return when (this) {
        DataError.NoInternet -> "No Internet Connection. Check Your Network."
        DataError.RequestTimeout -> "Request Timeout. Please try again later."
        DataError.Serialization -> "Failed to process data. Try again."
        DataError.Server -> "Server Error Occurred. Please try again later."
        DataError.TooManyRequests -> "Too Many Requests. Please slow down."
        is DataError.Unknown -> "An Unknown Error Occurred. ${this.errorMessage}"
    }
}


// neeche wala bhi kaam karega lekin best way nahi hai..

/*
fun getErrorMessage(error: DataError): String {
   return when (error) {
        DataError.NoInternet -> "No Internet Connection. Check Your Network."
        DataError.RequestTimeout -> "Request Timeout. Please try again later."
        DataError.Serialization -> "Failed to process data. Try again."
        DataError.Server -> "Server Error Occurred. Please try again later."
        DataError.TooManyRequests -> "Too Many Requests. Please slow down."
        is DataError.Unknown -> "An Unknown Error Occurred. ${error.errorMessage}"
    }
}*/
