package no.uio.ifi.in2000.team5.data.roomDataBase.dataAccObjs

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import no.uio.ifi.in2000.team5.data.roomDataBase.enteties.RoofEntity

@Dao
interface RoofDao {
    // Fetch all roofs from the RoofEntity table
    @Query("SELECT * FROM RoofEntity")
    fun getAll(): List<RoofEntity>

    // Get all roofs that belong to a specific user
    @Query("SELECT * FROM RoofEntity WHERE userId = :userId")
    fun getRoofsForUser(userId: Int): List<RoofEntity>

    // Insert one or more roof entries
    @Insert
    fun insertAll(vararg roofs: RoofEntity)

    // Delete a roof
    @Delete
    fun delete(roof: RoofEntity)

    // Update a roof
    @Update
    fun update(roof: RoofEntity)
}










