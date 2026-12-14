package uk.co.baycab.driver.data.api

import kotlinx.serialization.json.Json
import retrofit2.HttpException
import uk.co.baycab.driver.data.model.ApiErrorBody

object ApiErrorParser {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    fun message(error: HttpException): String {
        val raw = error.response()?.errorBody()?.string().orEmpty()
        val parsed = runCatching { json.decodeFromString<ApiErrorBody>(raw) }.getOrNull()
        val validation = parsed?.errors?.values?.flatten()?.firstOrNull()
        return validation
            ?: parsed?.message
            ?: when (error.code()) {
                401 -> "Invalid email or password."
                403 -> if (parsed?.code == "wrong_account_type") {
                    "This account is not a driver. Use the rider app instead."
                } else {
                    "You do not have permission to do that."
                }
                404 -> "Not found."
                422 -> "Please check your details and try again."
                429 -> "Too many attempts. Try again shortly."
                500 -> "Server error. Try again later."
                else -> "Request failed (${error.code()})."
            }
    }
}