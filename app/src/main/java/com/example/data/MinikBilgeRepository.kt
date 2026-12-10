package com.example.data

import com.example.data.local.ArtworkEntity
import com.example.data.local.BadgeEntity
import com.example.data.local.ChildProfileEntity
import com.example.data.local.DailyUsageEntity
import com.example.data.local.LearningProgressEntity
import com.example.data.local.MinikBilgeDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

class MinikBilgeRepository(private val dao: MinikBilgeDao) {

  val allProfiles: Flow<List<ChildProfileEntity>> = dao.getAllProfiles()
  val allProgress: Flow<List<LearningProgressEntity>> = dao.getAllProgress()
  val totalStars: Flow<Int> = dao.getTotalStarsFlow()
  val recentUsage: Flow<List<DailyUsageEntity>> = dao.getRecentUsage()
  val allArtworks: Flow<List<ArtworkEntity>> = dao.getAllArtworks()
  val allBadges: Flow<List<BadgeEntity>> = dao.getAllBadges()

  suspend fun ensureDefaultProfile(): ChildProfileEntity {
    val existing = dao.getAllProfiles().first()
    if (existing.isNotEmpty()) return existing.first()
    val newId = dao.insertProfile(
      ChildProfileEntity(
        name = "Minik Bilge",
        ageYears = 4,
        avatarEmoji = "🦁",
      ),
    ).toInt()
    return dao.getProfileById(newId) ?: ChildProfileEntity(id = 1, name = "Minik Bilge", ageYears = 4)
  }

  suspend fun createOrUpdateProfile(profile: ChildProfileEntity): Int {
    return dao.insertProfile(profile).toInt()
  }

  suspend fun deleteProfile(id: Int) {
    dao.deleteProfile(id)
  }

  suspend fun recordActivityProgress(
    profileId: Int,
    activityKey: String,
    domain: String,
    title: String,
    starsEarned: Int,
    parentVerified: Boolean? = null,
  ) {
    val existing = dao.getProgressByKey(activityKey)
    val updated = LearningProgressEntity(
      activityKey = activityKey,
      profileId = profileId,
      domain = domain,
      title = title,
      starsEarned = (existing?.starsEarned ?: 0) + starsEarned,
      completedCount = (existing?.completedCount ?: 0) + 1,
      parentVerified = parentVerified ?: (existing?.parentVerified ?: false),
      lastUpdatedAt = System.currentTimeMillis(),
    )
    dao.upsertProgress(updated)
    evaluateBadges()
  }

  suspend fun setParentVerifiedMemorized(
    profileId: Int,
    activityKey: String,
    domain: String,
    title: String,
    verified: Boolean,
  ) {
    val existing = dao.getProgressByKey(activityKey)
    val updated = LearningProgressEntity(
      activityKey = activityKey,
      profileId = profileId,
      domain = domain,
      title = title,
      starsEarned = existing?.starsEarned ?: 0,
      completedCount = existing?.completedCount ?: 0,
      parentVerified = verified,
      lastUpdatedAt = System.currentTimeMillis(),
    )
    dao.upsertProgress(updated)
    evaluateBadges()
  }

  suspend fun addDailyUsageSeconds(dateKey: String, domain: String, seconds: Int) {
    val cur = dao.getUsageForDate(dateKey) ?: DailyUsageEntity(dateKey = dateKey)
    val updated = when (domain) {
      "TURKISH", "ENGLISH" -> cur.copy(totalSeconds = cur.totalSeconds + seconds, turkishSeconds = cur.turkishSeconds + seconds)
      "MATH" -> cur.copy(totalSeconds = cur.totalSeconds + seconds, mathSeconds = cur.mathSeconds + seconds)
      "LOGIC", "SCIENCE", "ART", "CULTURE" -> cur.copy(totalSeconds = cur.totalSeconds + seconds, logicSeconds = cur.logicSeconds + seconds)
      "ISLAMIC" -> cur.copy(totalSeconds = cur.totalSeconds + seconds, islamicSeconds = cur.islamicSeconds + seconds)
      "STORY", "MUSIC" -> cur.copy(totalSeconds = cur.totalSeconds + seconds, storiesSeconds = cur.storiesSeconds + seconds)
      else -> cur.copy(totalSeconds = cur.totalSeconds + seconds)
    }
    dao.upsertDailyUsage(updated)
  }

  suspend fun saveArtwork(title: String, templateId: String, strokesSerialized: String): Long {
    val id = dao.insertArtwork(
      ArtworkEntity(
        title = title,
        templateId = templateId,
        strokesSerialized = strokesSerialized,
      ),
    )
    dao.insertBadge(
      BadgeEntity(
        id = "badge_artist",
        title = "Minik Ressam",
        description = "İlk dijital resmini boyayıp kaydettin!",
        emoji = "🎨",
      ),
    )
    return id
  }

  suspend fun deleteArtwork(id: Int) = dao.deleteArtwork(id)

  private suspend fun evaluateBadges() {
    val progress = dao.getAllProgress().first()
    val totalStars = progress.sumOf { it.starsEarned }
    val domains = progress.map { it.domain }.toSet()

    if (totalStars >= 1) {
      dao.insertBadge(BadgeEntity("badge_first_star", "İlk Yıldız", "İlk öğrenme yıldızını kazandın!", "⭐"))
    }
    if (totalStars >= 15) {
      dao.insertBadge(BadgeEntity("badge_explorer", "Meraklı Kaşif", "15 yıldız biriktirdin!", "🧭"))
    }
    if (totalStars >= 40) {
      dao.insertBadge(BadgeEntity("badge_wise", "Minik Bilge", "40 yıldızla bilgi ustası oldun!", "🦉"))
    }
    if ("ISLAMIC" in domains) {
      dao.insertBadge(BadgeEntity("badge_islamic", "Güzel Kalp", "İlk İslami eğitim etkinliğini tamamladın!", "🌙"))
    }
    if ("TURKISH" in domains && "MATH" in domains) {
      dao.insertBadge(BadgeEntity("badge_scholar", "Okul Öncesi Yıldızı", "Türkçe ve Matematik etkinliklerine katıldın!", "🎓"))
    }
    if ("CULTURE" in domains) {
      dao.insertBadge(BadgeEntity("badge_culture", "Yurdumuzu Seven", "Adıyaman ve Türkiye kültürünü keşfettin!", "🏰"))
    }
  }

  suspend fun exportSummaryJson(): String {
    val profiles = dao.getAllProfiles().first()
    val progress = dao.getAllProgress().first()
    val usage = dao.getRecentUsage().first()
    val badges = dao.getAllBadges().first()

    val root = JSONObject()
    root.put("app", "Minik Bilge")
    root.put("exportedAt", System.currentTimeMillis())

    val profilesArr = JSONArray()
    profiles.forEach { p ->
      profilesArr.put(
        JSONObject().apply {
          put("id", p.id)
          put("name", p.name)
          put("ageYears", p.ageYears)
        },
      )
    }
    root.put("profiles", profilesArr)

    val progArr = JSONArray()
    progress.forEach { item ->
      progArr.put(
        JSONObject().apply {
          put("activityKey", item.activityKey)
          put("domain", item.domain)
          put("title", item.title)
          put("starsEarned", item.starsEarned)
          put("completedCount", item.completedCount)
          put("parentVerified", item.parentVerified)
        },
      )
    }
    root.put("learningProgress", progArr)

    val usageArr = JSONArray()
    usage.forEach { u ->
      usageArr.put(
        JSONObject().apply {
          put("dateKey", u.dateKey)
          put("totalSeconds", u.totalSeconds)
        },
      )
    }
    root.put("dailyUsage", usageArr)
    root.put("unlockedBadgesCount", badges.size)
    return root.toString(2)
  }

  suspend fun clearAllUserData() {
    dao.clearAllProgress()
    dao.clearDailyUsage()
    dao.clearArtworks()
    dao.clearBadges()
  }
}
