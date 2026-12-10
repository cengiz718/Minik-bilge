package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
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

private enum class TurkishTab(val labelTr: String) {
  ALPHABET("Alfabe (29 Harf)"),
  SYLLABLES("Heceler & Cümle"),
  ANTONYMS("Zıt & Eş Anlam"),
  QUIZ("Mini Test"),
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TurkishLearningScreen(
  viewModel: MainViewModel,
  onBack: () -> Unit,
) {
  val stars by viewModel.totalStars.collectAsStateWithLifecycle()
  val caption by viewModel.currentCaption.collectAsStateWithLifecycle()

  var activeTab by remember { mutableStateOf(TurkishTab.ALPHABET) }
  var selectedLetterIdx by remember { mutableIntStateOf(0) }
  var showConfetti by remember { mutableStateOf(false) }
  val drawnStrokes = remember(selectedLetterIdx) { mutableStateListOf<List<Offset>>() }
  var currentStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }

  val letters = TurkishAndMathContent.turkishAlphabet
  val activeLetter = letters[selectedLetterIdx]

  LaunchedEffect(Unit) {
    viewModel.setActiveDomain("TURKISH")
    viewModel.speak("Türkçe öğrenmeye hoş geldin! Bir harfe dokun, sesini dinle ve parmağınla çiz!")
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
        title = "Türkçe Öğreniyorum",
        stars = stars,
        onBack = {
          viewModel.playSfx(SoundEffectType.TICK)
          onBack()
        },
        onSpeakPrompt = {
          viewModel.speak("${activeLetter.upper} harfi! ${activeLetter.phoneticCueTr} Örnek: ${activeLetter.exampleWord}.")
        },
        accentColor = SkyBlue,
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
          accentColor = SkyBlue,
        )

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          TurkishTab.entries.forEach { tab ->
            FilterChip(
              selected = activeTab == tab,
              onClick = {
                activeTab = tab
                viewModel.playSfx(SoundEffectType.TICK)
                viewModel.speak(tab.labelTr)
              },
              label = { Text(tab.labelTr, style = MaterialTheme.typography.labelLarge) },
              modifier = Modifier.testTag("turkish_tab_${tab.name.lowercase()}"),
            )
          }
        }

        when (activeTab) {
          TurkishTab.ALPHABET -> {
            FlowRow(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              letters.forEachIndexed { idx, item ->
                val isSelected = idx == selectedLetterIdx
                Surface(
                  onClick = {
                    selectedLetterIdx = idx
                    viewModel.playSfx(SoundEffectType.POP)
                    viewModel.speak("${item.upper} harfi! ${item.exampleWord}. ${item.phoneticCueTr}")
                    viewModel.recordProgress("turkish_${item.upper}", "TURKISH", "${item.upper} Harfi", 1)
                  },
                  modifier = Modifier
                    .size(48.dp)
                    .testTag("letter_btn_${item.upper}"),
                  shape = RoundedCornerShape(14.dp),
                  color = if (isSelected) item.accentColor else MaterialTheme.colorScheme.surface,
                  border = BorderStroke(2.dp, item.accentColor),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Text(
                      text = item.upper,
                      style = MaterialTheme.typography.titleLarge,
                      color = if (isSelected) Color.White else item.accentColor,
                    )
                  }
                }
              }
            }

            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(26.dp),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(2.5.dp, activeLetter.accentColor),
              shadowElevation = 5.dp,
            ) {
              Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                  Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                      text = "${activeLetter.upper} ${activeLetter.lower}",
                      style = MaterialTheme.typography.displayLarge,
                      color = activeLetter.accentColor,
                    )
                    Text(
                      text = activeLetter.syllableHint,
                      style = MaterialTheme.typography.titleMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = activeLetter.emoji, fontSize = 54.sp)
                    Text(
                      text = activeLetter.exampleWord,
                      style = MaterialTheme.typography.titleLarge,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }

                Text(
                  text = "Harfi Parmağınla Çiz (Yazma Alıştırması):",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(activeLetter.accentColor.copy(alpha = 0.08f)),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = "${activeLetter.upper} ${activeLetter.lower}",
                    fontSize = 110.sp,
                    fontWeight = FontWeight.Bold,
                    color = activeLetter.accentColor.copy(alpha = 0.16f),
                  )
                  Canvas(
                    modifier = Modifier
                      .fillMaxSize()
                      .pointerInput(selectedLetterIdx) {
                        detectDragGestures(
                          onDragStart = { start -> currentStroke = listOf(start) },
                          onDrag = { change, _ ->
                            change.consume()
                            currentStroke = currentStroke + change.position
                          },
                          onDragEnd = {
                            if (currentStroke.size > 1) drawnStrokes.add(currentStroke)
                            currentStroke = emptyList()
                          },
                        )
                      },
                  ) {
                    val all = drawnStrokes + listOf(currentStroke)
                    all.forEach { pts ->
                      if (pts.size > 1) {
                        val path = Path().apply {
                          moveTo(pts.first().x, pts.first().y)
                          for (i in 1 until pts.size) lineTo(pts[i].x, pts[i].y)
                        }
                        drawPath(
                          path = path,
                          color = activeLetter.accentColor,
                          style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                        )
                      }
                    }
                  }
                }

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  OutlinedButton(
                    onClick = { drawnStrokes.clear() },
                    modifier = Modifier.weight(1f).height(48.dp),
                  ) {
                    Icon(Icons.Rounded.Clear, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Temizle")
                  }
                  Button(
                    onClick = {
                      viewModel.playSfx(SoundEffectType.SUCCESS)
                      showConfetti = true
                      viewModel.recordProgress("turkish_write_${activeLetter.upper}", "TURKISH", "${activeLetter.upper} Yazma", 2)
                      viewModel.speak("Harika yazdın! ${activeLetter.upper} harfini çok güzel çizdin!")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = activeLetter.accentColor),
                    modifier = Modifier.weight(1f).height(48.dp),
                  ) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Tamamla")
                  }
                }
              }
            }
          }

          TurkishTab.SYLLABLES -> {
            TurkishAndMathContent.syllablesAndSentences.forEach { card ->
              BouncySurfaceCard(
                onClick = {
                  viewModel.playSfx(SoundEffectType.POP)
                  viewModel.speak("${card.syllables.joinToString(" ")}... ${card.fullWord}! ${card.sampleSentence}")
                  viewModel.recordProgress("syllable_${card.fullWord}", "TURKISH", card.fullWord, 1)
                },
                borderColor = DinoEmerald,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(16.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(text = card.emoji, fontSize = 44.sp)
                  Spacer(modifier = Modifier.width(14.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                      card.syllables.forEach { syl ->
                        Surface(
                          shape = RoundedCornerShape(10.dp),
                          color = DinoEmerald.copy(alpha = 0.16f),
                        ) {
                          Text(
                            text = syl,
                            style = MaterialTheme.typography.titleMedium,
                            color = DinoEmerald,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                          )
                        }
                      }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = card.fullWord, style = MaterialTheme.typography.titleLarge)
                    Text(text = card.sampleSentence, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                }
              }
            }
          }

          TurkishTab.ANTONYMS -> {
            Text("Zıt Anlamlı Kelimeler", style = MaterialTheme.typography.titleLarge)
            TurkishAndMathContent.antonyms.forEach { pair ->
              BouncySurfaceCard(
                onClick = {
                  viewModel.playSfx(SoundEffectType.POP)
                  viewModel.speak("${pair.wordA} ve ${pair.wordB}! ${pair.explanationTr}")
                },
                borderColor = SunnyGold,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(14.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text("${pair.emojiA} ${pair.wordA}", style = MaterialTheme.typography.titleLarge)
                    Text("↔️", fontSize = 24.sp)
                    Text("${pair.emojiB} ${pair.wordB}", style = MaterialTheme.typography.titleLarge)
                  }
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = pair.explanationTr,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                  )
                }
              }
            }
            Text("Eş Anlamlı Kelimelere Giriş", style = MaterialTheme.typography.titleLarge)
            TurkishAndMathContent.synonyms.forEach { syn ->
              BouncySurfaceCard(
                onClick = {
                  viewModel.playSfx(SoundEffectType.POP)
                  viewModel.speak("${syn.wordA} ile ${syn.wordB} aynı anlama gelir. ${syn.exampleTr}")
                },
                borderColor = SpaceIndigo,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                  Text(text = syn.emoji, fontSize = 36.sp)
                  Spacer(modifier = Modifier.width(12.dp))
                  Column {
                    Text("${syn.wordA} = ${syn.wordB}", style = MaterialTheme.typography.titleLarge, color = SpaceIndigo)
                    Text(syn.exampleTr, style = MaterialTheme.typography.bodyMedium)
                  }
                }
              }
            }
          }

          TurkishTab.QUIZ -> {
            var qIdx by remember { mutableIntStateOf(0) }
            val target = letters[qIdx % letters.size]
            val choices = remember(target.upper) {
              (letters.filter { it.upper != target.upper }.shuffled().take(2) + target).shuffled()
            }

            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(24.dp),
              color = SunnyGold.copy(alpha = 0.16f),
              border = BorderStroke(2.dp, SunnyGold),
            ) {
              Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Text("${target.emoji} ${target.exampleWord}", style = MaterialTheme.typography.headlineMedium)
                Spacer(modifier = Modifier.height(6.dp))
                Text("Bu kelime hangi harfle başlar?", style = MaterialTheme.typography.bodyLarge)
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              choices.forEach { opt ->
                BouncySurfaceCard(
                  onClick = {
                    if (opt.upper == target.upper) {
                      showConfetti = true
                      viewModel.playSfx(SoundEffectType.SUCCESS)
                      viewModel.recordProgress("turkish_quiz_${target.upper}", "TURKISH", "Harf Testi", 2)
                      viewModel.speak("Harikasın! ${target.exampleWord} ${target.upper} harfiyle başlar!")
                      qIdx = (qIdx + 3) % letters.size
                    } else {
                      viewModel.playSfx(SoundEffectType.TRY_AGAIN)
                      viewModel.speak("Bu ${opt.upper} harfi. Tekrar deneyelim!")
                    }
                  },
                  borderColor = opt.accentColor,
                  modifier = Modifier.weight(1f).height(110.dp),
                ) {
                  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "${opt.upper} ${opt.lower}", style = MaterialTheme.typography.headlineLarge, color = opt.accentColor)
                  }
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
