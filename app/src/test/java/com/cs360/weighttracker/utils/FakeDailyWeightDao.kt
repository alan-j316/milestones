package com.cs360.weighttracker.utils

import com.cs360.weighttracker.data.local.dao.DailyWeightDao
import com.cs360.weighttracker.data.local.models.DailyWeightEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class FakeDailyWeightDao : DailyWeightDao {

    private val dailyWeights: MutableList<DailyWeightEntity> = mutableListOf()

    override suspend fun upsert(weight: DailyWeightEntity): Long {
        if (weight.id >= 0 && weight.id <= dailyWeights.size) {
            // Update
            dailyWeights[weight.id.toInt()] = weight
            return weight.id
        }
        // Create
        val id = dailyWeights.size
        dailyWeights.add(weight.copy(id = id.toLong()))
        return id.toLong()
    }

    override suspend fun delete(id: Long): Int {
        if (id < 0 || id >= dailyWeights.size) return 0
        dailyWeights.remove(dailyWeights[id.toInt()])
        return 1
    }

    override fun getAllUserWeights(userId: Long): Flow<List<DailyWeightEntity>> = flow {
        emit(dailyWeights.filter { (_, _, uId, _) -> uId == userId })
    }

    override fun getLatestUserWeight(userId: Long): Flow<DailyWeightEntity?> = flow {
        emit(dailyWeights.lastOrNull { (_, _, uId, _) -> uId == userId })
    }

}