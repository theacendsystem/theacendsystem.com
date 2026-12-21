package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DailyActivityEntity
import com.example.data.currentEpochDay
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AccentCoralDim
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.AccentVolt
import com.example.ui.theme.AccentVoltDim
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceHigh
import com.example.ui.theme.TextMuted
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Solo Leveling inspired Holographic System Window panel:
 * Deep midnight navy glass body, chamfered angled corner glow, faint horizontal scanlines,
 * double wireframe electric-blue border inspired by the Hunter System UI.
 */
@Composable
fun ObsidianCard(
    modifier: Modifier = Modifier,
    borderColor: Color = AccentVolt.copy(alpha = 0.7f),
    containerColor: Color = SurfaceCard.copy(alpha = 0.92f),
    contentPadding: Dp = 15.dp,
    headerTitle: String? = null,
    headerIcon: ImageVector? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                val w = size.width
                val h = size.height
                val cut = 10.dp.toPx()

                val outerPath = Path().apply {
                    moveTo(cut, 0f)
                    lineTo(w - cut, 0f)
                    lineTo(w, cut)
                    lineTo(w, h - cut)
                    lineTo(w - cut, h)
                    lineTo(cut, h)
                    lineTo(0f, h - cut)
                    lineTo(0f, cut)
                    close()
                }

                // Subtle outer neon glow halo
                drawPath(
                    path = outerPath,
                    color = borderColor.copy(alpha = 0.14f),
                    style = Stroke(width = 5.dp.toPx())
                )

                // Dark holographic panel fill
                drawPath(
                    path = outerPath,
                    brush = Brush.verticalGradient(
                        listOf(
                            containerColor.copy(alpha = 0.96f),
                            ObsidianBg.copy(alpha = 0.94f)
                        )
                    )
                )

                // Faint horizontal CRT / system scanlines
                val lineStep = 6.dp.toPx()
                var y = lineStep
                while (y < h - 2f) {
                    drawLine(
                        color = borderColor.copy(alpha = 0.035f),
                        start = Offset(4f, y),
                        end = Offset(w - 4f, y),
                        strokeWidth = 1f
                    )
                    y += lineStep
                }

                // Primary sharp wireframe border
                drawPath(
                    path = outerPath,
                    color = borderColor.copy(alpha = 0.65f),
                    style = Stroke(width = 1.25.dp.toPx())
                )

                // Crisp bright corner L-brackets / bevel accents
                val brk = 16.dp.toPx()
                val strokeW = 2.2.dp.toPx()
                val bright = borderColor.copy(alpha = 0.95f)
                // Top-left bevel
                drawLine(bright, Offset(cut, 0f), Offset(cut + brk, 0f), strokeW)
                drawLine(bright, Offset(0f, cut), Offset(cut, 0f), strokeW)
                // Top-right bevel
                drawLine(bright, Offset(w - cut - brk, 0f), Offset(w - cut, 0f), strokeW)
                drawLine(bright, Offset(w - cut, 0f), Offset(w, cut), strokeW)
                // Bottom-left bevel
                drawLine(bright, Offset(0f, h - cut), Offset(cut, h), strokeW)
                drawLine(bright, Offset(cut, h), Offset(cut + brk, h), strokeW)
                // Bottom-right bevel
                drawLine(bright, Offset(w - cut - brk, h), Offset(w - cut, h), strokeW)
                drawLine(bright, Offset(w - cut, h), Offset(w, h - cut), strokeW)
            }
    ) {
        Column(modifier = Modifier.padding(contentPadding)) {
            if (headerTitle != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (headerIcon != null) {
                        Icon(
                            imageVector = headerIcon,
                            contentDescription = null,
                            tint = borderColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        text = headerTitle.uppercase(),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.4.sp
                        ),
                        color = AccentCyan
                    )
                }
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(borderColor.copy(alpha = 0.8f), borderColor.copy(alpha = 0.12f))
                            )
                        )
                )
                Spacer(Modifier.height(10.dp))
            }
            content()
        }
    }
}

/** Crisp Solo Leveling RPG status bar (outlined track with glowing fill). */
@Composable
fun SystemStatBar(
    label: String,
    valueText: String,
    progress: Float,
    color: Color = AccentVolt,
    modifier: Modifier = Modifier
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(500),
        label = "sys_bar"
    )
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(56.dp),
            maxLines = 1
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(12.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(ObsidianBg)
                .border(1.dp, color.copy(alpha = 0.6f), RoundedCornerShape(3.dp))
                .padding(2.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animated.coerceAtLeast(0.02f))
                    .height(8.dp)
                    .background(
                        Brush.horizontalGradient(listOf(color.copy(alpha = 0.75f), AccentCyan))
                    )
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = valueText,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1
        )
    }
}

/** Decorative void backdrop accent corners for main app frame. */
fun Modifier.systemVoidGrid(): Modifier = this.drawBehind {
    val w = size.width
    val h = size.height
    val gridStep = 42.dp.toPx()
    var x = 0f
    while (x < w) {
        drawLine(
            color = AccentVolt.copy(alpha = 0.03f),
            start = Offset(x, 0f),
            end = Offset(x, h),
            strokeWidth = 1f
        )
        x += gridStep
    }
    var y = 0f
    while (y < h) {
        drawLine(
            color = AccentVolt.copy(alpha = 0.03f),
            start = Offset(0f, y),
            end = Offset(w, y),
            strokeWidth = 1f
        )
        y += gridStep
    }
    // Subtle corner aura glow
    drawCircle(
        brush = Brush.radialGradient(
            listOf(AccentVolt.copy(alpha = 0.12f), Color.Transparent),
            center = Offset(0f, 0f),
            radius = w * 0.65f
        )
    )
    drawCircle(
        brush = Brush.radialGradient(
            listOf(AccentViolet.copy(alpha = 0.08f), Color.Transparent),
            center = Offset(w, h),
            radius = w * 0.7f
        )
    )
}

@Composable
fun PointsPill(
    points: Int,
    modifier: Modifier = Modifier,
    accentColor: Color = AccentAmber,
    backgroundColor: Color = AccentVoltDim.copy(alpha = 0.75f)
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = backgroundColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Bolt,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = "$points PTS",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = accentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun TagBadge(
    text: String,
    color: Color,
    background: Color = color.copy(alpha = 0.14f),
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(background)
            .border(0.75.dp, color.copy(alpha = 0.45f), RoundedCornerShape(4.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = color,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun RadialStepGauge(
    progress: Float,
    isPenaltyActive: Boolean,
    centerValue: String,
    centerLabel: String,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 600),
        label = "step_gauge"
    )
    val trackColor = SurfaceHigh
    val activeBrush = if (isPenaltyActive) {
        Brush.sweepGradient(listOf(AccentCoral, AccentAmber, AccentCoral))
    } else {
        Brush.sweepGradient(listOf(AccentVolt, AccentCyan, AccentVolt))
    }

    Box(
        modifier = modifier.size(106.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(100.dp)) {
            val strokeWidth = 9.dp.toPx()
            val inset = strokeWidth / 2f
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
            drawArc(
                color = trackColor,
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
            )
            if (animatedProgress > 0f) {
                drawArc(
                    brush = activeBrush,
                    startAngle = 140f,
                    sweepAngle = 260f * animatedProgress,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerValue,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = if (isPenaltyActive) AccentCoral else AccentCyan,
                maxLines = 1
            )
            Text(
                text = centerLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
fun WeeklyXpBarChart(
    activityList: List<DailyActivityEntity>,
    modifier: Modifier = Modifier
) {
    val today = currentEpochDay()
    val days = (6L downTo 0L).map { offset -> today - offset }
    val activityMap = activityList.associateBy { it.epochDay }
    val values = days.map { day -> activityMap[day]?.xpEarned ?: 0 }
    val maxVal = (values.maxOrNull() ?: 0).coerceAtLeast(100)
    val dayFmt = SimpleDateFormat("EEE", Locale.getDefault())

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(98.dp)
        ) {
            val count = days.size
            val gap = 10.dp.toPx()
            val barWidth = (size.width - gap * (count - 1)) / count
            val maxBarHeight = size.height - 6.dp.toPx()

            days.forEachIndexed { idx, epochDay ->
                val act = activityMap[epochDay]
                val xp = act?.xpEarned ?: 0
                val ratio = (xp.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                val barHeight = (maxBarHeight * ratio).coerceAtLeast(6.dp.toPx())
                val x = idx * (barWidth + gap)
                val y = maxBarHeight - barHeight

                drawRoundRect(
                    color = SurfaceHigh,
                    topLeft = Offset(x, 0f),
                    size = Size(barWidth, maxBarHeight),
                    cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                )

                val fillColor = when {
                    act?.wasMissed == true -> AccentCoral
                    epochDay == today && xp > 0 -> AccentVolt
                    xp > 0 -> AccentViolet
                    else -> OutlineSubtle
                }
                drawRoundRect(
                    color = fillColor,
                    topLeft = Offset(x, y),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            days.forEach { epochDay ->
                val label = if (epochDay == today) "NOW" else dayFmt.format(Date(epochDay * 86_400_000L)).uppercase()
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (epochDay == today) AccentCyan else TextMuted,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun PenaltyAlertBanner(
    penaltyStepsDue: Int,
    onInfoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ObsidianCard(
        modifier = modifier,
        borderColor = AccentCoral,
        containerColor = AccentCoralDim.copy(alpha = 0.85f),
        contentPadding = 13.dp
    ) {
        Surface(
            onClick = onInfoClick,
            color = Color.Transparent,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(AccentCoral.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = "Penalty quest active",
                        tint = AccentCoral,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "[ PENALTY QUEST: +${formatComma(penaltyStepsDue)} STEPS ]",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = AccentCoral
                    )
                    Text(
                        text = "Clear today's full step goal to remove penalty debt. Unlocked skills remain intact.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f)
                    )
                }
            }
        }
    }
}

fun formatComma(value: Int): String = "%,d".format(value)
