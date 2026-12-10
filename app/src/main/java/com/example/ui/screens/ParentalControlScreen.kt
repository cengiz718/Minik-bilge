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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AgeGroup
import com.example.ui.theme.DinoEmerald
import com.example.ui.theme.RocketCoral
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SpaceIndigo
import com.example.ui.theme.SunnyGold
import com.example.viewmodel.MainViewModel
import kotlin.random.Random

@Composable
fun ParentalControlScreen(
  viewModel: MainViewModel,
  onBack: (() -> Unit)? = null,
) {
  val prefs by viewModel.prefsState.collectAsStateWithLifecycle()
  val profiles by viewModel.profiles.collectAsStateWithLifecycle()
  val stars by viewModel.totalStars.collectAsStateWithLifecycle()
  val allProgress by viewModel.allProgress.collectAsStateWithLifecycle()
  val recentUsage by viewModel.recentUsage.collectAsStateWithLifecycle()
  val exportedJson by viewModel.exportedJson.collectAsStateWithLifecycle()

  var isUnlocked by remember { mutableStateOf(false) }
  var pinInput by remember { mutableStateOf("") }
  var gateError by remember { mutableStateOf<String?>(null) }

  val mathChallenge = remember {
    val a = Random.nextInt(4, 10)
    val b = Random.nextInt(3, 9)
    Triple(a, b, a * b)
  }

  var showPinDialog by remember { mutableStateOf(false) }
  var showResetConfirm by remember { mutableStateOf(false) }
  var showProfileDialog by remember { mutableStateOf(false) }

  val todayUsage = recentUsage.firstOrNull()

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
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (onBack != null) {
        Surface(
          onClick = onBack,
          modifier = Modifier
            .size(48.dp)
            .testTag("parent_back_button"),
          shape = CircleShape,
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(2.dp, SpaceIndigo.copy(alpha = 0.4f)),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Geri dön", tint = SpaceIndigo)
          }
        }
        Spacer(modifier = Modifier.width(12.dp))
      }
      Text(
        text = "Ebeveyn Kontrolü ve Gelişim Paneli",
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
      )
    }

    Column(
      modifier = Modifier
        .widthIn(max = 860.dp)
        .fillMaxWidth()
        .padding(horizontal = 16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      if (!isUnlocked) {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(26.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(2.dp, SpaceIndigo.copy(alpha = 0.45f)),
          shadowElevation = 5.dp,
        ) {
          Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier = Modifier
                .size(64.dp)
                .background(SpaceIndigo.copy(alpha = 0.14f), CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              Icon(Icons.Rounded.Lock, contentDescription = null, tint = SpaceIndigo, modifier = Modifier.size(34.dp))
            }
            Text("Yetişkin Doğrulaması", style = MaterialTheme.typography.headlineMedium)
            Text(
              text = if (prefs.parentPin.isNotEmpty()) {
                "Ebeveyn panelini açmak için 4 haneli PIN kodunuzu girin."
              } else {
                "Devam etmek için soruyu yanıtlayın:\n${mathChallenge.first} × ${mathChallenge.second} = ?"
              },
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )

            OutlinedTextField(
              value = pinInput,
              onValueChange = {
                pinInput = it.filter { ch -> ch.isDigit() }.take(4)
                gateError = null
              },
              label = { Text(if (prefs.parentPin.isNotEmpty()) "PIN Kodu" else "Yanıt") },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              visualTransformation = if (prefs.parentPin.isNotEmpty()) PasswordVisualTransformation() else VisualTransformation.None,
              modifier = Modifier.fillMaxWidth().testTag("parent_gate_input"),
            )

            gateError?.let {
              Text(text = it, style = MaterialTheme.typography.bodyMedium, color = RocketCoral)
            }

            Button(
              onClick = {
                val expected = if (prefs.parentPin.isNotEmpty()) prefs.parentPin else mathChallenge.third.toString()
                if (pinInput == expected) {
                  isUnlocked = true
                  gateError = null
                } else {
                  gateError = "Yanlış giriş, lütfen tekrar deneyin."
                }
              },
              colors = ButtonDefaults.buttonColors(containerColor = SpaceIndigo),
              shape = RoundedCornerShape(18.dp),
              modifier = Modifier.fillMaxWidth().height(50.dp).testTag("parent_gate_submit_button"),
            ) {
              Text("Paneli Aç", style = MaterialTheme.typography.labelLarge)
            }
          }
        }
      } else {
        // Pending Age-Upgrade Approval Banner
        prefs.pendingAgeUpgradeSuggestion?.let { suggestedAge ->
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = SunnyGold.copy(alpha = 0.2f),
            border = BorderStroke(2.dp, SunnyGold),
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Text(
                text = "Seviye Yükseltme Önerisi ($suggestedAge Yaş)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "Çocuğunuz mevcut etkinliklerde harika ilerleme kaydetti! $suggestedAge yaş seviyesine geçilmesini onaylıyor musunuz?",
                style = MaterialTheme.typography.bodyMedium,
              )
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                  onClick = { viewModel.approveAgeUpgrade(true) },
                  colors = ButtonDefaults.buttonColors(containerColor = DinoEmerald),
                  modifier = Modifier.testTag("approve_age_upgrade"),
                ) { Text("Onayla ($suggestedAge Yaş)") }
                OutlinedButton(
                  onClick = { viewModel.approveAgeUpgrade(false) },
                  modifier = Modifier.testTag("dismiss_age_upgrade"),
                ) { Text("Şimdilik Kalsın") }
              }
            }
          }
        }

        // 1. Child Profiles & Age Selector (3-6)
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(24.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Çocuk Profilleri ve Yaş Grubu", style = MaterialTheme.typography.titleLarge)
              OutlinedButton(
                onClick = { showProfileDialog = true },
                modifier = Modifier.testTag("add_profile_button"),
              ) {
                Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Profil Ekle")
              }
            }
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              profiles.forEach { profile ->
                FilterChip(
                  selected = profile.id == prefs.activeProfileId,
                  onClick = { viewModel.selectProfile(profile) },
                  label = { Text("${profile.avatarEmoji} ${profile.name} (${profile.ageYears} Yaş)") },
                  modifier = Modifier.testTag("profile_chip_${profile.id}"),
                )
              }
            }
            HorizontalDivider()
            Text("Yaş Seviyesi (3–6 Yaş)", style = MaterialTheme.typography.titleMedium)
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              AgeGroup.entries.forEach { group ->
                FilterChip(
                  selected = prefs.selectedAgeGroup == group,
                  onClick = { viewModel.setAgeGroup(group) },
                  label = { Text(group.labelTr) },
                  modifier = Modifier.testTag("age_group_${group.years}"),
                )
              }
            }
            Text(
              text = prefs.selectedAgeGroup.summaryTr,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        // 2. Educational Development Summary Report
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(24.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Eğitsel Gelişim Özeti", style = MaterialTheme.typography.titleLarge, color = SpaceIndigo)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              StatMiniCard("Toplam Yıldız", "$stars ⭐", SunnyGold, Modifier.weight(1f))
              StatMiniCard("Bugünkü Süre", "${prefs.usedSecondsToday / 60} dk", SkyBlue, Modifier.weight(1f))
              StatMiniCard("Konu Tamamlama", "${allProgress.sumOf { it.completedCount }}", DinoEmerald, Modifier.weight(1f))
            }
            val verifiedSurahs = allProgress.count { it.parentVerified }
            Text(
              text = "Bugün — Türkçe: ${(todayUsage?.turkishSeconds ?: 0) / 60} dk • Matematik: ${(todayUsage?.mathSeconds ?: 0) / 60} dk • İslami: ${(todayUsage?.islamicSeconds ?: 0) / 60} dk • Ebeveyn Onaylı Sure: $verifiedSurahs",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = "Not: Bu özetler yalnızca uygulama içi eğitsel etkinlik takibidir; tıbbi veya psikolojik teşhis niteliği taşımaz.",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        // 3. Daily Screen Time & Daily Plan Durations
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(24.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Rounded.Timer, contentDescription = null, tint = SkyBlue)
              Spacer(modifier = Modifier.width(8.dp))
              Text("Günlük Ekran Süresi ve Eğitim Planı", style = MaterialTheme.typography.titleLarge)
            }
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              listOf(0 to "Sınırsız", 15 to "15 dk", 30 to "30 dk", 45 to "45 dk", 60 to "60 dk").forEach { (mins, label) ->
                FilterChip(
                  selected = prefs.dailyLimitMinutes == mins,
                  onClick = { viewModel.setDailyLimitMinutes(mins) },
                  label = { Text(label) },
                  modifier = Modifier.testTag("limit_chip_$mins"),
                )
              }
            }
            if (prefs.dailyLimitMinutes > 0) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text("Kalan süre: ${prefs.remainingMinutes} dakika", style = MaterialTheme.typography.bodyMedium)
                OutlinedButton(
                  onClick = { viewModel.grantExtraMinutes(15) },
                  modifier = Modifier.testTag("grant_extra_time_button"),
                ) {
                  Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("+15 dk Ekle")
                }
              }
            }
            HorizontalDivider()
            Text("Günlük Eğitim Planı Hedefleri (${prefs.dailyPlan.totalPlannedMinutes} dk)", style = MaterialTheme.typography.titleMedium)
            PlanStepperRow("Türkçe & İngilizce", prefs.dailyPlan.turkishMinutes) {
              viewModel.setDailyPlan(prefs.dailyPlan.copy(turkishMinutes = it))
            }
            PlanStepperRow("Matematik", prefs.dailyPlan.mathMinutes) {
              viewModel.setDailyPlan(prefs.dailyPlan.copy(mathMinutes = it))
            }
            PlanStepperRow("Zekâ & Bilim", prefs.dailyPlan.logicMinutes) {
              viewModel.setDailyPlan(prefs.dailyPlan.copy(logicMinutes = it))
            }
            PlanStepperRow("İslami Eğitim", prefs.dailyPlan.islamicMinutes) {
              viewModel.setDailyPlan(prefs.dailyPlan.copy(islamicMinutes = it))
            }
            PlanStepperRow("Hikâye & Müzik", prefs.dailyPlan.storyMinutes) {
              viewModel.setDailyPlan(prefs.dailyPlan.copy(storyMinutes = it))
            }
          }
        }

        // 4. Audio, AI & Offline Safety Controls
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(24.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = DinoEmerald)
              Spacer(modifier = Modifier.width(8.dp))
              Text("Ses, Müzik ve Yapay Zekâ Güvenliği", style = MaterialTheme.typography.titleLarge)
            }
            SettingSwitchRow("Sesli Anlatım (Türkçe & İngilizce)", "Tüm etkinliklerde sıcak sesli rehberlik", prefs.isVoiceEnabled, viewModel::setVoiceEnabled, "switch_voice")
            SettingSwitchRow("Tebrik ve Sayma Ses Efektleri", "Doğru hamlelerde neşeli kutlama ve sayma notaları", prefs.isSfxEnabled, viewModel::setSfxEnabled, "switch_sfx")
            SettingSwitchRow("Müzik ve İlahiler", "Ksilofon ve çocuk ezgileri sesi", prefs.isMusicEnabled, viewModel::setMusicEnabled, "switch_music")
            SettingSwitchRow("Yavaş Konuşma Hızı", "3–4 yaş için tane tane seslendirme", prefs.slowSpeechMode, viewModel::setSlowSpeech, "switch_slow_speech")
            HorizontalDivider()
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = SpaceIndigo, modifier = Modifier.size(20.dp))
              Text("Ebeveyn Onaylı Çevrimiçi Özellikler", style = MaterialTheme.typography.titleMedium, color = SpaceIndigo)
            }
            SettingSwitchRow(
              title = "Bilge Yapay Zekâ Öğretmeni",
              subtitle = "Açıldığında okul öncesi güvenli konularla çevrimiçi yanıt verir",
              checked = prefs.aiTeacherEnabled,
              onCheckedChange = viewModel::setAiTeacherEnabled,
              testTag = "switch_ai_teacher",
            )
            SettingSwitchRow(
              title = "Tamamen Çevrimdışı Mod",
              subtitle = "İnternet isteklerini kapatır; tüm yerel dersler sorunsuz çalışır",
              checked = prefs.offlineOnlyMode,
              onCheckedChange = viewModel::setOfflineOnlyMode,
              testTag = "switch_offline_only",
            )
          }
        }

        // 5. Module Toggles
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(24.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Aktif Modül Yönetimi", style = MaterialTheme.typography.titleLarge)
            val moduleList = listOf(
              "turkish" to "Türkçe Öğreniyorum",
              "math" to "Matematik Dünyası",
              "logic" to "Zekâ Oyunları & Fark Bulma",
              "science" to "Bilim ve Keşif",
              "elifba" to "Kur'an ve Elifba",
              "surahs" to "12 Kısa Sure ve Dualar",
              "prophets" to "Peygamberler ve İslam",
              "morals" to "Güzel Ahlak & Sosyal Beceriler",
              "english" to "Çocuk İngilizcesi",
              "culture" to "Adıyaman ve Türkiye Kültürü",
              "art" to "Boyama ve Sanat Stüdyosu",
              "stories" to "Hikâyeler ve Sesli Kitaplık",
              "music" to "Müzik ve İlahiler",
            )
            moduleList.forEach { (id, title) ->
              SettingSwitchRow(
                title = title,
                subtitle = "Ana ekranda ve etkinliklerde görünür",
                checked = prefs.isModuleEnabled(id),
                onCheckedChange = { enabled -> viewModel.toggleModuleEnabled(id, enabled) },
                testTag = "switch_module_$id",
              )
            }
          }
        }

        // 6. PIN, JSON Export & Delete Data
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedButton(
            onClick = { showPinDialog = true },
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.weight(1f).height(50.dp).testTag("manage_pin_button"),
          ) {
            Icon(Icons.Rounded.Security, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (prefs.parentPin.isEmpty()) "PIN Belirle" else "PIN Değiştir")
          }
          OutlinedButton(
            onClick = { viewModel.exportAllData() },
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.weight(1f).height(50.dp).testTag("export_json_button"),
          ) {
            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Rapor Dışa Aktar")
          }
        }

        OutlinedButton(
          onClick = { showResetConfirm = true },
          shape = RoundedCornerShape(18.dp),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = RocketCoral),
          modifier = Modifier.fillMaxWidth().height(50.dp).testTag("reset_progress_button"),
        ) {
          Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Tüm Yerel İlerlemeyi ve Resimleri Sil")
        }
      }
      Spacer(modifier = Modifier.height(24.dp))
    }
  }

  if (showPinDialog) {
    var newPin by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { showPinDialog = false },
      title = { Text("4 Haneli Ebeveyn PIN'i") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Boş bırakırsanız çarpım tablosu doğrulamasına dönülür.")
          OutlinedTextField(
            value = newPin,
            onValueChange = { newPin = it.filter { c -> c.isDigit() }.take(4) },
            label = { Text("4 Haneli PIN") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          )
        }
      },
      confirmButton = {
        Button(onClick = {
          if (newPin.length == 4 || newPin.isEmpty()) {
            viewModel.setParentPin(newPin)
            showPinDialog = false
          }
        }) { Text("Kaydet") }
      },
      dismissButton = { TextButton(onClick = { showPinDialog = false }) { Text("İptal") } },
    )
  }

  if (showProfileDialog) {
    var childName by remember { mutableStateOf("") }
    var age by remember { mutableIntStateOf(4) }
    var avatar by remember { mutableStateOf("🦁") }
    AlertDialog(
      onDismissRequest = { showProfileDialog = false },
      title = { Text("Yeni Çocuk Profili") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = childName,
            onValueChange = { childName = it.take(24) },
            label = { Text("Çocuğun Adı") },
            singleLine = true,
            modifier = Modifier.testTag("new_profile_name_input"),
          )
          Text("Yaş Seç:", style = MaterialTheme.typography.labelLarge)
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            (3..6).forEach { y ->
              FilterChip(selected = age == y, onClick = { age = y }, label = { Text("$y Yaş") })
            }
          }
          Text("Avatar Seç:", style = MaterialTheme.typography.labelLarge)
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("🦁", "🦉", "🐰", "🐼", "🚀").forEach { em ->
              FilterChip(selected = avatar == em, onClick = { avatar = em }, label = { Text(em) })
            }
          }
        }
      },
      confirmButton = {
        Button(onClick = {
          viewModel.createOrUpdateProfile(childName, age, avatar)
          showProfileDialog = false
        }) { Text("Oluştur") }
      },
      dismissButton = { TextButton(onClick = { showProfileDialog = false }) { Text("İptal") } },
    )
  }

  exportedJson?.let { json ->
    AlertDialog(
      onDismissRequest = { viewModel.clearExportedJson() },
      title = { Text("Gelişim Verisi (JSON)") },
      text = {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
          Text(json, style = MaterialTheme.typography.bodySmall)
        }
      },
      confirmButton = {
        TextButton(onClick = { viewModel.clearExportedJson() }) { Text("Kapat") }
      },
    )
  }

  if (showResetConfirm) {
    AlertDialog(
      onDismissRequest = { showResetConfirm = false },
      title = { Text("Tüm Veriler Silinsin mi?") },
      text = { Text("Kazanılan yıldızlar, rozetler, boyama resimleri ve kullanım verileri kalıcı olarak temizlenecek.") },
      confirmButton = {
        Button(
          onClick = {
            viewModel.resetAllData()
            showResetConfirm = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = RocketCoral),
        ) { Text("Sil") }
      },
      dismissButton = { TextButton(onClick = { showResetConfirm = false }) { Text("Vazgeç") } },
    )
  }
}

@Composable
private fun PlanStepperRow(
  label: String,
  minutes: Int,
  onChange: (Int) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      OutlinedButton(onClick = { onChange((minutes - 5).coerceAtLeast(0)) }) { Text("-") }
      Text("$minutes dk", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      OutlinedButton(onClick = { onChange((minutes + 5).coerceAtMost(30)) }) { Text("+") }
    }
  }
}

@Composable
private fun StatMiniCard(
  label: String,
  value: String,
  color: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(16.dp),
    color = color.copy(alpha = 0.12f),
  ) {
    Column(
      modifier = Modifier.padding(10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(text = value, style = MaterialTheme.typography.titleLarge, color = color, fontWeight = FontWeight.Bold)
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Composable
private fun SettingSwitchRow(
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
      Text(text = title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
      Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      modifier = Modifier.testTag(testTag),
    )
  }
}
