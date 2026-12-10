package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.AppRoutes
import com.example.R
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

private data class HomeModuleTile(
  val moduleId: String,
  val route: String,
  val title: String,
  val subtitle: String,
  val badge: String,
  val emoji: String,
  val accentColor: Color,
)

@Composable
fun HomeScreen(
  viewModel: MainViewModel,
  onNavigate: (String) -> Unit,
) {
  val prefs by viewModel.prefsState.collectAsStateWithLifecycle()
  val profiles by viewModel.profiles.collectAsStateWithLifecycle()
  val stars by viewModel.totalStars.collectAsStateWithLifecycle()
  val recentUsage by viewModel.recentUsage.collectAsStateWithLifecycle()
  val caption by viewModel.currentCaption.collectAsStateWithLifecycle()

  var showBilgeAiDialog by remember { mutableStateOf(false) }

  val activeProfile = profiles.firstOrNull { it.id == prefs.activeProfileId } ?: profiles.firstOrNull()
  val childName = activeProfile?.name ?: "Minik Bilge"
  val todayUsage = recentUsage.firstOrNull()

  LaunchedEffect(Unit) {
    viewModel.setActiveDomain("GENERAL")
    if (prefs.isTimeLimitReached) {
      viewModel.speak("Bugünkü ekran süremiz doldu $childName! Şimdi gözlerimizi dinlendirelim.")
    } else {
      viewModel.speak("Merhaba $childName! Ben Bilge! ${prefs.selectedAgeGroup.labelTr} maceramıza başlayalım mı?")
    }
  }

  val modules = listOf(
    HomeModuleTile("turkish", AppRoutes.TURKISH, "Türkçe Öğreniyorum", "29 harf, yazma, hece & zıt anlam", "Dil Gelişimi", "🔤", SkyBlue),
    HomeModuleTile("math", AppRoutes.MATH, "Matematik Dünyası", "1–100 sayılar, saat, para & toplama", "Sayılar", "➕", RocketCoral),
    HomeModuleTile("logic", AppRoutes.LOGIC_HUB, "Zekâ Oyunları", "Hafıza, fark bulma & robot labirenti", "Beyin Jimnastiği", "🧩", SunnyGold),
    HomeModuleTile("science", AppRoutes.SCIENCE, "Bilim ve Keşif", "5 duyu, uzay, su döngüsü & doğa", "Fen Bilgisi", "🔬", DinoEmerald),
    HomeModuleTile("elifba", AppRoutes.ISLAMIC_ELIFBA, "Kur'an ve Elifba", "28 Kur'an harfi, harekeler & dinleme", "Elifba", "📖", DinoEmerald),
    HomeModuleTile("surahs", AppRoutes.ISLAMIC_SURAH_DUA, "Dualar ve Sureler", "12 kısa sure & 16 günlük dua", "Ezber Takibi", "🌙", SpaceIndigo),
    HomeModuleTile("prophets", AppRoutes.ISLAMIC_PROPHETS, "Peygamberler ve İslam", "İslam'ın şartları, siyer & kıssalar", "Manevi Eğitim", "🕌", DinoEmerald),
    HomeModuleTile("morals", AppRoutes.ISLAMIC_MORALS, "Güzel Ahlak & Sosyal", "Abdest, namaz, duygular & empati", "Değerler", "💛", SunnyGold),
    HomeModuleTile("english", AppRoutes.ENGLISH, "İngilizce Köşesi", "Türkçe açıklamalı sesli kelimeler", "English", "🌍", SkyBlue),
    HomeModuleTile("art", AppRoutes.ART, "Boyama ve Sanat", "Serbest çizim, şablon boyama & galeri", "Yaratıcılık", "🎨", RocketCoral),
    HomeModuleTile("stories", AppRoutes.STORIES, "Hikâyeler ve Kitaplık", "Sesli masallar, kelimeler & uyku modu", "Sesli Kitap", "📚", SpaceIndigo),
    HomeModuleTile("music", AppRoutes.MUSIC, "Müzik ve İlahiler", "Renkli ksilofon & neşeli ezgiler", "Ritim & Müzik", "🎵", SunnyGold),
    HomeModuleTile("rewards", AppRoutes.REWARDS, "Ödüllerim", "Yıldızlar, rozetler & başarı belgesi", "Başarılar", "🏆", SunnyGold),
    HomeModuleTile("culture", AppRoutes.CULTURE, "Adıyaman & Türkiye", "Nemrut, Cendere Köprüsü & şehirlerimiz", "Yurdumuz", "🏔️", RocketCoral),
  ).filter { prefs.isModuleEnabled(it.moduleId) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState()),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // Top Header Bar
    Row(
      modifier = Modifier
        .widthIn(max = 940.dp)
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
        Image(
          painter = painterResource(id = R.drawable.ic_minik_kasif_fg_clean),
          contentDescription = "Minik Bilge",
          modifier = Modifier
            .size(46.dp)
            .clip(CircleShape),
          contentScale = ContentScale.Crop,
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
          Text(
            text = "${activeProfile?.avatarEmoji ?: "🦉"} $childName",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "Minik Bilge • ${prefs.selectedAgeGroup.labelTr}",
            style = MaterialTheme.typography.labelMedium,
            color = SkyBlue,
          )
        }
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        if (prefs.dailyLimitMinutes > 0) {
          Surface(shape = RoundedCornerShape(50), color = SkyBlue.copy(alpha = 0.14f)) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(Icons.Rounded.Timer, contentDescription = "Kalan süre", tint = SkyBlue, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("${prefs.remainingMinutes} dk", style = MaterialTheme.typography.labelMedium, color = SkyBlue)
            }
          }
        }
        StarCounterBadge(stars = stars)
        Surface(
          onClick = {
            viewModel.playSfx(SoundEffectType.TICK)
            onNavigate(AppRoutes.PARENT_PANEL)
          },
          modifier = Modifier
            .size(48.dp)
            .testTag("parent_panel_button"),
          shape = CircleShape,
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
          shadowElevation = 3.dp,
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = "Ebeveyn Kontrolü Paneli", tint = SpaceIndigo)
          }
        }
      }
    }

    Column(
      modifier = Modifier
        .widthIn(max = 940.dp)
        .fillMaxWidth()
        .padding(horizontal = 16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      if (prefs.isTimeLimitReached) {
        TimeLimitLockCard(onParentUnlock = { onNavigate(AppRoutes.PARENT_PANEL) })
      } else {
        // Playful Hero Banner + Ask Bilge AI Teacher CTA
        Surface(
          onClick = {
            viewModel.playSfx(SoundEffectType.POP)
            viewModel.speak("Merhaba $childName! Bugün hangi eğlenceli dersi seçmek istersin?")
          },
          modifier = Modifier
            .fillMaxWidth()
            .height(176.dp)
            .testTag("hero_banner_card"),
          shape = RoundedCornerShape(28.dp),
          border = BorderStroke(2.5.dp, SkyBlue.copy(alpha = 0.55f)),
          shadowElevation = 6.dp,
        ) {
          Box(modifier = Modifier.fillMaxSize()) {
            Image(
              painter = painterResource(id = R.drawable.img_hero_explorer_1796936894210),
              contentDescription = "Minik Bilge Eğitim Dünyası",
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(
                  Brush.horizontalGradient(
                    colors = listOf(Color(0xDC12243E), Color(0x7012243E), Color.Transparent),
                  ),
                ),
            )
            Row(
              modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Surface(shape = RoundedCornerShape(50), color = SunnyGold) {
                  Text(
                    text = "${prefs.selectedAgeGroup.labelTr} Akıllı Eğitim",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF1A2942),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  )
                }
                Text(
                  text = "Minik Bilge ile Öğren!",
                  style = MaterialTheme.typography.headlineMedium,
                  color = Color.White,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = "Sesli anlatım, zekâ oyunları ve değerler eğitimi",
                  style = MaterialTheme.typography.bodyMedium,
                  color = Color.White.copy(alpha = 0.92f),
                )
              }
              Button(
                onClick = {
                  viewModel.playSfx(SoundEffectType.POP)
                  showBilgeAiDialog = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = SunnyGold, contentColor = Color(0xFF1A2942)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                  .height(48.dp)
                  .testTag("ask_bilge_ai_button"),
              ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Bilge'ye Sor", fontWeight = FontWeight.Bold)
              }
            }
          }
        }

        BilgeMascotSpeechBanner(
          caption = caption,
          onReplayClick = { viewModel.speak(caption) },
          accentColor = SkyBlue,
        )

        // Daily Education Plan Progress Card
        Surface(
          modifier = Modifier.fillMaxWidth().testTag("daily_plan_card"),
          shape = RoundedCornerShape(24.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.5.dp, DinoEmerald.copy(alpha = 0.45f)),
          shadowElevation = 3.dp,
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Bugünün Eğitim Planı", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DinoEmerald)
              Text(
                text = "Hedef: ${prefs.dailyPlan.totalPlannedMinutes} dk",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            val domains = listOf(
              Triple("Türkçe", (todayUsage?.turkishSeconds ?: 0) / 60, prefs.dailyPlan.turkishMinutes),
              Triple("Matematik", (todayUsage?.mathSeconds ?: 0) / 60, prefs.dailyPlan.mathMinutes),
              Triple("Zekâ & Bilim", (todayUsage?.logicSeconds ?: 0) / 60, prefs.dailyPlan.logicMinutes),
              Triple("İslami Eğitim", (todayUsage?.islamicSeconds ?: 0) / 60, prefs.dailyPlan.islamicMinutes),
              Triple("Hikâye & Müzik", (todayUsage?.storiesSeconds ?: 0) / 60, prefs.dailyPlan.storyMinutes),
            )
            domains.forEach { (label, doneMin, targetMin) ->
              val frac = if (targetMin <= 0) 1f else (doneMin.toFloat() / targetMin).coerceIn(0f, 1f)
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(label, style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(96.dp))
                LinearProgressIndicator(
                  progress = { frac },
                  modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(50)),
                  color = DinoEmerald,
                )
                Text("$doneMin/$targetMin dk", style = MaterialTheme.typography.labelMedium)
              }
            }
            if ((todayUsage?.totalSeconds ?: 0) >= 20 * 60) {
              Text(
                text = "20 dakikayı tamamladın! Gözlerini dinlendirmek için kısa bir ara ver 💧",
                style = MaterialTheme.typography.bodyMedium,
                color = SpaceIndigo,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }

        Text(
          text = "Eğitim Modülleri (${modules.size})",
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
          val columns = when {
            maxWidth >= 840.dp -> 3
            maxWidth >= 560.dp -> 2
            else -> 1
          }
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            modules.chunked(columns).forEach { rowTiles ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                rowTiles.forEach { tile ->
                  HomeModuleCard(
                    tile = tile,
                    onClick = {
                      viewModel.playSfx(SoundEffectType.POP)
                      onNavigate(tile.route)
                    },
                    modifier = Modifier.weight(1f),
                  )
                }
                repeat(columns - rowTiles.size) {
                  Spacer(modifier = Modifier.weight(1f))
                }
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(24.dp))
    }
  }

  if (showBilgeAiDialog) {
    BilgeAiTeacherDialog(
      viewModel = viewModel,
      onDismiss = { showBilgeAiDialog = false },
    )
  }
}

@Composable
private fun HomeModuleCard(
  tile: HomeModuleTile,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BouncySurfaceCard(
    onClick = onClick,
    containerColor = MaterialTheme.colorScheme.surface,
    borderColor = tile.accentColor,
    modifier = modifier
      .fillMaxWidth()
      .testTag("home_module_${tile.moduleId}"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(64.dp)
          .background(tile.accentColor.copy(alpha = 0.14f), RoundedCornerShape(18.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Text(text = tile.emoji, fontSize = 32.sp)
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(50),
          color = tile.accentColor.copy(alpha = 0.16f),
        ) {
          Text(
            text = tile.badge,
            style = MaterialTheme.typography.labelMedium,
            color = tile.accentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
          )
        }
        Text(
          text = tile.title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = tile.subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
        )
      }
      Spacer(modifier = Modifier.width(6.dp))
      Box(
        modifier = Modifier
          .size(40.dp)
          .background(tile.accentColor, CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.PlayArrow,
          contentDescription = "${tile.title} aç",
          tint = Color.White,
          modifier = Modifier.size(24.dp),
        )
      }
    }
  }
}

@Composable
private fun TimeLimitLockCard(
  onParentUnlock: () -> Unit,
) {
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 16.dp),
    shape = RoundedCornerShape(30.dp),
    color = SpaceIndigo.copy(alpha = 0.1f),
    border = BorderStroke(3.dp, SpaceIndigo),
  ) {
    Column(
      modifier = Modifier.padding(28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier = Modifier
          .size(84.dp)
          .background(SpaceIndigo, CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.Bedtime,
          contentDescription = "Dinlenme zamanı",
          tint = SunnyGold,
          modifier = Modifier.size(46.dp),
        )
      }
      Text(
        text = "Dinlenme Zamanı!",
        style = MaterialTheme.typography.headlineLarge,
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center,
      )
      Text(
        text = "Bugünkü ekran süren doldu. Gözlerini biraz dinlendir ve su iç!",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Button(
        onClick = onParentUnlock,
        colors = ButtonDefaults.buttonColors(containerColor = SpaceIndigo),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
          .height(50.dp)
          .testTag("time_limit_parent_unlock_button"),
      ) {
        Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Ebeveyn Kontrolü ile Aç", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
      }
    }
  }
}
