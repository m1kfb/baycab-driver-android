package uk.co.baycab.driver.data.repository

import retrofit2.HttpException
import uk.co.baycab.driver.data.api.ApiErrorParser
import java.io.IOException

class ApiException(message: String, cause: Throwable? = null) : Exception(message, cause) {
    companion object {
        fun from(error: Throwable): ApiException = when (error) {
            is ApiException -> error
            is HttpException -> ApiException(ApiErrorParser.message(error), error)
            is IOException -> ApiException("Network error. Check the API base URL and connection.", error)
            else -> ApiException(error.message ?: "Unexpected error", error)
        }
    }
}

fun <T> Result<T>.mapApiFailures(): Result<T> =
    fold(
        onSuccess = { Result.success(it) },
        onFailure = { error -> Result.failure(ApiException.from(error)) },
    )