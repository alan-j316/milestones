package com.cs360.weighttracker.data.local.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cs360.weighttracker.data.local.MilestonesDatabase
import com.cs360.weighttracker.data.local.models.DailyWeightEntity
import com.cs360.weighttracker.data.local.models.UserEntity
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DailyWeightDaoTest {
    private lateinit var db: MilestonesDatabase
    private lateinit var dailyWeightDao: DailyWeightDao
    private var userId1: Long = -1L
    private var userId2: Long = -1L

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, MilestonesDatabase::class.java)
            .allowMainThreadQueries().build()
        dailyWeightDao = db.dailyWeightDao

        // Create 2 users to satisfy the foreign key constraints
        runBlocking {
            userId1 = db.userDao.insert(UserEntity("user1", "pass1"))
            userId2 = db.userDao.insert(UserEntity("user2", "pass2"))
        }
    }

    @After
    fun tearDown() {
        db.close()
    }


    @Test
    fun upsert_addsANewWeight() = runTest {
        val dailyWeight = DailyWeightEntity(10.0f, 250, userId1)
        val id = dailyWeightDao.upsert(dailyWeight)
        assertTrue(id > -1)
    }

    @Test
    fun upsert_updatesExistingWeight() = runTest {
        val dailyWeight = DailyWeightEntity(10.0f, 250, userId1)
        val id = dailyWeightDao.upsert(dailyWeight)

        val updatedWeight = dailyWeight.copy(id = id, weight = 25.0f, dateTimeMillis = 270)
        val updatedId = dailyWeightDao.upsert(updatedWeight)

        assertEquals(id, updatedId)
    }


    @Test
    fun delete_deletesExistingWeight() = runTest {
        val dailyWeight = DailyWeightEntity(10.0f, 250, userId1)
        val id = dailyWeightDao.upsert(dailyWeight)

        val deletedCount = dailyWeightDao.delete(id)
        assertEquals(1, deletedCount)
    }

    @Test
    fun delete_invalidIdDeletesNoWeight() = runTest {
        val deletedCount = dailyWeightDao.delete(316)
        assertEquals(0, deletedCount)
    }

    @Test
    fun getAllUserWeights_returnsWeightForGivenUser() = runTest {
        val weight1 = DailyWeightEntity(10.0f, 250, userId1)
        val weight2 = DailyWeightEntity(25.0f, 300, userId1)
        val weight3 = DailyWeightEntity(15.0f, 310, userId2)

        dailyWeightDao.upsert(weight1)
        dailyWeightDao.upsert(weight2)
        dailyWeightDao.upsert(weight3)

        val weightsForUser1 = dailyWeightDao.getAllUserWeights(userId1).firstOrNull()
        assertNotNull(weightsForUser1)
        assertEquals(2, weightsForUser1?.size)
        assertEquals(10.0f, weightsForUser1?.get(0)?.weight)
        assertEquals(25.0f, weightsForUser1?.get(1)?.weight)
    }

    @Test
    fun getLatestUserWeight_getsTheLatestUserWeight() = runTest {
        val weight1 = DailyWeightEntity(10.0f, 250, userId1)
        val weight2 = DailyWeightEntity(25.0f, 300, userId1)
        dailyWeightDao.upsert(weight1)
        dailyWeightDao.upsert(weight2)

        val latestWeight = dailyWeightDao.getLatestUserWeight(userId1).firstOrNull()
        assertNotNull(latestWeight)
        assertEquals(25.0f, latestWeight?.weight)
    }

}