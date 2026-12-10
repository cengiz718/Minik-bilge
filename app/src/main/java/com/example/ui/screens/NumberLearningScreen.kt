package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LooksOne
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.SoundEffectType
import com.example.data.DifficultyLevel
import com.example.data.EducationalContent
import com.example.data.NumberItem
import com.example.ui.components.BouncySurfaceCard
import com.example.ui.components.ConfettiCelebrationOverlay
import com.example.ui.components.GameTopBar
import com.example.ui.components.VoiceCaptionBanner
import com.example.ui.theme.DinoEmerald
import com.example.ui.theme.RocketCoral
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SunnyGold
import com.example.viewmodel.MainViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NumberLearningScreen(
  viewModel: MainViewModel,
  onBack: () -> Unit,
) {
  val prefs by viewModel.prefsState.collectAsStateWithLifecycle()
  val stars by viewModel.totalStars.collectAsStateWithLifecycle()
  val caption by viewModel.currentCaption.collectAsStateWithLifecycle()

  val maxNumber = if (prefs.difficulty == DifficultyLevel.EASY_3_4) 5 else 10
  val availableNumbers = remember(maxNumber) {
    EducationalContent.numbers.filter { it.number <= maxNumber }
  }

  var isCountingGame by remember { mutableStateOf(false) }
  var selectedNumber by remember { mutableIntStateOf(1) }
  var visibleCount by remember { mutableIntStateOf(1) }
  var showConfetti by remember { mutableStateOf(false) }

  // Counting challenge state
  var quizTarget by remember { mutableStateOf(availableNumbers.random()) }
  val tappedIndices = remember(quizTarget.number) { mutableStateListOf<Int>() }

  val activeItem = availableNumbers.firstOrNull { it.number == selectedNumber } ?: availableNumbers.first()

  LaunchedEffect(Unit) {
    viewModel.speak("Sayıları öğrenmeye hazır mısın? Bir sayıya dokun ve birlikte sayalım!")
  }

  // Staggered pop-in animation when selecting a number in Learn mode
  LaunchedEffect(selectedNumber, isCountingGame) {
    if (!isCountingGame) {
      visibleCount = 0
      for (i in 1..selectedNumber) {
        delay(120)
        visibleCount = i
      }
    }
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
        title = "Sayı Öğrenme",
        stars = stars,
        onBack = {
          viewModel.playSfx(SoundEffectType.TICK)
          onBack()
        },
        onSpeakPrompt = {
          if (isCountingGame) {
            viewModel.speak("Burada kaç tane ${quizTarget.objectNameTr} var? Dokunarak say ve doğru sayıyı seç!")
          } else {
            viewModel.speak(activeItem.narrationTr)
          }
        },
        accentColor = RocketCoral,
      )

      Column(
        modifier = Modifier
          .widthIn(max = 680.dp)
          .fillMaxWidth()
          .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        VoiceCaptionBanner(
          caption = caption,
          onReplayClick = { viewModel.speak(caption) },
          accentColor = RocketCoral,
        )

        // Learn vs Count Challenge toggle
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            onClick = {
              isCountingGame = false
              viewModel.playSfx(SoundEffectType.TICK)
              viewModel.speak(activeItem.narrationTr)
            },
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .testTag("numbers_learn_tab"),
            shape = RoundedCornerShape(18.dp),
            color = if (!isCountingGame) SkyBlue else MaterialTheme.colorScheme.surface,
            border = BorderStroke(2.dp, SkyBlue),
          ) {
            Row(
              modifier = Modifier.fillMaxSize(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center,
            ) {
              Icon(
                Icons.Rounded.LooksOne,
                contentDescription = null,
                tint = if (!isCountingGame) Color.White else SkyBlue,
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Sayıları Tanı",
                style = MaterialTheme.typography.labelLarge,
                color = if (!isCountingGame) Color.White else SkyBlue,
              )
            }
          }

          Surface(
            onClick = {
              isCountingGame = true
              quizTarget = availableNumbers.random()
              viewModel.playSfx(SoundEffectType.TICK)
              viewModel.speak("Kaç tane ${quizTarget.objectNameTr} var? Tek tek dokunarak say!")
            },
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .testTag("numbers_quiz_tab"),
            shape = RoundedCornerShape(18.dp),
            color = if (isCountingGame) SunnyGold else MaterialTheme.colorScheme.surface,
            border = BorderStroke(2.dp, SunnyGold),
          ) {
            Row(
              modifier = Modifier.fillMaxSize(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center,
            ) {
              Icon(
                Icons.Rounded.Calculate,
                contentDescription = null,
                tint = if (isCountingGame) MaterialTheme.colorScheme.onTertiary else SunnyGold,
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Say ve Bul",
                style = MaterialTheme.typography.labelLarge,
                color = if (isCountingGame) MaterialTheme.colorScheme.onTertiary else SunnyGold,
              )
            }
          }
        }

        if (!isCountingGame) {
          // Number selector pills
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            availableNumbers.forEach { item ->
              val isSelected = item.number == selectedNumber
              Surface(
                onClick = {
                  selectedNumber = item.number
                  viewModel.playSfx(SoundEffectType.POP)
                  viewModel.speak(item.narrationTr)
                },
                modifier = Modifier
                  .size(54.dp)
                  .testTag("number_pill_${item.number}"),
                shape = CircleShape,
                color = if (isSelected) item.accentColor else MaterialTheme.colorScheme.surface,
                border = BorderStroke(2.5.dp, item.accentColor),
                shadowElevation = if (isSelected) 6.dp else 2.dp,
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text(
                    text = "${item.number}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (isSelected) Color.White else item.accentColor,
                  )
                }
              }
            }
          }

          // Big visual number showcase
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(3.dp, activeItem.accentColor),
            shadowElevation = 6.dp,
          ) {
            Column(
              modifier = Modifier.padding(20.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
              ) {
                Box(
                  modifier = Modifier
                    .size(88.dp)
                    .background(activeItem.accentColor.copy(alpha = 0.15f), CircleShape),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = "${activeItem.number}",
                    style = MaterialTheme.typography.displayLarge,
                    color = activeItem.accentColor,
                  )
                }
                Column {
                  Text(
                    text = activeItem.wordTr,
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = "${activeItem.number} tane ${activeItem.objectNameTr}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }

              Spacer(modifier = Modifier.height(18.dp))

              FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                for (i in 1..activeItem.number) {
                  AnimatedVisibility(
                    visible = i <= visibleCount,
                    enter = scaleIn(
                      animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium,
                      ),
                    ),
                  ) {
                    Surface(
                      onClick = {
                        val word = EducationalContent.numbers.getOrNull(i - 1)?.wordTr ?: "$i"
                        viewModel.playCountingStep(i, word)
                      },
                      shape = RoundedCornerShape(18.dp),
                      color = activeItem.accentColor.copy(alpha = 0.12f),
                      border = BorderStroke(1.5.dp, activeItem.accentColor.copy(alpha = 0.4f)),
                      modifier = Modifier.size(62.dp),
                    ) {
                      Box(contentAlignment = Alignment.Center) {
                        Text(text = activeItem.objectEmoji, fontSize = 32.sp)
                      }
                    }
                  }
                }
              }

              Spacer(modifier = Modifier.height(18.dp))
              Button(
                onClick = {
                  viewModel.playSfx(SoundEffectType.COUNT_CHIME)
                  viewModel.speak(activeItem.narrationTr)
                },
                colors = ButtonDefaults.buttonColors(containerColor = activeItem.accentColor),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                  .height(48.dp)
                  .testTag("number_listen_again_button"),
              ) {
                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Tekrar Say", style = MaterialTheme.typography.labelLarge)
              }
            }
          }
        } else {
          CountingChallengeContent(
            target = quizTarget,
            availableNumbers = availableNumbers,
            tappedIndices = tappedIndices,
            onObjectTap = { idx ->
              if (!tappedIndices.contains(idx)) {
                tappedIndices.add(idx)
                val spoken = EducationalContent.numbers.getOrNull(tappedIndices.size - 1)?.wordTr
                  ?: "${tappedIndices.size}"
                viewModel.playCountingStep(tappedIndices.size, spoken)
              }
            },
            onAnswerSelected = { chosen ->
              if (chosen.number == quizTarget.number) {
                showConfetti = true
                viewModel.recordProgress("number_count_${quizTarget.number}", "MATH", "Sayı Sayma ${quizTarget.number}", 2)
                val next = availableNumbers.filter { it.number != quizTarget.number }.randomOrNull()
                  ?: availableNumbers.first()
                viewModel.speakPraise("Tam ${quizTarget.number} tane ${quizTarget.objectNameTr} saydın!", playCelebrateFanfare = true)
                quizTarget = next
              } else {
                viewModel.speakGentleRetry("Bu ${chosen.wordTr}! Nesnelere tek tek dokunup tekrar sayalım.")
              }
            },
          )
        }

        Spacer(modifier = Modifier.height(24.dp))
      }
    }

    ConfettiCelebrationOverlay(visible = showConfetti)
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CountingChallengeContent(
  target: NumberItem,
  availableNumbers: List<NumberItem>,
  tappedIndices: List<Int>,
  onObjectTap: (Int) -> Unit,
  onAnswerSelected: (NumberItem) -> Unit,
) {
  val choices = remember(target.number, availableNumbers) {
    val distractors = availableNumbers.filter { it.number != target.number }.shuffled().take(2)
    (distractors + target).sortedBy { it.number }
  }

  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(26.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(3.dp, target.accentColor),
      shadowElevation = 6.dp,
    ) {
      Column(
        modifier = Modifier.padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(
          text = "Kaç tane ${target.objectNameTr} var?",
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = TextAlign.Center,
        )
        Text(
          text = "Saymak için resimlere dokun (${tappedIndices.size} sayıldı)",
          style = MaterialTheme.typography.bodyMedium,
          color = target.accentColor,
          fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(14.dp))

        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          repeat(target.number) { index ->
            val counted = tappedIndices.contains(index)
            val bounce by animateFloatAsState(
              targetValue = if (counted) 1.08f else 1f,
              animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
              label = "count_obj",
            )
            Box(
              modifier = Modifier
                .size(66.dp)
                .graphicsLayer {
                  scaleX = bounce
                  scaleY = bounce
                }
                .clip(RoundedCornerShape(18.dp))
                .background(
                  if (counted) DinoEmerald.copy(alpha = 0.2f) else target.accentColor.copy(alpha = 0.12f)
                )
                .clickable { onObjectTap(index) }
                .testTag("count_object_$index"),
              contentAlignment = Alignment.Center,
            ) {
              Text(text = target.objectEmoji, fontSize = 34.sp)
              if (counted) {
                Icon(
                  imageVector = Icons.Rounded.CheckCircle,
                  contentDescription = "Sayıldı",
                  tint = DinoEmerald,
                  modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(3.dp)
                    .size(18.dp),
                )
              }
            }
          }
        }
      }
    }

    Text(
      text = "Doğru Sayıyı Seç:",
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.onBackground,
    )

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      choices.forEach { choice ->
        BouncySurfaceCard(
          onClick = { onAnswerSelected(choice) },
          containerColor = choice.accentColor.copy(alpha = 0.12f),
          borderColor = choice.accentColor,
          modifier = Modifier
            .weight(1f)
            .height(92.dp)
            .testTag("count_choice_${choice.number}"),
        ) {
          Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Text(
              text = "${choice.number}",
              style = MaterialTheme.typography.displayMedium,
              color = choice.accentColor,
            )
            Text(
              text = choice.wordTr,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }
    }
  }
}
