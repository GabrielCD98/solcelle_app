package no.uio.ifi.in2000.team5.data.frost
import no.uio.ifi.in2000.team5.model.*
class FrostRepo {
    private val dataSource = FrostDataSource()

    suspend fun getSampleData(): FrostResponse? {
        return dataSource.fetchTemperatureData()
    }

suspend fun getExampleData(): List<TSeries>? {
    val data: FrostResponse?= dataSource.fetchTemperatureData()
    return data?.data?.tseries
    }
}