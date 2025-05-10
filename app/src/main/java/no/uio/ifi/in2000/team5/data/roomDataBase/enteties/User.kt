package no.uio.ifi.in2000.team5.data.roomDataBase.enteties

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import no.uio.ifi.in2000.team5.data.roomDataBase.enteties.SolarPanelEntity

@Entity(
    foreignKeys = [
        ForeignKey(
            entity = SolarPanelEntity::class,
            parentColumns = ["panelId"],
            childColumns = ["panId"],
            onDelete = ForeignKey.SET_NULL // or CASCADE, depending on what you prefer
        )
    ]
)
data class User(
    @PrimaryKey val uid: Int,
    val name: String,
    //position of house
    val lat: Double,
    val lon:Double,
    //solar panel id
    val panId: Int? // Nullable in case user hasn't chosen a panel yet
)
