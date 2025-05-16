package no.uio.ifi.in2000.team5.data.repository

import no.uio.ifi.in2000.team5.model.solarPanel.SolarPanel

// This repository provides 2 panels to choose from.
object PanelsRepository{
    val panelList = listOf(
        SolarPanel(
            name = "Standard-panel",
            area = 1.0,
            efficiency = 0.20,
            gamma = -0.004,
            tref = 25.0
        ),
        SolarPanel(
            name = "Bedre",
            area = 1.0,
            efficiency = 0.25,
            gamma = -0.004,
            tref = 25.0
        ),
    )

    fun getDefaultPanel(): SolarPanel = panelList.first()
}