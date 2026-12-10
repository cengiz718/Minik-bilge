package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "minik_bilge_prefs")

enum class AgeGroup(
  val years: Int,
  val labelTr: String,
  val summaryTr: String,
) {
  AGE_3(3, "3 Yaş", "Renkler, şekiller, hayvanlar, basit sayma, güzel davranışlar, Allah sevgisi"),
  AGE_4(4, "4 Yaş", "Harfler, 1–20 sayılar, hafıza oyunları, Elifba başlangıcı, kısa dualar, kıssalar"),
  AGE_5(5, "5 Yaş", "Alfabe, yazmaya hazırlık, 1–100 sayılar, harekeler, kısa sureler, namaz & abdest"),
  AGE_6(6, "6 Yaş", "Hece & okuma hazırlık, problem çözme, İngilizce, Kur'an harfleri, sure tekrarı"),
}

// Keep DifficultyLevel alias if referenced by older utilities
enum class DifficultyLevel(val labelTr: String, val subtitleTr: String) {
  EASY_3_4("3–4 Yaş (Başlangıç)", "Temel kavramlar, 1–20 sayılar, sade sorular"),
  ADVANCED_5_6("5–6 Yaş (Gelişim)", "1–100 sayılar, heceleme, mantık ve sure tekrarı"),
}

data class DailyPlanConfig(
  val turkishMinutes: Int = 5,
  val mathMinutes: Int = 5,
  val logicMinutes: Int = 5,
  val islamicMinutes: Int = 5,
  val storyMinutes: Int = 5,
) {
  val totalPlannedMinutes: Int
    get() = turkishMinutes + mathMinutes + logicMinutes + islamicMinutes + storyMinutes
}

data class AppPreferencesState(
  val activeProfileId: Int = 1,
  val selectedAgeGroup: AgeGroup = AgeGroup.AGE_4,
  val pendingAgeUpgradeSuggestion: Int? = null, // e.g., suggests 5 when child excels
  val isVoiceEnabled: Boolean = true,
  val isSfxEnabled: Boolean = true,
  val isMusicEnabled: Boolean = true,
  val slowSpeechMode: Boolean = false,
  val aiTeacherEnabled: Boolean = false, // Strictly gated behind Parental Control!
  val offlineOnlyMode: Boolean = false,
  val dailyLimitMinutes: Int = 30, // 0 = Sınırsız
  val usedSecondsToday: Int = 0,
  val extraUnlockedMinutes: Int = 0,
  val parentPin: String = "", // Empty = Math gate; 4 digits = PIN gate
  val dailyPlan: DailyPlanConfig = DailyPlanConfig(),
  val disabledModulesCsv: String = "",
) {
  val difficulty: DifficultyLevel
    get() = if (selectedAgeGroup.years <= 4) DifficultyLevel.EASY_3_4 else DifficultyLevel.ADVANCED_5_6

  val effectiveLimitSeconds: Int
    get() = if (dailyLimitMinutes == 0) Int.MAX_VALUE else (dailyLimitMinutes + extraUnlockedMinutes) * 60

  val isTimeLimitReached: Boolean
    get() = dailyLimitMinutes > 0 && usedSecondsToday >= effectiveLimitSeconds

  val remainingMinutes: Int
    get() = if (dailyLimitMinutes == 0) 999 else ((effectiveLimitSeconds - usedSecondsToday).coerceAtLeast(0) + 59) / 60

  fun isModuleEnabled(moduleId: String): Boolean =
    !disabledModulesCsv.split(",").filter { it.isNotBlank() }.contains(moduleId)
}

class ParentalPreferencesRepository(private val context: Context) {

  private object Keys {
    val ACTIVE_PROFILE_ID = intPreferencesKey("active_profile_id")
    val AGE_YEARS = intPreferencesKey("age_years")
    val PENDING_AGE_UPGRADE = intPreferencesKey("pending_age_upgrade")
    val VOICE_ENABLED = booleanPreferencesKey("voice_enabled")
    val SFX_ENABLED = booleanPreferencesKey("sfx_enabled")
    val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
    val SLOW_SPEECH = booleanPreferencesKey("slow_speech")
    val AI_TEACHER_ENABLED = booleanPreferencesKey("ai_teacher_enabled")
    val OFFLINE_ONLY_MODE = booleanPreferencesKey("offline_only_mode")
    val DAILY_LIMIT_MINUTES = intPreferencesKey("daily_limit_minutes")
    val USED_SECONDS_TODAY = intPreferencesKey("used_seconds_today")
    val EXTRA_UNLOCKED_MINUTES = intPreferencesKey("extra_unlocked_minutes")
    val LAST_ACTIVE_DATE = stringPreferencesKey("last_active_date")
    val PARENT_PIN = stringPreferencesKey("parent_pin")
    val PLAN_TURKISH = intPreferencesKey("plan_turkish")
    val PLAN_MATH = intPreferencesKey("plan_math")
    val PLAN_LOGIC = intPreferencesKey("plan_logic")
    val PLAN_ISLAMIC = intPreferencesKey("plan_islamic")
    val PLAN_STORY = intPreferencesKey("plan_story")
    val DISABLED_MODULES = stringPreferencesKey("disabled_modules")
  }

  fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

  val preferencesFlow: Flow<AppPreferencesState> = context.dataStore.data.map { prefs ->
    val today = todayKey()
    val savedDate = prefs[Keys.LAST_ACTIVE_DATE] ?: today
    val sameDay = savedDate == today
    val ageYears = prefs[Keys.AGE_YEARS] ?: 4
    val ageGroup = AgeGroup.entries.firstOrNull { it.years == ageYears } ?: AgeGroup.AGE_4
    val pendingUpgrade = prefs[Keys.PENDING_AGE_UPGRADE]?.takeIf { it > ageYears && it in 4..6 }

    AppPreferencesState(
      activeProfileId = prefs[Keys.ACTIVE_PROFILE_ID] ?: 1,
      selectedAgeGroup = ageGroup,
      pendingAgeUpgradeSuggestion = pendingUpgrade,
      isVoiceEnabled = prefs[Keys.VOICE_ENABLED] ?: true,
      isSfxEnabled = prefs[Keys.SFX_ENABLED] ?: true,
      isMusicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
      slowSpeechMode = prefs[Keys.SLOW_SPEECH] ?: false,
      aiTeacherEnabled = prefs[Keys.AI_TEACHER_ENABLED] ?: false,
      offlineOnlyMode = prefs[Keys.OFFLINE_ONLY_MODE] ?: false,
      dailyLimitMinutes = prefs[Keys.DAILY_LIMIT_MINUTES] ?: 30,
      usedSecondsToday = if (sameDay) (prefs[Keys.USED_SECONDS_TODAY] ?: 0) else 0,
      extraUnlockedMinutes = if (sameDay) (prefs[Keys.EXTRA_UNLOCKED_MINUTES] ?: 0) else 0,
      parentPin = prefs[Keys.PARENT_PIN] ?: "",
      dailyPlan = DailyPlanConfig(
        turkishMinutes = prefs[Keys.PLAN_TURKISH] ?: 5,
        mathMinutes = prefs[Keys.PLAN_MATH] ?: 5,
        logicMinutes = prefs[Keys.PLAN_LOGIC] ?: 5,
        islamicMinutes = prefs[Keys.PLAN_ISLAMIC] ?: 5,
        storyMinutes = prefs[Keys.PLAN_STORY] ?: 5,
      ),
      disabledModulesCsv = prefs[Keys.DISABLED_MODULES] ?: "",
    )
  }

  suspend fun addUsageSeconds(seconds: Int) {
    val today = todayKey()
    context.dataStore.edit { prefs ->
      val savedDate = prefs[Keys.LAST_ACTIVE_DATE] ?: today
      if (savedDate != today) {
        prefs[Keys.LAST_ACTIVE_DATE] = today
        prefs[Keys.USED_SECONDS_TODAY] = seconds
        prefs[Keys.EXTRA_UNLOCKED_MINUTES] = 0
      } else {
        prefs[Keys.LAST_ACTIVE_DATE] = today
        prefs[Keys.USED_SECONDS_TODAY] = (prefs[Keys.USED_SECONDS_TODAY] ?: 0) + seconds
      }
    }
  }

  suspend fun setActiveProfile(profileId: Int, ageYears: Int) {
    context.dataStore.edit {
      it[Keys.ACTIVE_PROFILE_ID] = profileId
      it[Keys.AGE_YEARS] = ageYears.coerceIn(3, 6)
      it.remove(Keys.PENDING_AGE_UPGRADE)
    }
  }

  suspend fun setAgeGroup(ageGroup: AgeGroup) {
    context.dataStore.edit {
      it[Keys.AGE_YEARS] = ageGroup.years
      it.remove(Keys.PENDING_AGE_UPGRADE)
    }
  }

  suspend fun suggestAgeUpgrade(nextAge: Int?) {
    context.dataStore.edit {
      if (nextAge == null) it.remove(Keys.PENDING_AGE_UPGRADE)
      else it[Keys.PENDING_AGE_UPGRADE] = nextAge
    }
  }

  suspend fun grantExtraMinutes(minutes: Int) {
    context.dataStore.edit { prefs ->
      prefs[Keys.EXTRA_UNLOCKED_MINUTES] = (prefs[Keys.EXTRA_UNLOCKED_MINUTES] ?: 0) + minutes
    }
  }

  suspend fun setVoiceEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.VOICE_ENABLED] = enabled }
  }

  suspend fun setSfxEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.SFX_ENABLED] = enabled }
  }

  suspend fun setMusicEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.MUSIC_ENABLED] = enabled }
  }

  suspend fun setSlowSpeech(enabled: Boolean) {
    context.dataStore.edit { it[Keys.SLOW_SPEECH] = enabled }
  }

  suspend fun setAiTeacherEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.AI_TEACHER_ENABLED] = enabled }
  }

  suspend fun setOfflineOnlyMode(enabled: Boolean) {
    context.dataStore.edit { it[Keys.OFFLINE_ONLY_MODE] = enabled }
  }

  suspend fun setDailyLimitMinutes(minutes: Int) {
    context.dataStore.edit {
      it[Keys.DAILY_LIMIT_MINUTES] = minutes
      it[Keys.EXTRA_UNLOCKED_MINUTES] = 0
    }
  }

  suspend fun setPlanDurations(plan: DailyPlanConfig) {
    context.dataStore.edit {
      it[Keys.PLAN_TURKISH] = plan.turkishMinutes
      it[Keys.PLAN_MATH] = plan.mathMinutes
      it[Keys.PLAN_LOGIC] = plan.logicMinutes
      it[Keys.PLAN_ISLAMIC] = plan.islamicMinutes
      it[Keys.PLAN_STORY] = plan.storyMinutes
    }
  }

  suspend fun toggleModuleEnabled(moduleId: String, enabled: Boolean) {
    context.dataStore.edit { prefs ->
      val current = (prefs[Keys.DISABLED_MODULES] ?: "")
        .split(",")
        .filter { it.isNotBlank() }
        .toMutableSet()
      if (enabled) current.remove(moduleId) else current.add(moduleId)
      prefs[Keys.DISABLED_MODULES] = current.joinToString(",")
    }
  }

  suspend fun setParentPin(pin: String) {
    context.dataStore.edit { it[Keys.PARENT_PIN] = pin }
  }

  suspend fun resetDailyUsage() {
    context.dataStore.edit {
      it[Keys.USED_SECONDS_TODAY] = 0
      it[Keys.EXTRA_UNLOCKED_MINUTES] = 0
    }
  }
}
