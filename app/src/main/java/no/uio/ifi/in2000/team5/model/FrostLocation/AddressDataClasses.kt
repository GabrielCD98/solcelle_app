package no.uio.ifi.in2000.team5.model.FrostLocation

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import no.uio.ifi.in2000.team5.model.location.AddressLocation
import no.uio.ifi.in2000.team5.model.sun.SunPosition

@Serializable
data class AddressFrostResponse(
    val data: Data
)

@Serializable
data class Data(
    val tstype: String,
    val tseries: List<TSeries>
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
    val parameterid: Int,
    val sensor: Int,
    val stationid: Int
)

@Serializable
data class Extra(
    val element: Element,
    val station: Station,
    val timeseries: TimeSeries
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
    val shortname: String?=null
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
    val timeoffset: String,
    val timeresolution: String? = null
)

@Serializable
data class Geometry(
    val level: Level
)

@Serializable
data class Level(
    val unit:String? =null,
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
    val qualitycode: String,
    val value: String
)

/*
@Serializable
data class Observation(
    val time: String,
    val value: Double? = null
)
*/

@Serializable
data class SunTSeries(
    val time: String,
    val properties: SunProperties
)

@Serializable
data class SunProperties(
    val solarnoon: SunPosition? = null,
    val solarmidnight: SunPosition? = null
)
