package com.example.quiztime.data.remote

import com.example.quiztime.domain.util.AppResult
import com.example.quiztime.domain.util.DataError
import io.ktor.client.call.NoTransformationFoundException
import io.ktor.client.call.body
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.statement.HttpResponse
import io.ktor.serialization.JsonConvertException
import io.ktor.util.network.UnresolvedAddressException
import java.net.UnknownHostException

suspend inline fun <reified T> safeCall(
    execute: () -> HttpResponse
): AppResult<T, DataError> {

    val response = try {
        execute()
    } catch (e: UnknownHostException) {
        return AppResult.Failure(DataError.NoInternet)
    } catch (e: UnresolvedAddressException) {
        return AppResult.Failure(DataError.NoInternet)
    } catch (e: SocketTimeoutException) {
        return AppResult.Failure(DataError.RequestTimeout)
    } catch (e: Exception) {
        e.printStackTrace()
        return AppResult.Failure(DataError.Unknown(errorMessage = e.message))
    }

    return when (response.status.value) {

        in 200..299 -> {
            try {
                AppResult.Success(response.body<T>())
            } catch (e: JsonConvertException) {
                AppResult.Failure(DataError.Serialization)
            } catch (e: NoTransformationFoundException) {
                AppResult.Failure(DataError.Serialization)
            } catch (e: Exception) {
                e.printStackTrace()
                AppResult.Failure(DataError.Unknown(errorMessage = e.message))
            }
        }

        408 -> AppResult.Failure(DataError.RequestTimeout)
        429 -> AppResult.Failure(DataError.TooManyRequests)
        in 500..599 -> AppResult.Failure(DataError.Server)
        else -> AppResult.Failure(DataError.Unknown())
    }
}