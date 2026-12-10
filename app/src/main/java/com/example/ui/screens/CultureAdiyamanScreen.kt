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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.example.data.content.CultureAndStoriesContent
import com.example.ui.components.BilgeMascotSpeechBanner
import com.example.ui.components.ConfettiCelebrationOverlay
import com.example.ui.components.GameTopBar
import com.example.ui.theme.DinoEmerald
import com.example.ui.theme.RocketCoral
import com.example.ui.theme.SunnyGold
import com.example.viewmodel.MainViewModel
import kotlinx.coroutines.delay

@Composable
fun CultureAdiyamanScreen(
  viewModel: MainViewModel,
  onBack: () -> Unit,
) {
  val stars by viewModel.totalStars.collectAsStateWithLifecycle()
  val caption by viewModel.currentCaption.collectAsStateWithLifecycle()

  var selectedRegion by remember { mutableStateOf("Tümü") }
  var showConfetti by remember { mutableStateOf(false) }

  val filtered = remember(selectedRegion) {
    if (selectedRegion == "Tümü") CultureAndStoriesContent.cultureItems
    else CultureAndStoriesContent.cultureItems.filter { it.region == selectedRegion }
  }

  LaunchedEffect(Unit) {
    viewModel.setActiveDomain("CULTURE")
    viewModel.speak("Adıyaman ve güzel Türkiye'mizi tanıyalım! Nemrut Dağı'ndan İstanbul'a yolculuğa hazır mısın?")
  }

  LaunchedEffect(showConfetti) {
    if (showConfetti) {
      delay(1500)
      showConfetti = false
    }
  }

  Box(modifier = Modifier.fillMaxSize()) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState()),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      GameTopBar(
        title = "Adıyaman & Türkiye",
        stars = stars,
        onBack = {
          viewModel.playSfx(SoundEffectType.TICK)
          onBack()
        },
        onSpeakPrompt = { viewModel.speak("Adıyaman ve Türkiye kültürünü keşfediyoruz!") },
        accentColor = RocketCoral,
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
          accentColor = RocketCoral,
        )

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          listOf("Tümü", "Adıyaman", "Türkiye").forEach { region ->
            FilterChip(
              selected = selectedRegion == region,
              onClick = {
                selectedRegion = region
                viewModel.playSfx(SoundEffectType.TICK)
              },
              label = { Text(region, style = MaterialTheme.typography.labelLarge) },
              modifier = Modifier.testTag("culture_region_$region"),
            )
          }
        }

        filtered.forEach { item ->
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(2.dp, item.accentColor),
            shadowElevation = 4.dp,
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Text(text = item.emoji, fontSize = 40.sp)
                Column(modifier = Modifier.weight(1f)) {
                  Surface(
                    shape = RoundedCornerShape(50),
                    color = item.accentColor.copy(alpha = 0.16f),
                  ) {
                    Text(
                      text = item.region,
                      style = MaterialTheme.typography.labelMedium,
                      color = item.accentColor,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                  }
                  Text(text = item.title, style = MaterialTheme.typography.titleLarge)
                }
              }

              Text(text = item.descriptionTr, style = MaterialTheme.typography.bodyLarge)

              Button(
                onClick = {
                  viewModel.playSfx(SoundEffectType.POP)
                  viewModel.speak("${item.title}. ${item.descriptionTr}")
                },
                colors = ButtonDefaults.buttonColors(containerColor = item.accentColor),
                shape = RoundedCornerShape(14.dp),
              ) {
                Text("Sesli Dinle")
              }

              Text(item.funQuestionTr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
              item.options.forEachIndexed { idx, opt ->
                Button(
                  onClick = {
                    if (idx == item.correctIndex) {
                      showConfetti = true
                      viewModel.playSfx(SoundEffectType.SUCCESS)
                      viewModel.recordProgress("culture_${item.id}", "CULTURE", item.title, 2)
                      viewModel.speak("Harikasın! Doğru cevap $opt!")
                    } else {
                      viewModel.playSfx(SoundEffectType.TRY_AGAIN)
                      viewModel.speak("Tekrar deneyelim kaşif!")
                    }
                  },
                  colors = ButtonDefaults.buttonColors(
                    containerColor = SunnyGold.copy(alpha = 0.22f),
                    contentColor = MaterialTheme.colorScheme.onBackground,
                  ),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Text(opt, style = MaterialTheme.typography.labelLarge)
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
