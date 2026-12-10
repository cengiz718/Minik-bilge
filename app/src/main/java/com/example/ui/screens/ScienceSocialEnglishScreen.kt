package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.SoundEffectType
import com.example.data.content.ScienceSocialEnglishContent
import com.example.ui.components.BilgeMascotSpeechBanner
import com.example.ui.components.BouncySurfaceCard
import com.example.ui.components.ConfettiCelebrationOverlay
import com.example.ui.components.GameTopBar
import com.example.ui.theme.DinoEmerald
import com.example.ui.theme.RocketCoral
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SpaceIndigo
import com.example.ui.theme.SunnyGold
import com.example.viewmodel.MainViewModel
import kotlinx.coroutines.delay

enum class ExploreSection(val titleTr: String) {
  SCIENCE("Bilim ve Keşif"),
  SOCIAL("Duygular ve Sosyal Beceriler"),
  ENGLISH("İngilizce"),
}

@Composable
fun ScienceSocialEnglishScreen(
  viewModel: MainViewModel,
  initialSection: ExploreSection,
  onBack: () -> Unit,
) {
  val stars by viewModel.totalStars.collectAsStateWithLifecycle()
  val caption by viewModel.currentCaption.collectAsStateWithLifecycle()

  var activeSection by remember(initialSection) { mutableStateOf(initialSection) }
  var showConfetti by remember { mutableStateOf(false) }

  LaunchedEffect(activeSection) {
    val domain = when (activeSection) {
      ExploreSection.SCIENCE -> "SCIENCE"
      ExploreSection.SOCIAL -> "ISLAMIC"
      ExploreSection.ENGLISH -> "ENGLISH"
    }
    viewModel.setActiveDomain(domain)
    viewModel.speak("${activeSection.titleTr} bölümüne hoş geldin! Kartlara dokunarak öğrenelim.")
  }

  LaunchedEffect(showConfetti) {
    if (showConfetti) {
      delay(1500)
      showConfetti = false
    }
  }

  val accent = when (activeSection) {
    ExploreSection.SCIENCE -> DinoEmerald
    ExploreSection.SOCIAL -> SunnyGold
    ExploreSection.ENGLISH -> SkyBlue
  }

  Box(modifier = Modifier.fillMaxSize()) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState()),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      GameTopBar(
        title = activeSection.titleTr,
        stars = stars,
        onBack = {
          viewModel.playSfx(SoundEffectType.TICK)
          onBack()
        },
        onSpeakPrompt = { viewModel.speak(activeSection.titleTr) },
        accentColor = accent,
      )

      Column(
        modifier = Modifier
          .widthIn(max = 820.dp)
          .fillMaxWidth()
          .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        BilgeMascotSpeechBanner(
          caption = caption,
          onReplayClick = { viewModel.speak(caption) },
          accentColor = accent,
        )

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          ExploreSection.entries.forEach { sec ->
            FilterChip(
              selected = activeSection == sec,
              onClick = {
                activeSection = sec
                viewModel.playSfx(SoundEffectType.TICK)
              },
              label = { Text(sec.titleTr, style = MaterialTheme.typography.labelLarge) },
            )
          }
        }

        when (activeSection) {
          ExploreSection.SCIENCE -> {
            var selectedTopicIdx by remember { mutableIntStateOf(0) }
            val topics = ScienceSocialEnglishContent.scienceTopics
            val topic = topics[selectedTopicIdx % topics.size]

            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              topics.forEachIndexed { idx, item ->
                FilterChip(
                  selected = idx == selectedTopicIdx,
                  onClick = {
                    selectedTopicIdx = idx
                    viewModel.playSfx(SoundEffectType.POP)
                    viewModel.speak("${item.title}. ${item.summaryTr}")
                  },
                  label = { Text("${item.emoji} ${item.title}") },
                )
              }
            }

            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(24.dp),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(2.5.dp, topic.accentColor),
            ) {
              Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("${topic.emoji} ${topic.title}", style = MaterialTheme.typography.headlineMedium, color = topic.accentColor)
                Text(topic.summaryTr, style = MaterialTheme.typography.bodyLarge)
                Text(topic.quizQuestionTr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                topic.quizOptions.forEachIndexed { idx, opt ->
                  Button(
                    onClick = {
                      if (idx == topic.correctIndex) {
                        showConfetti = true
                        viewModel.playSfx(SoundEffectType.SUCCESS)
                        viewModel.recordProgress("sci_${topic.id}", "SCIENCE", topic.title, 2)
                        viewModel.speak("Harikasın! Doğru cevap $opt!")
                      } else {
                        viewModel.playSfx(SoundEffectType.TRY_AGAIN)
                        viewModel.speak("Tekrar düşünelim şampiyon!")
                      }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = topic.accentColor),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                  ) {
                    Text(opt, style = MaterialTheme.typography.labelLarge)
                  }
                }
              }
            }
          }

          ExploreSection.SOCIAL -> {
            ScienceSocialEnglishContent.socialScenarios.forEach { sc ->
              Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(2.dp, SunnyGold),
              ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(sc.emoji, fontSize = 34.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(sc.emotionOrValue, style = MaterialTheme.typography.titleLarge, color = SpaceIndigo)
                  }
                  Text(sc.storyTr, style = MaterialTheme.typography.bodyLarge)
                  Text(sc.questionTr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                      onClick = {
                        showConfetti = true
                        viewModel.playSfx(SoundEffectType.SUCCESS)
                        viewModel.recordProgress("soc_${sc.id}", "ISLAMIC", sc.emotionOrValue, 2)
                        viewModel.speak(sc.praiseTr)
                      },
                      colors = ButtonDefaults.buttonColors(containerColor = DinoEmerald),
                      modifier = Modifier.weight(1f),
                    ) {
                      Text(sc.goodChoice, style = MaterialTheme.typography.labelMedium)
                    }
                    Button(
                      onClick = {
                        viewModel.playSfx(SoundEffectType.TRY_AGAIN)
                        viewModel.speak("Bu davranış arkadaşımızı üzebilir. Güzel olanı seçelim!")
                      },
                      colors = ButtonDefaults.buttonColors(containerColor = RocketCoral.copy(alpha = 0.85f)),
                      modifier = Modifier.weight(1f),
                    ) {
                      Text(sc.poorChoice, style = MaterialTheme.typography.labelMedium)
                    }
                  }
                }
              }
            }
          }

          ExploreSection.ENGLISH -> {
            Text(
              text = "İngilizce Kelimelere Dokun ve Dinle (Türkçe Açıklamalı)",
              style = MaterialTheme.typography.titleMedium,
            )
            ScienceSocialEnglishContent.englishWords.forEach { word ->
              BouncySurfaceCard(
                onClick = {
                  viewModel.playSfx(SoundEffectType.POP)
                  viewModel.speakEnglish(word.english, "${word.turkish} demektir. ${word.pronunciationTipTr}")
                  viewModel.recordProgress("eng_${word.english}", "ENGLISH", word.english, 1)
                },
                borderColor = SkyBlue,
                modifier = Modifier.fillMaxWidth().testTag("english_card_${word.english}"),
              ) {
                Row(
                  modifier = Modifier.padding(14.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(word.emoji, fontSize = 38.sp)
                  Spacer(modifier = Modifier.width(12.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text("${word.english} = ${word.turkish}", style = MaterialTheme.typography.titleLarge, color = SkyBlue)
                    Text("${word.category} • ${word.pronunciationTipTr}", style = MaterialTheme.typography.bodyMedium)
                  }
                  Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Dinle", tint = SkyBlue)
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(24.dp))
      }
    }

    ConfettiCelebrationOverlay(visible = showConfetti)
  }
}
