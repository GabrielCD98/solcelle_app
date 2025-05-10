package no.uio.ifi.in2000.team5.data.roomDataBase.enteties


import androidx.room.Entity
import androidx.room.PrimaryKey


//Solcellepanel
@Entity
data class SolarPanelEntity(
    @PrimaryKey(autoGenerate = true) val panelId: Int = 0,
    val name: String,
    val area: Double,
    val efficiency: Double,
    val gamma: Double,
    val Tref: Double
)
