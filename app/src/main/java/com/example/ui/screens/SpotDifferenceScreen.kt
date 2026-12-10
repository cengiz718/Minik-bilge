package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.SoundEffectType
import com.example.data.DifficultyLevel
import com.example.data.EducationalContent
import com.example.ui.components.ConfettiCelebrationOverlay
import com.example.ui.components.GameTopBar
import com.example.ui.components.SpotDifferencePictureCard
import com.example.ui.components.VoiceCaptionBanner
import com.example.ui.theme.DinoEmerald
import com.example.ui.theme.SpaceIndigo
import com.example.ui.theme.SunnyGold
import com.example.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import kotlin.math.hypot

@Composable
fun SpotDifferenceScreen(
  viewModel: MainViewModel,
  onBack: () -> Unit,
) {
  val prefs by viewModel.prefsState.collectAsStateWithLifecycle()
  val stars by viewModel.totalStars.collectAsStateWithLifecycle()
  val caption by viewModel.currentCaption.collectAsStateWithLifecycle()

  val levels = EducationalContent.spotDifferenceLevels
  var levelIndex by remember { mutableIntStateOf(0) }
  val activeLevel = levels[levelIndex]

  val diffLimit = if (prefs.difficulty == DifficultyLevel.EASY_3_4) 3 else 5
  val activeDifferences = remember(activeLevel.id, diffLimit) {
    activeLevel.differences.take(diffLimit)
  }

  val foundIds = remember(activeLevel.id, diffLimit) { mutableStateListOf<String>() }
  var hintSpotId by remember { mutableStateOf<String?>(null) }
  var wrongTapNorm by remember { mutableStateOf<Offset?>(null) }
  var showConfetti by remember { mutableStateOf(false) }

  val isLevelSolved = foundIds.size >= activeDifferences.size

  LaunchedEffect(activeLevel.id) {
    hintSpotId = null
    wrongTapNorm = null
    viewModel.speak("${activeLevel.titleTr}! ${activeLevel.subtitleTr}")
  }

  LaunchedEffect(wrongTapNorm) {
    if (wrongTapNorm != null) {
      delay(650)
      wrongTapNorm = null
    }
  }

  LaunchedEffect(showConfetti) {
    if (showConfetti) {
      delay(1800)
      showConfetti = false
    }
  }

  fun handlePictureTap(nx: Float, ny: Float) {
    if (isLevelSolved) return
    val matched = activeDifferences.firstOrNull { spot ->
      !foundIds.contains(spot.id) && hypot(nx - spot.normX, ny - spot.normY) <= spot.normRadius
    }
    if (matched != null) {
      foundIds.add(matched.id)
      hintSpotId = null
      if (foundIds.size >= activeDifferences.size) {
        showConfetti = true
        viewModel.playSfx(SoundEffectType.CELEBRATE)
        viewModel.recordProgress("spot_${activeLevel.id}", "LOGIC", activeLevel.titleTr, 3)
        viewModel.speak("Muhteşemsin! ${activeLevel.titleTr} bölümündeki bütün farkları buldun!")
      } else {
        viewModel.playSfx(SoundEffectType.STAR)
        viewModel.speak("Harika! ${matched.labelTr} farkını buldun!")
      }
    } else {
      wrongTapNorm = Offset(nx, ny)
      viewModel.playSfx(SoundEffectType.TRY_AGAIN)
      viewModel.speak("Burası aynı görünüyor. Farklı olan yere tekrar dokun!")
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
        title = "Farkları Bul",
        stars = stars,
        onBack = {
          viewModel.playSfx(SoundEffectType.TICK)
          onBack()
        },
        onSpeakPrompt = {
          viewModel.speak("${activeLevel.titleTr}: ${activeDifferences.size - foundIds.size} fark kaldı!")
        },
        accentColor = SpaceIndigo,
      )

      Column(
        modifier = Modifier
          .widthIn(max = 880.dp)
          .fillMaxWidth()
          .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        VoiceCaptionBanner(
          caption = caption,
          onReplayClick = { viewModel.speak(caption) },
          accentColor = SpaceIndigo,
        )

        // Level selector chips
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          levels.forEachIndexed { idx, lvl ->
            FilterChip(
              selected = idx == levelIndex,
              onClick = {
                levelIndex = idx
                viewModel.playSfx(SoundEffectType.TICK)
              },
              label = { Text(lvl.titleTr, style = MaterialTheme.typography.labelLarge) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = lvl.accentColor.copy(alpha = 0.22f),
                selectedLabelColor = lvl.accentColor,
              ),
              modifier = Modifier.testTag("spot_level_$idx"),
            )
          }
        }

        // Progress bar + Hint button
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "${foundIds.size} / ${activeDifferences.size} Fark Bulundu",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
              progress = { foundIds.size.toFloat() / activeDifferences.size.toFloat() },
              color = DinoEmerald,
              trackColor = MaterialTheme.colorScheme.surfaceVariant,
              modifier = Modifier
                .fillMaxWidth()
                .height(10.dp),
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
          Button(
            onClick = {
              val nextUnfound = activeDifferences.firstOrNull { !foundIds.contains(it.id) }
              if (nextUnfound != null) {
                hintSpotId = nextUnfound.id
                viewModel.playSfx(SoundEffectType.POP)
                viewModel.speak(nextUnfound.hintTr)
              }
            },
            enabled = !isLevelSolved,
            colors = ButtonDefaults.buttonColors(containerColor = SunnyGold),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
              .height(48.dp)
              .testTag("spot_hint_button"),
          ) {
            Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = Color(0xFF1A2942))
            Spacer(modifier = Modifier.width(4.dp))
            Text("İpucu", color = Color(0xFF1A2942), style = MaterialTheme.typography.labelLarge)
          }
        }

        // Side-by-side on wide screens, stacked on phones
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
          val isWide = maxWidth >= 620.dp
          if (isWide) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              SpotDifferencePictureCard(
                badgeLabel = "1. Resim",
                sceneType = activeLevel.sceneType,
                isModified = false,
                activeDifferences = activeDifferences,
                foundIds = foundIds.toSet(),
                hintSpotId = hintSpotId,
                wrongTapNorm = wrongTapNorm,
                onTapNormalized = ::handlePictureTap,
                modifier = Modifier
                  .weight(1f)
                  .testTag("spot_picture_original"),
              )
              SpotDifferencePictureCard(
                badgeLabel = "2. Resim",
                sceneType = activeLevel.sceneType,
                isModified = true,
                activeDifferences = activeDifferences,
                foundIds = foundIds.toSet(),
                hintSpotId = hintSpotId,
                wrongTapNorm = wrongTapNorm,
                onTapNormalized = ::handlePictureTap,
                modifier = Modifier
                  .weight(1f)
                  .testTag("spot_picture_modified"),
              )
            }
          } else {
            Column(
              modifier = Modifier.fillMaxWidth(),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              SpotDifferencePictureCard(
                badgeLabel = "Üst Resim (Orijinal)",
                sceneType = activeLevel.sceneType,
                isModified = false,
                activeDifferences = activeDifferences,
                foundIds = foundIds.toSet(),
                hintSpotId = hintSpotId,
                wrongTapNorm = wrongTapNorm,
                onTapNormalized = ::handlePictureTap,
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("spot_picture_original"),
              )
              SpotDifferencePictureCard(
                badgeLabel = "Alt Resim (Farklı)",
                sceneType = activeLevel.sceneType,
                isModified = true,
                activeDifferences = activeDifferences,
                foundIds = foundIds.toSet(),
                hintSpotId = hintSpotId,
                wrongTapNorm = wrongTapNorm,
                onTapNormalized = ::handlePictureTap,
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("spot_picture_modified"),
              )
            }
          }
        }

        if (isLevelSolved) {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = DinoEmerald.copy(alpha = 0.14f),
            border = BorderStroke(2.dp, DinoEmerald),
          ) {
            Row(
              modifier = Modifier.padding(16.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
              ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = DinoEmerald)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "Tebrikler! +3 Yıldız Kazandın!",
                  style = MaterialTheme.typography.titleMedium,
                  color = DinoEmerald,
                )
              }
              Button(
                onClick = {
                  foundIds.clear()
                  levelIndex = (levelIndex + 1) % levels.size
                  viewModel.playSfx(SoundEffectType.POP)
                },
                colors = ButtonDefaults.buttonColors(containerColor = DinoEmerald),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                  .height(48.dp)
                  .testTag("spot_next_level_button"),
              ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Sonraki", style = MaterialTheme.typography.labelLarge)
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
