package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [
    ChildProfileEntity::class,
    LearningProgressEntity::class,
    DailyUsageEntity::class,
    ArtworkEntity::class,
    BadgeEntity::class,
  ],
  version = 1,
  exportSchema = false,
)
abstract class MinikBilgeDatabase : RoomDatabase() {
  abstract fun dao(): MinikBilgeDao

  companion object {
    @Volatile
    private var INSTANCE: MinikBilgeDatabase? = null

    fun getInstance(context: Context): MinikBilgeDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          MinikBilgeDatabase::class.java,
          "minik_bilge_db",
        ).build().also { INSTANCE = it }
      }
    }
  }
}
