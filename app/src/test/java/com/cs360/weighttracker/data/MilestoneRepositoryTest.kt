package com.cs360.weighttracker.data

import com.cs360.weighttracker.data.local.IMilestonesSharedPref
import com.cs360.weighttracker.data.local.dao.DailyWeightDao
import com.cs360.weighttracker.data.local.dao.UserDao
import com.cs360.weighttracker.data.local.models.UserEntity
import com.cs360.weighttracker.data.utils.PasswordHasher
import com.cs360.weighttracker.domain.IMilestoneRepository
import com.cs360.weighttracker.domain.status.LoginStatus
import com.cs360.weighttracker.domain.status.RegisterStatus
import com.cs360.weighttracker.utils.FakeDailyWeightDao
import com.cs360.weighttracker.utils.FakeSharedPrefs
import com.cs360.weighttracker.utils.FakeUserDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.flow.lastOrNull
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.jupiter.api.assertNotNull
import org.junit.jupiter.api.assertNull

class MilestoneRepositoryTest {

    private lateinit var userDao: UserDao
    private lateinit var dailyWeightDao: DailyWeightDao
    private lateinit var sharedPrefs: IMilestonesSharedPref
    private lateinit var repository: IMilestoneRepository

    private lateinit var currentUser: UserEntity
    private lateinit var rawPassword: String

    @Before
    fun setUp() {
        userDao = FakeUserDao()
        dailyWeightDao = FakeDailyWeightDao()
        sharedPrefs = FakeSharedPrefs()
        repository = MilestoneRepository(userDao, dailyWeightDao, sharedPrefs)

        // Insert a single user
        rawPassword = "password"
        currentUser = UserEntity("username", PasswordHasher.hash(rawPassword))
        runBlocking {
            val id = userDao.insert(currentUser)
            currentUser = currentUser.copy(id = id)
        }
    }


    @Test
    fun loginUser_logsInAnExistingUser() {
        runBlocking {
            val status = repository.loginUser(currentUser.userName, rawPassword)
            assertEquals(LoginStatus.SUCCESS, status)
        }
    }


    @Test
    fun loginUser_wrongPassword_returnsError() {
        runBlocking {
            val status = repository.loginUser(currentUser.userName, "wrong-password")
            assertEquals(LoginStatus.PASSWORD_ERROR, status)
        }
    }

    @Test
    fun loginUser_wrongUsername_returnsError() {
        runBlocking {
            val status = repository.loginUser("wrong-username", rawPassword)
            assertEquals(LoginStatus.USERNAME_ERROR, status)
        }
    }


    @Test
    fun registerUser_createNewAccount() {
        runBlocking {
            val status = repository.registerUser("new-user", "new-password")
            assertEquals(RegisterStatus.SUCCESS, status)
        }
    }


    @Test
    fun registerUser_existingUserReturnsError() {
        runBlocking {
            val status = repository.registerUser(currentUser.userName, "new-password")
            assertEquals(RegisterStatus.USER_EXISTS, status)
        }
    }

    @Test
    fun setSMSSetting_updatesSMSSetting() {
        runBlocking {
            val initialSetting = repository.getSMSSetting().first()
            repository.setSMSSetting(!initialSetting)

            val newSetting = repository.getSMSSetting().first()
            assertEquals(!initialSetting, newSetting)
        }
    }

    @Test
    fun getSMSSetting_returnsSMSSetting() {
        runBlocking {
            val setting = repository.getSMSSetting().first()
            assertEquals(false, setting)
        }
    }

    @Test
    fun logoutUser() {
        runBlocking {
            // Login the user
            val loginStatus = repository.loginUser(currentUser.userName, rawPassword)
            assertEquals(LoginStatus.SUCCESS, loginStatus)
            // Ensure current user returns a non-null value
            assertNotNull(repository.getCurrentUser().first())

            // Log out the user
            repository.logoutUser()
            // Assert that the user is null
            assertNull(repository.getCurrentUser().first())

        }
    }

    @Test
    fun updateCurrentUserFullName() {
        runBlocking {
            repository.loginUser(currentUser.userName, rawPassword)
            val updated = repository.updateCurrentUserFullName("Fullname")
            assertTrue(updated)
        }
    }

    @Test
    fun getCurrentUser_returnsUserWhenThereIsALoggedInUser() {
        runBlocking {
            // Login the user
            repository.loginUser(currentUser.userName, rawPassword)
            val loggedInUser = repository.getCurrentUser().first()
            assertNotNull(loggedInUser)
            assertEquals(currentUser.userName, loggedInUser.userName)
            assertEquals(currentUser.id, loggedInUser.userId)
        }
    }

    @Test
    fun getCurrentUser_noUserReturnsNull() {
        runBlocking {
            logoutUser() // Remove the user added via the setup
            val loggedInUser = repository.getCurrentUser().lastOrNull()
            assertNull(loggedInUser)
        }
    }


    @Test
    fun logDailyWeight_addsUserWeight() {
        runBlocking {
            val added = repository.logDailyWeight(10.0f)
            assertTrue(added)
        }
    }

    @Test
    fun deleteDailyWeight_deletesWeight() {
        runBlocking {
            repository.logDailyWeight(10.0f)
            repository.logDailyWeight(23.0f)
            repository.logDailyWeight(15.0f)

            val weights = repository.dailyWeights.lastOrNull()
            assertNotNull(weights)
            assertEquals(3, weights.size)

            repository.deleteDailyWeight(weights[0].id)
            assertEquals(2, repository.dailyWeights.first().size)
        }
    }

    @Test
    fun upsertGoalWeight_updatesGoalAndCurrentWeight() {
        runBlocking {
            repository.upsertGoalWeight(15.0f, 25.0f)
            val user = repository.getCurrentUser().first()
            assertEquals(15.0f, user?.currentWeight)
            assertEquals(25.0f, user?.goalWeight)
        }
    }

    @Test
    fun updateUserInfo_updatesUsernameAndWeights() {
        runBlocking {
            val updated = repository.updateUserInfo("new fullname", 15.0f, 25.0f)
            assertTrue(updated)
            val user = repository.getCurrentUser().lastOrNull()
            assertEquals("new fullname", user?.fullName)
            assertEquals(15.0f, user?.currentWeight)
            assertEquals(25.0f, user?.goalWeight)
        }
    }

    @Test
    fun getDailyWeights_noWeightsReturnEmptyList() {
        runBlocking {
            val weights = repository.dailyWeights.firstOrNull()
            assertNotNull(weights)
            assertEquals(0, weights.size)
        }
    }


    @Test
    fun getDailyWeights_returnsUserWeights() {
        runBlocking {
            repository.logDailyWeight(15.0f)
            repository.logDailyWeight(25.0f)
            repository.logDailyWeight(35.0f)
            val weights = repository.dailyWeights.lastOrNull()
            assertNotNull(weights)
            assertEquals(3, weights.size)
            assertEquals(15.0f, weights[0].weight)
            assertEquals(25.0f, weights[1].weight)
            assertEquals(35.0f, weights[2].weight)
        }
    }

    @Test
    fun userHasGoalSet_returnsFalseByDefault() {
        runBlocking {
            val goalSet = repository.userHasGoalSet(currentUser.id)
            assertFalse(goalSet)
        }
    }


    @Test
    fun userHasGoalSet_returnsTrueIfUserHasGoalSet() {
        runBlocking {
            repository.upsertGoalWeight(25.0f, 15.0f)
            val goalSet = repository.userHasGoalSet(currentUser.id)
            assertTrue(goalSet)
        }
    }

    @Test
    fun getLatestLoggedWeight_getsTheLatestWeight() {
        runBlocking {
            val loggedIn = repository.loginUser(currentUser.userName, rawPassword)
            assertEquals(LoginStatus.SUCCESS, loggedIn)

            repository.logDailyWeight(15.0f)
            repository.logDailyWeight(25.0f)
            repository.logDailyWeight(35.0f)
            val latestWeight = repository.getLatestLoggedWeight().lastOrNull()
            assertNotNull(latestWeight)
            assertEquals(35.0f, latestWeight.weight)
        }
    }

    @Test
    fun setPhoneNumber_updatesUserPhoneNumber() {
        runBlocking {
            repository.setPhoneNumber("1234567890")
            val user = repository.getCurrentUser().first()
            assertNotNull(user)
            assertEquals("1234567890", user.phoneNumber)
        }
    }

}