package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class SoundEffectType {
  POP,
  TICK,
  SUCCESS,
  CELEBRATE,
  STAR,
  TRY_AGAIN,
  COUNT_CHIME,
  APPLAUSE,
}

class AudioCoach(context: Context) {
  private val appContext = context.applicationContext
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  private var tts: TextToSpeech? = null
  private var ttsReady = false
  private var activeSfxJob: Job? = null

  @Volatile var voiceEnabled: Boolean = true
  @Volatile var sfxEnabled: Boolean = true
  @Volatile var musicEnabled: Boolean = true
  @Volatile var slowSpeech: Boolean = false

  private val _currentCaption = MutableStateFlow("Merhaba! Ben Bilge! Bugün birlikte öğrenmeye hazır mısın?")
  val currentCaption: StateFlow<String> = _currentCaption.asStateFlow()

  private val _isSpeaking = MutableStateFlow(false)
  val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

  private var pendingSpeech: Pair<String, Locale>? = null
  private var praiseIndex = 0
  private var retryIndex = 0

  private val warmPraises = listOf(
    "Harikasın!",
    "Süpersin, bravo!",
    "Çok güzel yaptın!",
    "Tebrikler Minik Bilge!",
    "Muhteşem bir cevap!",
  )

  private val gentleRetries = listOf(
    "Çok yaklaştın! Haydi bir daha deneyelim.",
    "Merak etme, birlikte tekrar bakalım!",
    "Neredeyse buluyordun, bir kez daha dene!",
  )

  private val countingScaleHz = listOf(
    261.63, 293.66, 329.63, 349.23, 392.00,
    440.00, 493.88, 523.25, 587.33, 659.25,
  )

  init {
    tts = TextToSpeech(appContext) { status ->
      if (status == TextToSpeech.SUCCESS) {
        val trLocale = Locale("tr", "TR")
        val langResult = tts?.setLanguage(trLocale)
        if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
          tts?.language = Locale.getDefault()
        }
        // Warm, friendly pitch for children
        tts?.setPitch(1.12f)
        tts?.setSpeechRate(if (slowSpeech) 0.78f else 0.94f)
        tts?.setOnUtteranceProgressListener(
          object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
              _isSpeaking.value = true
            }

            override fun onDone(utteranceId: String?) {
              _isSpeaking.value = false
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
              _isSpeaking.value = false
            }
          },
        )
        ttsReady = true
        pendingSpeech?.let { (text, loc) ->
          pendingSpeech = null
          speakInternal(text, loc, true)
        }
      }
    }
  }

  fun speak(text: String, interrupt: Boolean = true) {
    _currentCaption.value = text
    if (!voiceEnabled) return
    val trLocale = Locale("tr", "TR")
    if (!ttsReady) {
      pendingSpeech = text to trLocale
      return
    }
    speakInternal(text, trLocale, interrupt)
  }

  fun speakPraise(extraMessage: String = "", playCelebrateFanfare: Boolean = true) {
    val prefix = warmPraises[praiseIndex % warmPraises.size]
    praiseIndex += 1
    playEffect(if (playCelebrateFanfare) SoundEffectType.CELEBRATE else SoundEffectType.SUCCESS)
    val fullText = if (extraMessage.isBlank()) prefix else "$prefix $extraMessage"
    speak(fullText, interrupt = true)
  }

  fun speakGentleRetry(hint: String = "") {
    val prefix = gentleRetries[retryIndex % gentleRetries.size]
    retryIndex += 1
    playEffect(SoundEffectType.TRY_AGAIN)
    val fullText = if (hint.isBlank()) prefix else "$prefix $hint"
    speak(fullText, interrupt = true)
  }

  fun playCountingStep(stepNumber: Int, spokenLabel: String) {
    if (sfxEnabled) {
      val idx = (stepNumber - 1).coerceIn(0, countingScaleHz.lastIndex)
      val freq = countingScaleHz[idx]
      activeSfxJob?.cancel()
      activeSfxJob = scope.launch {
        playNotes(listOf(Note(freq, 95, 0.42f), Note(freq * 1.25, 110, 0.35f)))
      }
    }
    speak(spokenLabel, interrupt = true)
  }

  fun speakEnglish(englishWord: String, turkishExplanation: String) {
    _currentCaption.value = "$englishWord — $turkishExplanation"
    if (!voiceEnabled) return
    if (!ttsReady) {
      pendingSpeech = turkishExplanation to Locale("tr", "TR")
      return
    }
    speakInternal(englishWord, Locale.US, true)
    speakInternal(turkishExplanation, Locale("tr", "TR"), false)
  }

  fun stopSpeaking() {
    _isSpeaking.value = false
    tts?.stop()
  }

  private fun speakInternal(text: String, locale: Locale, interrupt: Boolean) {
    val engine = tts ?: return
    val res = engine.setLanguage(locale)
    if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
      engine.language = Locale.getDefault()
    }
    engine.setPitch(1.12f)
    engine.setSpeechRate(if (slowSpeech) 0.78f else 0.94f)
    val queueMode = if (interrupt) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
    engine.speak(text, queueMode, null, "utterance_${System.currentTimeMillis()}")
  }

  fun playNoteFrequency(freqHz: Double, durationMs: Int = 260) {
    if (!musicEnabled && !sfxEnabled) return
    activeSfxJob?.cancel()
    activeSfxJob = scope.launch {
      playNotes(listOf(Note(freqHz, durationMs, 0.45f)))
    }
  }

  fun playMelody(notesHz: List<Pair<Double, Int>>) {
    if (!musicEnabled) return
    activeSfxJob?.cancel()
    activeSfxJob = scope.launch {
      playNotes(notesHz.map { (freq, dur) -> Note(freq, dur, 0.40f) })
    }
  }

  fun playEffect(type: SoundEffectType) {
    if (!sfxEnabled) return
    activeSfxJob?.cancel()
    activeSfxJob = scope.launch {
      when (type) {
        SoundEffectType.POP -> playNotes(listOf(Note(523.25, 65, 0.40f), Note(659.25, 75, 0.34f)))
        SoundEffectType.TICK -> playNotes(listOf(Note(440.0, 40, 0.26f)))
        SoundEffectType.STAR -> playNotes(listOf(Note(659.25, 85, 0.42f), Note(880.0, 150, 0.46f)))
        SoundEffectType.COUNT_CHIME -> playNotes(listOf(Note(587.33, 80, 0.40f), Note(783.99, 110, 0.42f)))
        SoundEffectType.SUCCESS -> playNotes(
          listOf(
            Note(523.25, 85, 0.42f),
            Note(659.25, 85, 0.45f),
            Note(783.99, 95, 0.48f),
            Note(1046.50, 220, 0.52f),
          ),
        )
        SoundEffectType.CELEBRATE -> playNotes(
          listOf(
            Note(523.25, 85, 0.45f),
            Note(659.25, 85, 0.45f),
            Note(783.99, 85, 0.48f),
            Note(1046.50, 140, 0.54f),
            Note(783.99, 80, 0.44f),
            Note(1046.50, 280, 0.56f),
          ),
        )
        SoundEffectType.APPLAUSE -> playNotes(
          listOf(
            Note(523.25, 75, 0.44f),
            Note(587.33, 75, 0.44f),
            Note(659.25, 75, 0.46f),
            Note(783.99, 90, 0.50f),
            Note(1046.50, 120, 0.52f),
            Note(1318.51, 240, 0.55f),
          ),
        )
        SoundEffectType.TRY_AGAIN -> playNotes(
          listOf(
            Note(349.23, 110, 0.26f),
            Note(293.66, 170, 0.22f),
          ),
        )
      }
    }
  }

  private data class Note(val freqHz: Double, val durationMs: Int, val volume: Float)

  private fun playNotes(notes: List<Note>) {
    val sampleRate = 22050
    val totalSamples = notes.sumOf { (sampleRate * it.durationMs) / 1000 }
    if (totalSamples <= 0) return

    val buffer = ShortArray(totalSamples)
    var offset = 0
    for (note in notes) {
      val count = (sampleRate * note.durationMs) / 1000
      for (i in 0 until count) {
        val t = i.toDouble() / sampleRate
        val progress = i.toDouble() / count
        val attack = if (progress < 0.08) progress / 0.08 else 1.0
        val decay = exp(-3.5 * progress)
        val fundamental = sin(2.0 * PI * note.freqHz * t)
        val overtone = 0.25 * sin(2.0 * PI * (note.freqHz * 2.0) * t)
        val warmth = 0.12 * sin(2.0 * PI * (note.freqHz * 0.5) * t)
        val sample = (fundamental + overtone + warmth) * attack * decay * note.volume
        buffer[offset + i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
      }
      offset += count
    }

    var track: AudioTrack? = null
    try {
      val minBuf = AudioTrack.getMinBufferSize(
        sampleRate,
        AudioFormat.CHANNEL_OUT_MONO,
        AudioFormat.ENCODING_PCM_16BIT,
      )
      val bufBytes = maxOf(minBuf, buffer.size * 2)
      track = AudioTrack.Builder()
        .setAudioAttributes(
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build(),
        )
        .setAudioFormat(
          AudioFormat.Builder()
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setSampleRate(sampleRate)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build(),
        )
        .setTransferMode(AudioTrack.MODE_STATIC)
        .setBufferSizeInBytes(bufBytes)
        .build()

      track.write(buffer, 0, buffer.size)
      track.play()
      val totalMs = notes.sumOf { it.durationMs }.toLong()
      Thread.sleep(totalMs + 40L)
    } catch (_: Throwable) {
      // Ignore audio hardware issues on headless/restricted environments
    } finally {
      try {
        track?.stop()
        track?.release()
      } catch (_: Throwable) {
      }
    }
  }

  fun release() {
    activeSfxJob?.cancel()
    scope.cancel()
    tts?.stop()
    tts?.shutdown()
    tts = null
  }
}
