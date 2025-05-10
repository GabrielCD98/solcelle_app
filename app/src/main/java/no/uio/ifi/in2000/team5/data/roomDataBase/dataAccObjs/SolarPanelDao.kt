package no.uio.ifi.in2000.team5.data.roomDataBase.dataAccObjs

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import no.uio.ifi.in2000.team5.data.roomDataBase.enteties.SolarPanelEntity


@Dao
interface SolarPanelDao {
    // Fetch all solar panels
    @Query("SELECT * FROM SolarPanelEntity")
    fun getAll(): List<SolarPanelEntity>

    // Find a specific panel by its ID
    @Query("SELECT * FROM SolarPanelEntity WHERE panelId = :id")
    fun getById(id: Int): SolarPanelEntity?

    // Insert one or more solar panels
    @Insert
    fun insertAll(vararg panels: SolarPanelEntity)

    // Delete a specific panel
    @Delete
    fun delete(panel: SolarPanelEntity)

    // Update a panel's info
    @Update
    fun update(panel: SolarPanelEntity)
}

