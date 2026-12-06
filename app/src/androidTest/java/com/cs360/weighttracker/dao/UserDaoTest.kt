package com.cs360.weighttracker.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cs360.weighttracker.data.local.MilestonesDatabase
import com.cs360.weighttracker.data.local.dao.UserDao
import com.cs360.weighttracker.data.local.models.UserEntity
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith


@RunWith(AndroidJUnit4::class)
class UserDaoTest {

    private lateinit var db: MilestonesDatabase
    private lateinit var userDao: UserDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, MilestonesDatabase::class.java)
            .allowMainThreadQueries().build()
        userDao = db.userDao
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun insert_insertsUserIntoDatabase() = runTest {
        val user = UserEntity("username", "hash")
        val id = userDao.insert(user)
        // Assert that the id is greater than -1
        // which implies that a user has been inserted.
        assertTrue(id > -1)
    }


    @Test
    fun insert_doesNotInsertDuplicateUser() = runTest {
        val user = UserEntity("username", "hash")
        val userId = userDao.insert(user)

        // Since ID is the primary key we need to insert it to create a duplicate user
        val dupUser = user.copy(id = userId)
        val dupId = userDao.insert(dupUser)
        assertEquals(-1, dupId)
    }


    @Test
    fun update_updatesExistingUser() = runTest {
        val user = UserEntity("username", "hash")
        val id = userDao.insert(user)
        val updatedUser = user.copy(id = id, goalWeight = 100.0f, currentWeight = 90.0f)
        userDao.update(updatedUser);

        val retrievedUser = userDao.getUser(id)
        assertNotNull(retrievedUser)
        assertEquals(100.0f, retrievedUser?.goalWeight)
        assertEquals(90.0f, retrievedUser?.currentWeight)
    }

    @Test
    fun getUserById_retrieveUserIfExists() = runTest {
        val user = UserEntity("username", "hash")
        val id = userDao.insert(user)

        val retrievedUser = userDao.getUser(id)
        assertNotNull(retrievedUser)
        assertEquals("username", retrievedUser?.userName)
        assertEquals("hash", retrievedUser?.passwordHash)
    }


    @Test
    fun getUserById_returnsNullIfUserDoesNotExist() = runTest {
        val retrievedUser = userDao.getUser(316)
        assertNull(retrievedUser)
    }

    @Test
    fun getUserByUsername_retrieveUserIfExists() = runTest {
        val username = "username"
        val user = UserEntity(username, "hash")
        userDao.insert(user)

        val retrievedUser = userDao.getUser(username)
        assertNotNull(retrievedUser)
        assertEquals("username", retrievedUser?.userName)
        assertEquals("hash", retrievedUser?.passwordHash)
    }


    @Test
    fun getUserByUsername_returnsNullIfUserDoesNotExist() = runTest {
        val retrievedUser = userDao.getUser("this-user-doesnot-exist")
        assertNull(retrievedUser)
    }

    @Test
    fun getUserLatest_returnsTheLatestUserData() = runTest {
        val user = UserEntity("username", "hash")
        val id = userDao.insert(user)
        // Get the initial user
        val firstUserRetrieval = userDao.getUserLatest(id).firstOrNull()
        assertNotNull(firstUserRetrieval)
        // Update the user
        val updatedUser = user.copy(id = id, goalWeight = 100.0f, currentWeight = 90.0f)
        userDao.update(updatedUser);
        // Collect the updated user ensuring that there is user in the flow.
        val latestUserRetrieval = userDao.getUserLatest(id).firstOrNull()
        assertNotNull(latestUserRetrieval)
        assertEquals(100.0f, latestUserRetrieval?.goalWeight)
        assertEquals(90.0f, latestUserRetrieval?.currentWeight)
    }

    @Test
    fun validateUser_ReturnNonNullUserWithValidUsernameAndPassword() = runTest {
        val username = "username"
        val password = "hash"
        val user = UserEntity(username, password)
        userDao.insert(user)

        val validatedUser = userDao.validateUser(username, password)
        assertNotNull(validatedUser)
        assertEquals(username, validatedUser?.userName)
        assertEquals(password, validatedUser?.passwordHash)
    }


    @Test
    fun validateUser_ReturnNullWithWrongPassword() = runTest {
        val username = "username"
        val password = "hash"
        val user = UserEntity(username, password)
        userDao.insert(user)

        val validatedUser = userDao.validateUser(username, password + "wrong")
        assertNull(validatedUser)
    }

    @Test
    fun validateUser_ReturnNullWithWrongUsername() = runTest {
        val username = "username"
        val password = "hash"
        val user = UserEntity(username, password)
        userDao.insert(user)

        val validatedUser = userDao.validateUser("wrong$username", password)
        assertNull(validatedUser)
    }

    @Test
    fun deleteUser_deletesUser() = runTest {
        // Establish a baseline(user exists)
        val username = "username"
        val password = "hash"
        userDao.insert(UserEntity(username, password))
        // Get the user to ensure that they exist
        val user = userDao.getUser(username)
        assertNotNull(user)

        // Delete the user
        userDao.delete(user!!)
        // Assert that the user is deleted
        val userAfterDelete = userDao.getUser(username)
        assertNull(userAfterDelete)
    }

}