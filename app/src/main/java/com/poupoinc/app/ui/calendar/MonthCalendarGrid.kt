package com.poupoinc.app.ui.calendar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.poupoinc.app.domain.model.CalendarDayData
import com.poupoinc.app.domain.util.CurrencyFormatter
import com.poupoinc.app.ui.theme.poupOincColors
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

private val WEEKDAY_LABELS = listOf("DOM", "SEG", "TER", "QUA", "QUI", "SEX", "SÁB")

@Composable
fun MonthCalendarGrid(
    yearMonth: YearMonth,
    today: LocalDate,
    selectedDate: LocalDate?,
    daysMap: Map<LocalDate, CalendarDayData>,
    onDateClick: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val firstDayOffset = yearMonth.atDay(1).dayOfWeek.value % 7
    val daysInMonth = yearMonth.lengthOfMonth()
    val totalCells = firstDayOffset + daysInMonth
    val rowCount = (totalCells + 6) / 7

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Weekday headers (DOM in vibrant primary pink)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                WEEKDAY_LABELS.forEachIndexed { index, label ->
                    val isSunday = index == 0
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isSunday) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Week rows
            for (row in 0 until rowCount) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (col in 0 until 7) {
                        val cellIndex = row * 7 + col
                        val dayOfMonth = cellIndex - firstDayOffset + 1
                        if (dayOfMonth in 1..daysInMonth) {
                            val date = yearMonth.atDay(dayOfMonth)
                            val dayData = daysMap[date]
                            CalendarDayCell(
                                date = date,
                                isToday = date == today,
                                isSelected = date == selectedDate,
                                dayData = dayData,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onDateClick(date)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            Spacer(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(62.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    date: LocalDate,
    isToday: Boolean,
    isSelected: Boolean,
    dayData: CalendarDayData?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semanticColors = MaterialTheme.poupOincColors
    val hasActivity = dayData != null && dayData.transactions.isNotEmpty()
    val hasDeposit = (dayData?.depositedCents ?: 0L) > 0L
    val hasWithdraw = (dayData?.withdrawnCents ?: 0L) > 0L
    val isSunday = date.dayOfWeek == DayOfWeek.SUNDAY
    val highlightCircle = isSelected || isToday

    val cellShape = RoundedCornerShape(14.dp)
    val cellContainerColor = when {
        isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        hasActivity -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.55f)
        else -> Color.Transparent
    }
    val cellBorder = when {
        isSelected -> BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        isToday -> BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
        hasActivity -> BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        else -> null
    }

    val netCents = if (dayData != null) {
        dayData.depositedCents - dayData.withdrawnCents
    } else {
        0L
    }

    val accessibilityLabel = buildString {
        append(CurrencyFormatter.formatDate(date))
        if (isToday) append(", hoje")
        if (hasActivity) {
            append(", ")
            append(dayData!!.transactions.size)
            append(if (dayData.transactions.size == 1) " movimentação" else " movimentações")
        }
    }

    Surface(
        shape = cellShape,
        color = cellContainerColor,
        border = cellBorder,
        modifier = modifier
            .height(62.dp)
            .clip(cellShape)
            .semantics {
                contentDescription = accessibilityLabel
                selected = isSelected
            }
            .clickable(role = Role.Button, onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Day number badge
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(24.dp)
                    .then(
                        if (highlightCircle) {
                            Modifier.background(
                                color = MaterialTheme.colorScheme.primary,
                                shape = CircleShape
                            )
                        } else {
                            Modifier
                        }
                    )
            ) {
                Text(
                    text = date.dayOfMonth.toString(),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    fontWeight = if (highlightCircle || hasActivity) {
                        FontWeight.ExtraBold
                    } else {
                        FontWeight.Medium
                    },
                    color = when {
                        highlightCircle -> MaterialTheme.colorScheme.onPrimary
                        isSunday -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                )
            }

            // Activity dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.height(6.dp)
            ) {
                if (hasDeposit) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .background(semanticColors.deposit, CircleShape)
                    )
                }
                if (hasWithdraw) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .background(semanticColors.withdraw, CircleShape)
                    )
                }
            }

            // Compact net pill
            if (hasActivity) {
                val pillBg = when {
                    netCents > 0L -> semanticColors.depositContainer
                    netCents < 0L -> semanticColors.withdrawContainer
                    else -> MaterialTheme.colorScheme.surfaceContainerHighest
                }
                val pillFg = when {
                    netCents > 0L -> semanticColors.onDepositContainer
                    netCents < 0L -> semanticColors.onWithdrawContainer
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                val pillText = if (netCents == 0L) {
                    "0"
                } else {
                    CurrencyFormatter.formatCompact(netCents)
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(pillBg, RoundedCornerShape(6.dp))
                        .padding(horizontal = 2.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = pillText,
                        fontSize = 9.sp,
                        lineHeight = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = pillFg,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Clip,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFeatureSettings = "tnum"
                        )
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(13.dp))
            }
        }
    }
}
