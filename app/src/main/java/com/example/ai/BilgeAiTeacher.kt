package com.example.ai

import android.util.Log
import com.example.data.AgeGroup
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.HarmBlockThreshold
import com.google.firebase.ai.type.HarmCategory
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.SafetySetting
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "BilgeAiTeacher"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
  "unavailable",
  "overloaded",
  "high demand",
  "resource exhausted",
  "resource_exhausted",
  "quota",
  "rate limit",
  "too many requests",
  "deadline exceeded",
)

enum class BilgeTopic(val titleTr: String, val emoji: String, val offlineSampleTr: String) {
  LETTERS(
    "Harfler ve Türkçe",
    "🔤",
    "Harika bir soru! Mesela A harfi ile Aslan ve Armut başlar. A harfini söylerken ağzımızı kocaman açarız!",
  ),
  NUMBERS(
    "Sayılar ve Matematik",
    "🔢",
    "Sayılar çok eğlencelidir! İki elmanın yanına bir elma daha koyarsak toplam 3 elma olur. Bir, iki, üç!",
  ),
  NATURE(
    "Doğa, Bilim ve Adıyaman",
    "🌍",
    "Doğamız harikalarla dolu! Güneş dünyamızı ısıtır, yağmur çiçekleri büyütür. Adıyaman'daki Nemrut Dağı'nda güneşin doğuşu da çok güzeldir!",
  ),
  ISLAM(
    "Güzel Ahlak ve İslam",
    "🌙",
    "Yemeğe başlarken Bismillah, bitirince Elhamdülillah deriz. Paylaşmak, doğru söylemek ve anne babamıza sevgi göstermek çok güzel davranışlardır!",
  ),
  STORY(
    "Kısa Eğitici Hikâye",
    "📖",
    "Bir varmış bir yokmuş, ormanda paylaşmayı çok seven minik bir sincap varmış. Fındıklarını arkadaşlarıyla paylaşınca kalbi mutlulukla dolmuş!",
  ),
}

sealed interface AiTeacherState {
  data object Idle : AiTeacherState
  data object Loading : AiTeacherState
  data class Streaming(val text: String) : AiTeacherState
  data class Success(val text: String, val isOfflineFallback: Boolean = false) : AiTeacherState
  data class Error(val message: String) : AiTeacherState
}

class BilgeAiTeacher {
  private val safetySettings = listOf(
    SafetySetting(HarmCategory.HARASSMENT, HarmBlockThreshold.LOW_AND_ABOVE),
    SafetySetting(HarmCategory.HATE_SPEECH, HarmBlockThreshold.LOW_AND_ABOVE),
    SafetySetting(HarmCategory.SEXUALLY_EXPLICIT, HarmBlockThreshold.LOW_AND_ABOVE),
    SafetySetting(HarmCategory.DANGEROUS_CONTENT, HarmBlockThreshold.LOW_AND_ABOVE),
  )

  private val systemInstruction = content {
    text(
      """
      Sen 'Bilge' adlı, 3-6 yaş arası okul öncesi çocuklara yönelik sevecen, sabırlı ve neşeli bir Türk öğretmen maskotusun.
      Kurallar:
      1. Yalnızca Türkçe konuş ve kısa, sade, neşeli cümleler kur (en fazla 3-4 cümle).
      2. Konular sadece okul öncesi eğitim ile sınırlıdır: Harfler, sayılar, basit matematik, doğa, hayvanlar, Adıyaman/Türkiye kültürü, güzel ahlak, temel İslami sevgi kavramları ve kısa hikâyeler.
      3. Asla çocuktan kişisel bilgi (isim, adres, telefon, okul) isteme.
      4. Asla korkutucu, tehditkâr, utandırıcı veya yaşa uygun olmayan içerik üretme; yanlış cevaplarda bile nazikçe teşvik et.
      5. Dini konularda yalnızca güvenilir, sevgi odaklı temel bilgiler ver; uydurma ayet veya hadis yazma.
      6. Her cevabın sonunda çocuğa küçük, eğlenceli bir soru veya övgü ekle.
      """.trimIndent(),
    )
  }

  private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
    Firebase.ai.generativeModel(
      modelName = modelName,
      generationConfig = generationConfig {
        maxOutputTokens = 1024
        thinkingConfig = thinkingConfig {
          thinkingLevel = level
        }
      },
      safetySettings = safetySettings,
      systemInstruction = systemInstruction,
    )

  private val primaryModel by lazy {
    createModel("gemini-4-hydrogen", ThinkingLevel.LOW)
  }

  private val fallbackModel by lazy {
    createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
  }

  private fun isTransientAiFailure(e: Exception): Boolean {
    if (e is RequestTimeoutException || e is QuotaExceededException) {
      return true
    }
    if (e is ServerException) {
      val message = e.message.orEmpty().lowercase()
      if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
        return false
      }
      return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
        TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
    }
    return false
  }

  private suspend fun <T> runWithFallback(
    block: suspend (GenerativeModel) -> T,
  ): T {
    try {
      return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
    } catch (e: TimeoutCancellationException) {
      currentCoroutineContext().ensureActive()
      Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (!isTransientAiFailure(e)) {
        throw e
      }
      Log.w(TAG, "Primary model hit transient error; falling back", e)
    }
    return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
  }

  suspend fun askBilgeStream(
    topic: BilgeTopic,
    ageGroup: AgeGroup,
    promptPrompt: String,
    onStreamingChunk: (String) -> Unit,
  ): String {
    val cleanQuery = promptPrompt.trim().take(160)
    val fullPrompt = "Öğrenci yaşı: ${ageGroup.labelTr}. Seçilen konu: ${topic.titleTr}. Çocuk şunu soruyor/istiyor: $cleanQuery"

    return runWithFallback { model ->
      val buffer = StringBuilder()
      model.generateContentStream(fullPrompt).collect { chunk ->
        val delta = chunk.text
        if (!delta.isNullOrEmpty()) {
          buffer.append(delta)
          onStreamingChunk(buffer.toString())
        }
      }
      buffer.toString()
    }
  }
}
