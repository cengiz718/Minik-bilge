package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "child_profiles")
data class ChildProfileEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val name: String,
  val ageYears: Int, // 3, 4, 5, or 6
  val avatarEmoji: String = "🦁",
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "learning_progress")
data class LearningProgressEntity(
  @PrimaryKey val activityKey: String, // e.g., "sure_fatiha", "turkish_A", "math_add"
  val profileId: Int = 1,
  val domain: String, // "TURKISH", "MATH", "LOGIC", "SCIENCE", "ISLAMIC", "CULTURE", "ENGLISH", "STORY"
  val title: String,
  val starsEarned: Int = 0,
  val completedCount: Int = 0,
  val parentVerified: Boolean = false,
  val lastUpdatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "daily_usage")
data class DailyUsageEntity(
  @PrimaryKey val dateKey: String, // yyyy-MM-dd
  val totalSeconds: Int = 0,
  val turkishSeconds: Int = 0,
  val mathSeconds: Int = 0,
  val logicSeconds: Int = 0,
  val islamicSeconds: Int = 0,
  val storiesSeconds: Int = 0,
)

@Entity(tableName = "artworks")
data class ArtworkEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val title: String,
  val templateId: String,
  val strokesSerialized: String,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "badges")
data class BadgeEntity(
  @PrimaryKey val id: String,
  val title: String,
  val description: String,
  val emoji: String,
  val unlockedAt: Long = System.currentTimeMillis(),
)
