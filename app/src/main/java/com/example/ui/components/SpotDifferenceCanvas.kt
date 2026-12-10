package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.data.DifferenceSpot
import com.example.data.SpotSceneType
import com.example.ui.theme.DinoEmerald
import com.example.ui.theme.SunnyGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SpotDifferencePictureCard(
  badgeLabel: String,
  sceneType: SpotSceneType,
  isModified: Boolean,
  activeDifferences: List<DifferenceSpot>,
  foundIds: Set<String>,
  hintSpotId: String?,
  wrongTapNorm: Offset?,
  onTapNormalized: (Float, Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  val activeDiffIds = activeDifferences.map { it.id }.toSet()
  val infiniteTransition = rememberInfiniteTransition(label = "hint_pulse")
  val hintPulse by infiniteTransition.animateFloat(
    initialValue = 0.85f,
    targetValue = 1.2f,
    animationSpec = infiniteRepeatable(
      animation = tween(650, easing = LinearEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "hint_scale",
  )

  Surface(
    modifier = modifier.aspectRatio(1.48f),
    shape = RoundedCornerShape(22.dp),
    border = BorderStroke(2.5.dp, if (isModified) SunnyGold else Color(0xFF42A5F5)),
    shadowElevation = 5.dp,
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      Canvas(
        modifier = Modifier
          .fillMaxSize()
          .pointerInput(sceneType, isModified, activeDifferences) {
            detectTapGestures { offset ->
              if (size.width > 0 && size.height > 0) {
                onTapNormalized(
                  (offset.x / size.width.toFloat()).coerceIn(0f, 1f),
                  (offset.y / size.height.toFloat()).coerceIn(0f, 1f),
                )
              }
            }
          },
      ) {
        when (sceneType) {
          SpotSceneType.SPACE_ADVENTURE -> drawSpaceScene(isModified, activeDiffIds)
          SpotSceneType.DINO_VALLEY -> drawDinoScene(isModified, activeDiffIds)
          SpotSceneType.CONSTRUCTION_SITE -> drawConstructionScene(isModified, activeDiffIds)
          SpotSceneType.SUBMARINE_SEA -> drawSubmarineScene(isModified, activeDiffIds)
        }

        // Draw found markers
        activeDifferences.forEach { spot ->
          val center = Offset(spot.normX * size.width, spot.normY * size.height)
          val radius = spot.normRadius * minOf(size.width, size.height) * 0.9f
          if (foundIds.contains(spot.id)) {
            drawCircle(
              color = DinoEmerald.copy(alpha = 0.25f),
              radius = radius,
              center = center,
            )
            drawCircle(
              color = DinoEmerald,
              radius = radius,
              center = center,
              style = Stroke(width = 4.dp.toPx()),
            )
          } else if (hintSpotId == spot.id) {
            drawCircle(
              color = SunnyGold,
              radius = radius * hintPulse,
              center = center,
              style = Stroke(width = 4.dp.toPx()),
            )
          }
        }

        // Draw wrong tap gentle indicator
        wrongTapNorm?.let { pt ->
          drawCircle(
            color = Color(0xFFFF5A36).copy(alpha = 0.55f),
            radius = 16.dp.toPx(),
            center = Offset(pt.x * size.width, pt.y * size.height),
            style = Stroke(width = 3.dp.toPx()),
          )
        }
      }

      Surface(
        modifier = Modifier
          .align(Alignment.TopStart)
          .padding(10.dp),
        shape = RoundedCornerShape(50),
        color = Color.Black.copy(alpha = 0.55f),
      ) {
        Text(
          text = badgeLabel,
          style = MaterialTheme.typography.labelMedium,
          color = Color.White,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
      }
    }
  }
}

private fun DrawScope.drawStar(center: Offset, outerR: Float, innerR: Float, color: Color) {
  val path = Path()
  for (i in 0 until 10) {
    val angle = -PI / 2.0 + i * PI / 5.0
    val r = if (i % 2 == 0) outerR else innerR
    val x = center.x + (cos(angle) * r).toFloat()
    val y = center.y + (sin(angle) * r).toFloat()
    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
  }
  path.close()
  drawPath(path, color = color)
}

private fun DrawScope.drawSpaceScene(isModified: Boolean, diffs: Set<String>) {
  val w = size.width
  val h = size.height
  drawRect(
    brush = Brush.verticalGradient(listOf(Color(0xFF1A237E), Color(0xFF3949AB))),
  )

  // Background tiny stars
  listOf(
    Offset(0.10f * w, 0.16f * h),
    Offset(0.45f * w, 0.14f * h),
    Offset(0.64f * w, 0.18f * h),
    Offset(0.88f * w, 0.65f * h),
    Offset(0.12f * w, 0.45f * h),
    Offset(0.85f * w, 0.85f * h),
  ).forEach {
    drawCircle(Color.White.copy(alpha = 0.85f), radius = 3.dp.toPx(), center = it)
  }

  // Diff sp_1: Big Golden Star at (0.28, 0.25)
  val showBigStar = !(isModified && diffs.contains("sp_1"))
  if (showBigStar) {
    drawStar(Offset(0.28f * w, 0.25f * h), outerR = 0.085f * h, innerR = 0.038f * h, color = Color(0xFFFFD54F))
  }

  // Diff sp_3: Ringed Planet at (0.78, 0.28)
  val planetCenter = Offset(0.78f * w, 0.28f * h)
  val planetColor = if (isModified && diffs.contains("sp_3")) Color(0xFF4DD0E1) else Color(0xFFFF8A65)
  drawCircle(planetColor, radius = 0.10f * h, center = planetCenter)
  if (!(isModified && diffs.contains("sp_3"))) {
    rotate(-20f, pivot = planetCenter) {
      drawOval(
        color = Color(0xFFFFE082),
        topLeft = Offset(planetCenter.x - 0.17f * h, planetCenter.y - 0.035f * h),
        size = Size(0.34f * h, 0.07f * h),
        style = Stroke(width = 4.dp.toPx()),
      )
    }
  }

  // Diff sp_5: Moon at (0.18, 0.74)
  val moonCenter = Offset(0.18f * w, 0.74f * h)
  if (!(isModified && diffs.contains("sp_5"))) {
    drawCircle(Color(0xFFE0E0E0), radius = 0.09f * h, center = moonCenter)
    drawCircle(Color(0xFFBDBDBD), radius = 0.02f * h, center = Offset(moonCenter.x - 0.03f * h, moonCenter.y - 0.02f * h))
    drawCircle(Color(0xFFBDBDBD), radius = 0.015f * h, center = Offset(moonCenter.x + 0.03f * h, moonCenter.y + 0.03f * h))
  } else {
    // Green friendly UFO instead of Moon
    drawOval(Color(0xFF66BB6A), topLeft = Offset(moonCenter.x - 0.11f * h, moonCenter.y - 0.03f * h), size = Size(0.22f * h, 0.07f * h))
    drawCircle(Color(0xFF81D4FA), radius = 0.05f * h, center = Offset(moonCenter.x, moonCenter.y - 0.03f * h))
  }

  // Rocket in Center (0.50, 0.54)
  val rx = 0.50f * w
  val ry = 0.54f * h
  // Diff sp_4: Exhaust Flame at (0.50, 0.84)
  val flamePath = Path().apply {
    moveTo(rx - 0.05f * w, ry + 0.17f * h)
    if (isModified && diffs.contains("sp_4")) {
      lineTo(rx, ry + 0.25f * h)
    } else {
      lineTo(rx, ry + 0.35f * h)
    }
    lineTo(rx + 0.05f * w, ry + 0.17f * h)
    close()
  }
  drawPath(flamePath, color = if (isModified && diffs.contains("sp_4")) Color(0xFF4FC3F7) else Color(0xFFFF9800))

  // Rocket Fins
  val leftFin = Path().apply {
    moveTo(rx - 0.07f * w, ry + 0.08f * h)
    lineTo(rx - 0.14f * w, ry + 0.20f * h)
    lineTo(rx - 0.05f * w, ry + 0.17f * h)
    close()
  }
  val rightFin = Path().apply {
    moveTo(rx + 0.07f * w, ry + 0.08f * h)
    lineTo(rx + 0.14f * w, ry + 0.20f * h)
    lineTo(rx + 0.05f * w, ry + 0.17f * h)
    close()
  }
  drawPath(leftFin, Color(0xFFE53935))
  drawPath(rightFin, Color(0xFFE53935))

  // Rocket Body
  drawOval(
    color = Color(0xFFF5F5F5),
    topLeft = Offset(rx - 0.08f * w, ry - 0.22f * h),
    size = Size(0.16f * w, 0.40f * h),
  )
  // Rocket Nose Cone
  val nose = Path().apply {
    moveTo(rx, ry - 0.26f * h)
    lineTo(rx - 0.06f * w, ry - 0.13f * h)
    lineTo(rx + 0.06f * w, ry - 0.13f * h)
    close()
  }
  drawPath(nose, Color(0xFFE53935))

  // Diff sp_2: Rocket Window at (0.50, 0.53)
  val winCenter = Offset(rx, 0.53f * h)
  drawCircle(Color(0xFF455A64), radius = 0.065f * h, center = winCenter)
  val winColor = if (isModified && diffs.contains("sp_2")) Color(0xFFAEEA00) else Color(0xFF4FC3F7)
  drawCircle(winColor, radius = 0.048f * h, center = winCenter)
}

private fun DrawScope.drawDinoScene(isModified: Boolean, diffs: Set<String>) {
  val w = size.width
  val h = size.height
  drawRect(Brush.verticalGradient(listOf(Color(0xFF81D4FA), Color(0xFFE1F5FE))))

  // Green Rolling Hills
  drawOval(
    color = Color(0xFF66BB6A),
    topLeft = Offset(-0.15f * w, 0.62f * h),
    size = Size(0.85f * w, 0.55f * h),
  )
  drawOval(
    color = Color(0xFF4CAF50),
    topLeft = Offset(0.35f * w, 0.65f * h),
    size = Size(0.80f * w, 0.55f * h),
  )

  // Diff dn_1: Sun at (0.18, 0.20)
  val sunCenter = Offset(0.18f * w, 0.20f * h)
  drawCircle(
    color = if (isModified && diffs.contains("dn_1")) Color(0xFFFF7043) else Color(0xFFFFCA28),
    radius = 0.095f * h,
    center = sunCenter,
  )
  if (isModified && diffs.contains("dn_1")) {
    // Sunglasses on sun!
    drawRect(Color(0xFF212121), topLeft = Offset(sunCenter.x - 0.06f * h, sunCenter.y - 0.02f * h), size = Size(0.05f * h, 0.03f * h))
    drawRect(Color(0xFF212121), topLeft = Offset(sunCenter.x + 0.01f * h, sunCenter.y - 0.02f * h), size = Size(0.05f * h, 0.03f * h))
  }

  // Diff dn_2: Cloud at (0.54, 0.22)
  if (!(isModified && diffs.contains("dn_2"))) {
    drawCircle(Color.White, radius = 0.065f * h, center = Offset(0.50f * w, 0.22f * h))
    drawCircle(Color.White, radius = 0.08f * h, center = Offset(0.55f * w, 0.19f * h))
    drawCircle(Color.White, radius = 0.06f * h, center = Offset(0.60f * w, 0.22f * h))
  }

  // Volcano at right (0.80, 0.58)
  val volcano = Path().apply {
    moveTo(0.66f * w, 0.72f * h)
    lineTo(0.76f * w, 0.45f * h)
    lineTo(0.84f * w, 0.45f * h)
    lineTo(0.95f * w, 0.72f * h)
    close()
  }
  drawPath(volcano, Color(0xFF795548))
  // Diff dn_5: Volcano smoke/lava at (0.80, 0.38)
  if (isModified && diffs.contains("dn_5")) {
    drawCircle(Color(0xFFFF5722), radius = 0.055f * h, center = Offset(0.80f * w, 0.40f * h))
  } else {
    drawCircle(Color(0xFFCFD8DC), radius = 0.05f * h, center = Offset(0.79f * w, 0.37f * h))
    drawCircle(Color(0xFFECEFF1), radius = 0.06f * h, center = Offset(0.83f * w, 0.32f * h))
  }

  // Cute Green Dino at (0.34, 0.64)
  val dx = 0.34f * w
  val dy = 0.66f * h
  // Tail
  val tail = Path().apply {
    moveTo(dx - 0.06f * w, dy + 0.02f * h)
    lineTo(dx - 0.20f * w, dy + 0.10f * h)
    lineTo(dx - 0.06f * w, dy + 0.12f * h)
    close()
  }
  drawPath(tail, Color(0xFF2E7D32))
  // Diff dn_3: Back spikes
  val spikeColor = if (isModified && diffs.contains("dn_3")) Color(0xFFAB47BC) else Color(0xFFFF9800)
  for (i in 0..2) {
    val sx = dx - 0.06f * w + i * 0.04f * w
    val sy = dy - 0.06f * h - i * 0.02f * h
    val spike = Path().apply {
      moveTo(sx - 0.015f * w, sy + 0.04f * h)
      lineTo(sx, sy - 0.03f * h)
      lineTo(sx + 0.015f * w, sy + 0.04f * h)
      close()
    }
    drawPath(spike, spikeColor)
  }
  // Body + Head
  drawOval(Color(0xFF43A047), topLeft = Offset(dx - 0.09f * w, dy - 0.05f * h), size = Size(0.18f * w, 0.22f * h))
  drawCircle(Color(0xFF43A047), radius = 0.09f * h, center = Offset(dx + 0.06f * w, dy - 0.13f * h))
  drawCircle(Color.White, radius = 0.022f * h, center = Offset(dx + 0.085f * w, dy - 0.145f * h))
  drawCircle(Color.Black, radius = 0.012f * h, center = Offset(dx + 0.088f * w, dy - 0.145f * h))

  // Diff dn_4: Dino Egg at (0.78, 0.72)
  val ex = 0.78f * w
  val ey = 0.73f * h
  drawOval(Color(0xFFFFF8E1), topLeft = Offset(ex - 0.045f * w, ey - 0.09f * h), size = Size(0.09f * w, 0.16f * h))
  if (isModified && diffs.contains("dn_4")) {
    drawCircle(Color(0xFF29B6F6), radius = 0.025f * h, center = Offset(ex, ey - 0.01f * h))
  } else {
    drawCircle(Color(0xFFEF5350), radius = 0.02f * h, center = Offset(ex - 0.015f * w, ey - 0.02f * h))
    drawCircle(Color(0xFFEF5350), radius = 0.016f * h, center = Offset(ex + 0.015f * w, ey + 0.02f * h))
  }
}

private fun DrawScope.drawConstructionScene(isModified: Boolean, diffs: Set<String>) {
  val w = size.width
  val h = size.height
  drawRect(Brush.verticalGradient(listOf(Color(0xFF90CAF9), Color(0xFFE3F2FD))))
  // Road
  drawRect(Color(0xFF78909C), topLeft = Offset(0f, 0.68f * h), size = Size(w, 0.32f * h))
  drawRect(Color(0xFFFFEE58), topLeft = Offset(0.08f * w, 0.83f * h), size = Size(0.16f * w, 0.025f * h))
  drawRect(Color(0xFFFFEE58), topLeft = Offset(0.42f * w, 0.83f * h), size = Size(0.16f * w, 0.025f * h))

  // Diff cn_4: Sun at (0.78, 0.22)
  val sunC = Offset(0.78f * w, 0.22f * h)
  drawCircle(if (isModified && diffs.contains("cn_4")) Color(0xFFFF8A65) else Color(0xFFFFD54F), radius = 0.095f * h, center = sunC)

  // Diff cn_5: Balloon / Bird at (0.16, 0.24)
  if (!(isModified && diffs.contains("cn_5"))) {
    drawCircle(Color(0xFFEF5350), radius = 0.07f * h, center = Offset(0.16f * w, 0.22f * h))
    drawLine(Color(0xFF455A64), Offset(0.16f * w, 0.29f * h), Offset(0.16f * w, 0.39f * h), strokeWidth = 2.dp.toPx())
  }

  // Yellow Dump Truck
  // Cabin
  drawRoundRect(
    color = Color(0xFFFFB300),
    topLeft = Offset(0.24f * w, 0.47f * h),
    size = Size(0.14f * w, 0.20f * h),
    cornerRadius = CornerRadius(12.dp.toPx()),
  )
  drawRoundRect(
    color = Color(0xFFB3E5FC),
    topLeft = Offset(0.26f * w, 0.50f * h),
    size = Size(0.08f * w, 0.09f * h),
    cornerRadius = CornerRadius(6.dp.toPx()),
  )
  // Diff cn_2: Roof Beacon at (0.32, 0.46)
  if (!(isModified && diffs.contains("cn_2"))) {
    drawCircle(Color(0xFFFF5722), radius = 0.032f * h, center = Offset(0.32f * w, 0.45f * h))
  } else {
    drawCircle(Color(0xFF29B6F6), radius = 0.032f * h, center = Offset(0.32f * w, 0.45f * h))
  }

  // Dump Bed
  drawRoundRect(
    color = Color(0xFFFFCA28),
    topLeft = Offset(0.39f * w, 0.42f * h),
    size = Size(0.24f * w, 0.22f * h),
    cornerRadius = CornerRadius(8.dp.toPx()),
  )
  // Wheels
  drawCircle(Color(0xFF263238), radius = 0.075f * h, center = Offset(0.31f * w, 0.68f * h))
  drawCircle(Color(0xFFFFD54F), radius = 0.035f * h, center = Offset(0.31f * w, 0.68f * h))

  // Diff cn_1: Rear Wheel at (0.42..0.54, 0.68) -> placed near (0.45, 0.66)
  val rearWheelC = Offset(0.50f * w, 0.68f * h)
  drawCircle(Color(0xFF263238), radius = 0.075f * h, center = rearWheelC)
  val hubColor = if (isModified && diffs.contains("cn_1")) Color(0xFFEF5350) else Color(0xFFFFD54F)
  drawCircle(hubColor, radius = 0.035f * h, center = rearWheelC)

  // Diff cn_3: Traffic Cone at (0.77, 0.72)
  if (!(isModified && diffs.contains("cn_3"))) {
    val cone = Path().apply {
      moveTo(0.77f * w, 0.58f * h)
      lineTo(0.72f * w, 0.78f * h)
      lineTo(0.82f * w, 0.78f * h)
      close()
    }
    drawPath(cone, Color(0xFFFF5722))
    drawRect(Color.White, topLeft = Offset(0.745f * w, 0.68f * h), size = Size(0.05f * w, 0.025f * h))
  }
}

private fun DrawScope.drawSubmarineScene(isModified: Boolean, diffs: Set<String>) {
  val w = size.width
  val h = size.height
  drawRect(Brush.verticalGradient(listOf(Color(0xFF0288D1), Color(0xFF01579B))))
  // Seafloor Sand
  drawRect(Color(0xFFFFE082), topLeft = Offset(0f, 0.80f * h), size = Size(w, 0.20f * h))

  // Diff sb_1: Periscope at (0.48, 0.40)
  if (!(isModified && diffs.contains("sb_1"))) {
    drawRect(Color(0xFFFFA000), topLeft = Offset(0.47f * w, 0.36f * h), size = Size(0.025f * w, 0.14f * h))
    drawRect(Color(0xFFFFA000), topLeft = Offset(0.47f * w, 0.35f * h), size = Size(0.06f * w, 0.03f * h))
  }

  // Submarine Body
  drawRoundRect(
    color = Color(0xFFFFCA28),
    topLeft = Offset(0.32f * w, 0.48f * h),
    size = Size(0.34f * w, 0.24f * h),
    cornerRadius = CornerRadius(60.dp.toPx()),
  )
  // Submarine Windows
  drawCircle(Color(0xFF81D4FA), radius = 0.045f * h, center = Offset(0.42f * w, 0.60f * h))
  // Diff sb_2: Second Window at (0.54, 0.60)
  val win2Color = if (isModified && diffs.contains("sb_2")) Color(0xFF66BB6A) else Color(0xFF81D4FA)
  drawCircle(win2Color, radius = 0.045f * h, center = Offset(0.54f * w, 0.60f * h))

  // Diff sb_3: Fish at (0.20, 0.30)
  val fishColor = if (isModified && diffs.contains("sb_3")) Color(0xFFBA68C8) else Color(0xFFFF7043)
  drawOval(fishColor, topLeft = Offset(0.14f * w, 0.26f * h), size = Size(0.11f * w, 0.09f * h))
  val fTail = Path().apply {
    moveTo(0.14f * w, 0.305f * h)
    lineTo(0.10f * w, 0.26f * h)
    lineTo(0.10f * w, 0.35f * h)
    close()
  }
  drawPath(fTail, fishColor)

  // Diff sb_4: Starfish at (0.80, 0.76)
  if (!(isModified && diffs.contains("sb_4"))) {
    drawStar(Offset(0.80f * w, 0.78f * h), outerR = 0.065f * h, innerR = 0.03f * h, color = Color(0xFFFF4081))
  }

  // Diff sb_5: Bubbles at (0.76, 0.28)
  if (!(isModified && diffs.contains("sb_5"))) {
    drawCircle(Color.White.copy(alpha = 0.65f), radius = 0.035f * h, center = Offset(0.75f * w, 0.26f * h))
    drawCircle(Color.White.copy(alpha = 0.65f), radius = 0.025f * h, center = Offset(0.79f * w, 0.34f * h))
    drawCircle(Color.White.copy(alpha = 0.65f), radius = 0.02f * h, center = Offset(0.73f * w, 0.36f * h))
  }
}
