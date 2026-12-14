package uk.co.baycab.driver.data.model

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.longOrNull

object FlexibleDoubleSerializer : KSerializer<Double?> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("FlexibleDouble", PrimitiveKind.DOUBLE)

    override fun deserialize(decoder: Decoder): Double? {
        val jsonDecoder = decoder as? JsonDecoder ?: return runCatching { decoder.decodeDouble() }.getOrNull()
        return when (val element = jsonDecoder.decodeJsonElement()) {
            is JsonNull -> null
            is JsonPrimitive -> element.doubleOrNull ?: element.content.toDoubleOrNull()
            else -> null
        }
    }

    override fun serialize(encoder: Encoder, value: Double?) {
        if (value == null) encoder.encodeNull() else encoder.encodeDouble(value)
    }
}

object FlexibleLongSerializer : KSerializer<Long?> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("FlexibleLong", PrimitiveKind.LONG)

    override fun deserialize(decoder: Decoder): Long? {
        val jsonDecoder = decoder as? JsonDecoder ?: return runCatching { decoder.decodeLong() }.getOrNull()
        return when (val element = jsonDecoder.decodeJsonElement()) {
            is JsonNull -> null
            is JsonPrimitive -> element.longOrNull ?: element.content.toLongOrNull()
            else -> null
        }
    }

    override fun serialize(encoder: Encoder, value: Long?) {
        if (value == null) encoder.encodeNull() else encoder.encodeLong(value)
    }
}

@Serializable
data class DataEnvelope<T>(val data: T)

@Serializable
data class PaginatedEnvelope<T>(
    val data: List<T> = emptyList(),
    val meta: PageMeta? = null,
)

@Serializable
data class ListEnvelope<T>(val data: List<T> = emptyList())

@Serializable
data class PageMeta(
    @SerialName("current_page") val currentPage: Int = 1,
    @SerialName("last_page") val lastPage: Int = 1,
    val total: Int = 0,
)

@Serializable
data class MessageResponse(
    val message: String? = null,
)

@Serializable
data class ApiErrorBody(
    val message: String? = null,
    val errors: Map<String, List<String>>? = null,
    val code: String? = null,
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String,
    @SerialName("device_name") val deviceName: String = "baycab-driver-android",
)

@Serializable
data class AuthResponse(
    val token: String,
    val user: UserDto,
)

@Serializable
data class UserDto(
    val id: Long,
    val name: String,
    val email: String,
    @SerialName("account_type") val accountType: String? = null,
    @SerialName("driver_profile") val driverProfile: DriverProfileDto? = null,
)

@Serializable
data class DriverProfileDto(
    val id: Long,
    @SerialName("team_id") val teamId: Long? = null,
    @SerialName("current_vehicle_id") val currentVehicleId: Long? = null,
    @SerialName("is_online") val isOnline: Boolean = false,
    @Serializable(with = FlexibleDoubleSerializer::class)
    @SerialName("last_known_lat") val lastKnownLat: Double? = null,
    @Serializable(with = FlexibleDoubleSerializer::class)
    @SerialName("last_known_lng") val lastKnownLng: Double? = null,
)

@Serializable
data class DriverPresenceRequest(
    @SerialName("is_online") val isOnline: Boolean? = null,
    val lat: Double? = null,
    val lng: Double? = null,
    @SerialName("current_vehicle_id") val currentVehicleId: Long? = null,
)

@Serializable
data class TripTransitionRequest(
    val status: String,
    @SerialName("final_fare_pence") val finalFarePence: Int? = null,
)

@Serializable
data class PlaceDto(
    @Serializable(with = FlexibleDoubleSerializer::class) val lat: Double? = null,
    @Serializable(with = FlexibleDoubleSerializer::class) val lng: Double? = null,
    val address: String? = null,
    val postcode: String? = null,
)

@Serializable
data class TripEventDto(
    val id: Long,
    @SerialName("from_status") val fromStatus: String? = null,
    @SerialName("to_status") val toStatus: String? = null,
    @SerialName("actor_user_id") val actorUserId: Long? = null,
    val meta: JsonElement? = null,
    @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
data class TripDto(
    val id: Long,
    val status: String,
    @SerialName("rider_user_id") val riderUserId: Long? = null,
    @SerialName("team_id") val teamId: Long? = null,
    @SerialName("driver_profile_id") val driverProfileId: Long? = null,
    @SerialName("vehicle_id") val vehicleId: Long? = null,
    val pickup: PlaceDto? = null,
    val dropoff: PlaceDto? = null,
    @SerialName("estimated_fare_pence") val estimatedFarePence: Int? = null,
    @SerialName("final_fare_pence") val finalFarePence: Int? = null,
    val events: List<TripEventDto> = emptyList(),
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
)

@Serializable
data class VehicleDto(
    val id: Long,
    @SerialName("team_id") val teamId: Long? = null,
    @SerialName("registration_plate") val registrationPlate: String? = null,
    val make: String? = null,
    val model: String? = null,
    val colour: String? = null,
    val seats: Int? = null,
    @SerialName("is_active") val isActive: Boolean = true,
)