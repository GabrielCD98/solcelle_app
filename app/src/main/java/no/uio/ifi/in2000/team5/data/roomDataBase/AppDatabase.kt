package no.uio.ifi.in2000.team5.data.roomDataBase

import androidx.room.Database
import androidx.room.RoomDatabase
import no.uio.ifi.in2000.team5.data.roomDataBase.dataAccObjs.RoofDao
import no.uio.ifi.in2000.team5.data.roomDataBase.dataAccObjs.SolarPanelDao
import no.uio.ifi.in2000.team5.data.roomDataBase.dataAccObjs.UserDao
import no.uio.ifi.in2000.team5.data.roomDataBase.enteties.RoofEntity
import no.uio.ifi.in2000.team5.data.roomDataBase.enteties.SolarPanelEntity
import no.uio.ifi.in2000.team5.data.roomDataBase.enteties.User

@Database(
    entities = [RoofEntity::class, SolarPanelEntity::class, User::class],
    version = 1
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun solarPanelDao(): SolarPanelDao
    abstract fun roofDao(): RoofDao
}
