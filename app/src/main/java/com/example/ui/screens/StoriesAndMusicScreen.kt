package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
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
import com.example.data.content.CultureAndStoriesContent
import com.example.data.content.EducationalStory
import com.example.ui.components.BilgeMascotSpeechBanner
import com.example.ui.components.BouncySurfaceCard
import com.example.ui.components.ConfettiCelebrationOverlay
import com.example.ui.components.GameTopBar
import com.example.ui.components.StarCounterBadge
import com.example.ui.theme.DinoEmerald
import com.example.ui.theme.RocketCoral
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SpaceIndigo
import com.example.ui.theme.SunnyGold
import com.example.viewmodel.MainViewModel
import kotlinx.coroutines.delay

@Composable
fun StoriesLibraryScreen(
  viewModel: MainViewModel,
  onBack: (() -> Unit)? = null,
) {
  val prefs by viewModel.prefsState.collectAsStateWithLifecycle()
  val stars by viewModel.totalStars.collectAsStateWithLifecycle()
  val caption by viewModel.currentCaption.collectAsStateWithLifecycle()

  val stories = CultureAndStoriesContent.storiesLibrary
  val categories = remember { listOf("Tümü") + stories.map { it.category }.distinct() }

  var selectedCategory by remember { mutableStateOf("Tümü") }
  var activeStory by remember { mutableStateOf<EducationalStory?>(null) }
  var pageIndex by remember { mutableIntStateOf(0) }
  var sleepTimerSecondsLeft by remember { mutableIntStateOf(0) }
  var sleepReached by remember { mutableStateOf(false) }
  var showConfetti by remember { mutableStateOf(false) }

  val filteredStories = remember(selectedCategory, prefs.selectedAgeGroup) {
    stories.filter { story ->
      (selectedCategory == "Tümü" || story.category == selectedCategory) &&
        story.minAge <= prefs.selectedAgeGroup.years + 1
    }
  }

  LaunchedEffect(Unit) {
    viewModel.setActiveDomain("STORY")
    viewModel.speak("Sesli hikâye kütüphanesine hoş geldin! Dinlemek istediğin masalı seç.")
  }

  LaunchedEffect(sleepTimerSecondsLeft) {
    if (sleepTimerSecondsLeft > 0) {
      delay(1000L)
      sleepTimerSecondsLeft -= 1
      if (sleepTimerSecondsLeft == 0) {
        sleepReached = true
        viewModel.audioCoach.stopSpeaking()
        viewModel.speak("Uyku zamanı geldi! İyi geceler ve tatlı rüyalar Minik Bilge.")
      }
    }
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
      if (onBack != null || activeStory != null) {
        GameTopBar(
          title = activeStory?.titleTr ?: "Sesli Hikâyeler",
          stars = stars,
          onBack = {
            viewModel.playSfx(SoundEffectType.TICK)
            if (activeStory != null) {
              viewModel.audioCoach.stopSpeaking()
              activeStory = null
              pageIndex = 0
            } else {
              onBack?.invoke()
            }
          },
          onSpeakPrompt = {
            val s = activeStory
            if (s != null && pageIndex < s.pages.size) {
              viewModel.speak(s.pages[pageIndex].textTr)
            } else {
              viewModel.speak("Bir hikâye seç ve birlikte okuyalım!")
            }
          },
          accentColor = SpaceIndigo,
        )
      } else {
        Row(
          modifier = Modifier
            .widthIn(max = 860.dp)
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Hikâyeler ve Sesli Kitaplık",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.weight(1f),
          )
          StarCounterBadge(stars = stars)
        }
      }

      Column(
        modifier = Modifier
          .widthIn(max = 860.dp)
          .fillMaxWidth()
          .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        BilgeMascotSpeechBanner(
          caption = caption,
          onReplayClick = { viewModel.speak(caption) },
          accentColor = SpaceIndigo,
        )

        // Sleep timer bar
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(20.dp),
          color = SpaceIndigo.copy(alpha = 0.08f),
          border = BorderStroke(1.5.dp, SpaceIndigo.copy(alpha = 0.3f)),
        ) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Rounded.Bedtime, contentDescription = null, tint = SpaceIndigo)
              Text(
                text = if (sleepTimerSecondsLeft > 0) {
                  "Uyku Zamanlayıcı: ${sleepTimerSecondsLeft / 60} dk ${sleepTimerSecondsLeft % 60} sn"
                } else {
                  "Uyku Zamanlayıcı"
                },
                style = MaterialTheme.typography.titleMedium,
                color = SpaceIndigo,
              )
            }
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              listOf(0 to "Kapalı", 5 to "5 dk", 10 to "10 dk", 15 to "15 dk").forEach { (mins, label) ->
                FilterChip(
                  selected = (mins == 0 && sleepTimerSecondsLeft == 0) ||
                    (mins > 0 && sleepTimerSecondsLeft in ((mins - 1) * 60 + 1)..(mins * 60)),
                  onClick = {
                    sleepReached = false
                    sleepTimerSecondsLeft = mins * 60
                    viewModel.playSfx(SoundEffectType.TICK)
                  },
                  label = { Text(label) },
                  modifier = Modifier.testTag("sleep_timer_$mins"),
                )
              }
            }
            if (sleepReached) {
              Text(
                text = "Uyku zamanı geldi. Ekranı kapatıp tatlı rüyalara dalabilirsin 🌙",
                style = MaterialTheme.typography.bodyMedium,
                color = SpaceIndigo,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }

        val currentStory = activeStory
        if (currentStory == null) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            categories.forEach { cat ->
              FilterChip(
                selected = selectedCategory == cat,
                onClick = {
                  viewModel.playSfx(SoundEffectType.TICK)
                  selectedCategory = cat
                },
                label = { Text(cat) },
                modifier = Modifier.testTag("story_cat_${cat.lowercase().replace(" ", "_")}"),
              )
            }
          }

          BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val cols = if (maxWidth >= 600.dp) 2 else 1
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
              filteredStories.chunked(cols).forEach { row ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  row.forEach { story ->
                    BouncySurfaceCard(
                      onClick = {
                        viewModel.playSfx(SoundEffectType.POP)
                        activeStory = story
                        pageIndex = 0
                        viewModel.speak("${story.titleTr}. ${story.pages.first().textTr}")
                      },
                      borderColor = SpaceIndigo,
                      modifier = Modifier
                        .weight(1f)
                        .testTag("story_card_${story.id}"),
                    ) {
                      Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                      ) {
                        Box(
                          modifier = Modifier
                            .size(64.dp)
                            .background(SpaceIndigo.copy(alpha = 0.14f), CircleShape),
                          contentAlignment = Alignment.Center,
                        ) {
                          Text(text = story.coverEmoji, fontSize = 34.sp)
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                          Surface(
                            shape = RoundedCornerShape(50),
                            color = SunnyGold.copy(alpha = 0.25f),
                          ) {
                            Text(
                              text = "${story.category} • ${story.minAge}+ yaş",
                              style = MaterialTheme.typography.labelMedium,
                              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                          }
                          Text(text = story.titleTr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                          Text(
                            text = "${story.pages.size} sayfa + Anlama Testi",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                          )
                        }
                      }
                    }
                  }
                  if (cols == 2 && row.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
              }
            }
          }
        } else {
          // Story Reader View
          val isQuizStep = pageIndex >= currentStory.pages.size
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(2.5.dp, SpaceIndigo),
            shadowElevation = 5.dp,
          ) {
            Column(
              modifier = Modifier.padding(20.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              if (!isQuizStep) {
                val page = currentStory.pages[pageIndex]
                Text(
                  text = "Sayfa ${pageIndex + 1} / ${currentStory.pages.size}",
                  style = MaterialTheme.typography.labelLarge,
                  color = SpaceIndigo,
                )
                Text(text = page.illustrationEmoji, fontSize = 84.sp)
                Text(
                  text = page.textTr,
                  style = MaterialTheme.typography.headlineSmall,
                  textAlign = TextAlign.Center,
                  color = MaterialTheme.colorScheme.onSurface,
                )

                if (page.vocabularyWord != null && page.vocabularyMeaning != null) {
                  Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SunnyGold.copy(alpha = 0.18f),
                    border = BorderStroke(1.5.dp, SunnyGold),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                      Text(
                        text = "Yeni Kelime: ${page.vocabularyWord}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = SpaceIndigo,
                      )
                      Text(text = page.vocabularyMeaning, style = MaterialTheme.typography.bodyMedium)
                    }
                  }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  OutlinedButton(
                    onClick = { viewModel.speak(page.textTr) },
                    modifier = Modifier.height(48.dp).testTag("story_play_page"),
                  ) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Dinle")
                  }
                  OutlinedButton(
                    onClick = { viewModel.audioCoach.stopSpeaking() },
                    modifier = Modifier.height(48.dp).testTag("story_stop_audio"),
                  ) {
                    Icon(Icons.Rounded.Stop, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Durdur")
                  }
                }

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  OutlinedButton(
                    enabled = pageIndex > 0,
                    onClick = {
                      pageIndex -= 1
                      viewModel.speak(currentStory.pages[pageIndex].textTr)
                    },
                    modifier = Modifier.height(48.dp).testTag("story_prev_page"),
                  ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Önceki")
                  }

                  Button(
                    onClick = {
                      pageIndex += 1
                      if (pageIndex < currentStory.pages.size) {
                        viewModel.speak(currentStory.pages[pageIndex].textTr)
                      } else {
                        viewModel.speak("${currentStory.moralMessageTr}. Şimdi sorumuz geliyor: ${currentStory.questionTr}")
                      }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SpaceIndigo),
                    modifier = Modifier.height(48.dp).testTag("story_next_page"),
                  ) {
                    Text(if (pageIndex == currentStory.pages.lastIndex) "Soruya Geç" else "Sonraki")
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                  }
                }
              } else {
                // Moral & Comprehension Quiz
                Text(text = currentStory.coverEmoji, fontSize = 60.sp)
                Surface(
                  shape = RoundedCornerShape(18.dp),
                  color = DinoEmerald.copy(alpha = 0.14f),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Text(
                    text = "Günün Mesajı: ${currentStory.moralMessageTr}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = DinoEmerald,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(12.dp),
                  )
                }
                Text(
                  text = currentStory.questionTr,
                  style = MaterialTheme.typography.titleLarge,
                  textAlign = TextAlign.Center,
                )
                currentStory.options.forEachIndexed { idx, opt ->
                  Button(
                    onClick = {
                      if (idx == currentStory.correctIndex) {
                        viewModel.playSfx(SoundEffectType.CELEBRATE)
                        viewModel.recordProgress("story_${currentStory.id}", "STORY", currentStory.titleTr, 3)
                        showConfetti = true
                        viewModel.speak("Harikasın! Hikâyeyi çok güzel anladın!")
                      } else {
                        viewModel.playSfx(SoundEffectType.TRY_AGAIN)
                        viewModel.speak("Tekrar düşünelim, cevabı mutlaka bulacaksın!")
                      }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SkyBlue),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("story_quiz_opt_$idx"),
                  ) {
                    Text(opt, style = MaterialTheme.typography.titleMedium)
                  }
                }
                Text(
                  text = "Kaynak: ${currentStory.sourceRef}",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(
                  onClick = {
                    activeStory = null
                    pageIndex = 0
                  },
                  modifier = Modifier.height(48.dp).testTag("story_back_to_list"),
                ) {
                  Text("Kütüphaneye Dön")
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

private data class XylophoneNote(
  val name: String,
  val freqHz: Double,
  val color: Color,
)

@Composable
fun MusicScreen(
  viewModel: MainViewModel,
  onBack: () -> Unit,
) {
  val stars by viewModel.totalStars.collectAsStateWithLifecycle()
  val caption by viewModel.currentCaption.collectAsStateWithLifecycle()

  val notes = remember {
    listOf(
      XylophoneNote("Do", 261.63, RocketCoral),
      XylophoneNote("Re", 293.66, SunnyGold),
      XylophoneNote("Mi", 329.63, DinoEmerald),
      XylophoneNote("Fa", 349.23, SkyBlue),
      XylophoneNote("Sol", 392.00, SpaceIndigo),
      XylophoneNote("La", 440.00, RocketCoral.copy(alpha = 0.85f)),
      XylophoneNote("Si", 493.88, SunnyGold.copy(alpha = 0.85f)),
      XylophoneNote("Do+", 523.25, DinoEmerald.copy(alpha = 0.85f)),
    )
  }

  LaunchedEffect(Unit) {
    viewModel.setActiveDomain("MUSIC")
    viewModel.speak("Müzik ve ilahiler köşesine hoş geldin! Renkli tuşlara basarak kendi müziğini çal!")
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState()),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    GameTopBar(
      title = "Müzik ve İlahiler",
      stars = stars,
      onBack = {
        viewModel.playSfx(SoundEffectType.TICK)
        onBack()
      },
      onSpeakPrompt = { viewModel.speak("Notalara dokun ve neşeli ezgiler dinle!") },
      accentColor = SunnyGold,
    )

    Column(
      modifier = Modifier
        .widthIn(max = 840.dp)
        .fillMaxWidth()
        .padding(horizontal = 16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      BilgeMascotSpeechBanner(
        caption = caption,
        onReplayClick = { viewModel.speak(caption) },
        accentColor = SunnyGold,
      )

      Text("Renkli Ksilofon", style = MaterialTheme.typography.titleLarge)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        notes.forEachIndexed { idx, note ->
          BouncySurfaceCard(
            onClick = { viewModel.playNote(note.freqHz) },
            containerColor = note.color,
            borderColor = note.color,
            modifier = Modifier
              .width(74.dp)
              .height((148 - idx * 6).dp)
              .testTag("xylophone_note_${note.name}"),
          ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Rounded.MusicNote, contentDescription = note.name, tint = Color.White)
                Text(
                  text = note.name,
                  style = MaterialTheme.typography.titleMedium,
                  color = Color.White,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        }
      }

      Text("Eğitici Çocuk İlahileri ve Şarkılar", style = MaterialTheme.typography.titleLarge)
      CultureAndStoriesContent.musicAndChants.forEach { chant ->
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(24.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(2.dp, SunnyGold),
          shadowElevation = 3.dp,
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              Text(text = chant.emoji, fontSize = 36.sp)
              Text(text = chant.titleTr, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            chant.lyricsLines.forEach { line ->
              Text(text = line, style = MaterialTheme.typography.bodyLarge)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              Button(
                onClick = {
                  viewModel.playMelody(chant.melodyHz)
                  viewModel.recordProgress("music_${chant.id}", "MUSIC", chant.titleTr, 1)
                },
                colors = ButtonDefaults.buttonColors(containerColor = SunnyGold, contentColor = Color(0xFF1F2A3E)),
                modifier = Modifier.height(48.dp).testTag("play_melody_${chant.id}"),
              ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Melodiyi Çal")
              }
              OutlinedButton(
                onClick = { viewModel.speak(chant.lyricsLines.joinToString(". ")) },
                modifier = Modifier.height(48.dp).testTag("read_lyrics_${chant.id}"),
              ) {
                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Sözleri Dinle")
              }
            }
          }
        }
      }
      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}
