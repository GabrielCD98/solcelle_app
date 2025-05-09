package no.uio.ifi.in2000.team5


import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import no.uio.ifi.in2000.team5.data.roomDataBase.AppDatabase
import no.uio.ifi.in2000.team5.data.roomDataBase.User
import no.uio.ifi.in2000.team5.data.roomDataBase.UserDao
import org.junit.*
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TestRoomDB {

    private lateinit var db: AppDatabase
    private lateinit var userDao: UserDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        userDao = db.userDao()
    }


    @After
    fun closeDb() {
        if (this::db.isInitialized) {
            db.close()
        }
    }



    @Test
    fun writeAndReadUser() {
        val user = User(1, "Amalie", "Håland")
        userDao.insertAll(user)
        val result = userDao.findByName("Amalie", "Håland")
        Assert.assertEquals(user.uid, result.uid)
    }
}
