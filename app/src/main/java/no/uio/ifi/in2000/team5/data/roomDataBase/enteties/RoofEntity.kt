package no.uio.ifi.in2000.team5.data.roomDataBase.enteties

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey


// Roof: has a foreign key/referance to a user,
// the user is referenced by id.
@Entity(
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["uid"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE // deletes roofs if user is deleted
        )
    ]
)

data class RoofEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fid: Int,
    val slopeMean: Double,
    //Mean direction
    val meanDir: Double,
    val area: Double,
    val perimeter: Double,
    val sutability: Double,
    // position coordinates
    val lat: Double,
    val lon: Double,
    val panelCount: Int,
    val userId: Int // Foreign key to User.uid
)













