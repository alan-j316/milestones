package com.cs360.weighttracker.data.local

import android.content.SharedPreferences
import kotlinx.coroutines.flow.Flow

interface IMilestonesSharedPref {
    val sharedPreferences: SharedPreferences

    /**
     * Get/Set the current logged-in user's id.
     * @remarks Reads are writes and directly propagated to the shared preference.
     */
    var currentUserId: Long

    /**
     * @brief A boolean flag indicating whether the user has SMS option turned ON or OFF
     */
    fun getSMSSetting(): Flow<Boolean>

    /**
     * Update the SMS setting for the user.
     */
    fun setSMSSetting(status: Boolean)

    /**
     * Delete the current user id from the shared preference.
     */
    fun deleteCurrentUserId()

    /**
     * Delete the current user's SMS setting.
     */
    fun deleteSMSSetting()
}