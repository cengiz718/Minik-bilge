package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MinikBilgeDao {

  // Child Profiles
  @Query("SELECT * FROM child_profiles ORDER BY id ASC")
  fun getAllProfiles(): Flow<List<ChildProfileEntity>>

  @Query("SELECT * FROM child_profiles WHERE id = :id LIMIT 1")
  suspend fun getProfileById(id: Int): ChildProfileEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertProfile(profile: ChildProfileEntity): Long

  @Update
  suspend fun updateProfile(profile: ChildProfileEntity)

  @Query("DELETE FROM child_profiles WHERE id = :id")
  suspend fun deleteProfile(id: Int)

  // Learning Progress
  @Query("SELECT * FROM learning_progress ORDER BY lastUpdatedAt DESC")
  fun getAllProgress(): Flow<List<LearningProgressEntity>>

  @Query("SELECT * FROM learning_progress WHERE domain = :domain")
  fun getProgressByDomain(domain: String): Flow<List<LearningProgressEntity>>

  @Query("SELECT * FROM learning_progress WHERE activityKey = :key LIMIT 1")
  suspend fun getProgressByKey(key: String): LearningProgressEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertProgress(progress: LearningProgressEntity)

  @Query("SELECT COALESCE(SUM(starsEarned), 0) FROM learning_progress")
  fun getTotalStarsFlow(): Flow<Int>

  @Query("DELETE FROM learning_progress")
  suspend fun clearAllProgress()

  // Daily Usage & Reports
  @Query("SELECT * FROM daily_usage ORDER BY dateKey DESC LIMIT 30")
  fun getRecentUsage(): Flow<List<DailyUsageEntity>>

  @Query("SELECT * FROM daily_usage WHERE dateKey = :dateKey LIMIT 1")
  suspend fun getUsageForDate(dateKey: String): DailyUsageEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertDailyUsage(usage: DailyUsageEntity)

  @Query("DELETE FROM daily_usage")
  suspend fun clearDailyUsage()

  // Saved Artworks
  @Query("SELECT * FROM artworks ORDER BY createdAt DESC")
  fun getAllArtworks(): Flow<List<ArtworkEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertArtwork(artwork: ArtworkEntity): Long

  @Query("DELETE FROM artworks WHERE id = :id")
  suspend fun deleteArtwork(id: Int)

  @Query("DELETE FROM artworks")
  suspend fun clearArtworks()

  // Badges
  @Query("SELECT * FROM badges ORDER BY unlockedAt DESC")
  fun getAllBadges(): Flow<List<BadgeEntity>>

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertBadge(badge: BadgeEntity)

  @Query("DELETE FROM badges")
  suspend fun clearBadges()
}
