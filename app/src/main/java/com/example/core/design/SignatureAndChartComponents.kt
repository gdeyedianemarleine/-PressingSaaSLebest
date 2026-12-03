package com.example.core.design

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.pressingAnimDurationMs

data class ChartSlice(
    val label: String,
    val value: Double,
    val displayValue: String,
    val color: Color
)

/**
 * Interactive touch signature pad for counter pickup and delivery handover proof (E097).
 */
@Composable
fun SignaturePadCanvas(
    onStrokeCountChanged: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val strokes = remember { mutableStateListOf<List<Offset>>() }
    val activeStroke = remember { mutableStateListOf<Offset>() }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Draw,
                    contentDescription = "Zone de signature tactile",
                    tint = if (strokes.isNotEmpty()) SuccessGreen else RoyalBlue,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (strokes.isEmpty()) {
                        "Signature client (glissez le doigt ci-dessous)"
                    } else {
                        "Signature enregistrée (${strokes.size} trait${if (strokes.size > 1) "s" else ""})"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = if (strokes.isNotEmpty()) SuccessGreen else MaterialTheme.colorScheme.onSurface
                )
            }
            OutlinedButton(
                onClick = {
                    strokes.clear()
                    activeStroke.clear()
                    onStrokeCountChanged(0)
                },
                enabled = strokes.isNotEmpty(),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("signature_clear_button")
            ) {
                Icon(Icons.Filled.CleaningServices, contentDescription = "Effacer la signature", modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Effacer")
            }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color.White,
            border = BorderStroke(
                width = 1.5.dp,
                color = if (strokes.isNotEmpty()) SuccessGreen else MaterialTheme.colorScheme.outlineVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .semantics { contentDescription = "Zone de signature manuscrite du réceptionnaire" }
                        .testTag("signature_pad_canvas")
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { startOffset ->
                                    activeStroke.clear()
                                    activeStroke.add(startOffset)
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    val pos = change.position
                                    val clamped = Offset(
                                        x = pos.x.coerceIn(0f, size.width.toFloat()),
                                        y = pos.y.coerceIn(0f, size.height.toFloat())
                                    )
                                    activeStroke.add(clamped)
                                },
                                onDragEnd = {
                                    if (activeStroke.isNotEmpty()) {
                                        strokes.add(activeStroke.toList())
                                        activeStroke.clear()
                                        onStrokeCountChanged(strokes.size)
                                    }
                                },
                                onDragCancel = {
                                    activeStroke.clear()
                                }
                            )
                        }
                ) {
                    // Baseline guide line
                    val baselineY = size.height * 0.78f
                    drawLine(
                        color = Color(0xFFE2E8F0),
                        start = Offset(24f, baselineY),
                        end = Offset(size.width - 24f, baselineY),
                        strokeWidth = 2f
                    )

                    fun drawStrokePoints(points: List<Offset>) {
                        if (points.size == 1) {
                            drawCircle(
                                color = MidnightNavy,
                                radius = 3.5f,
                                center = points.first()
                            )
                        } else if (points.size > 1) {
                            val path = Path().apply {
                                moveTo(points.first().x, points.first().y)
                                for (i in 1 until points.size) {
                                    val prev = points[i - 1]
                                    val curr = points[i]
                                    val mid = Offset((prev.x + curr.x) / 2f, (prev.y + curr.y) / 2f)
                                    quadraticTo(prev.x, prev.y, mid.x, mid.y)
                                }
                                lineTo(points.last().x, points.last().y)
                            }
                            drawPath(
                                path = path,
                                color = MidnightNavy,
                                style = Stroke(
                                    width = 6f,
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }
                    }

                    strokes.forEach { drawStrokePoints(it) }
                    if (activeStroke.isNotEmpty()) {
                        drawStrokePoints(activeStroke)
                    }
                }

                if (strokes.isEmpty() && activeStroke.isEmpty()) {
                    Text(
                        text = "Signez ici",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF94A3B8),
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}

/**
 * Data-driven horizontal bar chart built with Jetpack Compose Canvas.
 */
@Composable
fun HorizontalBarChartCard(
    title: String,
    subtitle: String? = null,
    slices: List<ChartSlice>,
    modifier: Modifier = Modifier,
    emptyMessage: String = "Aucune donnée enregistrée pour ce graphique."
) {
    val positiveSlices = slices.filter { it.value > 0.0 }
    val maxVal = positiveSlices.maxOfOrNull { it.value } ?: 0.0
    val animDuration = pressingAnimDurationMs(350)

    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (positiveSlices.isEmpty() || maxVal <= 0.0) {
                Text(
                    text = emptyMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                val trackColor = MaterialTheme.colorScheme.surfaceVariant
                positiveSlices.forEach { slice ->
                    val targetFraction = (slice.value / maxVal).toFloat().coerceIn(0.03f, 1f)
                    val animatedFraction by animateFloatAsState(
                        targetValue = targetFraction,
                        animationSpec = tween(durationMillis = animDuration),
                        label = "bar_${slice.label}"
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = slice.label,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = slice.displayValue,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = slice.color
                            )
                        }
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .semantics { contentDescription = "${slice.label} : ${slice.displayValue}" }
                        ) {
                            val radius = CornerRadius(size.height / 2f, size.height / 2f)
                            drawRoundRect(
                                color = trackColor,
                                size = size,
                                cornerRadius = radius
                            )
                            drawRoundRect(
                                color = slice.color,
                                size = Size(width = size.width * animatedFraction, height = size.height),
                                cornerRadius = radius
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Data-driven donut breakdown chart built with Jetpack Compose Canvas.
 */
@Composable
fun DonutBreakdownChartCard(
    title: String,
    centerLabel: String,
    centerValue: String,
    slices: List<ChartSlice>,
    modifier: Modifier = Modifier,
    emptyMessage: String = "Aucune donnée disponible."
) {
    val positiveSlices = slices.filter { it.value > 0.0 }
    val total = positiveSlices.sumOf { it.value }

    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            if (positiveSlices.isEmpty() || total <= 0.0) {
                Text(
                    text = emptyMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier.size(124.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .semantics { contentDescription = "$title : $centerValue" }
                        ) {
                            val strokePx = size.minDimension * 0.18f
                            val arcSize = Size(size.width - strokePx, size.height - strokePx)
                            val topLeft = Offset(strokePx / 2f, strokePx / 2f)
                            var startAngle = -90f
                            positiveSlices.forEach { slice ->
                                val sweep = ((slice.value / total) * 360.0).toFloat().coerceAtLeast(2f)
                                drawArc(
                                    color = slice.color,
                                    startAngle = startAngle,
                                    sweepAngle = sweep,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Butt)
                                )
                                startAngle += sweep
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = centerLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = centerValue,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        positiveSlices.take(6).forEach { slice ->
                            val pct = ((slice.value / total) * 100.0).toInt()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(slice.color)
                                    )
                                    Text(
                                        text = slice.label,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "$pct% • ${slice.displayValue}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
