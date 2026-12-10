package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.audio.SoundEffectType
import com.example.data.CardCategory
import com.example.data.EducationalContent
import com.example.data.FlashcardItem
import com.example.ui.components.BouncySurfaceCard
import com.example.ui.components.ConfettiCelebrationOverlay
import com.example.ui.components.FloatingEmojiBadge
import com.example.ui.components.GameTopBar
import com.example.ui.components.VoiceCaptionBanner
import com.example.ui.theme.DinoEmerald
import com.example.ui.theme.RocketCoral
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SunnyGold
import com.example.viewmodel.MainViewModel
import kotlinx.coroutines.delay

@Composable
fun FlashcardsScreen(
  viewModel: MainViewModel,
  onBack: () -> Unit,
) {
  val prefs by viewModel.prefsState.collectAsStateWithLifecycle()
  val stars by viewModel.totalStars.collectAsStateWithLifecycle()
  val caption by viewModel.currentCaption.collectAsStateWithLifecycle()

  var selectedCategory by remember { mutableStateOf<CardCategory?>(null) }
  var isQuizMode by remember { mutableStateOf(false) }
  var currentIndex by remember { mutableIntStateOf(0) }
  var isFlipped by remember { mutableStateOf(false) }
  var showConfetti by remember { mutableStateOf(false) }

  val filteredCards = remember(selectedCategory) {
    val list = if (selectedCategory == null) {
      EducationalContent.flashcards
    } else {
      EducationalContent.flashcards.filter { it.category == selectedCategory }
    }
    list.ifEmpty { EducationalContent.flashcards }
  }

  val activeCard = filteredCards[currentIndex % filteredCards.size]

  LaunchedEffect(Unit) {
    viewModel.speak("Zeka kartlarına hoş geldin! Kartlara dokunarak sesli dinleyebilirsin.")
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
        title = "Zeka Kartları",
        stars = stars,
        onBack = {
          viewModel.playSfx(SoundEffectType.TICK)
          onBack()
        },
        onSpeakPrompt = {
          if (isQuizMode) {
            viewModel.speak("Hangisi ${activeCard.titleTr}? Haydi doğru kartı seç!")
          } else {
            viewModel.speak("${activeCard.titleTr}! ${activeCard.soundCueTr}")
          }
        },
        accentColor = DinoEmerald,
      )

      Column(
        modifier = Modifier
          .widthIn(max = 680.dp)
          .fillMaxWidth()
          .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        VoiceCaptionBanner(
          caption = caption,
          onReplayClick = { viewModel.speak(caption) },
          accentColor = DinoEmerald,
        )

        // Mode switcher: Explore vs Quiz
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          ModeToggleButton(
            text = "Kartları Keşfet",
            icon = Icons.Rounded.Style,
            selected = !isQuizMode,
            color = SkyBlue,
            onClick = {
              isQuizMode = false
              isFlipped = false
              viewModel.playSfx(SoundEffectType.TICK)
              viewModel.speak("${activeCard.titleTr}! Kartı çevirmek için dokun.")
            },
            modifier = Modifier
              .weight(1f)
              .testTag("flashcard_explore_tab"),
          )
          ModeToggleButton(
            text = "Zeka Bulmacası",
            icon = Icons.Rounded.Quiz,
            selected = isQuizMode,
            color = RocketCoral,
            onClick = {
              isQuizMode = true
              isFlipped = false
              viewModel.playSfx(SoundEffectType.TICK)
              viewModel.speak("Bulmaca zamanı! Hangisi ${activeCard.titleTr}?")
            },
            modifier = Modifier
              .weight(1f)
              .testTag("flashcard_quiz_tab"),
          )
        }

        // Category pills
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = selectedCategory == null,
            onClick = {
              selectedCategory = null
              currentIndex = 0
              isFlipped = false
              viewModel.playSfx(SoundEffectType.TICK)
            },
            label = { Text("✨ Tümü", style = MaterialTheme.typography.labelLarge) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = SkyBlue.copy(alpha = 0.2f),
              selectedLabelColor = SkyBlue,
            ),
            modifier = Modifier.testTag("category_all_chip"),
          )
          CardCategory.entries.forEach { category ->
            FilterChip(
              selected = selectedCategory == category,
              onClick = {
                selectedCategory = category
                currentIndex = 0
                isFlipped = false
                viewModel.playSfx(SoundEffectType.TICK)
                viewModel.speak("${category.titleTr} kartları!")
              },
              label = { Text("${category.emoji} ${category.titleTr}", style = MaterialTheme.typography.labelLarge) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = category.accentColor.copy(alpha = 0.2f),
                selectedLabelColor = category.accentColor,
              ),
              modifier = Modifier.testTag("category_${category.name.lowercase()}_chip"),
            )
          }
        }

        if (!isQuizMode) {
          ExploreFlashcardContent(
            card = activeCard,
            index = currentIndex % filteredCards.size,
            total = filteredCards.size,
            isFlipped = isFlipped,
            onToggleFlip = {
              isFlipped = !isFlipped
              viewModel.playSfx(SoundEffectType.POP)
              if (isFlipped) {
                viewModel.speak(activeCard.funFactTr)
                viewModel.recordProgress("flashcard_${activeCard.id}", "LOGIC", activeCard.titleTr, 1)
              } else {
                viewModel.speak("${activeCard.titleTr}! ${activeCard.soundCueTr}")
              }
            },
            onPrev = {
              isFlipped = false
              currentIndex = if (currentIndex == 0) filteredCards.lastIndex else currentIndex - 1
              val next = filteredCards[currentIndex]
              viewModel.playSfx(SoundEffectType.TICK)
              viewModel.speak("${next.titleTr}! ${next.soundCueTr}")
            },
            onNext = {
              isFlipped = false
              currentIndex = (currentIndex + 1) % filteredCards.size
              val next = filteredCards[currentIndex]
              viewModel.playSfx(SoundEffectType.TICK)
              viewModel.speak("${next.titleTr}! ${next.soundCueTr}")
            },
            onSpeakFact = {
              viewModel.playSfx(SoundEffectType.POP)
              viewModel.speak("${activeCard.titleTr}. ${activeCard.funFactTr}")
            },
          )
        } else {
          QuizFlashcardContent(
            targetCard = activeCard,
            allCards = EducationalContent.flashcards,
            onCorrect = {
              showConfetti = true
              viewModel.playSfx(SoundEffectType.SUCCESS)
              viewModel.recordProgress("flashcard_quiz_${activeCard.id}", "LOGIC", "Zeka Kartı Testi", 2)
              viewModel.speak("Harikasın! Evet, bu ${activeCard.titleTr}!")
              isFlipped = false
              currentIndex = (currentIndex + 1) % filteredCards.size
              val upcoming = filteredCards[currentIndex]
              viewModel.speak("Şimdi sırada: Hangisi ${upcoming.titleTr}?", interrupt = false)
            },
            onWrong = { chosen ->
              viewModel.playSfx(SoundEffectType.TRY_AGAIN)
              viewModel.speak("Bu ${chosen.titleTr}! Şimdi ${activeCard.titleTr} bulalım!")
            },
          )
        }

        Spacer(modifier = Modifier.height(24.dp))
      }
    }

    ConfettiCelebrationOverlay(visible = showConfetti)
  }
}

@Composable
private fun ModeToggleButton(
  text: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  selected: Boolean,
  color: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    modifier = modifier.height(48.dp),
    shape = RoundedCornerShape(18.dp),
    color = if (selected) color else MaterialTheme.colorScheme.surface,
    border = BorderStroke(2.dp, color),
    shadowElevation = if (selected) 4.dp else 1.dp,
  ) {
    Row(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (selected) Color.White else color,
        modifier = Modifier.size(20.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = if (selected) Color.White else color,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun ExploreFlashcardContent(
  card: FlashcardItem,
  index: Int,
  total: Int,
  isFlipped: Boolean,
  onToggleFlip: () -> Unit,
  onPrev: () -> Unit,
  onNext: () -> Unit,
  onSpeakFact: () -> Unit,
) {
  val rotation by animateFloatAsState(
    targetValue = if (isFlipped) 180f else 0f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessLow,
    ),
    label = "card_flip",
  )

  val categoryBannerRes = when (card.category) {
    CardCategory.DINOSAURS -> R.drawable.img_dino_park_1796936895285
    CardCategory.VEHICLES -> R.drawable.img_construction_trucks_1796936895519
    CardCategory.SPACE -> R.drawable.img_space_rocket_1796936894584
    CardCategory.ANIMALS -> R.drawable.img_hero_explorer_1796936894210
  }

  Column(
    modifier = Modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .height(330.dp)
        .graphicsLayer {
          rotationY = rotation
          cameraDistance = 12f * density
        }
        .clip(RoundedCornerShape(30.dp))
        .clickable(onClick = onToggleFlip)
        .testTag("flashcard_flip_card"),
      shape = RoundedCornerShape(30.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(3.dp, card.accentColor),
      shadowElevation = 8.dp,
    ) {
      if (rotation <= 90f) {
        // Front Face
        Column(
          modifier = Modifier.fillMaxSize(),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(124.dp),
          ) {
            Image(
              painter = painterResource(id = categoryBannerRes),
              contentDescription = card.category.titleTr,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.22f)),
            )
            Surface(
              modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp),
              shape = RoundedCornerShape(50),
              color = card.accentColor,
            ) {
              Text(
                text = "${card.category.emoji} ${card.category.titleTr}",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
            Surface(
              modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp),
              shape = CircleShape,
              color = Color.White.copy(alpha = 0.9f),
            ) {
              Icon(
                imageVector = Icons.Rounded.Flip,
                contentDescription = "Kartı çevir",
                tint = card.accentColor,
                modifier = Modifier
                  .padding(6.dp)
                  .size(20.dp),
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))
          FloatingEmojiBadge(
            emoji = card.emoji,
            accentColor = card.accentColor,
            sizeDp = 102,
          )
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = card.titleTr,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Bilgi için karta dokun!",
            style = MaterialTheme.typography.bodyMedium,
            color = card.accentColor,
            fontWeight = FontWeight.Bold,
          )
        }
      } else {
        // Back Face (un-mirror with rotationY = 180f)
        Column(
          modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { rotationY = 180f }
            .background(card.accentColor.copy(alpha = 0.08f))
            .padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.AutoAwesome,
              contentDescription = null,
              tint = SunnyGold,
              modifier = Modifier.size(26.dp),
            )
            Text(
              text = "Bunu Biliyor Muydun?",
              style = MaterialTheme.typography.titleLarge,
              color = card.accentColor,
            )
          }
          Spacer(modifier = Modifier.height(16.dp))
          Text(text = card.emoji, fontSize = 56.sp)
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = card.funFactTr,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(16.dp))
          Button(
            onClick = onSpeakFact,
            colors = ButtonDefaults.buttonColors(containerColor = card.accentColor),
            shape = RoundedCornerShape(50),
            modifier = Modifier.testTag("flashcard_speak_fact_button"),
          ) {
            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Tekrar Dinle", style = MaterialTheme.typography.labelLarge)
          }
        }
      }
    }

    // Previous / Counter / Next controls
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Button(
        onClick = onPrev,
        colors = ButtonDefaults.buttonColors(containerColor = SkyBlue),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
          .height(52.dp)
          .testTag("flashcard_prev_button"),
      ) {
        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Önceki")
        Spacer(modifier = Modifier.width(6.dp))
        Text("Önceki", style = MaterialTheme.typography.labelLarge)
      }

      Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceVariant,
      ) {
        Text(
          text = "${index + 1} / $total",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
      }

      Button(
        onClick = onNext,
        colors = ButtonDefaults.buttonColors(containerColor = DinoEmerald),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
          .height(52.dp)
          .testTag("flashcard_next_button"),
      ) {
        Text("Sonraki", style = MaterialTheme.typography.labelLarge)
        Spacer(modifier = Modifier.width(6.dp))
        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Sonraki")
      }
    }
  }
}

@Composable
private fun QuizFlashcardContent(
  targetCard: FlashcardItem,
  allCards: List<FlashcardItem>,
  onCorrect: () -> Unit,
  onWrong: (FlashcardItem) -> Unit,
) {
  val options = remember(targetCard.id) {
    val distractors = allCards.filter { it.id != targetCard.id }.shuffled().take(3)
    (distractors + targetCard).shuffled()
  }

  Column(
    modifier = Modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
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
        Text(
          text = "Hangisi?",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(4.dp))
        AnimatedContent(targetState = targetCard.titleTr, label = "quiz_title") { title ->
          Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
          )
        }
      }
    }

    // 2x2 grid of big picture choices
    options.chunked(2).forEach { rowItems ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        rowItems.forEach { option ->
          BouncySurfaceCard(
            onClick = {
              if (option.id == targetCard.id) onCorrect() else onWrong(option)
            },
            containerColor = MaterialTheme.colorScheme.surface,
            borderColor = option.accentColor.copy(alpha = 0.6f),
            modifier = Modifier
              .weight(1f)
              .height(145.dp)
              .testTag("quiz_option_${option.id}"),
          ) {
            Column(
              modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center,
            ) {
              Text(text = option.emoji, fontSize = 54.sp)
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = option.titleTr,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
              )
            }
          }
        }
      }
    }
  }
}
