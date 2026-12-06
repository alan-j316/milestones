package com.cs360.weighttracker.data.local.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cs360.weighttracker.data.local.MilestonesDatabase
import com.cs360.weighttracker.data.local.models.UserEntity
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert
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
        Assert.assertTrue(id > -1)
    }


    @Test
    fun insert_doesNotInsertDuplicateUser() = runTest {
        val user = UserEntity("username", "hash")
        val userId = userDao.insert(user)

        // Since ID is the primary key we need to insert it to create a duplicate user
        val dupUser = user.copy(id = userId)
        val dupId = userDao.insert(dupUser)
        Assert.assertEquals(-1, dupId)
    }


    @Test
    fun update_updatesExistingUser() = runTest {
        val user = UserEntity("username", "hash")
        val id = userDao.insert(user)
        val updatedUser = user.copy(id = id, goalWeight = 100.0f, currentWeight = 90.0f)
        userDao.update(updatedUser);

        val retrievedUser = userDao.getUser(id)
        Assert.assertNotNull(retrievedUser)
        Assert.assertEquals(100.0f, retrievedUser?.goalWeight)
        Assert.assertEquals(90.0f, retrievedUser?.currentWeight)
    }

    @Test
    fun getUserById_retrieveUserIfExists() = runTest {
        val user = UserEntity("username", "hash")
        val id = userDao.insert(user)

        val retrievedUser = userDao.getUser(id)
        Assert.assertNotNull(retrievedUser)
        Assert.assertEquals("username", retrievedUser?.userName)
        Assert.assertEquals("hash", retrievedUser?.passwordHash)
    }


    @Test
    fun getUserById_returnsNullIfUserDoesNotExist() = runTest {
        val retrievedUser = userDao.getUser(316)
        Assert.assertNull(retrievedUser)
    }

    @Test
    fun getUserByUsername_retrieveUserIfExists() = runTest {
        val username = "username"
        val user = UserEntity(username, "hash")
        userDao.insert(user)

        val retrievedUser = userDao.getUser(username)
        Assert.assertNotNull(retrievedUser)
        Assert.assertEquals("username", retrievedUser?.userName)
        Assert.assertEquals("hash", retrievedUser?.passwordHash)
    }


    @Test
    fun getUserByUsername_returnsNullIfUserDoesNotExist() = runTest {
        val retrievedUser = userDao.getUser("this-user-doesnot-exist")
        Assert.assertNull(retrievedUser)
    }

    @Test
    fun getUserLatest_returnsTheLatestUserData() = runTest {
        val user = UserEntity("username", "hash")
        val id = userDao.insert(user)
        // Get the initial user
        val firstUserRetrieval = userDao.getUserLatest(id).firstOrNull()
        Assert.assertNotNull(firstUserRetrieval)
        // Update the user
        val updatedUser = user.copy(id = id, goalWeight = 100.0f, currentWeight = 90.0f)
        userDao.update(updatedUser);
        // Collect the updated user ensuring that there is user in the flow.
        val latestUserRetrieval = userDao.getUserLatest(id).firstOrNull()
        Assert.assertNotNull(latestUserRetrieval)
        Assert.assertEquals(100.0f, latestUserRetrieval?.goalWeight)
        Assert.assertEquals(90.0f, latestUserRetrieval?.currentWeight)
    }

    @Test
    fun validateUser_ReturnNonNullUserWithValidUsernameAndPassword() = runTest {
        val username = "username"
        val password = "hash"
        val user = UserEntity(username, password)
        userDao.insert(user)

        val validatedUser = userDao.validateUser(username, password)
        Assert.assertNotNull(validatedUser)
        Assert.assertEquals(username, validatedUser?.userName)
        Assert.assertEquals(password, validatedUser?.passwordHash)
    }


    @Test
    fun validateUser_ReturnNullWithWrongPassword() = runTest {
        val username = "username"
        val password = "hash"
        val user = UserEntity(username, password)
        userDao.insert(user)

        val validatedUser = userDao.validateUser(username, password + "wrong")
        Assert.assertNull(validatedUser)
    }

    @Test
    fun validateUser_ReturnNullWithWrongUsername() = runTest {
        val username = "username"
        val password = "hash"
        val user = UserEntity(username, password)
        userDao.insert(user)

        val validatedUser = userDao.validateUser("wrong$username", password)
        Assert.assertNull(validatedUser)
    }

    @Test
    fun deleteUser_deletesUser() = runTest {
        // Establish a baseline(user exists)
        val username = "username"
        val password = "hash"
        userDao.insert(UserEntity(username, password))
        // Get the user to ensure that they exist
        val user = userDao.getUser(username)
        Assert.assertNotNull(user)

        // Delete the user
        userDao.delete(user!!)
        // Assert that the user is deleted
        val userAfterDelete = userDao.getUser(username)
        Assert.assertNull(userAfterDelete)
    }

}