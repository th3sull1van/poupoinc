package com.poupoinc.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.poupoinc.app.domain.model.EvolutionPoint
import com.poupoinc.app.domain.util.CurrencyFormatter
import com.poupoinc.app.ui.theme.PoupOincTheme
import com.poupoinc.app.ui.theme.poupOincColors
import kotlin.math.ceil
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToInt

@Composable
fun EvolutionAreaChart(
    points: List<EvolutionPoint>,
    goalCents: Long,
    modifier: Modifier = Modifier,
) {
    if (points.isEmpty()) {
        EmptyEvolutionState(modifier = modifier)
        return
    }

    var selectedIndex by remember(points) { mutableStateOf<Int?>(null) }

    val primaryColor = MaterialTheme.colorScheme.primary
    val surfaceColor = MaterialTheme.colorScheme.surfaceContainerLow
    val outlineVariant = MaterialTheme.colorScheme.outlineVariant
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    val depositColor = MaterialTheme.poupOincColors.deposit
    val withdrawColor = MaterialTheme.poupOincColors.withdraw

    val axisTextStyle = MaterialTheme.typography.labelSmall.copy(
        color = onSurfaceVariant,
        fontSize = 10.sp,
    )
    val goalLabelStyle = MaterialTheme.typography.labelSmall.copy(
        color = depositColor,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
    )

    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current

    val rawMaxBalance = remember(points) {
        points.maxOf { it.balanceCents }.coerceAtLeast(100L)
    }
    val yMaxCents = remember(rawMaxBalance) {
        computeNiceAxisMaxCents(rawMaxBalance)
    }
    val showGoalLine = goalCents in 1L..yMaxCents

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(228.dp),
    ) {
        val totalWidthPx = with(density) { maxWidth.toPx() }
        val leftPadPx = with(density) { 58.dp.toPx() }
        val rightPadPx = with(density) { 16.dp.toPx() }
        val topPadPx = with(density) { 18.dp.toPx() }
        val bottomPadPx = with(density) { 28.dp.toPx() }

        val chartWidth = (totalWidthPx - leftPadPx - rightPadPx).coerceAtLeast(1f)

        fun indexForTouchX(touchX: Float): Int {
            if (points.size <= 1) return 0
            val clamped = (touchX - leftPadPx).coerceIn(0f, chartWidth)
            val fraction = clamped / chartWidth
            return (fraction * (points.size - 1)).roundToInt().coerceIn(0, points.lastIndex)
        }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(points, totalWidthPx) {
                    detectTapGestures(
                        onTap = { offset ->
                            val tapped = indexForTouchX(offset.x)
                            selectedIndex = if (selectedIndex == tapped) null else tapped
                        },
                    )
                }
                .pointerInput(points, totalWidthPx) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            selectedIndex = indexForTouchX(offset.x)
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            selectedIndex = indexForTouchX(change.position.x)
                        },
                    )
                },
        ) {
            val chartHeight = (size.height - topPadPx - bottomPadPx).coerceAtLeast(1f)
            val chartBottom = topPadPx + chartHeight
            val chartRight = leftPadPx + chartWidth

            fun xForIndex(index: Int): Float {
                return if (points.size <= 1) {
                    leftPadPx + chartWidth / 2f
                } else {
                    leftPadPx + (index.toFloat() / (points.size - 1).toFloat()) * chartWidth
                }
            }

            fun yForCents(cents: Long): Float {
                val ratio = (cents.coerceAtLeast(0L).toFloat() / yMaxCents.toFloat()).coerceIn(0f, 1f)
                return chartBottom - ratio * chartHeight
            }

            // Horizontal Y-axis gridlines and BRL labels (4 steps -> 5 lines)
            val gridSteps = 4
            for (step in 0..gridSteps) {
                val valueCents = (yMaxCents * step) / gridSteps
                val y = yForCents(valueCents)

                drawLine(
                    color = outlineVariant.copy(alpha = if (step == 0) 0.7f else 0.45f),
                    start = Offset(leftPadPx, y),
                    end = Offset(chartRight, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = if (step == 0) null else PathEffect.dashPathEffect(floatArrayOf(6f, 6f)),
                )

                val axisText = formatShortAxisBrl(valueCents)
                val layoutResult = textMeasurer.measure(
                    text = axisText,
                    style = axisTextStyle,
                )
                drawText(
                    textLayoutResult = layoutResult,
                    topLeft = Offset(
                        x = (leftPadPx - layoutResult.size.width - 8.dp.toPx()).coerceAtLeast(0f),
                        y = (y - layoutResult.size.height / 2f).coerceIn(0f, size.height - layoutResult.size.height),
                    ),
                )
            }

            // Optional dashed goal line when within chart scale
            if (showGoalLine) {
                val goalY = yForCents(goalCents)
                drawLine(
                    color = depositColor.copy(alpha = 0.75f),
                    start = Offset(leftPadPx, goalY),
                    end = Offset(chartRight, goalY),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
                )
                val goalLayout = textMeasurer.measure(text = "Meta", style = goalLabelStyle)
                drawText(
                    textLayoutResult = goalLayout,
                    topLeft = Offset(
                        x = (chartRight - goalLayout.size.width).coerceAtLeast(leftPadPx),
                        y = (goalY - goalLayout.size.height - 2.dp.toPx()).coerceAtLeast(0f),
                    ),
                )
            }

            // Compute data point coordinates
            val coords = points.mapIndexed { idx, pt ->
                Offset(x = xForIndex(idx), y = yForCents(pt.balanceCents))
            }

            // Build monotonic smooth line path + closed area fill path
            val linePath = Path().apply {
                moveTo(coords.first().x, coords.first().y)
                for (i in 0 until coords.lastIndex) {
                    val p0 = coords[i]
                    val p1 = coords[i + 1]
                    if (coords.size == 2) {
                        lineTo(p1.x, p1.y)
                    } else {
                        val midX = (p0.x + p1.x) / 2f
                        cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                    }
                }
            }

            if (coords.size >= 2) {
                val areaPath = Path().apply {
                    addPath(linePath)
                    lineTo(coords.last().x, chartBottom)
                    lineTo(coords.first().x, chartBottom)
                    close()
                }
                drawPath(
                    path = areaPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            primaryColor.copy(alpha = 0.28f),
                            primaryColor.copy(alpha = 0.02f),
                        ),
                        startY = topPadPx,
                        endY = chartBottom,
                    ),
                )

                drawPath(
                    path = linePath,
                    color = primaryColor,
                    style = Stroke(
                        width = 3.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )
            }

            // Draw hollow circular data nodes (skip clutter if very dense, always draw selected)
            val drawAllNodes = coords.size <= 24
            val nodeRadius = 4.2.dp.toPx()
            val nodeStroke = 2.4.dp.toPx()
            coords.forEachIndexed { idx, offset ->
                if (drawAllNodes || idx == 0 || idx == coords.lastIndex || idx == selectedIndex) {
                    drawCircle(
                        color = surfaceColor,
                        radius = nodeRadius,
                        center = offset,
                    )
                    drawCircle(
                        color = primaryColor,
                        radius = nodeRadius,
                        center = offset,
                        style = Stroke(width = nodeStroke),
                    )
                }
            }

            // X-axis labels (start, middle, end)
            val xLabelIndices = when {
                points.size == 1 -> listOf(0)
                points.size == 2 -> listOf(0, 1)
                else -> listOf(0, points.lastIndex / 2, points.lastIndex).distinct()
            }
            xLabelIndices.forEach { idx ->
                val label = points[idx].label.ifBlank {
                    CurrencyFormatter.formatDateTime(points[idx].timestampMillis).take(5)
                }
                val layoutResult = textMeasurer.measure(text = label, style = axisTextStyle)
                val rawX = coords[idx].x - layoutResult.size.width / 2f
                val clampedX = rawX.coerceIn(leftPadPx, (chartRight - layoutResult.size.width).coerceAtLeast(leftPadPx))
                drawText(
                    textLayoutResult = layoutResult,
                    topLeft = Offset(x = clampedX, y = chartBottom + 8.dp.toPx()),
                )
            }

            // Active scrub vertical guideline and halo
            selectedIndex?.let { selIdx ->
                if (selIdx in coords.indices) {
                    val activeOffset = coords[selIdx]
                    drawLine(
                        color = primaryColor.copy(alpha = 0.6f),
                        start = Offset(activeOffset.x, topPadPx),
                        end = Offset(activeOffset.x, chartBottom),
                        strokeWidth = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)),
                    )
                    drawCircle(
                        color = primaryColor.copy(alpha = 0.22f),
                        radius = 11.dp.toPx(),
                        center = activeOffset,
                    )
                    drawCircle(
                        color = surfaceColor,
                        radius = 5.5.dp.toPx(),
                        center = activeOffset,
                    )
                    drawCircle(
                        color = primaryColor,
                        radius = 5.5.dp.toPx(),
                        center = activeOffset,
                        style = Stroke(width = 2.8.dp.toPx()),
                    )
                }
            }
        }

        // Expressive floating tooltip when a point is selected
        selectedIndex?.let { selIdx ->
            val point = points.getOrNull(selIdx) ?: return@let
            val fraction = if (points.size <= 1) 0.5f else selIdx.toFloat() / (points.size - 1).toFloat()
            val anchorX = leftPadPx + fraction * chartWidth
            val tooltipWidthPx = with(density) { 164.dp.toPx() }
            val tooltipX = (anchorX - tooltipWidthPx / 2f)
                .coerceIn(8f, (totalWidthPx - tooltipWidthPx - 8f).coerceAtLeast(8f))

            Surface(
                modifier = Modifier
                    .offset { IntOffset(x = tooltipX.roundToInt(), y = 2) }
                    .widthIn(min = 136.dp, max = 172.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                tonalElevation = 4.dp,
                shadowElevation = 4.dp,
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = if (point.timestampMillis > 0L) {
                            CurrencyFormatter.formatDateTime(point.timestampMillis)
                        } else {
                            point.label
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = CurrencyFormatter.format(point.balanceCents),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                    )
                    if (point.deltaCents != 0L) {
                        val isPositive = point.deltaCents > 0L
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = CurrencyFormatter.formatSigned(
                                    cents = kotlin.math.abs(point.deltaCents),
                                    isDeposit = isPositive,
                                ),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = if (isPositive) depositColor else withdrawColor,
                                maxLines = 1,
                            )
                            if (point.reason.isNotBlank()) {
                                Text(
                                    text = "• ${point.reason}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    } else if (point.reason.isNotBlank()) {
                        Text(
                            text = point.reason,
                            style = MaterialTheme.typography.labelSmall,
                            color = onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyEvolutionState(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = Icons.Rounded.ShowChart,
                contentDescription = null,
                modifier = Modifier.size(36.dp),
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
            )
            Text(
                text = "Sem dados neste período",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 8.dp),
            )
            Text(
                text = "Guarde ou retire valores para ver a evolução do seu cofrinho aqui.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

private fun computeNiceAxisMaxCents(rawMaxCents: Long): Long {
    val reais = (rawMaxCents.toDouble() / 100.0).coerceAtLeast(1.0)
    val padded = reais * 1.15
    val magnitude = 10.0.pow(kotlin.math.floor(log10(padded)))
    val normalized = padded / magnitude
    val niceNormalized = when {
        normalized <= 1.2 -> 1.2
        normalized <= 1.6 -> 1.6
        normalized <= 2.0 -> 2.0
        normalized <= 2.4 -> 2.4
        normalized <= 3.0 -> 3.0
        normalized <= 4.0 -> 4.0
        normalized <= 5.0 -> 5.0
        normalized <= 6.0 -> 6.0
        normalized <= 8.0 -> 8.0
        else -> 10.0
    }
    val niceReais = ceil(niceNormalized * magnitude).toLong().coerceAtLeast(4L)
    return niceReais * 100L
}

private fun formatShortAxisBrl(cents: Long): String {
    val reais = cents / 100L
    return when {
        reais >= 1_000_000L -> "R$ ${reais / 1_000_000L}M"
        reais >= 10_000L -> "R$ ${reais / 1_000L}k"
        reais >= 1_000L -> {
            val wholeK = reais / 1_000L
            val remHundreds = (reais % 1_000L) / 100L
            if (remHundreds == 0L) "R$ ${wholeK}k" else "R$ ${wholeK},${remHundreds}k"
        }
        else -> "R$ $reais"
    }
}

@Preview(showBackground = true)
@Composable
private fun EvolutionAreaChartPreview() {
    PoupOincTheme {
        Surface {
            EvolutionAreaChart(
                points = listOf(
                    EvolutionPoint(
                        timestampMillis = 1795600000000L,
                        balanceCents = 0L,
                        deltaCents = 0L,
                        reason = "Início",
                        label = "Início",
                    ),
                    EvolutionPoint(
                        timestampMillis = 1795650000000L,
                        balanceCents = 5_000L,
                        deltaCents = 5_000L,
                        reason = "Mesada",
                        label = "26/11",
                    ),
                    EvolutionPoint(
                        timestampMillis = 1795700000000L,
                        balanceCents = 12_500L,
                        deltaCents = 7_500L,
                        reason = "Freela",
                        label = "27/11",
                    ),
                ),
                goalCents = 15_000L,
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
