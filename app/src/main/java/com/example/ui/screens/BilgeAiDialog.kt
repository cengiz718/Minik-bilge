package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ai.AiTeacherState
import com.example.ai.BilgeTopic
import com.example.ui.theme.DinoEmerald
import com.example.ui.theme.RocketCoral
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SpaceIndigo
import com.example.ui.theme.SunnyGold
import com.example.viewmodel.MainViewModel

@Composable
fun BilgeAiTeacherDialog(
  viewModel: MainViewModel,
  onDismiss: () -> Unit,
) {
  val prefs by viewModel.prefsState.collectAsStateWithLifecycle()
  val aiState by viewModel.aiState.collectAsStateWithLifecycle()

  var selectedTopic by remember { mutableStateOf(BilgeTopic.LETTERS) }
  var questionText by remember { mutableStateOf("") }

  val starterQuestions = listOf(
    "A harfiyle neler başlar?",
    "2 ile 3'ü toplarsak kaç eder?",
    "Adıyaman'daki Nemrut Dağı nasıldır?",
    "Yemeğe başlarken ne deriz?",
    "Bana kısa ve güzel bir hikâye anlat",
  )

  AlertDialog(
    onDismissRequest = {
      viewModel.resetAiState()
      onDismiss()
    },
    title = {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("🦉 Bilge Öğretmen")
        Surface(shape = RoundedCornerShape(50), color = SkyBlue.copy(alpha = 0.16f)) {
          Text(
            text = prefs.selectedAgeGroup.labelTr,
            style = MaterialTheme.typography.labelMedium,
            color = SkyBlue,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
      }
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (!prefs.aiTeacherEnabled || prefs.offlineOnlyMode) {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = SunnyGold.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, SunnyGold),
          ) {
            Text(
              text = "Çevrimiçi Yapay Zekâ modu şu an Ebeveyn Kontrolü tarafından kapalı. Aşağıdaki konulardan çevrimdışı örnek Bilge anlatımlarını dinleyebilirsiniz.",
              style = MaterialTheme.typography.bodyMedium,
              modifier = Modifier.padding(10.dp),
            )
          }
        }

        Text("Konu Seç:", style = MaterialTheme.typography.labelLarge)
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          BilgeTopic.entries.forEach { topic ->
            FilterChip(
              selected = selectedTopic == topic,
              onClick = { selectedTopic = topic },
              label = { Text("${topic.emoji} ${topic.titleTr}") },
              modifier = Modifier.testTag("ai_topic_${topic.name.lowercase()}"),
            )
          }
        }

        Text("Hızlı Sorular:", style = MaterialTheme.typography.labelLarge)
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          starterQuestions.forEachIndexed { idx, q ->
            OutlinedButton(
              onClick = {
                questionText = q
                viewModel.askBilgeTeacher(selectedTopic, q)
              },
              modifier = Modifier.testTag("ai_starter_$idx"),
            ) {
              Text(q)
            }
          }
        }

        OutlinedTextField(
          value = questionText,
          onValueChange = { questionText = it.take(120) },
          label = { Text("Bilge'ye ne sormak istersin?") },
          singleLine = false,
          maxLines = 2,
          modifier = Modifier.fillMaxWidth().testTag("ai_question_input"),
        )

        Button(
          onClick = {
            val q = questionText.ifBlank { "${selectedTopic.titleTr} hakkında kısa bilgi ver" }
            viewModel.askBilgeTeacher(selectedTopic, q)
          },
          colors = ButtonDefaults.buttonColors(containerColor = SpaceIndigo),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("ai_ask_submit_button"),
        ) {
          Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null)
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (prefs.aiTeacherEnabled && !prefs.offlineOnlyMode) "Bilge'ye Sor" else "Çevrimdışı Örneği Dinle")
        }

        when (val state = aiState) {
          AiTeacherState.Idle -> Unit
          AiTeacherState.Loading -> {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              CircularProgressIndicator(strokeWidth = 3.dp)
              Text("Bilge düşünüyor...", style = MaterialTheme.typography.bodyMedium)
            }
          }
          is AiTeacherState.Streaming -> {
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = SkyBlue.copy(alpha = 0.1f),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(state.text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(12.dp))
            }
          }
          is AiTeacherState.Success -> {
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = DinoEmerald.copy(alpha = 0.12f),
              border = BorderStroke(1.5.dp, DinoEmerald),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (state.isOfflineFallback) {
                  Text(
                    text = "Çevrimdışı Rehber Anlatımı",
                    style = MaterialTheme.typography.labelMedium,
                    color = DinoEmerald,
                    fontWeight = FontWeight.Bold,
                  )
                }
                Text(state.text, style = MaterialTheme.typography.bodyLarge)
                TextButton(onClick = { viewModel.speak(state.text) }) {
                  Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Tekrar Seslendir")
                }
              }
            }
          }
          is AiTeacherState.Error -> {
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = RocketCoral.copy(alpha = 0.12f),
              border = BorderStroke(1.5.dp, RocketCoral),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = state.message,
                style = MaterialTheme.typography.bodyMedium,
                color = RocketCoral,
                modifier = Modifier.padding(12.dp),
              )
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(
        onClick = {
          viewModel.resetAiState()
          onDismiss()
        },
        modifier = Modifier.testTag("ai_dialog_close_button"),
      ) {
        Text("Kapat")
      }
    },
  )
}
