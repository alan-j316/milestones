package com.cs360.weighttracker.utils

import com.cs360.weighttracker.data.local.IMilestonesSharedPref
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class FakeSharedPrefs : IMilestonesSharedPref {

    private var userId: Long = 0
    private var smsSetting = false


    override var currentUserId: Long
        get() = userId
        set(value) {
            userId = value
        }

    override fun getSMSSetting(): Flow<Boolean> = flow {
        emit(smsSetting)
    }

    override fun setSMSSetting(status: Boolean) {
        smsSetting = status
    }

    override fun deleteCurrentUserId() {
        userId = -1
    }

    override fun deleteSMSSetting() {
        smsSetting = false
    }
}