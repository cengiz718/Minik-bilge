package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DinoEmerald
import com.example.ui.theme.RocketCoral
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SpaceIndigo
import com.example.ui.theme.SunnyGold
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun BouncySurfaceCard(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  containerColor: Color = MaterialTheme.colorScheme.surface,
  borderColor: Color = MaterialTheme.colorScheme.outline,
  content: @Composable () -> Unit,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val isFocused by interactionSource.collectIsFocusedAsState()
  val scale by animateFloatAsState(
    targetValue = when {
      isPressed -> 0.95f
      isFocused -> 1.04f // Clear TV D-Pad / focus indicator!
      else -> 1f
    },
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessMedium,
    ),
    label = "bouncy_scale",
  )

  Surface(
    onClick = onClick,
    interactionSource = interactionSource,
    modifier = modifier
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .focusable(interactionSource = interactionSource)
      .minimumInteractiveComponentSize(),
    shape = RoundedCornerShape(24.dp),
    color = containerColor,
    border = BorderStroke(
      width = if (isFocused) 4.dp else 2.5.dp,
      color = if (isFocused) SunnyGold else borderColor,
    ),
    shadowElevation = if (isFocused) 10.dp else 5.dp,
  ) {
    content()
  }
}

@Composable
fun StarCounterBadge(
  stars: Int,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(50),
    color = SunnyGold.copy(alpha = 0.22f),
    border = BorderStroke(2.dp, SunnyGold),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.Star,
        contentDescription = "Yıldızlar",
        tint = SunnyGold,
        modifier = Modifier.size(22.dp),
      )
      Text(
        text = "$stars",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}

@Composable
fun BilgeMascotSpeechBanner(
  caption: String,
  onReplayClick: () -> Unit,
  modifier: Modifier = Modifier,
  accentColor: Color = SkyBlue,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "bilge_pulse")
  val pulse by infiniteTransition.animateFloat(
    initialValue = 0.95f,
    targetValue = 1.06f,
    animationSpec = infiniteRepeatable(
      animation = tween(950, easing = LinearEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "pulse",
  )

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(22.dp))
      .clickable(onClick = onReplayClick)
      .testTag("voice_caption_banner"),
    shape = RoundedCornerShape(22.dp),
    color = accentColor.copy(alpha = 0.12f),
    border = BorderStroke(1.8.dp, accentColor.copy(alpha = 0.4f)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(44.dp)
          .graphicsLayer {
            scaleX = pulse
            scaleY = pulse
          }
          .background(accentColor, CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Text(text = "🦉", fontSize = 24.sp)
      }
      Spacer(modifier = Modifier.width(12.dp))
      Text(
        text = caption,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
        contentDescription = "Bilge'yi tekrar dinle",
        tint = accentColor,
        modifier = Modifier.size(24.dp),
      )
    }
  }
}

@Composable
fun VoiceCaptionBanner(
  caption: String,
  onReplayClick: () -> Unit,
  modifier: Modifier = Modifier,
  accentColor: Color = SkyBlue,
) {
  BilgeMascotSpeechBanner(caption, onReplayClick, modifier, accentColor)
}

@Composable
fun GameTopBar(
  title: String,
  stars: Int,
  onBack: () -> Unit,
  onSpeakPrompt: () -> Unit,
  accentColor: Color = SkyBlue,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.weight(1f),
    ) {
      Surface(
        onClick = onBack,
        modifier = Modifier
          .size(48.dp)
          .testTag("game_back_button"),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(2.dp, accentColor.copy(alpha = 0.45f)),
        shadowElevation = 3.dp,
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "Geri dön",
            tint = accentColor,
            modifier = Modifier.size(26.dp),
          )
        }
      }
      Spacer(modifier = Modifier.width(12.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      IconButton(
        onClick = onSpeakPrompt,
        modifier = Modifier
          .size(48.dp)
          .background(accentColor.copy(alpha = 0.14f), CircleShape)
          .testTag("speak_prompt_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
          contentDescription = "Sesli anlatımı dinle",
          tint = accentColor,
        )
      }
      StarCounterBadge(stars = stars)
    }
  }
}

private data class ConfettiParticle(
  val startXFrac: Float,
  val angleRad: Float,
  val speed: Float,
  val sizeDp: Float,
  val color: Color,
)

@Composable
fun ConfettiCelebrationOverlay(
  visible: Boolean,
  modifier: Modifier = Modifier,
) {
  val progress = remember { Animatable(0f) }
  val particles = remember {
    val palette = listOf(SkyBlue, SunnyGold, DinoEmerald, RocketCoral, SpaceIndigo)
    List(42) { idx ->
      val rnd = Random(idx * 37 + 13)
      ConfettiParticle(
        startXFrac = 0.15f + rnd.nextFloat() * 0.7f,
        angleRad = (rnd.nextFloat() * 140f - 160f) * (Math.PI.toFloat() / 180f),
        speed = 350f + rnd.nextFloat() * 550f,
        sizeDp = 7f + rnd.nextFloat() * 8f,
        color = palette[idx % palette.size],
      )
    }
  }

  LaunchedEffect(visible) {
    if (visible) {
      progress.snapTo(0f)
      progress.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 1500, easing = LinearEasing),
      )
    }
  }

  AnimatedVisibility(
    visible = visible,
    enter = fadeIn(tween(150)),
    exit = fadeOut(tween(300)),
    modifier = modifier.fillMaxSize(),
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val t = progress.value
      val gravity = 980f
      val alpha = (1f - t).coerceIn(0f, 1f)
      particles.forEach { p ->
        val startX = size.width * p.startXFrac
        val startY = size.height * 0.35f
        val vx = cos(p.angleRad) * p.speed
        val vy = sin(p.angleRad) * p.speed
        val x = startX + vx * t
        val y = startY + vy * t + 0.5f * gravity * t * t
        drawCircle(
          color = p.color.copy(alpha = alpha),
          radius = p.sizeDp.dp.toPx() * 0.6f,
          center = Offset(x, y),
        )
      }
    }
  }
}

@Composable
fun FloatingEmojiBadge(
  emoji: String,
  accentColor: Color,
  sizeDp: Int = 88,
  modifier: Modifier = Modifier,
) {
  val transition = rememberInfiniteTransition(label = "emoji_float")
  val floatOffset by transition.animateFloat(
    initialValue = -4f,
    targetValue = 4f,
    animationSpec = infiniteRepeatable(
      animation = tween(1400),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "float_y",
  )

  Box(
    modifier = modifier
      .size(sizeDp.dp)
      .graphicsLayer { translationY = floatOffset }
      .background(accentColor.copy(alpha = 0.14f), CircleShape),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = emoji,
      fontSize = (sizeDp * 0.52f).sp,
    )
  }
}
