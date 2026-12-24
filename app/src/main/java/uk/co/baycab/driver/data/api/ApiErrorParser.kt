package uk.co.baycab.driver.data.api

import kotlinx.serialization.json.Json
import retrofit2.HttpException
import uk.co.baycab.driver.data.model.ApiErrorBody

object ApiErrorParser {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    fun message(error: HttpException): String {
        val parsed = parseBody(error)
        return validationMessage(parsed)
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

    internal fun parseBody(error: HttpException): ApiErrorBody? {
        val raw = error.response()?.errorBody()?.string().orEmpty()
        if (raw.isEmpty()) return null
        return runCatching { json.decodeFromString<ApiErrorBody>(raw) }.getOrNull()
    }

    internal fun validationMessage(parsed: ApiErrorBody?): String? {
        val errors = parsed?.errors ?: return null
        errors["stripe_connect"]?.firstOrNull()?.let { return it }
        return errors.values.flatten().firstOrNull()
    }
}