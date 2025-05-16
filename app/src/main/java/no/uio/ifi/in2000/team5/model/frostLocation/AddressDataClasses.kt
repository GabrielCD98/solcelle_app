package no.uio.ifi.in2000.team5.model.frostLocation

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AddressFrostResponse(
    val data: Data
)

@Serializable
data class Data(
    val tsType: String,
    val tSeries: List<TSeries>
)

@Serializable
data class TSeries(
    val header: Header,
    val observations: List<Observation>? = null
)

@Serializable
data class Header(
    val id: Id,
    val extra: Extra,
    val available: Available
)

@Serializable
data class Id(
    val level: Int,
    val parameterID: Int,
    val sensor: Int,
    val stationID: Int
)

@Serializable
data class Extra(
    val element: Element,
    val station: Station,
    val timeSeries: TimeSeries
)

@Serializable
data class Element(
    val description: String,
    val id: String,
    val name: String,
    val unit: String
)

@Serializable
data class Station(
    val location: List<Location>,
    val shortname: String? = null
)

@Serializable
data class Location(
    val from: String,
    val to: String,
    val value: LocationValue
)

@Serializable
data class LocationValue(
    @SerialName("elevation(masl/hs)") val elevation: String,
    val latitude: String,
    val longitude: String
)

@Serializable
data class TimeSeries(
    val geometry: Geometry? = null,
    val quality: Quality,
    val timeOffset: String,
    val timeResolution: String? = null
)

@Serializable
data class Geometry(
    val level: Level
)

@Serializable
data class Level(
    val unit: String? = null,
    val value: String
)

@Serializable
data class Quality(
    val exposure: List<QualityValue>,
    val performance: List<QualityValue>
)

@Serializable
data class QualityValue(
    val from: String,
    val to: String,
    val value: String
)

@Serializable
data class Available(
    val from: String,
    val to: String? = null
)

@Serializable
data class Observation(
    val time: String,
    val body: Body
)

@Serializable
data class Body(
    val qualityCode: String,
    val value: String
)

