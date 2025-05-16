package no.uio.ifi.in2000.team5

import no.uio.ifi.in2000.team5.data.repository.Co2Repository
import org.junit.Assert
import org.junit.Test
import org.junit.Assert.*

class TestCo2Repository {
    @Test
    fun co2Savings_isCorrect() { //tests if the calculation of CO2 savings is correct
        //ARRANGE
        // 4000 kWh * 0,19 kg/kWh = 760 k
        val annualKWh = 4_000.0
        val gridEmissionKgPer = 0.19
        val expectedKg = 760.0
        val tolerance = 0.1

        //ACT
        val actualKg = Co2Repository.co2SavingsPerYear(annualKWh, gridEmissionKgPer)

        //ASSERT
        assertEquals(expectedKg, actualKg, tolerance)
    }
}