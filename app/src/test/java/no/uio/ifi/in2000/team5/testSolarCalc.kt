package no.uio.ifi.in2000.team5

import no.uio.ifi.in2000.team5.utility.calculations.solarenergy.SolarCalc
import org.junit.Assert.assertEquals
import org.junit.Test

//unit tests for SolarCalc (math calculations)
class testSolarCalc {
    //tests that it calculates energy produced over time
    @Test
    fun testEnergyOverTime() {
        //Arrange
        val pOutput = 200.0      //watt
        val hours   = 3.5        //hours

        //Act
        val energyWh = SolarCalc.energyPerHour(pOutput, hours)

        //Assert
        assertEquals(700.0, energyWh, 0.001)
    }

    //tests that panel efficiency decreases with temperature
    @Test
    fun testTemperateEfficiencyDec() {
        //Arrange
        val nSTC = 0.20          //efficiency under standard test conditions
        val y    = -0.004        // temperature coefficient (negative means efficiency drops with heat)
        val tCell = 35.0         // actual panel temperature (warmer than STC)

        //Act
        val efficiency = SolarCalc.n_panel(nSTC, y, tCell)

        //Assert
        assertEquals(0.192, efficiency, 0.0001)
    }

    //tests that panels receive energy from direct, diffuse and reflected light
    @Test
    fun testLightSources() {
        //Arrange
        val theta      = Math.toRadians(30.0)   //sunlight hits the panel at 30 degrees
        val gBeam      = 800.0                  //direct sunlight
        val gDiffuse   = 100.0                  //diffuse sunlight
        val gReflected = 20.0                   //ground-reflected sunlight

        //Act
        val totalGi = SolarCalc.Gi(theta, gBeam, gDiffuse, gReflected)

        //Assert
        assertEquals(813.0, totalGi, 1.0)
    }
}