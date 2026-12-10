package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Save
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
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.SoundEffectType
import com.example.ui.components.BilgeMascotSpeechBanner
import com.example.ui.components.ConfettiCelebrationOverlay
import com.example.ui.components.GameTopBar
import com.example.ui.theme.DinoEmerald
import com.example.ui.theme.RocketCoral
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SpaceIndigo
import com.example.ui.theme.SunnyGold
import com.example.viewmodel.MainViewModel
import kotlinx.coroutines.delay

private data class DrawStroke(
  val points: List<Offset>,
  val color: Color,
  val widthPx: Float,
)

private enum class ColoringTemplate(val labelTr: String, val ghostText: String) {
  FREE("Serbest Çizim", ""),
  LETTER_A("Harf Boyama (A)", "A"),
  NUMBER_3("Sayı Boyama (3)", "3"),
  STAR("Yıldız Şekli", "★"),
  MOSQUE("Cami & Hilal", "🕌"),
  CAT("Sevimli Kedi", "🐱"),
}

@Composable
fun ArtStudioScreen(
  viewModel: MainViewModel,
  onBack: () -> Unit,
) {
  val stars by viewModel.totalStars.collectAsStateWithLifecycle()
  val artworks by viewModel.artworks.collectAsStateWithLifecycle()
  val caption by viewModel.currentCaption.collectAsStateWithLifecycle()

  val palette = listOf(
    RocketCoral,
    SunnyGold,
    DinoEmerald,
    SkyBlue,
    SpaceIndigo,
    Color(0xFF9C27B0),
    Color(0xFF795548),
    Color(0xFF212121),
  )

  var activeColor by remember { mutableStateOf(SkyBlue) }
  var brushWidth by remember { mutableFloatStateOf(16f) }
  var selectedTemplate by remember { mutableStateOf(ColoringTemplate.STAR) }
  val strokes = remember { mutableStateListOf<DrawStroke>() }
  var activePoints by remember { mutableStateOf<List<Offset>>(emptyList()) }
  var showConfetti by remember { mutableStateOf(false) }

  LaunchedEffect(Unit) {
    viewModel.setActiveDomain("ART")
    viewModel.speak("Boyama ve sanat atölyesine hoş geldin! Rengini seç, şablonu boya ve resmini kaydet!")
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
        title = "Boyama ve Sanat",
        stars = stars,
        onBack = {
          viewModel.playSfx(SoundEffectType.TICK)
          onBack()
        },
        onSpeakPrompt = { viewModel.speak("Harika resimler çizip kaydedebilirsin!") },
        accentColor = RocketCoral,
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
          accentColor = RocketCoral,
        )

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          ColoringTemplate.entries.forEach { tpl ->
            FilterChip(
              selected = selectedTemplate == tpl,
              onClick = {
                selectedTemplate = tpl
                viewModel.playSfx(SoundEffectType.TICK)
                viewModel.speak(tpl.labelTr)
              },
              label = { Text(tpl.labelTr) },
            )
          }
        }

        // Drawing Canvas
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .height(320.dp),
          shape = RoundedCornerShape(26.dp),
          color = Color.White,
          border = BorderStroke(3.dp, activeColor),
          shadowElevation = 6.dp,
        ) {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (selectedTemplate.ghostText.isNotEmpty()) {
              Text(
                text = selectedTemplate.ghostText,
                fontSize = 170.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black.copy(alpha = 0.10f),
              )
            }
            Canvas(
              modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(26.dp))
                .pointerInput(activeColor, brushWidth) {
                  detectDragGestures(
                    onDragStart = { start -> activePoints = listOf(start) },
                    onDrag = { change, _ ->
                      change.consume()
                      activePoints = activePoints + change.position
                    },
                    onDragEnd = {
                      if (activePoints.size > 1) {
                        strokes.add(DrawStroke(activePoints, activeColor, brushWidth))
                      }
                      activePoints = emptyList()
                    },
                  )
                }
                .testTag("art_drawing_canvas"),
            ) {
              val all = strokes + if (activePoints.size > 1) listOf(DrawStroke(activePoints, activeColor, brushWidth)) else emptyList()
              all.forEach { s ->
                val path = Path().apply {
                  moveTo(s.points.first().x, s.points.first().y)
                  for (i in 1 until s.points.size) lineTo(s.points[i].x, s.points[i].y)
                }
                drawPath(
                  path = path,
                  color = s.color,
                  style = Stroke(width = s.widthPx, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
              }
            }
          }
        }

        // Color Palette Row
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          palette.forEach { color ->
            val selected = color == activeColor
            Box(
              modifier = Modifier
                .size(if (selected) 46.dp else 38.dp)
                .clip(CircleShape)
                .background(color)
                .border(
                  width = if (selected) 4.dp else 2.dp,
                  color = if (selected) SunnyGold else Color.White,
                  shape = CircleShape,
                )
                .clickable {
                  activeColor = color
                  viewModel.playSfx(SoundEffectType.POP)
                },
            )
          }
        }

        // Brush Sizes + Controls
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          listOf(10f to "İnce", 18f to "Orta", 28f to "Kalın").forEach { (w, lbl) ->
            FilterChip(
              selected = brushWidth == w,
              onClick = { brushWidth = w },
              label = { Text(lbl) },
            )
          }
          Spacer(modifier = Modifier.weight(1f))
          OutlinedButton(
            onClick = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) },
          ) {
            Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Geri Al")
          }
          OutlinedButton(
            onClick = { strokes.clear() },
          ) {
            Icon(Icons.Rounded.Delete, contentDescription = "Temizle")
          }
        }

        Button(
          onClick = {
            if (strokes.isNotEmpty()) {
              val serialized = strokes.joinToString(";") { st ->
                val pts = st.points.joinToString(",") { "${it.x.toInt()}:${it.y.toInt()}" }
                "${st.color.toArgb()}|${st.widthPx.toInt()}|$pts"
              }
              viewModel.saveArtwork("${selectedTemplate.labelTr} #${artworks.size + 1}", selectedTemplate.name, serialized)
              viewModel.recordProgress("art_save_${System.currentTimeMillis()}", "ART", "Dijital Resim", 2)
              showConfetti = true
              viewModel.playSfx(SoundEffectType.CELEBRATE)
              viewModel.speak("Harika bir eser! Resmini cihazına kaydettik!")
            } else {
              viewModel.speak("Önce biraz boyama yapalım!")
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = DinoEmerald),
          shape = RoundedCornerShape(18.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("save_artwork_button"),
        ) {
          Icon(Icons.Rounded.Save, contentDescription = null)
          Spacer(modifier = Modifier.width(8.dp))
          Text("Resmi Kaydet (${artworks.size} Kayıtlı)", style = MaterialTheme.typography.labelLarge)
        }

        Spacer(modifier = Modifier.height(24.dp))
      }
    }

    ConfettiCelebrationOverlay(visible = showConfetti)
  }
}
