package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ComicInkBlack
import com.example.ui.theme.JourneyTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

sealed interface CelebrationEvent {
    val key: Long

    data class StreakUp(
        val fromStreak: Int,
        val toStreak: Int,
        override val key: Long = System.nanoTime()
    ) : CelebrationEvent

    data class ProgressUp(
        val label: String,
        val fromPercent: Int,
        val toPercent: Int,
        override val key: Long = System.nanoTime()
    ) : CelebrationEvent
}

/**
 * Smoothly rolls a percentage from its previous value to the new value with a crisp spring pop on increase.
 */
@Composable
fun AnimatedPercentText(
    percent: Int,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    suffix: String = "%"
) {
    val animatedValue by animateIntAsState(
        targetValue = percent,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "percent_roll"
    )
    var previousTarget by remember { mutableIntStateOf(percent) }
    val popScale = remember { Animatable(1f) }

    LaunchedEffect(percent) {
        if (percent > previousTarget) {
            popScale.snapTo(1f)
            popScale.animateTo(
                targetValue = 1.24f,
                animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessHigh)
            )
            popScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium)
            )
        }
        previousTarget = percent
    }

    Text(
        text = "$animatedValue$suffix",
        style = style,
        color = color,
        modifier = modifier.graphicsLayer {
            scaleX = popScale.value
            scaleY = popScale.value
        }
    )
}

/**
 * Smoothly rolls integer counts (e.g., completed topics) with a subtle bounce when increasing.
 */
@Composable
fun AnimatedCountText(
    count: Int,
    formatter: (Int) -> String = { it.toString() },
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier
) {
    val animatedValue by animateIntAsState(
        targetValue = count,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "count_roll"
    )
    var previousTarget by remember { mutableIntStateOf(count) }
    val popScale = remember { Animatable(1f) }

    LaunchedEffect(count) {
        if (count > previousTarget) {
            popScale.snapTo(1f)
            popScale.animateTo(1.16f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessHigh))
            popScale.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium))
        }
        previousTarget = count
    }

    Text(
        text = formatter(animatedValue),
        style = style,
        color = color,
        modifier = modifier.graphicsLayer {
            scaleX = popScale.value
            scaleY = popScale.value
        }
    )
}

/**
 * Duolingo-style alive fire icon that gently flickers when active and bounces on streak increment.
 */
@Composable
fun AnimatedFireIcon(
    streakCount: Int,
    isActiveToday: Boolean,
    tint: Color,
    size: Dp = 16.dp,
    contentDescription: String = "Daily activity streak",
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "flame_flicker")
    val flickerScale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = if (streakCount > 0 && isActiveToday) 1.14f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 720, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flame_scale"
    )
    val flickerTilt by infinite.animateFloat(
        initialValue = if (streakCount > 0 && isActiveToday) -5f else 0f,
        targetValue = if (streakCount > 0 && isActiveToday) 5f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 840, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flame_tilt"
    )
    var prevStreak by remember { mutableIntStateOf(streakCount) }
    val burstScale = remember { Animatable(1f) }

    LaunchedEffect(streakCount) {
        if (streakCount > prevStreak) {
            burstScale.snapTo(0.85f)
            burstScale.animateTo(1.45f, spring(dampingRatio = 0.35f, stiffness = Spring.StiffnessMedium))
            burstScale.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium))
        }
        prevStreak = streakCount
    }

    Icon(
        imageVector = Icons.Rounded.LocalFireDepartment,
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier
            .size(size)
            .graphicsLayer {
                val s = flickerScale * burstScale.value
                scaleX = s
                scaleY = s
                rotationZ = flickerTilt
            }
    )
}

/**
 * Floating non-blocking celebration pill with radial comic fire/sparkle burst overlay.
 */
@Composable
fun CelebrationBannerOverlay(
    event: CelebrationEvent?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = JourneyTheme.extraColors
    val burstProgress = remember { Animatable(0f) }
    val badgeBounce = remember { Animatable(0.6f) }

    LaunchedEffect(event?.key) {
        if (event != null) {
            burstProgress.snapTo(0f)
            badgeBounce.snapTo(0.55f)
            launch {
                burstProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 780, easing = FastOutSlowInEasing)
                )
            }
            launch {
                badgeBounce.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMedium)
                )
            }
            delay(2300L)
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = event != null,
        enter = slideInVertically(
            initialOffsetY = { -it },
            animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium)
        ) + fadeIn(tween(180)) + scaleIn(initialScale = 0.85f),
        exit = slideOutVertically(
            targetOffsetY = { -it },
            animationSpec = tween(220)
        ) + fadeOut(tween(180)) + scaleOut(targetScale = 0.9f),
        modifier = modifier
    ) {
        event?.let { current ->
            val isStreak = current is CelebrationEvent.StreakUp
            val accentBg = if (isStreak) extra.highlightYellow else extra.badgeCyan
            val particleColors = remember(isStreak) {
                if (isStreak) {
                    listOf(
                        Color(0xFFFF6B35),
                        Color(0xFFFFD60A),
                        Color(0xFFF25C54),
                        Color(0xFF58C054)
                    )
                } else {
                    listOf(
                        Color(0xFF6ED4E6),
                        Color(0xFFFFD60A),
                        Color(0xFF58C054),
                        Color(0xFFF7A8C4)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                // Radial comic confetti / spark burst behind banner
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp)
                ) {
                    val p = burstProgress.value
                    if (p > 0f && p < 1f) {
                        val center = Offset(size.width / 2f, size.height * 0.42f)
                        val count = 16
                        val alpha = (1f - p).coerceIn(0f, 1f)
                        for (i in 0 until count) {
                            val angle = (2.0 * PI * i / count) + (if (i % 2 == 0) 0.1 else -0.1)
                            val radius = (38.dp.toPx() + 92.dp.toPx() * p) * (if (i % 2 == 0) 1f else 0.72f)
                            val pos = Offset(
                                x = center.x + (cos(angle) * radius).toFloat(),
                                y = center.y + (sin(angle) * radius * 0.55f).toFloat()
                            )
                            val dotR = (5.5.dp.toPx() * (1f - p * 0.55f)).coerceAtLeast(1.5f)
                            val col = particleColors[i % particleColors.size]
                            drawCircle(
                                color = ComicInkBlack.copy(alpha = alpha * 0.85f),
                                radius = dotR + 1.4.dp.toPx(),
                                center = pos
                            )
                            drawCircle(
                                color = col.copy(alpha = alpha),
                                radius = dotR,
                                center = pos
                            )
                        }
                    }
                }

                // Crisp comic hard-shadow celebration pill
                Box(
                    modifier = Modifier
                        .padding(end = 3.dp, bottom = 3.dp)
                        .graphicsLayer {
                            scaleX = badgeBounce.value
                            scaleY = badgeBounce.value
                        }
                        .clickable { onDismiss() }
                ) {
                    Surface(
                        modifier = Modifier
                            .matchParentSize()
                            .offset(x = 3.dp, y = 3.dp),
                        shape = RoundedCornerShape(50),
                        color = extra.hardShadow
                    ) {}
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = accentBg,
                        border = BorderStroke(2.dp, extra.inkStroke)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Surface(
                                modifier = Modifier.size(32.dp),
                                shape = CircleShape,
                                color = if (isStreak) Color(0xFFFF6B35) else Color(0xFF58C054),
                                border = BorderStroke(1.6.dp, extra.inkStroke)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isStreak) {
                                            Icons.Rounded.LocalFireDepartment
                                        } else {
                                            Icons.Rounded.AutoAwesome
                                        },
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                when (current) {
                                    is CelebrationEvent.StreakUp -> {
                                        Text(
                                            text = "STREAK +1!",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = ComicInkBlack
                                        )
                                        Text(
                                            text = "${current.fromStreak}d → ${current.toStreak}d active streak",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = ComicInkBlack.copy(alpha = 0.82f)
                                        )
                                    }

                                    is CelebrationEvent.ProgressUp -> {
                                        val delta = current.toPercent - current.fromPercent
                                        Text(
                                            text = "${current.label} +$delta%",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = ComicInkBlack
                                        )
                                        AnimatedPercentFromTo(
                                            fromPercent = current.fromPercent,
                                            toPercent = current.toPercent,
                                            color = ComicInkBlack.copy(alpha = 0.84f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimatedPercentFromTo(
    fromPercent: Int,
    toPercent: Int,
    color: Color
) {
    val anim = remember(fromPercent, toPercent) { Animatable(fromPercent.toFloat()) }
    LaunchedEffect(fromPercent, toPercent) {
        anim.snapTo(fromPercent.toFloat())
        delay(120L)
        anim.animateTo(
            targetValue = toPercent.toFloat(),
            animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing)
        )
    }
    Text(
        text = "$fromPercent% → ${anim.value.toInt()}%",
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        color = color
    )
}
