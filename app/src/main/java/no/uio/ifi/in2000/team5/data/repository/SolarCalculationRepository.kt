package no.uio.ifi.in2000.team5.data.repository

import no.uio.ifi.in2000.team5.model.SolarPanel.*
import org.json.JSONObject
import java.lang.Math.toRadians
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.PI

object SolarCalculationRepository {

    /**
     * Kalkulerer gjennomsnittlig daglig produksjon utifra et JSON-objekt
     * og det valgte solpanelet. Dette er basert på PVGIS-data.
     */
    fun calculateAverageDailyProduction(jsonObj: JSONObject, panel: SolarPanel): Double {
        val outputs = jsonObj.getJSONObject("outputs")
        val hourlyArray = outputs.getJSONArray("hourly")
        val panelArea = panel.area
        val efficiency = panel.efficiency
        val gamma = panel.gamma
        val tRef = panel.Tref

        val dailyMap = mutableMapOf<String, Double>()

        for (i in 0 until hourlyArray.length()) {
            val item = hourlyArray.getJSONObject(i)
            val timeStr = item.getString("time")  // Format: "yyyyMMdd:HHmm"
            val day = timeStr.substring(0, 8)

            val gi = item.optDouble("G(i)", 0.0)
            val t2m = item.optDouble("T2m", tRef)
            // Produksjonsformel: P = area * G(i) * efficiency * (1 + gamma*(T2m - Tref))
            val production = panelArea * gi * efficiency * (1 + gamma * (t2m - tRef))
            dailyMap[day] = dailyMap.getOrDefault(day, 0.0) + production
        }
        return if (dailyMap.isNotEmpty()) dailyMap.values.average() else 0.0
    }

    /**
     * Lager en streng for nåværende dato og time med fast år 2020.
     * Format: "yyyyMMdd:HH" – f.eks. "20200327:19"
     */
    fun getCurrentDateHourString(): String {
        val calendar = Calendar.getInstance()
        val month = (calendar.get(Calendar.MONTH) + 1).toString().padStart(2, '0')
        val day = calendar.get(Calendar.DAY_OF_MONTH).toString().padStart(2, '0')
        val hour = calendar.get(Calendar.HOUR_OF_DAY).toString().padStart(2, '0')
        return "2020$month$day:$hour"
    }

    /**
     * Henter ut H_sun-verdi (solhøyde) for nåværende tidspunkt fra JSON-objektet.
     * Returnerer H_sun (i grader) eller null dersom tidspunktet ikke finnes.
     */
    fun getHSunFromJson(jsonObj: JSONObject): Double? {
        val currentDateHour = getCurrentDateHourString() // f.eks. "20200327:19"
        val outputs = jsonObj.getJSONObject("outputs")
        val hourlyArray = outputs.getJSONArray("hourly")
        for (i in 0 until hourlyArray.length()) {
            val item = hourlyArray.getJSONObject(i)
            val timeStr = item.getString("time") // eksempel: "20200101:1111"
            // Ta ut de første 11 tegnene ("yyyyMMdd:HH")
            val dateHourFromJson = timeStr.substring(0, 11)
            if (dateHourFromJson == currentDateHour) {
                return item.optDouble("H_sun", Double.NaN)
            }
        }
        return null
    }

    /**
     * Kalkulerer I_clear basert på H_sun (solhøyde).
     * Formelen: I_clear = I_0 * cos(zenAngle) * e^(-k*m),
     * der zenAngle = 90 - H_sun og m = 1/cos(zenAngle).
     */
    fun computeIClear(hSun: Double): Double {
        val zenAngle = 90.0 - hSun
        if (zenAngle <= 0.0) return 0.0

        val solarConstant = 1361.0 // W/m²
        val k = 0.14             // atmosfærisk koeffisient
        val cosZen = cos(toRadians(zenAngle))
        if (cosZen <= 0) return 0.0
        val m = 1.0 / cosZen
        val expFactor = exp(-k * m)
        return solarConstant * cosZen * expFactor
    }

    /**
     * Kalkulerer effektiv innkommende solenergi (Gi) basert på I_clear og skydekke.
     * @param iClear Klar himmel-irradians
     * @param cloudFraction Skydekke i prosent (f.eks. 30 for 30%)
     * @return Beregnet innkommende solenergi
     */
    fun computeIncomingSolarEnergy(iClear: Double, cloudFraction: Double): Double {
        val cloudFractionDecimal = cloudFraction / 100.0
        return iClear * (1 - cloudFractionDecimal)
    }

    /**
     * Kalkulerer strømproduksjon for den neste timen.
     * @param incomingSolarEnergy Effektiv innkommende solenergi (Gi)
     * @param tempNextHour Temperatur for neste time
     * @param currentSnow Snøfaktor (0-1 der 1 betyr at alt GI blokkeres)
     * @param panel Solpanelet som benyttes
     * @return Beregnet produksjon for neste time
     */
    fun computeNextHourProduction(
        incomingSolarEnergy: Double,
        tempNextHour: Double,
        currentSnow: Double,
        panel: SolarPanel
    ): Double {
        val panelArea = panel.area
        val efficiency = panel.efficiency
        val gamma = panel.gamma
        val tRef = panel.Tref
        val effectiveGi = incomingSolarEnergy * (1 - currentSnow)
        return panelArea * effectiveGi * efficiency * (1 + gamma * (tempNextHour - tRef))
    }
}
