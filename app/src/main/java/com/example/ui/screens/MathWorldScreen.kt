package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.SoundEffectType
import com.example.data.content.TurkishAndMathContent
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

private enum class MathTab(val labelTr: String) {
  COUNTING("Sayıları Öğren (1-100)"),
  CONCEPTS("Kavramlar & Saat"),
  PROBLEMS("Toplama & Çıkarma"),
  CALENDAR("Günler & Mevsimler"),
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MathWorldScreen(
  viewModel: MainViewModel,
  onBack: () -> Unit,
  onOpenCountingAdventure: () -> Unit,
) {
  val prefs by viewModel.prefsState.collectAsStateWithLifecycle()
  val stars by viewModel.totalStars.collectAsStateWithLifecycle()
  val caption by viewModel.currentCaption.collectAsStateWithLifecycle()

  var activeTab by remember { mutableStateOf(MathTab.COUNTING) }
  var selectedNumber by remember { mutableIntStateOf(1) }
  var problemIndex by remember { mutableIntStateOf(0) }
  var showConfetti by remember { mutableStateOf(false) }

  val maxNumberForAge = when (prefs.selectedAgeGroup.years) {
    3 -> 10
    4 -> 20
    else -> 100
  }

  LaunchedEffect(Unit) {
    viewModel.setActiveDomain("MATH")
    viewModel.speak("Matematik dünyasına hoş geldin! Sayıları, saatleri ve toplamayı birlikte keşfedelim!")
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
        title = "Matematik Dünyası",
        stars = stars,
        onBack = {
          viewModel.playSfx(SoundEffectType.TICK)
          onBack()
        },
        onSpeakPrompt = { viewModel.speak("Seçili sayı $selectedNumber! Matematik çok eğlencelidir.") },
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

        BouncySurfaceCard(
          onClick = {
            viewModel.playSfx(SoundEffectType.POP)
            onOpenCountingAdventure()
          },
          containerColor = SunnyGold.copy(alpha = 0.16f),
          borderColor = SunnyGold,
          modifier = Modifier.fillMaxWidth().testTag("math_open_counting_game"),
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("🚀 Nesne Sayma Macerası", style = MaterialTheme.typography.titleLarge)
              Text("Roket ve dinozorları dokunarak say!", style = MaterialTheme.typography.bodyMedium)
            }
            Text("Oyna →", style = MaterialTheme.typography.labelLarge, color = RocketCoral)
          }
        }

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          MathTab.entries.forEach { tab ->
            FilterChip(
              selected = activeTab == tab,
              onClick = {
                activeTab = tab
                viewModel.playSfx(SoundEffectType.TICK)
                viewModel.speak(tab.labelTr)
              },
              label = { Text(tab.labelTr, style = MaterialTheme.typography.labelLarge) },
              modifier = Modifier.testTag("math_tab_${tab.name.lowercase()}"),
            )
          }
        }

        when (activeTab) {
          MathTab.COUNTING -> {
            Text(
              text = "${prefs.selectedAgeGroup.labelTr} Seviyesi (1–$maxNumberForAge)",
              style = MaterialTheme.typography.titleMedium,
              color = SkyBlue,
            )
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(24.dp),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(2.5.dp, RocketCoral),
            ) {
              Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Text(
                  text = "$selectedNumber",
                  style = MaterialTheme.typography.displayLarge,
                  color = RocketCoral,
                )
                if (selectedNumber <= 20) {
                  Text(
                    text = "⭐".repeat(selectedNumber),
                    fontSize = 22.sp,
                    textAlign = TextAlign.Center,
                  )
                } else {
                  Text(
                    text = "${selectedNumber / 10} onluk + ${selectedNumber % 10} birlik",
                    style = MaterialTheme.typography.titleMedium,
                    color = DinoEmerald,
                  )
                }
              }
            }

            FlowRow(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              for (n in 1..maxNumberForAge) {
                val isSelected = n == selectedNumber
                Surface(
                  onClick = {
                    selectedNumber = n
                    viewModel.playSfx(SoundEffectType.POP)
                    viewModel.speak("$n!")
                    viewModel.recordProgress("math_num_$n", "MATH", "$n Sayısı", 1)
                  },
                  modifier = Modifier.size(48.dp),
                  shape = RoundedCornerShape(12.dp),
                  color = if (isSelected) RocketCoral else MaterialTheme.colorScheme.surface,
                  border = BorderStroke(1.5.dp, RocketCoral.copy(alpha = 0.5f)),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Text(
                      text = "$n",
                      style = MaterialTheme.typography.titleMedium,
                      color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
              }
            }
          }

          MathTab.CONCEPTS -> {
            TurkishAndMathContent.mathConcepts.forEach { card ->
              BouncySurfaceCard(
                onClick = {
                  viewModel.playSfx(SoundEffectType.POP)
                  viewModel.speak("${card.title}. ${card.explanationTr}")
                  viewModel.recordProgress("math_${card.id}", "MATH", card.title, 1)
                },
                borderColor = SkyBlue,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Text(card.title, style = MaterialTheme.typography.titleLarge, color = SkyBlue)
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                  ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                      Text(card.leftEmoji, fontSize = 30.sp)
                      Text(card.leftLabel, style = MaterialTheme.typography.labelLarge)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                      Text(card.rightEmoji, fontSize = 30.sp)
                      Text(card.rightLabel, style = MaterialTheme.typography.labelLarge)
                    }
                  }
                  Text(card.explanationTr, style = MaterialTheme.typography.bodyMedium)
                }
              }
            }
          }

          MathTab.PROBLEMS -> {
            val problems = TurkishAndMathContent.mathProblems
            val problem = problems[problemIndex % problems.size]

            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(26.dp),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(2.5.dp, DinoEmerald),
            ) {
              Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Text(
                  text = problem.questionTr,
                  style = MaterialTheme.typography.headlineMedium,
                  textAlign = TextAlign.Center,
                )
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Text(problem.visualEmoji.repeat(problem.countA), fontSize = 26.sp)
                  Text(if (problem.isAddition) "+" else "−", style = MaterialTheme.typography.headlineLarge, color = RocketCoral)
                  Text(problem.visualEmoji.repeat(problem.countB), fontSize = 26.sp)
                  Text("= ?", style = MaterialTheme.typography.headlineLarge, color = SkyBlue)
                }
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              problem.options.forEach { opt ->
                BouncySurfaceCard(
                  onClick = {
                    if (opt == problem.answer) {
                      showConfetti = true
                      viewModel.playSfx(SoundEffectType.SUCCESS)
                      viewModel.recordProgress("math_${problem.id}", "MATH", "Matematik İşlemi", 2)
                      viewModel.speak("Harikasın! Doğru cevap $opt!")
                      problemIndex = (problemIndex + 1) % problems.size
                    } else {
                      viewModel.playSfx(SoundEffectType.TRY_AGAIN)
                      viewModel.speak("Neredeyse! Nesneleri yeniden sayalım.")
                    }
                  },
                  borderColor = SunnyGold,
                  modifier = Modifier.weight(1f).height(96.dp),
                ) {
                  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("$opt", style = MaterialTheme.typography.displayMedium, color = SpaceIndigo)
                  }
                }
              }
            }
          }

          MathTab.CALENDAR -> {
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(22.dp),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(2.dp, SpaceIndigo),
            ) {
              Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Haftanın 7 Günü", style = MaterialTheme.typography.titleLarge, color = SpaceIndigo)
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  TurkishAndMathContent.daysOfWeekTr.forEach { day ->
                    Surface(
                      onClick = {
                        viewModel.playSfx(SoundEffectType.POP)
                        viewModel.speak(day)
                      },
                      shape = RoundedCornerShape(14.dp),
                      color = SpaceIndigo.copy(alpha = 0.12f),
                    ) {
                      Text(
                        text = day,
                        style = MaterialTheme.typography.labelLarge,
                        color = SpaceIndigo,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                      )
                    }
                  }
                }
              }
            }

            TurkishAndMathContent.seasonsAndMonthsTr.forEach { seasonLine ->
              BouncySurfaceCard(
                onClick = {
                  viewModel.playSfx(SoundEffectType.POP)
                  viewModel.speak(seasonLine)
                },
                borderColor = DinoEmerald,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = seasonLine,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(16.dp),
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
