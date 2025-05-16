package no.uio.ifi.in2000.team5.model.frostV0Response

import kotlinx.serialization.Serializable

//this data class represents the response from the Frost API for observations.
@Serializable
data class V0ObservationResponse(
    val data: List<V0Series>
)

//this data class represents a series of observations from one specific station
@Serializable
data class V0Series(
    val sourceId: String,
    val referenceTime: String,
    val observations: List<V0Observation>
)

//this data class represents a single observation within a time series
@Serializable
data class V0Observation(
    val elementId: String,
    val value: Double,
    val unit: String,
    val timeOffset: String,
    val timeResolution: String,
    val qualityCode: Int? = null,
)

@Serializable
data class V0Source(
    val id: String
)
@Serializable
data class V0SourceListResponse(
    val data: List<V0Source>
)

