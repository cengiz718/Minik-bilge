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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import com.example.data.content.IslamicEducationContent
import com.example.data.content.IslamicStoriesAndMoralsContent
import com.example.data.content.ProphetOrSahabeStory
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

enum class IslamicTab(val titleTr: String) {
  ELIFBA("Elifba & Harekeler"),
  SURAHS("12 Kısa Sure"),
  DUAS("Günlük Dualar"),
  PROPHETS_PILLARS("Peygamberler & Şartlar"),
  WUDU_NAMAZ_MORALS("Abdest, Namaz & Ahlak"),
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IslamicHubScreen(
  viewModel: MainViewModel,
  initialTab: IslamicTab,
  onBack: () -> Unit,
) {
  val stars by viewModel.totalStars.collectAsStateWithLifecycle()
  val allProgress by viewModel.allProgress.collectAsStateWithLifecycle()
  val caption by viewModel.currentCaption.collectAsStateWithLifecycle()

  var activeTab by remember(initialTab) { mutableStateOf(initialTab) }
  var showConfetti by remember { mutableStateOf(false) }

  LaunchedEffect(activeTab) {
    viewModel.setActiveDomain("ISLAMIC")
    viewModel.speak("${activeTab.titleTr} bölümüne hoş geldin!")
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
        title = "İslami Eğitim",
        stars = stars,
        onBack = {
          viewModel.playSfx(SoundEffectType.TICK)
          onBack()
        },
        onSpeakPrompt = { viewModel.speak(activeTab.titleTr) },
        accentColor = DinoEmerald,
      )

      Column(
        modifier = Modifier
          .widthIn(max = 840.dp)
          .fillMaxWidth()
          .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        BilgeMascotSpeechBanner(
          caption = caption,
          onReplayClick = { viewModel.speak(caption) },
          accentColor = DinoEmerald,
        )

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          IslamicTab.entries.forEach { tab ->
            FilterChip(
              selected = activeTab == tab,
              onClick = {
                activeTab = tab
                viewModel.playSfx(SoundEffectType.TICK)
              },
              label = { Text(tab.titleTr, style = MaterialTheme.typography.labelLarge) },
              modifier = Modifier.testTag("islamic_tab_${tab.name.lowercase()}"),
            )
          }
        }

        when (activeTab) {
          IslamicTab.ELIFBA -> ElifbaSection(viewModel) { showConfetti = true }
          IslamicTab.SURAHS -> SurahsSection(viewModel, allProgress) { showConfetti = true }
          IslamicTab.DUAS -> DuasSection(viewModel)
          IslamicTab.PROPHETS_PILLARS -> ProphetsAndPillarsSection(viewModel) { showConfetti = true }
          IslamicTab.WUDU_NAMAZ_MORALS -> WuduNamazMoralsSection(viewModel) { showConfetti = true }
        }

        Spacer(modifier = Modifier.height(24.dp))
      }
    }

    ConfettiCelebrationOverlay(visible = showConfetti)
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ElifbaSection(
  viewModel: MainViewModel,
  onSuccess: () -> Unit,
) {
  val letters = IslamicEducationContent.elifbaLetters
  var selectedIdx by remember { mutableIntStateOf(0) }
  var quizMode by remember { mutableStateOf(false) }
  val active = letters[selectedIdx]

  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    FilterChip(selected = !quizMode, onClick = { quizMode = false }, label = { Text("28 Harf & Harekeler") })
    FilterChip(selected = quizMode, onClick = {
      quizMode = true
      viewModel.speak("Hangisi ${active.nameTr} harfi?")
    }, label = { Text("Harf Bulma Oyunu") })
  }

  if (!quizMode) {
    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(24.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(2.5.dp, DinoEmerald),
    ) {
      Column(
        modifier = Modifier.padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(text = active.arabic, fontSize = 68.sp, color = DinoEmerald)
        Text(text = active.nameTr, style = MaterialTheme.typography.headlineLarge)
        Text(text = active.soundCueTr, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        Text(text = "Başta / Ortada / Sonda: ${active.formsTr}", style = MaterialTheme.typography.titleMedium, color = SpaceIndigo)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
          Surface(shape = RoundedCornerShape(12.dp), color = SkyBlue.copy(alpha = 0.14f)) {
            Text("Üstün: ${active.ustunSample}", modifier = Modifier.padding(8.dp), style = MaterialTheme.typography.labelLarge)
          }
          Surface(shape = RoundedCornerShape(12.dp), color = SunnyGold.copy(alpha = 0.2f)) {
            Text("Esre: ${active.esreSample}", modifier = Modifier.padding(8.dp), style = MaterialTheme.typography.labelLarge)
          }
          Surface(shape = RoundedCornerShape(12.dp), color = RocketCoral.copy(alpha = 0.14f)) {
            Text("Ötre: ${active.otreSample}", modifier = Modifier.padding(8.dp), style = MaterialTheme.typography.labelLarge)
          }
        }
      }
    }

    FlowRow(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      letters.forEachIndexed { idx, item ->
        val selected = idx == selectedIdx
        Surface(
          onClick = {
            selectedIdx = idx
            viewModel.playSfx(SoundEffectType.POP)
            viewModel.speak("${item.nameTr}! ${item.soundCueTr}")
            viewModel.recordProgress("elifba_${item.nameTr}", "ISLAMIC", "Elifba: ${item.nameTr}", 1)
          },
          modifier = Modifier.size(54.dp),
          shape = RoundedCornerShape(14.dp),
          color = if (selected) DinoEmerald else MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.5.dp, DinoEmerald),
        ) {
          Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Text(item.arabic, fontSize = 22.sp, color = if (selected) Color.White else DinoEmerald)
            Text(item.nameTr, fontSize = 10.sp, color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface)
          }
        }
      }
    }

    Text("Harekeler ve Temel Tecvid", style = MaterialTheme.typography.titleLarge)
    IslamicEducationContent.harekeLessons.forEach { (title, desc, sample) ->
      BouncySurfaceCard(
        onClick = {
          viewModel.playSfx(SoundEffectType.POP)
          viewModel.speak("$title. $desc $sample")
        },
        borderColor = SkyBlue,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SkyBlue)
          Text(desc, style = MaterialTheme.typography.bodyMedium)
          Text(sample, style = MaterialTheme.typography.titleMedium, color = DinoEmerald)
        }
      }
    }
  } else {
    val choices = remember(active.nameTr) {
      (letters.filter { it.nameTr != active.nameTr }.shuffled().take(2) + active).shuffled()
    }
    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(22.dp),
      color = SunnyGold.copy(alpha = 0.16f),
      border = BorderStroke(2.dp, SunnyGold),
    ) {
      Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Hangisi '${active.nameTr}' harfidir?", style = MaterialTheme.typography.headlineMedium)
      }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
      choices.forEach { opt ->
        BouncySurfaceCard(
          onClick = {
            if (opt.nameTr == active.nameTr) {
              onSuccess()
              viewModel.playSfx(SoundEffectType.SUCCESS)
              viewModel.recordProgress("elifba_quiz_${active.nameTr}", "ISLAMIC", "Elifba Testi", 2)
              selectedIdx = (selectedIdx + 3) % letters.size
              val next = letters[selectedIdx]
              viewModel.speak("Harikasın! Şimdi sırada: Hangisi ${next.nameTr}?")
            } else {
              viewModel.playSfx(SoundEffectType.TRY_AGAIN)
              viewModel.speak("Bu ${opt.nameTr} harfi. Tekrar deneyelim!")
            }
          },
          borderColor = DinoEmerald,
          modifier = Modifier.weight(1f).height(110.dp),
        ) {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(opt.arabic, fontSize = 52.sp, color = DinoEmerald)
          }
        }
      }
    }
  }
}

@Composable
private fun SurahsSection(
  viewModel: MainViewModel,
  allProgress: List<com.example.data.local.LearningProgressEntity>,
  onSuccess: () -> Unit,
) {
  val surahs = IslamicEducationContent.shortSurahs
  var selectedIdx by remember { mutableIntStateOf(0) }
  val activeSurah = surahs[selectedIdx]
  val progressEntry = allProgress.firstOrNull { it.activityKey == activeSurah.id }
  val repeatCount = progressEntry?.completedCount ?: 0
  val isParentMemorized = progressEntry?.parentVerified ?: false

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    surahs.forEachIndexed { idx, s ->
      val done = allProgress.any { it.activityKey == s.id && it.parentVerified }
      FilterChip(
        selected = idx == selectedIdx,
        onClick = {
          selectedIdx = idx
          viewModel.playSfx(SoundEffectType.TICK)
          viewModel.speak("${s.titleTr}. ${s.childSummaryTr}")
        },
        label = { Text(if (done) "✅ ${s.titleTr}" else s.titleTr) },
      )
    }
  }

  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(2.5.dp, SpaceIndigo),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Text(activeSurah.arabicTitle, fontSize = 26.sp, color = SpaceIndigo, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
      Text(activeSurah.titleTr, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
      Text(activeSurah.childSummaryTr, style = MaterialTheme.typography.bodyLarge)
      Text("Kaynak: ${activeSurah.sourceRef}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Tekrar Sayısı: $repeatCount", style = MaterialTheme.typography.titleMedium, color = DinoEmerald)
        Button(
          onClick = {
            onSuccess()
            viewModel.playSfx(SoundEffectType.STAR)
            val fullReading = activeSurah.verses.joinToString(". ") { it.turkishReading }
            viewModel.speak(fullReading)
            viewModel.recordProgress(activeSurah.id, "ISLAMIC", activeSurah.titleTr, 2)
          },
          colors = ButtonDefaults.buttonColors(containerColor = SpaceIndigo),
        ) {
          Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
          Spacer(modifier = Modifier.width(6.dp))
          Text("Tekrar Et (+1)")
        }
      }

      HorizontalDivider()
      // Parent-evaluated memorization status (never auto-marked without parent confirmation)
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("Ebeveyn Ezber Onayı", style = MaterialTheme.typography.titleMedium)
          Text("Çocuğunuz sureyi ezberlediğinde işaretleyin", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
          checked = isParentMemorized,
          onCheckedChange = { checked ->
            viewModel.setParentVerifiedMemorized(activeSurah.id, activeSurah.titleTr, checked)
          },
        )
      }
    }
  }

  Text("Ayet Ayet Dinle ve Öğren", style = MaterialTheme.typography.titleLarge)
  activeSurah.verses.forEach { v ->
    BouncySurfaceCard(
      onClick = {
        viewModel.playSfx(SoundEffectType.POP)
        viewModel.speak("${v.verseNumber}. ayet: ${v.turkishReading}. Anlamı: ${v.turkishMeaning}")
      },
      borderColor = SkyBlue,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("${v.verseNumber}. ${v.arabic}", fontSize = 22.sp, color = SpaceIndigo, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
        Text(v.turkishReading, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(v.turkishMeaning, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
    }
  }
}

@Composable
private fun DuasSection(viewModel: MainViewModel) {
  IslamicEducationContent.dailyDuas.forEach { dua ->
    BouncySurfaceCard(
      onClick = {
        viewModel.playSfx(SoundEffectType.POP)
        viewModel.speak("${dua.titleTr}. ${dua.turkishReading}. Anlamı: ${dua.meaningTr} ${dua.childExplanationTr}")
        viewModel.recordProgress(dua.id, "ISLAMIC", dua.titleTr, 1)
      },
      borderColor = DinoEmerald,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(dua.emoji, fontSize = 30.sp)
          Spacer(modifier = Modifier.width(10.dp))
          Text(dua.titleTr, style = MaterialTheme.typography.titleLarge, color = DinoEmerald, modifier = Modifier.weight(1f))
          Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Dinle", tint = DinoEmerald)
        }
        Text(dua.arabic, fontSize = 22.sp, color = SpaceIndigo, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
        Text("Okunuşu: ${dua.turkishReading}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text("Anlamı: ${dua.meaningTr}", style = MaterialTheme.typography.bodyMedium)
        Text("${dua.childExplanationTr} (Kaynak: ${dua.sourceRef})", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
    }
  }
}

@Composable
private fun ProphetsAndPillarsSection(
  viewModel: MainViewModel,
  onSuccess: () -> Unit,
) {
  var subFilter by remember { mutableStateOf("Şartlar") }
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    listOf("Şartlar", "Peygamberimiz (S.A.V.)", "14 Peygamber", "Sahabeler").forEach { label ->
      FilterChip(selected = subFilter == label, onClick = { subFilter = label }, label = { Text(label) })
    }
  }

  when (subFilter) {
    "Şartlar" -> {
      Text("İslam'ın 5 Şartı", style = MaterialTheme.typography.titleLarge, color = DinoEmerald)
      IslamicStoriesAndMoralsContent.pillarsOfIslam.forEach { p ->
        BouncySurfaceCard(
          onClick = {
            viewModel.playSfx(SoundEffectType.POP)
            viewModel.speak("${p.number}. ${p.titleTr}. ${p.childExplanationTr}")
            viewModel.recordProgress("pillar_islam_${p.number}", "ISLAMIC", p.titleTr, 1)
          },
          borderColor = DinoEmerald,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(p.emoji, fontSize = 32.sp)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text("${p.number}. ${p.titleTr}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
              Text(p.childExplanationTr, style = MaterialTheme.typography.bodyMedium)
              Text("Kaynak: ${p.sourceRef}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
          }
        }
      }
      Text("İmanın 6 Şartı", style = MaterialTheme.typography.titleLarge, color = SpaceIndigo)
      IslamicStoriesAndMoralsContent.pillarsOfIman.forEach { p ->
        BouncySurfaceCard(
          onClick = {
            viewModel.playSfx(SoundEffectType.POP)
            viewModel.speak("${p.number}. ${p.titleTr}. ${p.childExplanationTr}")
            viewModel.recordProgress("pillar_iman_${p.number}", "ISLAMIC", p.titleTr, 1)
          },
          borderColor = SpaceIndigo,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(p.emoji, fontSize = 32.sp)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text("${p.number}. ${p.titleTr}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
              Text(p.childExplanationTr, style = MaterialTheme.typography.bodyMedium)
            }
          }
        }
      }
    }
    "Peygamberimiz (S.A.V.)" -> StoryCardList(IslamicStoriesAndMoralsContent.siyerStories, viewModel, onSuccess)
    "14 Peygamber" -> StoryCardList(IslamicStoriesAndMoralsContent.otherProphetsStories, viewModel, onSuccess)
    else -> StoryCardList(IslamicStoriesAndMoralsContent.sahabeStories, viewModel, onSuccess)
  }
}

@Composable
private fun WuduNamazMoralsSection(
  viewModel: MainViewModel,
  onSuccess: () -> Unit,
) {
  var subFilter by remember { mutableStateOf("Abdest") }
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    listOf("Abdest", "Namaz Sevgisi", "Güzel Ahlak", "Özel Günler").forEach { label ->
      FilterChip(selected = subFilter == label, onClick = { subFilter = label }, label = { Text(label) })
    }
  }

  when (subFilter) {
    "Abdest" -> {
      Text("8 Adımda Neşeli Abdest Rehberi", style = MaterialTheme.typography.titleLarge, color = SkyBlue)
      IslamicStoriesAndMoralsContent.wuduSteps.forEach { step ->
        BouncySurfaceCard(
          onClick = {
            viewModel.playSfx(SoundEffectType.POP)
            viewModel.speak("${step.stepNumber}. adım: ${step.titleTr}. ${step.descriptionTr}")
            viewModel.recordProgress("wudu_${step.stepNumber}", "ISLAMIC", step.titleTr, 1)
          },
          borderColor = SkyBlue,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(step.emoji, fontSize = 32.sp)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text("${step.stepNumber}. ${step.titleTr}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SkyBlue)
              Text(step.descriptionTr, style = MaterialTheme.typography.bodyMedium)
            }
          }
        }
      }
    }
    "Namaz Sevgisi" -> {
      IslamicStoriesAndMoralsContent.namazConcepts.forEach { item ->
        BouncySurfaceCard(
          onClick = {
            viewModel.playSfx(SoundEffectType.POP)
            viewModel.speak("${item.titleTr}. ${item.explanationTr}")
          },
          borderColor = DinoEmerald,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(item.emoji, fontSize = 32.sp)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(item.titleTr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
              Text(item.explanationTr, style = MaterialTheme.typography.bodyMedium)
            }
          }
        }
      }
    }
    "Güzel Ahlak" -> StoryCardList(IslamicStoriesAndMoralsContent.islamicMorals, viewModel, onSuccess)
    else -> {
      IslamicStoriesAndMoralsContent.specialDays.forEach { day ->
        BouncySurfaceCard(
          onClick = {
            viewModel.playSfx(SoundEffectType.POP)
            viewModel.speak("${day.titleTr}. ${day.explanationTr}")
          },
          borderColor = SunnyGold,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(day.emoji, fontSize = 32.sp)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(day.titleTr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
              Text(day.explanationTr, style = MaterialTheme.typography.bodyMedium)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun StoryCardList(
  items: List<ProphetOrSahabeStory>,
  viewModel: MainViewModel,
  onSuccess: () -> Unit,
) {
  items.forEach { story ->
    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(24.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(2.dp, DinoEmerald),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(story.badgeEmoji, fontSize = 34.sp)
          Spacer(modifier = Modifier.width(10.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(story.nameTr, style = MaterialTheme.typography.titleLarge, color = DinoEmerald)
            Text("Kaynak: ${story.sourceRef}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
        Text(story.shortStoryTr, style = MaterialTheme.typography.bodyLarge)
        Text("✨ Mesaj: ${story.keyLessonTr}", style = MaterialTheme.typography.titleMedium, color = SpaceIndigo)
        Button(
          onClick = {
            viewModel.playSfx(SoundEffectType.POP)
            viewModel.speak("${story.nameTr}. ${story.shortStoryTr} ${story.keyLessonTr}")
          },
          colors = ButtonDefaults.buttonColors(containerColor = SkyBlue),
        ) {
          Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
          Spacer(modifier = Modifier.width(6.dp))
          Text("Sesli Dinle")
        }
        Text(story.quizQuestionTr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        story.options.forEachIndexed { idx, opt ->
          Button(
            onClick = {
              if (idx == story.correctIndex) {
                onSuccess()
                viewModel.playSfx(SoundEffectType.SUCCESS)
                viewModel.recordProgress(story.id, "ISLAMIC", story.nameTr, 2)
                viewModel.speak("Harikasın! Doğru cevap $opt!")
              } else {
                viewModel.playSfx(SoundEffectType.TRY_AGAIN)
                viewModel.speak("Tekrar deneyelim!")
              }
            },
            colors = ButtonDefaults.buttonColors(
              containerColor = SunnyGold.copy(alpha = 0.22f),
              contentColor = MaterialTheme.colorScheme.onBackground,
            ),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(opt)
          }
        }
      }
    }
  }
}
