package no.uio.ifi.in2000.team5.model.energy

// This file contains data classes for handling the energy response
import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse(
    val data: List<DataItem>,
    val links: Links,
    val meta: Meta
)

@Serializable
data class DataItem(
    val id: String,
    val type: String,
    val attributes: Attributes
)

@Serializable
data class Attributes(
    val consumptionPerGroupMbaHour: List<ConsumptionPerGroupMbaHour>,
    val country: String,
    val eic: String,
    val name: String
)

@Serializable
data class ConsumptionPerGroupMbaHour(
    val consumptionGroup: String,
    val endTime: String,
    val lastUpdatedTime: String,
    val meteringPointCount: Int,
    val priceArea: String,
    val quantityKwh: Double,
    val startTime: String
)

@Serializable
data class Links(
    val self: String
)

@Serializable
data class Meta(
    val created: String,
    val lastUpdated: String
)