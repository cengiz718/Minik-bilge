package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiTeacherState
import com.example.ai.BilgeAiTeacher
import com.example.ai.BilgeTopic
import com.example.audio.AudioCoach
import com.example.audio.SoundEffectType
import com.example.data.AgeGroup
import com.example.data.AppPreferencesState
import com.example.data.DailyPlanConfig
import com.example.data.MinikBilgeRepository
import com.example.data.ParentalPreferencesRepository
import com.example.data.local.ArtworkEntity
import com.example.data.local.BadgeEntity
import com.example.data.local.ChildProfileEntity
import com.example.data.local.DailyUsageEntity
import com.example.data.local.LearningProgressEntity
import com.example.data.local.MinikBilgeDatabase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private const val TAG = "MainViewModel"

class MainViewModel(application: Application) : AndroidViewModel(application) {
  private val prefsRepo = ParentalPreferencesRepository(application)
  private val db = MinikBilgeDatabase.getInstance(application)
  private val roomRepo = MinikBilgeRepository(db.dao())
  private val bilgeAi = BilgeAiTeacher()
  val audioCoach = AudioCoach(application)

  val prefsState: StateFlow<AppPreferencesState> = prefsRepo.preferencesFlow.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = AppPreferencesState(),
  )

  val profiles: StateFlow<List<ChildProfileEntity>> = roomRepo.allProfiles.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = emptyList(),
  )

  val allProgress: StateFlow<List<LearningProgressEntity>> = roomRepo.allProgress.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = emptyList(),
  )

  val totalStars: StateFlow<Int> = roomRepo.totalStars.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = 0,
  )

  val recentUsage: StateFlow<List<DailyUsageEntity>> = roomRepo.recentUsage.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = emptyList(),
  )

  val artworks: StateFlow<List<ArtworkEntity>> = roomRepo.allArtworks.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = emptyList(),
  )

  val badges: StateFlow<List<BadgeEntity>> = roomRepo.allBadges.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = emptyList(),
  )

  val currentCaption: StateFlow<String> = audioCoach.currentCaption
  val isSpeaking: StateFlow<Boolean> = audioCoach.isSpeaking

  private val _aiState = MutableStateFlow<AiTeacherState>(AiTeacherState.Idle)
  val aiState: StateFlow<AiTeacherState> = _aiState.asStateFlow()

  private val _activeDomain = MutableStateFlow("GENERAL")
  private val _isAppActive = MutableStateFlow(true)
  private val _exportedJson = MutableStateFlow<String?>(null)
  val exportedJson: StateFlow<String?> = _exportedJson.asStateFlow()

  init {
    viewModelScope.launch {
      val defaultProfile = roomRepo.ensureDefaultProfile()
      if (prefsState.value.activeProfileId == 1 && defaultProfile.id != 1) {
        prefsRepo.setActiveProfile(defaultProfile.id, defaultProfile.ageYears)
      }
    }

    viewModelScope.launch {
      prefsState.collect { state ->
        audioCoach.voiceEnabled = state.isVoiceEnabled
        audioCoach.sfxEnabled = state.isSfxEnabled
        audioCoach.musicEnabled = state.isMusicEnabled
        audioCoach.slowSpeech = state.slowSpeechMode
      }
    }

    viewModelScope.launch {
      while (isActive) {
        delay(5000L)
        val current = prefsState.value
        if (_isAppActive.value && !current.isTimeLimitReached) {
          prefsRepo.addUsageSeconds(5)
          roomRepo.addDailyUsageSeconds(prefsRepo.todayKey(), _activeDomain.value, 5)
        }
      }
    }
  }

  fun setActiveDomain(domain: String) {
    _activeDomain.value = domain
  }

  fun setForegroundActive(active: Boolean) {
    _isAppActive.value = active
    if (!active) audioCoach.stopSpeaking()
  }

  fun speak(text: String, interrupt: Boolean = true) {
    audioCoach.speak(text, interrupt)
  }

  fun speakPraise(extraMessage: String = "", playCelebrateFanfare: Boolean = true) {
    audioCoach.speakPraise(extraMessage, playCelebrateFanfare)
  }

  fun speakGentleRetry(hint: String = "") {
    audioCoach.speakGentleRetry(hint)
  }

  fun playCountingStep(stepNumber: Int, spokenLabel: String) {
    audioCoach.playCountingStep(stepNumber, spokenLabel)
  }

  fun speakEnglish(english: String, turkishExplanation: String) {
    audioCoach.speakEnglish(english, turkishExplanation)
  }

  fun playSfx(type: SoundEffectType) {
    audioCoach.playEffect(type)
  }

  fun playNote(freqHz: Double) {
    audioCoach.playNoteFrequency(freqHz)
  }

  fun playMelody(notesHz: List<Pair<Double, Int>>) {
    audioCoach.playMelody(notesHz)
  }

  fun recordProgress(
    activityKey: String,
    domain: String,
    title: String,
    starsEarned: Int,
  ) {
    viewModelScope.launch {
      val profileId = prefsState.value.activeProfileId
      roomRepo.recordActivityProgress(profileId, activityKey, domain, title, starsEarned)
      // Suggest age-group advancement after significant mastery (parent must approve!)
      val curAge = prefsState.value.selectedAgeGroup.years
      val curStars = totalStars.value + starsEarned
      if (curAge < 6 && curStars >= curAge * 10 && prefsState.value.pendingAgeUpgradeSuggestion == null) {
        prefsRepo.suggestAgeUpgrade(curAge + 1)
      }
    }
  }

  fun setParentVerifiedMemorized(activityKey: String, title: String, verified: Boolean) {
    viewModelScope.launch {
      roomRepo.setParentVerifiedMemorized(
        profileId = prefsState.value.activeProfileId,
        activityKey = activityKey,
        domain = "ISLAMIC",
        title = title,
        verified = verified,
      )
    }
  }

  fun saveArtwork(title: String, templateId: String, strokesSerialized: String) {
    viewModelScope.launch {
      roomRepo.saveArtwork(title, templateId, strokesSerialized)
    }
  }

  fun deleteArtwork(id: Int) {
    viewModelScope.launch {
      roomRepo.deleteArtwork(id)
    }
  }

  fun askBilgeTeacher(topic: BilgeTopic, question: String) {
    val state = prefsState.value
    if (!state.aiTeacherEnabled || state.offlineOnlyMode) {
      val fallbackMsg = topic.offlineSampleTr
      _aiState.value = AiTeacherState.Success(fallbackMsg, isOfflineFallback = true)
      speak(fallbackMsg)
      return
    }

    viewModelScope.launch {
      _aiState.value = AiTeacherState.Loading
      try {
        val fullText = bilgeAi.askBilgeStream(
          topic = topic,
          ageGroup = state.selectedAgeGroup,
          promptPrompt = question,
          onStreamingChunk = { partial ->
            _aiState.value = AiTeacherState.Streaming(partial)
          },
        )
        if (fullText.isNotBlank()) {
          _aiState.value = AiTeacherState.Success(fullText, isOfflineFallback = false)
          speak(fullText)
        } else {
          _aiState.value = AiTeacherState.Error("Bilge şu an yanıt üretemedi. Yerel modu deneyebilirsiniz.")
        }
      } catch (e: TimeoutCancellationException) {
        Log.e(TAG, "Bilge AI request timed out", e)
        _aiState.value = AiTeacherState.Error("Bağlantı zaman aşımına uğradı. İnternet olmadan yerel içeriklerle devam edebilirsin.")
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Bilge AI request failed", e)
        _aiState.value = AiTeacherState.Error(
          e.localizedMessage ?: "Bilge Yapay Zekâ Öğretmeni şu an çevrimdışı.",
        )
      }
    }
  }

  fun resetAiState() {
    _aiState.value = AiTeacherState.Idle
  }

  // Parental Control Actions
  fun createOrUpdateProfile(name: String, ageYears: Int, avatarEmoji: String, existingId: Int = 0) {
    viewModelScope.launch {
      val cleanName = name.trim().ifEmpty { "Minik Bilge" }
      val id = roomRepo.createOrUpdateProfile(
        ChildProfileEntity(id = existingId, name = cleanName, ageYears = ageYears.coerceIn(3, 6), avatarEmoji = avatarEmoji),
      )
      prefsRepo.setActiveProfile(id, ageYears.coerceIn(3, 6))
    }
  }

  fun selectProfile(profile: ChildProfileEntity) {
    viewModelScope.launch {
      prefsRepo.setActiveProfile(profile.id, profile.ageYears)
    }
  }

  fun setAgeGroup(ageGroup: AgeGroup) {
    viewModelScope.launch { prefsRepo.setAgeGroup(ageGroup) }
  }

  fun approveAgeUpgrade(approved: Boolean) {
    viewModelScope.launch {
      val next = prefsState.value.pendingAgeUpgradeSuggestion
      if (approved && next != null) {
        val group = AgeGroup.entries.firstOrNull { it.years == next }
        if (group != null) prefsRepo.setAgeGroup(group)
      } else {
        prefsRepo.suggestAgeUpgrade(null)
      }
    }
  }

  fun setVoiceEnabled(enabled: Boolean) {
    viewModelScope.launch {
      prefsRepo.setVoiceEnabled(enabled)
      if (!enabled) audioCoach.stopSpeaking()
    }
  }

  fun setSfxEnabled(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setSfxEnabled(enabled) }
  }

  fun setMusicEnabled(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setMusicEnabled(enabled) }
  }

  fun setSlowSpeech(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setSlowSpeech(enabled) }
  }

  fun setAiTeacherEnabled(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setAiTeacherEnabled(enabled) }
  }

  fun setOfflineOnlyMode(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setOfflineOnlyMode(enabled) }
  }

  fun setDailyLimitMinutes(minutes: Int) {
    viewModelScope.launch { prefsRepo.setDailyLimitMinutes(minutes) }
  }

  fun grantExtraMinutes(minutes: Int) {
    viewModelScope.launch { prefsRepo.grantExtraMinutes(minutes) }
  }

  fun setDailyPlan(plan: DailyPlanConfig) {
    viewModelScope.launch { prefsRepo.setPlanDurations(plan) }
  }

  fun toggleModuleEnabled(moduleId: String, enabled: Boolean) {
    viewModelScope.launch { prefsRepo.toggleModuleEnabled(moduleId, enabled) }
  }

  fun setParentPin(pin: String) {
    viewModelScope.launch { prefsRepo.setParentPin(pin) }
  }

  fun exportAllData() {
    viewModelScope.launch {
      _exportedJson.value = roomRepo.exportSummaryJson()
    }
  }

  fun clearExportedJson() {
    _exportedJson.value = null
  }

  fun resetAllData() {
    viewModelScope.launch {
      roomRepo.clearAllUserData()
      prefsRepo.resetDailyUsage()
    }
  }

  override fun onCleared() {
    super.onCleared()
    audioCoach.release()
  }
}
