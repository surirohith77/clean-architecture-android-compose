package com.rohith.cleanarchsample.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.rohith.cleanarchsample.data.local.entity.UserEntity

/**
 * Room database class for local caching.
 */
@Database(
    entities = [UserEntity::class],
    version = 1,
    exportSchema = false
)
abstract class UserDatabase : RoomDatabase() {
    abstract val userDao: UserDao

    companion object {
        const val DATABASE_NAME = "user_db"
    }
}
