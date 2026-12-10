package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.AppRoutes
import com.example.audio.SoundEffectType
import com.example.ui.components.BilgeMascotSpeechBanner
import com.example.ui.components.BouncySurfaceCard
import com.example.ui.components.StarCounterBadge
import com.example.ui.theme.DinoEmerald
import com.example.ui.theme.RocketCoral
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SpaceIndigo
import com.example.ui.theme.SunnyGold
import com.example.viewmodel.MainViewModel

private data class ActivityDirectoryEntry(
  val moduleId: String,
  val route: String,
  val titleTr: String,
  val subtitleTr: String,
  val emoji: String,
  val color: Color,
)

@Composable
fun ActivitiesHubScreen(
  viewModel: MainViewModel,
  onNavigate: (String) -> Unit,
) {
  val prefs by viewModel.prefsState.collectAsStateWithLifecycle()
  val stars by viewModel.totalStars.collectAsStateWithLifecycle()
  val caption by viewModel.currentCaption.collectAsStateWithLifecycle()

  val allEntries = listOf(
    ActivityDirectoryEntry("turkish", AppRoutes.TURKISH, "Türkçe Öğreniyorum", "29 harf, yazma alanı, hece ve zıt anlam", "🔤", SkyBlue),
    ActivityDirectoryEntry("math", AppRoutes.MATH, "Matematik Dünyası", "1-100 sayılar, toplama, çıkarma, saat & para", "➕", RocketCoral),
    ActivityDirectoryEntry("numbers", AppRoutes.NUMBERS, "Sayı Sayma Oyunu", "Nesneleri dokunarak sayalım", "🚀", RocketCoral),
    ActivityDirectoryEntry("logic", AppRoutes.LOGIC_HUB, "Zekâ Oyunları Merkezi", "Hafıza kartları, robot labirenti, farklar", "🧩", SunnyGold),
    ActivityDirectoryEntry("flashcards", AppRoutes.FLASHCARDS, "Sesli Zeka Kartları", "Dinozorlar, uzay, araçlar ve hayvanlar", "🃏", DinoEmerald),
    ActivityDirectoryEntry("spot_diff", AppRoutes.SPOT_DIFF, "Resimdeki Farkları Bul", "Dikkat ve görsel tarama sahneleri", "🔍", SpaceIndigo),
    ActivityDirectoryEntry("science", AppRoutes.SCIENCE, "Bilim ve Keşif", "5 duyu, su döngüsü, uzay ve doğa", "🔬", DinoEmerald),
    ActivityDirectoryEntry("social", AppRoutes.SOCIAL, "Duygular ve Sosyal", "Paylaşma, empati ve günlük yaşam", "💛", SunnyGold),
    ActivityDirectoryEntry("english", AppRoutes.ENGLISH, "Çocuk İngilizcesi", "Türkçe açıklamalı temel kelimeler", "🌍", SkyBlue),
    ActivityDirectoryEntry("culture", AppRoutes.CULTURE, "Adıyaman & Türkiye", "Nemrut, Cendere Köprüsü ve şehirlerimiz", "🏔️", RocketCoral),
    ActivityDirectoryEntry("elifba", AppRoutes.ISLAMIC_ELIFBA, "Kur'an ve Elifba", "28 harf, harekeler ve sesli dinleme", "📖", DinoEmerald),
    ActivityDirectoryEntry("surahs", AppRoutes.ISLAMIC_SURAH_DUA, "Sureler ve Dualar", "12 kısa sure ve 16 günlük dua", "🌙", SpaceIndigo),
    ActivityDirectoryEntry("prophets", AppRoutes.ISLAMIC_PROPHETS, "Peygamberler & İslam", "İslam'ın ve imanın şartları, güzel kıssalar", "🕌", DinoEmerald),
    ActivityDirectoryEntry("morals", AppRoutes.ISLAMIC_MORALS, "Abdest, Namaz & Ahlak", "Adım adım abdest ve güzel davranışlar", "🤲", SkyBlue),
    ActivityDirectoryEntry("art", AppRoutes.ART, "Boyama ve Sanat", "Serbest çizim, şablonlar ve kayıt", "🎨", RocketCoral),
    ActivityDirectoryEntry("music", AppRoutes.MUSIC, "Müzik ve İlahiler", "Renkli ksilofon ve çocuk ezgileri", "🎵", SunnyGold),
  ).filter { prefs.isModuleEnabled(it.moduleId) }

  LaunchedEffect(Unit) {
    viewModel.setActiveDomain("GENERAL")
    viewModel.speak("${prefs.selectedAgeGroup.labelTr} için hazırlanan tüm etkinlikler burada!")
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState()),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Row(
      modifier = Modifier
        .widthIn(max = 900.dp)
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text("Tüm Etkinlikler", style = MaterialTheme.typography.headlineMedium)
        Text(
          text = "${prefs.selectedAgeGroup.labelTr}: ${prefs.selectedAgeGroup.summaryTr}",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      StarCounterBadge(stars = stars)
    }

    Column(
      modifier = Modifier
        .widthIn(max = 900.dp)
        .fillMaxWidth()
        .padding(horizontal = 16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      BilgeMascotSpeechBanner(
        caption = caption,
        onReplayClick = { viewModel.speak(caption) },
        accentColor = SkyBlue,
      )

      BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val cols = when {
          maxWidth >= 820.dp -> 3
          maxWidth >= 560.dp -> 2
          else -> 1
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          allEntries.chunked(cols).forEach { row ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              row.forEach { entry ->
                BouncySurfaceCard(
                  onClick = {
                    viewModel.playSfx(SoundEffectType.POP)
                    onNavigate(entry.route)
                  },
                  borderColor = entry.color,
                  modifier = Modifier
                    .weight(1f)
                    .testTag("activity_entry_${entry.moduleId}"),
                ) {
                  Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                  ) {
                    Box(
                      modifier = Modifier
                        .size(56.dp)
                        .background(entry.color.copy(alpha = 0.14f), CircleShape),
                      contentAlignment = Alignment.Center,
                    ) {
                      Text(text = entry.emoji, fontSize = 28.sp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                      Text(entry.titleTr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                      Text(
                        text = entry.subtitleTr,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                      )
                    }
                  }
                }
              }
              repeat(cols - row.size) {
                Spacer(modifier = Modifier.weight(1f))
              }
            }
          }
        }
      }
      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}

@Composable
fun RewardsDashboardScreen(
  viewModel: MainViewModel,
) {
  val prefs by viewModel.prefsState.collectAsStateWithLifecycle()
  val profiles by viewModel.profiles.collectAsStateWithLifecycle()
  val stars by viewModel.totalStars.collectAsStateWithLifecycle()
  val badges by viewModel.badges.collectAsStateWithLifecycle()
  val artworks by viewModel.artworks.collectAsStateWithLifecycle()
  val allProgress by viewModel.allProgress.collectAsStateWithLifecycle()
  val caption by viewModel.currentCaption.collectAsStateWithLifecycle()

  val activeProfile = profiles.firstOrNull { it.id == prefs.activeProfileId } ?: profiles.firstOrNull()
  val childName = activeProfile?.name ?: "Minik Bilge"

  LaunchedEffect(Unit) {
    viewModel.setActiveDomain("GENERAL")
    viewModel.speak("Harika başarıların burada $childName! Şu ana kadar tam $stars yıldız topladın!")
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState()),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Row(
      modifier = Modifier
        .widthIn(max = 860.dp)
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text("Ödüllerim ve Galerim", style = MaterialTheme.typography.headlineMedium)
      StarCounterBadge(stars = stars)
    }

    Column(
      modifier = Modifier
        .widthIn(max = 860.dp)
        .fillMaxWidth()
        .padding(horizontal = 16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      BilgeMascotSpeechBanner(
        caption = caption,
        onReplayClick = { viewModel.speak(caption) },
        accentColor = SunnyGold,
      )

      // Certificate Card
      Surface(
        modifier = Modifier.fillMaxWidth().testTag("certificate_card"),
        shape = RoundedCornerShape(28.dp),
        color = SunnyGold.copy(alpha = 0.15f),
        border = BorderStroke(3.dp, SunnyGold),
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = SunnyGold, modifier = Modifier.size(48.dp))
          Text(
            text = "Minik Bilge Başarı Sertifikası",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
          )
          Text(
            text = "${activeProfile?.avatarEmoji ?: "🦉"} $childName (${prefs.selectedAgeGroup.labelTr})",
            style = MaterialTheme.typography.headlineSmall,
            color = SpaceIndigo,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "Toplam $stars yıldız ve ${allProgress.size} tamamlanan konu ile gurur tablomuzda parlıyor!",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
          )
        }
      }

      // Badges
      Text("Kazanılan Rozetler (${badges.size})", style = MaterialTheme.typography.titleLarge)
      if (badges.isEmpty()) {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
        ) {
          Text(
            text = "Etkinlikleri tamamladıkça ⭐ İlk Yıldız, 🧭 Meraklı Kaşif, 🌙 Güzel Kalp ve 🎨 Minik Ressam rozetlerin burada açılacak!",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(16.dp),
          )
        }
      } else {
        badges.forEach { badge ->
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, DinoEmerald.copy(alpha = 0.5f)),
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Text(text = badge.emoji, fontSize = 36.sp)
              Column {
                Text(text = badge.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(text = badge.description, style = MaterialTheme.typography.bodyMedium)
              }
            }
          }
        }
      }

      // Saved Artworks Gallery
      Text("Kaydedilen Resimlerim (${artworks.size})", style = MaterialTheme.typography.titleLarge)
      if (artworks.isEmpty()) {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
        ) {
          Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(Icons.Rounded.Palette, contentDescription = null, tint = RocketCoral)
            Text(
              text = "Boyama ve Sanat stüdyosunda çizip kaydettiğin resimler burada sergilenir!",
              style = MaterialTheme.typography.bodyLarge,
            )
          }
        }
      } else {
        artworks.forEach { art ->
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, RocketCoral.copy(alpha = 0.45f)),
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = "🖼️", fontSize = 32.sp)
                Column {
                  Text(art.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                  Text("Şablon: ${art.templateId}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
              }
              IconButton(
                onClick = { viewModel.deleteArtwork(art.id) },
                modifier = Modifier.size(48.dp).testTag("delete_art_${art.id}"),
              ) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Resmi sil", tint = RocketCoral)
              }
            }
          }
        }
      }
      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}
