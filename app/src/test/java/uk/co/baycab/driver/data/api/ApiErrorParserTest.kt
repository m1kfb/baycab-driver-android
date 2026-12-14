package uk.co.baycab.driver.data.api

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class ApiErrorParserTest {
    @Test
    fun mapsWrongAccountTypeMessage() {
        val body = """{ "code": "wrong_account_type" }"""
        val error = HttpException(
            Response.error<Any>(
                403,
                body.toResponseBody("application/json".toMediaType()),
            ),
        )
        assertEquals(
            "This account is not a driver. Use the rider app instead.",
            ApiErrorParser.message(error),
        )
    }
}