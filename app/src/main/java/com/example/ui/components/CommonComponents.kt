package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.entity.TopicType
import com.example.ui.theme.JourneyTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Clean comic polka-dot page backdrop inspired by crisp editorial comic UIs.
 */
@Composable
fun ComicHalftoneBackground(
    modifier: Modifier = Modifier
) {
    val dotColor = JourneyTheme.extraColors.halftoneDot
    Canvas(modifier = modifier.fillMaxSize()) {
        val spacing = 34f
        val radius = 2.4f
        var row = 0
        var y = spacing / 2f
        while (y < size.height + spacing) {
            val xOffset = if (row % 2 == 0) 0f else spacing / 2f
            var x = xOffset + spacing / 2f
            while (x < size.width + spacing) {
                drawCircle(
                    color = dotColor,
                    radius = radius,
                    center = Offset(x, y)
                )
                x += spacing
            }
            y += spacing
            row++
        }
    }
}

/**
 * Signature playful hand-drawn comic squiggle accent (echoing the yellow brush swoosh).
 */
@Composable
fun ComicSquiggleAccent(
    color: Color = JourneyTheme.extraColors.highlightYellow,
    modifier: Modifier = Modifier.size(width = 48.dp, height = 18.dp)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(0f, h * 0.72f)
            cubicTo(w * 0.16f, h * 0.05f, w * 0.28f, h * 0.95f, w * 0.48f, h * 0.32f)
            cubicTo(w * 0.64f, h * 0.02f, w * 0.78f, h * 0.92f, w, h * 0.25f)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 4.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

/**
 * Crisp 4-point comic sparkle doodle used around hero moments.
 */
@Composable
fun ComicSparkleDoodle(
    color: Color = JourneyTheme.extraColors.highlightYellow,
    outlineColor: Color = JourneyTheme.extraColors.inkStroke,
    modifier: Modifier = Modifier.size(18.dp)
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension / 2f * 0.92f
        val inner = r * 0.32f
        val path = Path().apply {
            moveTo(cx, cy - r)
            quadraticTo(cx + inner, cy - inner, cx + r, cy)
            quadraticTo(cx + inner, cy + inner, cx, cy + r)
            quadraticTo(cx - inner, cy + inner, cx - r, cy)
            quadraticTo(cx - inner, cy - inner, cx, cy - r)
            close()
        }
        drawPath(path = path, color = color)
        drawPath(
            path = path,
            color = outlineColor,
            style = Stroke(width = 1.4.dp.toPx(), join = StrokeJoin.Round)
        )
    }
}

/**
 * Signature rounded comic-page card with crisp ink border and tight solid offset shadow.
 */
@Composable
fun JourneyCard(
    modifier: Modifier = Modifier,
    borderColor: Color = JourneyTheme.extraColors.cardBorder,
    shadowColor: Color = JourneyTheme.extraColors.hardShadow,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentPadding: Dp = 16.dp,
    shadowOffset: Dp = 3.dp,
    borderWidth: Dp = 1.8.dp,
    cornerRadius: Dp = 18.dp,
    tiltDegrees: Float = 0f,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { rotationZ = tiltDegrees }
            .padding(end = shadowOffset, bottom = shadowOffset)
    ) {
        Surface(
            modifier = Modifier
                .matchParentSize()
                .offset(x = shadowOffset, y = shadowOffset),
            shape = shape,
            color = shadowColor
        ) {}
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .let { if (onClick != null) it.clickable(onClick = onClick) else it },
            shape = shape,
            color = containerColor,
            border = BorderStroke(borderWidth, borderColor)
        ) {
            Column(
                modifier = Modifier.padding(contentPadding),
                content = content
            )
        }
    }
}

/**
 * Hard-shadowed comic pill button ("I'm Done!", "Continue Day X", "Jump to Next").
 */
@Composable
fun ComicActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = JourneyTheme.extraColors.highlightYellow,
    contentColor: Color = JourneyTheme.extraColors.contrastInkOn(containerColor),
    borderColor: Color = JourneyTheme.extraColors.inkStroke,
    shadowColor: Color = JourneyTheme.extraColors.hardShadow,
    shadowOffset: Dp = 3.dp,
    cornerRadius: Dp = 16.dp,
    height: Dp = 50.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    fillWidth: Boolean = false,
    testTag: String? = null,
    content: @Composable RowScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .let { if (fillWidth) it.fillMaxWidth() else it }
            .minimumInteractiveComponentSize()
            .let { if (testTag != null) it.testTag(testTag) else it }
            .clip(shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .let { if (fillWidth) it.fillMaxWidth() else it }
                .padding(end = shadowOffset, bottom = shadowOffset)
        ) {
            Surface(
                modifier = Modifier
                    .matchParentSize()
                    .offset(x = shadowOffset, y = shadowOffset),
                shape = shape,
                color = shadowColor
            ) {}
            Surface(
                modifier = Modifier
                    .let { if (fillWidth) it.fillMaxWidth() else it }
                    .height(height),
                shape = shape,
                color = containerColor,
                border = BorderStroke(1.8.dp, borderColor)
            ) {
                Row(
                    modifier = Modifier.padding(contentPadding),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    androidx.compose.runtime.CompositionLocalProvider(
                        androidx.compose.material3.LocalContentColor provides contentColor
                    ) {
                        content()
                    }
                }
            }
        }
    }
}

/**
 * Circular comic top-bar action button with crisp ink outline & tiny solid shadow.
 */
@Composable
fun ComicCircleIconButton(
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    iconTint: Color = MaterialTheme.colorScheme.onSurface,
    visualSize: Dp = 38.dp,
    testTag: String? = null
) {
    val extra = JourneyTheme.extraColors
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .clip(CircleShape)
            .let { if (testTag != null) it.testTag(testTag) else it }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(modifier = Modifier.padding(end = 2.dp, bottom = 2.dp)) {
            Surface(
                modifier = Modifier
                    .size(visualSize)
                    .offset(x = 2.dp, y = 2.dp),
                shape = CircleShape,
                color = extra.hardShadow
            ) {}
            Surface(
                modifier = Modifier.size(visualSize),
                shape = CircleShape,
                color = containerColor,
                border = BorderStroke(1.6.dp, extra.cardBorder)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = contentDescription,
                        tint = iconTint,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AnimatedProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 108.dp,
    strokeWidth: Dp = 12.dp,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    indicatorColor: Color = JourneyTheme.extraColors.highlightYellow,
    secondaryProgress: Float = 0f,
    secondaryIndicatorColor: Color = JourneyTheme.extraColors.badgeCyan,
    tertiaryProgress: Float = 0f,
    tertiaryIndicatorColor: Color = JourneyTheme.extraColors.badgeBlush,
    centerContent: @Composable () -> Unit
) {
    val extra = JourneyTheme.extraColors
    val totalProgress = (progress + secondaryProgress + tertiaryProgress).coerceIn(0f, 1f)
    val animatedPrimary by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow),
        label = "comic_progress_ring_primary"
    )
    val animatedSecondary by animateFloatAsState(
        targetValue = secondaryProgress.coerceIn(0f, (1f - progress).coerceAtLeast(0f)),
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow),
        label = "comic_progress_ring_secondary"
    )
    val animatedTertiary by animateFloatAsState(
        targetValue = tertiaryProgress.coerceIn(0f, (1f - progress - secondaryProgress).coerceAtLeast(0f)),
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow),
        label = "comic_progress_ring_tertiary"
    )
    var prevProgress by remember { mutableFloatStateOf(totalProgress) }
    val ringPop = remember { Animatable(1f) }
    LaunchedEffect(totalProgress) {
        if (totalProgress > prevProgress + 0.001f) {
            ringPop.snapTo(1f)
            ringPop.animateTo(1.07f, spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessMedium))
            ringPop.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium))
        }
        prevProgress = totalProgress
    }
    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = ringPop.value
                scaleY = ringPop.value
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val outerStroke = Stroke(width = strokeWidth.toPx() + 4.dp.toPx(), cap = StrokeCap.Round)
            val innerStroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            val activeSegments = listOf(animatedPrimary, animatedSecondary, animatedTertiary).count { it > 0.001f }
            val segStroke = Stroke(
                width = strokeWidth.toPx(),
                cap = if (activeSegments > 1) StrokeCap.Butt else StrokeCap.Round
            )
            drawArc(
                color = extra.inkStroke,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = outerStroke
            )
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = innerStroke
            )
            val primarySweep = animatedPrimary * 360f
            val secondarySweep = animatedSecondary * 360f
            val tertiarySweep = animatedTertiary * 360f
            if (animatedPrimary > 0f) {
                drawArc(
                    color = indicatorColor,
                    startAngle = -90f,
                    sweepAngle = primarySweep,
                    useCenter = false,
                    style = segStroke
                )
            }
            if (animatedSecondary > 0f) {
                drawArc(
                    color = secondaryIndicatorColor,
                    startAngle = -90f + primarySweep,
                    sweepAngle = secondarySweep,
                    useCenter = false,
                    style = segStroke
                )
            }
            if (animatedTertiary > 0f) {
                drawArc(
                    color = tertiaryIndicatorColor,
                    startAngle = -90f + primarySweep + secondarySweep,
                    sweepAngle = tertiarySweep,
                    useCenter = false,
                    style = segStroke
                )
            }
        }
        centerContent()
    }
}

@Composable
fun JourneyLinearBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 13.dp,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    indicatorColor: Color = JourneyTheme.extraColors.highlightYellow
) {
    val extra = JourneyTheme.extraColors
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
        label = "comic_linear_bar"
    )
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        shape = RoundedCornerShape(50),
        color = trackColor,
        border = BorderStroke(1.6.dp, extra.inkStroke)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val fillWidth = size.width * animatedProgress.coerceIn(0f, 1f)
            if (fillWidth > 0f) {
                drawRect(
                    color = indicatorColor,
                    topLeft = Offset.Zero,
                    size = androidx.compose.ui.geometry.Size(fillWidth, size.height)
                )
                // Crisp ink divider line at the tip of progress fill
                if (fillWidth < size.width - 3f) {
                    drawLine(
                        color = extra.inkStroke,
                        start = Offset(fillWidth, 0f),
                        end = Offset(fillWidth, size.height),
                        strokeWidth = 1.6.dp.toPx()
                    )
                }
            }
        }
    }
}

@Composable
fun StatusPill(
    label: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    tiltDegrees: Float = 0f,
    borderColor: Color? = null
) {
    val extra = JourneyTheme.extraColors
    val outline = borderColor ?: extra.inkStroke
    Surface(
        modifier = modifier.graphicsLayer { rotationZ = tiltDegrees },
        color = containerColor,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.4.dp, outline)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun TopicTypeBadge(taskType: String) {
    val extra = JourneyTheme.extraColors
    val (label, bg, fg) = when (taskType) {
        TopicType.CODING.name -> Triple(
            "CODE",
            extra.badgeCyan.copy(alpha = if (extra.isDark) 0.25f else 0.35f),
            if (extra.isDark) extra.badgeCyan else extra.inkStroke
        )
        TopicType.ASSIGNMENT.name -> Triple(
            "TASK",
            extra.warningContainer,
            if (extra.isDark) extra.warning else extra.inkStroke
        )
        TopicType.CHECKLIST.name -> Triple(
            "CHECK",
            extra.successContainer,
            if (extra.isDark) extra.success else extra.inkStroke
        )
        TopicType.CUSTOM.name -> Triple(
            "CUSTOM",
            extra.badgeBlush.copy(alpha = if (extra.isDark) 0.25f else 0.45f),
            if (extra.isDark) extra.badgeBlush else extra.inkStroke
        )
        else -> Triple(
            "LEARN",
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurface
        )
    }
    StatusPill(label = label, containerColor = bg, contentColor = fg, borderColor = extra.cardBorder)
}

@Composable
fun CompletionCheckControl(
    checked: Boolean,
    onToggle: () -> Unit,
    contentDescription: String,
    testTag: String,
    accentColor: Color = JourneyTheme.extraColors.success,
    modifier: Modifier = Modifier
) {
    val extra = JourneyTheme.extraColors
    val haptic = LocalHapticFeedback.current
    var wasChecked by remember { mutableStateOf(checked) }
    val burst = remember { Animatable(0f) }
    val popScale = remember { Animatable(1f) }

    LaunchedEffect(checked) {
        if (checked && !wasChecked) {
            burst.snapTo(0f)
            popScale.snapTo(0.8f)
            burst.animateTo(1f, tween(durationMillis = 360, easing = FastOutSlowInEasing))
            popScale.animateTo(1.22f, spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessHigh))
            popScale.animateTo(1f, spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMedium))
        }
        wasChecked = checked
    }

    val fill by animateColorAsState(
        targetValue = if (checked) accentColor else MaterialTheme.colorScheme.surface,
        animationSpec = tween(160),
        label = "comic_check_fill"
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .clip(CircleShape)
            .testTag(testTag)
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onToggle()
            },
        contentAlignment = Alignment.Center
    ) {
        // Quick radial spark dots when checked (Duolingo-style pop)
        Canvas(modifier = Modifier.size(46.dp)) {
            val p = burst.value
            if (p > 0f && p < 1f) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val alpha = (1f - p).coerceIn(0f, 1f)
                val r = 13.dp.toPx() + 9.dp.toPx() * p
                val dotColors = listOf(accentColor, extra.highlightYellow, extra.success)
                for (i in 0 until 6) {
                    val angle = 2.0 * PI * i / 6.0
                    val pt = Offset(
                        x = center.x + (cos(angle) * r).toFloat(),
                        y = center.y + (sin(angle) * r).toFloat()
                    )
                    drawCircle(
                        color = dotColors[i % dotColors.size].copy(alpha = alpha),
                        radius = (2.8.dp.toPx() * (1f - p * 0.45f)).coerceAtLeast(1f),
                        center = pt
                    )
                }
            }
        }
        Surface(
            modifier = Modifier
                .size(25.dp)
                .scale(popScale.value),
            shape = CircleShape,
            color = fill,
            border = BorderStroke(1.8.dp, extra.inkStroke)
        ) {
            if (checked) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = contentDescription,
                        tint = extra.contrastInkOn(fill),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun StrikeableSubtopicItem(
    text: String,
    isStruck: Boolean,
    accentColor: Color,
    onToggle: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val extra = JourneyTheme.extraColors
    val bg by animateColorAsState(
        targetValue = if (isStruck) {
            accentColor.copy(alpha = if (extra.isDark) 0.16f else 0.22f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        animationSpec = tween(160),
        label = "comic_subtopic_bg"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .testTag(testTag)
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(1.5.dp, if (isStruck) extra.inkStroke else extra.cardBorder.copy(alpha = 0.72f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                modifier = Modifier.size(21.dp),
                shape = CircleShape,
                color = if (isStruck) accentColor else MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.6.dp, extra.inkStroke)
            ) {
                if (isStruck) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Subtopic done",
                            tint = extra.contrastInkOn(accentColor),
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isStruck) FontWeight.Normal else FontWeight.SemiBold,
                color = if (isStruck) extra.textMuted else MaterialTheme.colorScheme.onSurface,
                textDecoration = if (isStruck) TextDecoration.LineThrough else TextDecoration.None,
                modifier = Modifier.weight(1f)
            )
            if (isStruck) {
                StatusPill(
                    label = "DONE",
                    containerColor = extra.highlightYellow,
                    contentColor = extra.inkOnAccent,
                    borderColor = extra.inkStroke
                )
            }
        }
    }
}

/**
 * Clean editorial comic section header with hand-drawn highlighter underline accent.
 */
@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    accentColor: Color = JourneyTheme.extraColors.highlightYellow,
    trailing: (@Composable () -> Unit)? = null
) {
    val extra = JourneyTheme.extraColors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Box(contentAlignment = Alignment.BottomStart) {
                Surface(
                    modifier = Modifier
                        .width(64.dp)
                        .height(9.dp)
                        .offset(y = (-1).dp),
                    shape = RoundedCornerShape(50),
                    color = accentColor.copy(alpha = if (extra.isDark) 0.55f else 0.78f)
                ) {}
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
            }
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.textMuted
                )
            }
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailing()
        }
    }
}
