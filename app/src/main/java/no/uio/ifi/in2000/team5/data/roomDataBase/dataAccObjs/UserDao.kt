package no.uio.ifi.in2000.team5.data.roomDataBase.dataAccObjs
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import no.uio.ifi.in2000.team5.data.roomDataBase.enteties.User

//Data access objects.
//These are used for retrieving,editing,inserting and deleting from their respective tables.

@Dao
interface UserDao {
    // Fetch all users from the User table
    @Query("SELECT * FROM user")
    fun getAll(): List<User>

    // Fetch all users with the specified IDs
    @Query("SELECT * FROM user WHERE uid IN (:userIds)")
    fun loadAllByIds(userIds: IntArray): List<User>

    // Find a user by first and last name
    @Query("SELECT * FROM user WHERE name LIKE :name LIMIT 1")
    fun findByName(name: String): User?

    // Insert one or more users into the table
    @Insert
    fun insertAll(vararg users: User)

    // Delete a specific user
    @Delete
    fun delete(user: User)

    // Update an existing user
    @Update
    fun update(user: User)
}
