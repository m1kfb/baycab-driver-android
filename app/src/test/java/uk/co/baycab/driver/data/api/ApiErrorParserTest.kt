package uk.co.baycab.driver.data.api

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class ApiErrorParserTest {
    private val stripeConnectMessage =
        "This operator's Stripe Connect payouts are not enabled yet. Complete Connect onboarding before accepting or assigning trips."

    @Test
    fun mapsStripeConnectValidationErrorOnTripAccept() {
        val body = """
            {
              "message": "$stripeConnectMessage",
              "errors": {
                "stripe_connect": ["$stripeConnectMessage"]
              }
            }
        """.trimIndent()
        val error = httpError(422, body)
        assertEquals(stripeConnectMessage, ApiErrorParser.message(error))
    }

    @Test
    fun mapsStripeConnectFromMessageWhenErrorsMissing() {
        val body = """{ "message": "$stripeConnectMessage" }"""
        val error = httpError(422, body)
        assertEquals(stripeConnectMessage, ApiErrorParser.message(error))
    }

    @Test
    fun prefersStripeConnectFieldOverOtherValidationKeys() {
        val body = """
            {
              "errors": {
                "status": ["Invalid status."],
                "stripe_connect": ["$stripeConnectMessage"]
              }
            }
        """.trimIndent()
        assertEquals(stripeConnectMessage, ApiErrorParser.validationMessage(ApiErrorParser.parseBody(httpError(422, body))))
    }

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

    private fun httpError(code: Int, body: String): HttpException =
        HttpException(
            Response.error<Any>(
                code,
                body.toResponseBody("application/json".toMediaType()),
            ),
        )
}