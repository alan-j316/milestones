package com.cs360.weighttracker.utils

import com.cs360.weighttracker.data.local.dao.UserDao
import com.cs360.weighttracker.data.local.models.UserEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class FakeUserDao : UserDao {

    private var userList: MutableList<UserEntity> = mutableListOf()

    override suspend fun insert(user: UserEntity): Long {
        val id = userList.size
        userList.addFirst(user.copy(id = id.toLong()))
        return id.toLong()
    }

    override suspend fun update(user: UserEntity): Int {
        if (user.id >= userList.size) return 0
        userList[user.id.toInt()] = user
        return 1
    }

    override suspend fun getUser(userId: Long): UserEntity? {
        if (userId >= userList.size) return null
        return userList[userId.toInt()]
    }

    override fun getUserLatest(userId: Long): Flow<UserEntity?> = flow {
        emit(getUser(userId))
    }

    override suspend fun validateUser(
        userName: String,
        passwordHash: String
    ): UserEntity? {
        val user = getUser(userName) ?: return null
        if (user.passwordHash == passwordHash) return user
        return null
    }

    override suspend fun getUser(userName: String): UserEntity? {
        return userList.find { user -> user.userName == userName }
    }

    override suspend fun delete(user: UserEntity) {
        if (user.id >= userList.size) return
        userList.remove(user)
    }
}