package uk.co.baycab.driver.data.api

import kotlinx.serialization.json.Json
import retrofit2.HttpException
import uk.co.baycab.driver.data.model.ApiErrorBody

object ApiErrorParser {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    fun message(error: HttpException): String {
        if (error.code() >= 500) {
            return GENERIC_SERVER_MESSAGE
        }
        val raw = error.response()?.errorBody()?.string().orEmpty()
        val parsed = runCatching { json.decodeFromString<ApiErrorBody>(raw) }.getOrNull()
        val validation = parsed?.errors?.values?.flatten()?.firstOrNull()
        if (validation != null) return validation
        return when (error.code()) {
            401 -> "That email and password don't match. Check them and try again."
            403 -> if (parsed?.code == "wrong_account_type") {
                "This account is not a driver. Use the rider app instead."
            } else {
                "You do not have permission to do that."
            }
            404 -> "Not found."
            422 -> "Please check your details and try again."
            429 -> "Too many attempts. Try again shortly."
            else -> parsed?.message?.takeIf { it.isNotBlank() } ?: GENERIC_SERVER_MESSAGE
        }
    }

    /** Matches [uk.co.baycab.driver.R.string.error_server]; kept here for use without Context. */
    private const val GENERIC_SERVER_MESSAGE = "Something went wrong. Try again later."
}