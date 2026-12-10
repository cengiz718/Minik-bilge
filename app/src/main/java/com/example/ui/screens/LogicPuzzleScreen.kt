package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.SoundEffectType
import com.example.data.EducationalContent
import com.example.ui.components.BouncySurfaceCard
import com.example.ui.components.ConfettiCelebrationOverlay
import com.example.ui.components.GameTopBar
import com.example.ui.components.VoiceCaptionBanner
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SunnyGold
import com.example.viewmodel.MainViewModel
import kotlinx.coroutines.delay

@Composable
fun LogicPuzzleScreen(
  viewModel: MainViewModel,
  onBack: () -> Unit,
) {
  val stars by viewModel.totalStars.collectAsStateWithLifecycle()
  val caption by viewModel.currentCaption.collectAsStateWithLifecycle()

  val puzzles = EducationalContent.logicPuzzles
  var puzzleIndex by remember { mutableIntStateOf(0) }
  var showConfetti by remember { mutableStateOf(false) }

  val puzzle = puzzles[puzzleIndex % puzzles.size]

  LaunchedEffect(puzzle.id) {
    viewModel.speak(puzzle.promptSpeechTr)
  }

  LaunchedEffect(showConfetti) {
    if (showConfetti) {
      delay(1600)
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
        title = "Zeka Eşleştirme",
        stars = stars,
        onBack = {
          viewModel.playSfx(SoundEffectType.TICK)
          onBack()
        },
        onSpeakPrompt = { viewModel.speak(puzzle.promptSpeechTr) },
        accentColor = SunnyGold,
      )

      Column(
        modifier = Modifier
          .widthIn(max = 680.dp)
          .fillMaxWidth()
          .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        VoiceCaptionBanner(
          caption = caption,
          onReplayClick = { viewModel.speak(caption) },
          accentColor = SunnyGold,
        )

        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(28.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(3.dp, SkyBlue),
          shadowElevation = 6.dp,
        ) {
          Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = puzzle.titleTr,
              style = MaterialTheme.typography.headlineLarge,
              color = MaterialTheme.colorScheme.onSurface,
              textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (puzzle.isPatternPuzzle) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                puzzle.sequenceEmojis.forEach { item ->
                  val isMissing = item == "?"
                  Box(
                    modifier = Modifier
                      .size(54.dp)
                      .background(
                        if (isMissing) SunnyGold.copy(alpha = 0.24f) else SkyBlue.copy(alpha = 0.1f),
                        RoundedCornerShape(14.dp),
                      ),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = item,
                      fontSize = if (isMissing) 28.sp else 30.sp,
                      fontWeight = FontWeight.Bold,
                      color = if (isMissing) SunnyGold else Color.Unspecified,
                    )
                  }
                }
              }
            } else {
              // Real Vector Silhouette Shadow Match Card
              val isTruck = puzzle.correctOptionId == "opt_fire"
              Box(
                modifier = Modifier
                  .size(144.dp)
                  .background(SkyBlue.copy(alpha = 0.12f), RoundedCornerShape(28.dp)),
                contentAlignment = Alignment.Center,
              ) {
                androidx.compose.foundation.Canvas(modifier = Modifier.size(96.dp)) {
                  val silColor = Color(0xFF1A2942)
                  val w = size.width
                  val h = size.height
                  if (isTruck) {
                    // Fire Truck Silhouette
                    drawRoundRect(
                      color = silColor,
                      topLeft = androidx.compose.ui.geometry.Offset(0.08f * w, 0.34f * h),
                      size = androidx.compose.ui.geometry.Size(0.84f * w, 0.38f * h),
                      cornerRadius = androidx.compose.ui.geometry.CornerRadius(10.dp.toPx()),
                    )
                    drawRoundRect(
                      color = silColor,
                      topLeft = androidx.compose.ui.geometry.Offset(0.58f * w, 0.22f * h),
                      size = androidx.compose.ui.geometry.Size(0.28f * w, 0.20f * h),
                      cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx()),
                    )
                    // Ladder on top
                    drawRect(
                      color = silColor,
                      topLeft = androidx.compose.ui.geometry.Offset(0.14f * w, 0.25f * h),
                      size = androidx.compose.ui.geometry.Size(0.40f * w, 0.06f * h),
                    )
                    // Wheels
                    drawCircle(silColor, radius = 0.12f * w, center = androidx.compose.ui.geometry.Offset(0.26f * w, 0.74f * h))
                    drawCircle(silColor, radius = 0.12f * w, center = androidx.compose.ui.geometry.Offset(0.74f * w, 0.74f * h))
                  } else {
                    // Robot Silhouette
                    // Antenna
                    drawLine(
                      color = silColor,
                      start = androidx.compose.ui.geometry.Offset(0.50f * w, 0.08f * h),
                      end = androidx.compose.ui.geometry.Offset(0.50f * w, 0.20f * h),
                      strokeWidth = 4.dp.toPx(),
                    )
                    drawCircle(silColor, radius = 0.06f * w, center = androidx.compose.ui.geometry.Offset(0.50f * w, 0.08f * h))
                    // Head
                    drawRoundRect(
                      color = silColor,
                      topLeft = androidx.compose.ui.geometry.Offset(0.26f * w, 0.20f * h),
                      size = androidx.compose.ui.geometry.Size(0.48f * w, 0.28f * h),
                      cornerRadius = androidx.compose.ui.geometry.CornerRadius(10.dp.toPx()),
                    )
                    // Body
                    drawRoundRect(
                      color = silColor,
                      topLeft = androidx.compose.ui.geometry.Offset(0.22f * w, 0.50f * h),
                      size = androidx.compose.ui.geometry.Size(0.56f * w, 0.34f * h),
                      cornerRadius = androidx.compose.ui.geometry.CornerRadius(10.dp.toPx()),
                    )
                    // Arms
                    drawRoundRect(
                      color = silColor,
                      topLeft = androidx.compose.ui.geometry.Offset(0.08f * w, 0.54f * h),
                      size = androidx.compose.ui.geometry.Size(0.11f * w, 0.24f * h),
                      cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx()),
                    )
                    drawRoundRect(
                      color = silColor,
                      topLeft = androidx.compose.ui.geometry.Offset(0.81f * w, 0.54f * h),
                      size = androidx.compose.ui.geometry.Size(0.11f * w, 0.24f * h),
                      cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx()),
                    )
                    // Legs
                    drawRect(silColor, topLeft = androidx.compose.ui.geometry.Offset(0.32f * w, 0.84f * h), size = androidx.compose.ui.geometry.Size(0.12f * w, 0.12f * h))
                    drawRect(silColor, topLeft = androidx.compose.ui.geometry.Offset(0.56f * w, 0.84f * h), size = androidx.compose.ui.geometry.Size(0.12f * w, 0.12f * h))
                  }
                }
              }
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "Bu gölge kime ait? Aşağıdan seç!",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          puzzle.options.forEach { option ->
            BouncySurfaceCard(
              onClick = {
                if (option.id == puzzle.correctOptionId) {
                  showConfetti = true
                  viewModel.playSfx(SoundEffectType.SUCCESS)
                  viewModel.recordProgress("logic_${puzzle.id}", "LOGIC", puzzle.titleTr, 2)
                  viewModel.speak("Harika! Doğru cevap ${option.labelTr}!")
                  puzzleIndex = (puzzleIndex + 1) % puzzles.size
                } else {
                  viewModel.playSfx(SoundEffectType.TRY_AGAIN)
                  viewModel.speak("Bu ${option.labelTr}. Tekrar düşünelim!")
                }
              },
              containerColor = MaterialTheme.colorScheme.surface,
              borderColor = option.accentColor,
              modifier = Modifier
                .weight(1f)
                .height(130.dp)
                .testTag("logic_option_${option.id}"),
            ) {
              Column(
                modifier = Modifier
                  .fillMaxSize()
                  .padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
              ) {
                Text(text = option.emoji, fontSize = 48.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = option.labelTr,
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                  textAlign = TextAlign.Center,
                )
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
