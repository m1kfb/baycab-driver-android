package uk.co.baycab.driver.data.repository

import uk.co.baycab.driver.data.api.BayCabApi
import uk.co.baycab.driver.data.model.DriverProfileDto
import uk.co.baycab.driver.data.model.PresenceRequest
import uk.co.baycab.driver.data.model.TransitionRequest
import uk.co.baycab.driver.data.model.TripDto
import uk.co.baycab.driver.data.model.VehicleDto
import uk.co.baycab.driver.domain.TripStatus

class DriverRepository(
    private val api: BayCabApi,
) {
    suspend fun fetchTrips(): Result<List<TripDto>> = runCatching {
        api.trips(page = 1).data
    }.mapApiFailures()

    suspend fun fetchTrip(id: Long): Result<TripDto> = runCatching {
        api.trip(id).data
    }.mapApiFailures()

    suspend fun setOnline(
        isOnline: Boolean,
        lat: Double? = null,
        lng: Double? = null,
        currentVehicleId: Long? = null,
    ): Result<DriverProfileDto> = runCatching {
        val profile = api.updatePresence(
            PresenceRequest(
                isOnline = isOnline,
                lat = lat,
                lng = lng,
                currentVehicleId = currentVehicleId,
            ),
        ).data
        profile
    }.mapApiFailures()

    suspend fun vehicles(): Result<List<VehicleDto>> = runCatching {
        api.vehicles().data
    }.mapApiFailures()

    suspend fun acceptTrip(id: Long): Result<TripDto> = runCatching {
        api.acceptTrip(id).data
    }.mapApiFailures()

    suspend fun declineTrip(id: Long): Result<TripDto> = runCatching {
        api.declineTrip(id).data
    }.mapApiFailures()

    suspend fun transitionTrip(id: Long, status: TripStatus, finalFarePence: Int? = null): Result<TripDto> {
        if (finalFarePence != null && finalFarePence < 0) {
            return Result.failure(ApiException("Final fare must be zero or greater."))
        }
        return runCatching {
            api.transitionTrip(
                id,
                TransitionRequest(
                    status = status.apiValue,
                    finalFarePence = finalFarePence,
                ),
            ).data
        }.mapApiFailures()
    }
}