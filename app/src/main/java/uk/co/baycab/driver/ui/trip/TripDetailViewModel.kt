package uk.co.baycab.driver.ui.trip

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import uk.co.baycab.driver.data.model.TripDto
import uk.co.baycab.driver.data.repository.DriverRepository
import uk.co.baycab.driver.domain.PlaceSummary
import uk.co.baycab.driver.domain.TripStatus
import uk.co.baycab.driver.domain.driverActionLabelRes
import uk.co.baycab.driver.domain.isTripOffer
import uk.co.baycab.driver.domain.nextDriverTransition

data class TripDetailUiState(
    val loading: Boolean = true,
    val acting: Boolean = false,
    val error: String? = null,
    val trip: TripDto? = null,
    val driverProfileId: Long? = null,
) {
    val status: TripStatus get() = TripStatus.from(trip?.status)
    val isOffer: Boolean get() = trip != null && isTripOffer(trip.driverProfileId, status)
    val canDecline: Boolean get() =
        trip?.driverProfileId == driverProfileId && status == TripStatus.Assigned
    val nextTransition: TripStatus? get() = nextDriverTransition(status)
    val actionLabelRes: Int? get() = driverActionLabelRes(status)
    val canAdvance: Boolean get() =
        actionLabelRes != null && !status.isTerminal && !isOffer
    val pickup: PlaceSummary? get() = trip?.pickup?.let {
        PlaceSummary.from(it.address, it.postcode, it.lat, it.lng)
    }
    val dropoff: PlaceSummary? get() = trip?.dropoff?.let {
        PlaceSummary.from(it.address, it.postcode, it.lat, it.lng)
    }
}

class TripDetailViewModel(
    private val driverRepository: DriverRepository,
    private val tripId: Long,
    private val driverProfileId: Long?,
) : ViewModel() {
    private val _state = MutableStateFlow(TripDetailUiState(driverProfileId = driverProfileId))
    val state: StateFlow<TripDetailUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = it.trip == null, error = null) }
            driverRepository.trip(tripId)
                .onSuccess { trip -> _state.update { it.copy(trip = trip, loading = false, error = null) } }
                .onFailure { err -> _state.update { it.copy(loading = false, error = err.message) } }
        }
    }

    fun accept() = runTripAction { driverRepository.acceptTrip(tripId) }

    fun decline() = runTripAction { driverRepository.declineTrip(tripId) }

    fun advanceStatus() {
        val next = _state.value.nextTransition ?: return
        runTripAction { driverRepository.transitionTrip(tripId, next) }
    }

    private fun runTripAction(block: suspend () -> Result<TripDto>) {
        viewModelScope.launch {
            _state.update { it.copy(acting = true, error = null) }
            block()
                .onSuccess { trip -> _state.update { it.copy(trip = trip, acting = false) } }
                .onFailure { err -> _state.update { it.copy(acting = false, error = err.message) } }
        }
    }

    companion object {
        fun factory(
            driverRepository: DriverRepository,
            tripId: Long,
            driverProfileId: Long?,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                TripDetailViewModel(driverRepository, tripId, driverProfileId) as T
        }
    }
}