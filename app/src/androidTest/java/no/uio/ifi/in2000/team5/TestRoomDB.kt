package no.uio.ifi.in2000.team5

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import no.uio.ifi.in2000.team5.data.roomDataBase.*
import no.uio.ifi.in2000.team5.data.roomDataBase.dataAccObjs.RoofDao
import no.uio.ifi.in2000.team5.data.roomDataBase.dataAccObjs.SolarPanelDao
import no.uio.ifi.in2000.team5.data.roomDataBase.dataAccObjs.UserDao
import no.uio.ifi.in2000.team5.data.roomDataBase.enteties.SolarPanelEntity
import no.uio.ifi.in2000.team5.data.roomDataBase.enteties.User
import org.junit.*
import org.junit.runner.RunWith
import no.uio.ifi.in2000.team5.data.roomDataBase.enteties.RoofEntity
@RunWith(AndroidJUnit4::class)
class TestRoomDB {

    private lateinit var db: AppDatabase
    private lateinit var userDao: UserDao
    private lateinit var solarPanelDao: SolarPanelDao
    private lateinit var roofDao: RoofDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        userDao = db.userDao()
        solarPanelDao = db.solarPanelDao()
        roofDao = db.roofDao()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun insertAndRetrieveUserWithPanelAndRoofs() {
        // Insert a solar panel
        val panel = SolarPanelEntity(name = "TestPanel", area = 1.6, efficiency = 0.2, gamma = 30.0, Tref = 25.0)
        solarPanelDao.insertAll(panel) // Room inserts return List<Long>
        val panelId = solarPanelDao.getById(0)?.panelId
        // Insert a user referencing the solar panel
        val user = User(uid = 1, name = "Ole", lat = 59.91, lon = 10.75, panId = panelId)
        userDao.insertAll(user)

        // Insert a roof for the user
        val roof = RoofEntity(
            fid = 101,
            slopeMean = 25.0,
            meanDir = 180.0,
            area = 30.0,
            perimeter = 24.0,
            sutability = 0.8,
            lat = 59.91,
            lon = 10.75,
            panelCount = 10,
            userId = user.uid
        )
        roofDao.insertAll(roof)

        // Validate user retrieval
        val retrievedUser = userDao.loadAllByIds(intArrayOf(1)).first()
        Assert.assertEquals("Ole", retrievedUser.name)

        // Validate panel retrieval

        // Validate roof retrieval
        val userRoofs = roofDao.getRoofsForUser(1)
        Assert.assertEquals(1, userRoofs.size)
        Assert.assertEquals(101, userRoofs.first().fid)
    }
}
