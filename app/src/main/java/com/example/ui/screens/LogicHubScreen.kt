package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.SoundEffectType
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

private enum class LogicSubMode(val labelTr: String) {
  HUB("Oyunlar"),
  MEMORY("Hafıza Kartları"),
  CODING("Robot Labirenti"),
}

private data class MemoryCard(
  val uid: Int,
  val emoji: String,
  val labelTr: String,
)

@Composable
fun LogicHubScreen(
  viewModel: MainViewModel,
  onBack: () -> Unit,
  onOpenFlashcards: () -> Unit,
  onOpenSpotDiff: () -> Unit,
  onOpenPatternLogic: () -> Unit,
) {
  val stars by viewModel.totalStars.collectAsStateWithLifecycle()
  val caption by viewModel.currentCaption.collectAsStateWithLifecycle()

  var mode by remember { mutableStateOf(LogicSubMode.HUB) }
  var showConfetti by remember { mutableStateOf(false) }

  LaunchedEffect(Unit) {
    viewModel.setActiveDomain("LOGIC")
    viewModel.speak("Zekâ oyunlarına hoş geldin! Hafıza kartları, fark bulma ve robot labirenti seni bekliyor!")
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
        title = "Zekâ Oyunları",
        stars = stars,
        onBack = {
          viewModel.playSfx(SoundEffectType.TICK)
          onBack()
        },
        onSpeakPrompt = { viewModel.speak("Hangi zekâ oyununu oynamak istersin?") },
        accentColor = SpaceIndigo,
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
          accentColor = SpaceIndigo,
        )

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          LogicSubMode.entries.forEach { tab ->
            FilterChip(
              selected = mode == tab,
              onClick = {
                mode = tab
                viewModel.playSfx(SoundEffectType.TICK)
                viewModel.speak(tab.labelTr)
              },
              label = { Text(tab.labelTr, style = MaterialTheme.typography.labelLarge) },
              modifier = Modifier.testTag("logic_tab_${tab.name.lowercase()}"),
            )
          }
        }

        when (mode) {
          LogicSubMode.HUB -> {
            LogicShortcutCard("🃏", "Hafıza Kartları", "Aynı resimleri eşleştir ve hafızanı güçlendir!", DinoEmerald) {
              mode = LogicSubMode.MEMORY
              viewModel.playSfx(SoundEffectType.POP)
            }
            LogicShortcutCard("🤖", "Basit Kodlama ve Labirent", "Ok tuşlarıyla robotu yıldıza ulaştır!", SpaceIndigo) {
              mode = LogicSubMode.CODING
              viewModel.playSfx(SoundEffectType.POP)
            }
            LogicShortcutCard("🔍", "Resimdeki Farkları Bul", "İki resim arasındaki gizli farkları yakala!", RocketCoral) {
              viewModel.playSfx(SoundEffectType.POP)
              onOpenSpotDiff()
            }
            LogicShortcutCard("🧩", "Örüntü ve Gölge Eşleştirme", "Eksik parçayı ve gölgeyi bul!", SunnyGold) {
              viewModel.playSfx(SoundEffectType.POP)
              onOpenPatternLogic()
            }
            LogicShortcutCard("🦕", "Zeka Bilgi Kartları", "Dinozorlar, araçlar, uzay ve hayvanları keşfet!", SkyBlue) {
              viewModel.playSfx(SoundEffectType.POP)
              onOpenFlashcards()
            }
          }

          LogicSubMode.MEMORY -> {
            MemoryMatchGame(
              onPairMatched = { label ->
                viewModel.playSfx(SoundEffectType.STAR)
                viewModel.speak("Harika! İki tane $label buldun!")
              },
              onAllMatched = {
                showConfetti = true
                viewModel.playSfx(SoundEffectType.CELEBRATE)
                viewModel.recordProgress("logic_memory", "LOGIC", "Hafıza Kartları", 3)
                viewModel.speak("Tebrikler! Bütün hafıza kartlarını eşleştirdin!")
              },
              onMismatch = {
                viewModel.playSfx(SoundEffectType.TRY_AGAIN)
              },
            )
          }

          LogicSubMode.CODING -> {
            RobotMazeCodingGame(
              onStep = { viewModel.playSfx(SoundEffectType.POP) },
              onGoalReached = {
                showConfetti = true
                viewModel.playSfx(SoundEffectType.CELEBRATE)
                viewModel.recordProgress("logic_coding_maze", "LOGIC", "Robot Labirenti", 3)
                viewModel.speak("Süper kodlama! Robotu yıldıza ulaştırdın!")
              },
              onBlocked = {
                viewModel.playSfx(SoundEffectType.TRY_AGAIN)
                viewModel.speak("Orada engel var! Başka yön seçelim.")
              },
            )
          }
        }

        Spacer(modifier = Modifier.height(24.dp))
      }
    }

    ConfettiCelebrationOverlay(visible = showConfetti)
  }
}

@Composable
private fun LogicShortcutCard(
  emoji: String,
  title: String,
  subtitle: String,
  color: Color,
  onClick: () -> Unit,
) {
  BouncySurfaceCard(
    onClick = onClick,
    borderColor = color,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(58.dp)
          .background(color.copy(alpha = 0.14f), RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Text(text = emoji, fontSize = 30.sp)
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(text = title, style = MaterialTheme.typography.titleLarge)
        Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = color)
    }
  }
}

@Composable
private fun MemoryMatchGame(
  onPairMatched: (String) -> Unit,
  onAllMatched: () -> Unit,
  onMismatch: () -> Unit,
) {
  var roundSeed by remember { mutableIntStateOf(0) }
  val deck = remember(roundSeed) {
    val base = listOf(
      "🚀" to "Roket",
      "🦖" to "Dinozor",
      "🚒" to "İtfaiye",
      "🦁" to "Aslan",
    )
    (base + base).shuffled().mapIndexed { idx, (emoji, label) ->
      MemoryCard(uid = idx, emoji = emoji, labelTr = label)
    }
  }

  val matchedUids = remember(roundSeed) { mutableStateListOf<Int>() }
  val flippedUids = remember(roundSeed) { mutableStateListOf<Int>() }

  LaunchedEffect(flippedUids.size) {
    if (flippedUids.size == 2) {
      val a = deck.first { it.uid == flippedUids[0] }
      val b = deck.first { it.uid == flippedUids[1] }
      delay(450)
      if (a.emoji == b.emoji) {
        matchedUids.add(a.uid)
        matchedUids.add(b.uid)
        flippedUids.clear()
        if (matchedUids.size == deck.size) {
          onAllMatched()
        } else {
          onPairMatched(a.labelTr)
        }
      } else {
        onMismatch()
        delay(450)
        flippedUids.clear()
      }
    }
  }

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "Eşleşen: ${matchedUids.size / 2} / ${deck.size / 2}",
        style = MaterialTheme.typography.titleMedium,
      )
      OutlinedButton(onClick = { roundSeed++ }) {
        Icon(Icons.Rounded.Refresh, contentDescription = null)
        Spacer(modifier = Modifier.width(4.dp))
        Text("Yeni Oyun")
      }
    }

    deck.chunked(4).forEach { rowCards ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        rowCards.forEach { card ->
          val isOpen = matchedUids.contains(card.uid) || flippedUids.contains(card.uid)
          val isMatched = matchedUids.contains(card.uid)
          BouncySurfaceCard(
            onClick = {
              if (!isOpen && flippedUids.size < 2) {
                flippedUids.add(card.uid)
              }
            },
            containerColor = when {
              isMatched -> DinoEmerald.copy(alpha = 0.16f)
              isOpen -> SunnyGold.copy(alpha = 0.2f)
              else -> SkyBlue.copy(alpha = 0.16f)
            },
            borderColor = if (isMatched) DinoEmerald else SkyBlue,
            modifier = Modifier
              .weight(1f)
              .height(92.dp),
          ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
              Text(
                text = if (isOpen) card.emoji else "❓",
                fontSize = 34.sp,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun RobotMazeCodingGame(
  onStep: () -> Unit,
  onGoalReached: () -> Unit,
  onBlocked: () -> Unit,
) {
  // 4x4 Simple Coding Maze: Robot starts (0,0), Star at (3,3), obstacles at (1,0), (2,2), (0,3)
  var rx by remember { mutableIntStateOf(0) }
  var ry by remember { mutableIntStateOf(0) }
  val obstacles = remember { setOf(1 to 0, 2 to 2, 0 to 3, 1 to 2) }
  val goal = 3 to 3
  val reached = rx == goal.first && ry == goal.second

  fun tryMove(dx: Int, dy: Int) {
    if (reached) return
    val nx = rx + dx
    val ny = ry + dy
    if (nx !in 0..3 || ny !in 0..3 || (nx to ny) in obstacles) {
      onBlocked()
    } else {
      rx = nx
      ry = ny
      if (rx == goal.first && ry == goal.second) onGoalReached() else onStep()
    }
  }

  Column(
    verticalArrangement = Arrangement.spacedBy(12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = "Robotu ok tuşlarıyla yönlendirip yıldıza ulaştır!",
      style = MaterialTheme.typography.titleMedium,
    )

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      for (y in 0..3) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          for (x in 0..3) {
            val isRobot = x == rx && y == ry
            val isGoal = x == goal.first && y == goal.second
            val isRock = (x to y) in obstacles
            Surface(
              modifier = Modifier.size(64.dp),
              shape = RoundedCornerShape(14.dp),
              color = when {
                isRobot -> SkyBlue.copy(alpha = 0.25f)
                isGoal -> SunnyGold.copy(alpha = 0.25f)
                isRock -> Color(0xFFCFD8DC)
                else -> MaterialTheme.colorScheme.surface
              },
              border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = when {
                    isRobot -> "🤖"
                    isGoal -> "⭐"
                    isRock -> "🪨"
                    else -> ""
                  },
                  fontSize = 28.sp,
                )
              }
            }
          }
        }
      }
    }

    // D-Pad Coding Controls
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Button(
        onClick = { tryMove(0, -1) },
        colors = ButtonDefaults.buttonColors(containerColor = SpaceIndigo),
        modifier = Modifier.size(56.dp),
      ) {
        Icon(Icons.Rounded.ArrowUpward, contentDescription = "Yukarı")
      }
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(
          onClick = { tryMove(-1, 0) },
          colors = ButtonDefaults.buttonColors(containerColor = SpaceIndigo),
          modifier = Modifier.size(56.dp),
        ) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Sola")
        }
        Button(
          onClick = { tryMove(0, 1) },
          colors = ButtonDefaults.buttonColors(containerColor = SpaceIndigo),
          modifier = Modifier.size(56.dp),
        ) {
          Icon(Icons.Rounded.ArrowDownward, contentDescription = "Aşağı")
        }
        Button(
          onClick = { tryMove(1, 0) },
          colors = ButtonDefaults.buttonColors(containerColor = SpaceIndigo),
          modifier = Modifier.size(56.dp),
        ) {
          Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Sağa")
        }
      }
    }

    if (reached) {
      Button(
        onClick = { rx = 0; ry = 0 },
        colors = ButtonDefaults.buttonColors(containerColor = DinoEmerald),
      ) {
        Icon(Icons.Rounded.Refresh, contentDescription = null)
        Spacer(modifier = Modifier.width(6.dp))
        Text("Tekrar Oyna")
      }
    }
  }
}
