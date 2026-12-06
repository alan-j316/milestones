package com.cs360.weighttracker.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import com.cs360.weighttracker.data.local.dao.DailyWeightDao
import com.cs360.weighttracker.data.local.dao.UserDao
import com.cs360.weighttracker.data.local.models.DailyWeightEntity
import com.cs360.weighttracker.data.local.models.UserEntity

@Database(
    entities = [DailyWeightEntity::class, UserEntity::class],
    version = 2,
    exportSchema = false
)
abstract class MilestonesDatabase : RoomDatabase() {

    abstract val userDao: UserDao
    abstract val dailyWeightDao: DailyWeightDao

    companion object {

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(connection: SQLiteConnection) {
                // Migrate users
                connection.execSQL(
                    "CREATE TABLE IF NOT EXISTS " +
                            "`users_new` (`userName` TEXT NOT NULL, `passwordHash` TEXT NOT NULL, " +
                            "`goalWeight` REAL NOT NULL, `currentWeight` REAL NOT NULL, " +
                            "`fullName` TEXT NOT NULL, `phoneNumber` TEXT NOT NULL, " +
                            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL)"
                )
                connection.execSQL(
                    "INSERT INTO users_new(" +
                            "`id`, `userName`, `passwordHash`, `goalWeight`, `currentWeight`, " +
                            "`fullName`, `phoneNumber`" +
                            ") SELECT users.`_id`, users.`username`, users.`password_hash`, " +
                            "COALESCE(goal_weight.`goal_weight`, 0.0), " +
                            "COALESCE(goal_weight.`current_weight`, 0.0)," +
                            "COALESCE(users.`full_name`, ''), " +
                            "COALESCE(users.`phone_number`, '') FROM users " +
                            "LEFT JOIN `goal_weight` on users.`_id` = goal_weight.`user_id`"
                )

                // Migrate daily weights
                connection.execSQL(
                    "CREATE TABLE IF NOT EXISTS `dailyWeights` " +
                            "(`weight` REAL NOT NULL, `dateTimeMillis` INTEGER NOT NULL, " +
                            "`userId` INTEGER NOT NULL, `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "FOREIGN KEY(`userId`) REFERENCES `users`(`id`) " +
                            "ON UPDATE NO ACTION ON DELETE CASCADE )"
                )
                connection.execSQL(
                    "INSERT INTO dailyWeights " +
                            "(weight, dateTimeMillis, userId, id) " +
                            "SELECT " +
                            "COALESCE(daily_weight.`weight`, 0.0), " +
                            "COALESCE(daily_weight.`date`, 0), " +
                            "daily_weight.`user_id`, daily_weight.`_id` FROM daily_weight"
                )

                // Drop legacy tables
                connection.execSQL("DROP TABLE IF EXISTS daily_weight")
                connection.execSQL("DROP TABLE IF EXISTS goal_weight")
                connection.execSQL("DROP TABLE IF EXISTS users")

                // Alter our new tables
                connection.execSQL("ALTER TABLE users_new RENAME TO users")
            }
        }
    }

}