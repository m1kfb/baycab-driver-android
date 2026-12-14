package uk.co.baycab.driver.data.api

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import uk.co.baycab.driver.data.model.AuthResponse
import uk.co.baycab.driver.data.model.DataEnvelope
import uk.co.baycab.driver.data.model.DriverPresenceRequest
import uk.co.baycab.driver.data.model.DriverProfileDto
import uk.co.baycab.driver.data.model.ListEnvelope
import uk.co.baycab.driver.data.model.LoginRequest
import uk.co.baycab.driver.data.model.MessageResponse
import uk.co.baycab.driver.data.model.PaginatedEnvelope
import uk.co.baycab.driver.data.model.TripDto
import uk.co.baycab.driver.data.model.TripTransitionRequest
import uk.co.baycab.driver.data.model.UserDto
import uk.co.baycab.driver.data.model.VehicleDto

interface BayCabDriverApi {
    @POST("api/v1/driver/login")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @GET("api/v1/me")
    suspend fun me(): DataEnvelope<UserDto>

    @POST("api/v1/logout")
    suspend fun logout(): MessageResponse

    @PATCH("api/v1/driver/presence")
    suspend fun updatePresence(@Body body: DriverPresenceRequest): DataEnvelope<DriverProfileDto>

    @GET("api/v1/driver/vehicles")
    suspend fun vehicles(): ListEnvelope<VehicleDto>

    @GET("api/v1/driver/trips")
    suspend fun trips(@Query("page") page: Int = 1): PaginatedEnvelope<TripDto>

    @GET("api/v1/driver/trips/{id}")
    suspend fun trip(@Path("id") id: Long): DataEnvelope<TripDto>

    @POST("api/v1/driver/trips/{id}/accept")
    suspend fun acceptTrip(@Path("id") id: Long): DataEnvelope<TripDto>

    @POST("api/v1/driver/trips/{id}/decline")
    suspend fun declineTrip(@Path("id") id: Long): DataEnvelope<TripDto>

    @POST("api/v1/driver/trips/{id}/transition")
    suspend fun transitionTrip(
        @Path("id") id: Long,
        @Body body: TripTransitionRequest,
    ): DataEnvelope<TripDto>
}