package uk.co.baycab.driver.data.repository

import uk.co.baycab.driver.data.api.BayCabDriverApi
import uk.co.baycab.driver.data.model.DriverPresenceRequest
import uk.co.baycab.driver.data.model.DriverProfileDto
import uk.co.baycab.driver.data.model.TripDto
import uk.co.baycab.driver.data.model.TripTransitionRequest
import uk.co.baycab.driver.domain.TripStatus

class DriverRepository(
    private val api: BayCabDriverApi,
) {
    suspend fun setOnline(isOnline: Boolean): Result<DriverProfileDto> = runCatching {
        api.updatePresence(DriverPresenceRequest(isOnline = isOnline)).data
    }.mapApiFailures()

    suspend fun trips(page: Int = 1): Result<List<TripDto>> = runCatching {
        api.trips(page).data
    }.mapApiFailures()

    suspend fun trip(id: Long): Result<TripDto> = runCatching {
        api.trip(id).data
    }.mapApiFailures()

    suspend fun acceptTrip(id: Long): Result<TripDto> = runCatching {
        api.acceptTrip(id).data
    }.mapApiFailures()

    suspend fun declineTrip(id: Long): Result<TripDto> = runCatching {
        api.declineTrip(id).data
    }.mapApiFailures()

    suspend fun transitionTrip(id: Long, status: TripStatus, finalFarePence: Int? = null): Result<TripDto> =
        runCatching {
            api.transitionTrip(
                id,
                TripTransitionRequest(
                    status = status.apiValue,
                    finalFarePence = finalFarePence,
                ),
            ).data
        }.mapApiFailures()
}