package com.poupoinc.app.ui.calendar

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.poupoinc.app.domain.model.CalendarDayData
import com.poupoinc.app.domain.model.MonthlySummary
import com.poupoinc.app.domain.model.PiggyTransaction
import com.poupoinc.app.domain.model.TransactionType
import com.poupoinc.app.domain.util.CalendarAggregator
import com.poupoinc.app.domain.util.CurrencyFormatter
import com.poupoinc.app.ui.theme.PoupOincTheme
import com.poupoinc.app.ui.theme.poupOincColors
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.flow.distinctUntilChanged

private const val TOTAL_MONTH_PAGES = 1200
private const val INITIAL_MONTH_PAGE = TOTAL_MONTH_PAGES / 2

@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CalendarScreenContent(
        uiState = uiState,
        onPreviousMonth = viewModel::goToPreviousMonth,
        onNextMonth = viewModel::goToNextMonth,
        onSelectMonth = viewModel::selectMonth,
        onGoToToday = viewModel::goToToday,
        onSelectDate = viewModel::selectDate,
        modifier = modifier
    )
}

@Composable
fun CalendarScreenContent(
    uiState: CalendarUiState,
    onPreviousMonth: () -> Unit = {},
    onNextMonth: () -> Unit = {},
    onSelectMonth: (YearMonth) -> Unit = {},
    onGoToToday: () -> Unit = {},
    onSelectDate: (LocalDate?) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val anchorMonth = remember { uiState.displayedMonth }
    val pagerState = rememberPagerState(
        initialPage = INITIAL_MONTH_PAGE,
        pageCount = { TOTAL_MONTH_PAGES }
    )
    val scrollState = rememberScrollState()
    val currentDisplayedMonth by rememberUpdatedState(uiState.displayedMonth)
    val currentOnSelectMonth by rememberUpdatedState(onSelectMonth)

    // Sync pager swipes -> ViewModel
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .collect { page ->
                val targetMonth = anchorMonth.plusMonths((page - INITIAL_MONTH_PAGE).toLong())
                if (targetMonth != currentDisplayedMonth) {
                    currentOnSelectMonth(targetMonth)
                }
            }
    }

    // Sync ViewModel month changes (arrows / Today button) -> pager
    LaunchedEffect(uiState.displayedMonth) {
        val offset = ChronoUnit.MONTHS.between(anchorMonth, uiState.displayedMonth).toInt()
        val targetPage = (INITIAL_MONTH_PAGE + offset).coerceIn(0, TOTAL_MONTH_PAGES - 1)
        if (pagerState.settledPage != targetPage) {
            pagerState.animateScrollToPage(targetPage)
        }
    }

    // Smoothly scroll down when user selects a day so DayDetailsPanel is visible
    LaunchedEffect(uiState.selectedDate) {
        if (uiState.selectedDate != null) {
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp)
                .padding(top = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Calendário de Movimentações",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Toque em um dia para ver os detalhes dos depósitos e retiradas",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Month Navigator Row
            MonthNavigatorBar(
                displayedMonth = uiState.displayedMonth,
                showTodayChip = !uiState.isCurrentMonth,
                onPreviousClick = onPreviousMonth,
                onNextClick = onNextMonth,
                onTodayClick = onGoToToday
            )

            // Monthly KPI Summary Cards (2 + 1 layout)
            MonthlyKpiSummary(summary = uiState.monthlySummary)

            // Interactive Swipable Month Calendar Grid
            HorizontalPager(
                state = pagerState,
                pageSpacing = 12.dp,
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.fillMaxWidth()
            ) { page ->
                val pageMonth = anchorMonth.plusMonths((page - INITIAL_MONTH_PAGE).toLong())
                val pageDaysMap = remember(pageMonth, uiState.allTransactions, uiState.daysMap) {
                    if (pageMonth == uiState.displayedMonth) {
                        uiState.daysMap
                    } else {
                        CalendarAggregator.buildDaysMap(pageMonth, uiState.allTransactions)
                    }
                }
                MonthCalendarGrid(
                    yearMonth = pageMonth,
                    today = uiState.today,
                    selectedDate = uiState.selectedDate,
                    daysMap = pageDaysMap,
                    onDateClick = { clickedDate -> onSelectDate(clickedDate) }
                )
            }

            // Animated Day Details Panel
            val selectedDate = uiState.selectedDate
            val selectedDayData = uiState.selectedDayData
            AnimatedVisibility(
                visible = selectedDate != null && selectedDayData != null,
                enter = fadeIn(
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                ) + expandVertically(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ),
                exit = fadeOut() + shrinkVertically()
            ) {
                if (selectedDate != null && selectedDayData != null) {
                    DayDetailsPanel(
                        date = selectedDate,
                        dayData = selectedDayData,
                        onClose = { onSelectDate(null) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthNavigatorBar(
    displayedMonth: YearMonth,
    showTodayChip: Boolean,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    onTodayClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                FilledTonalIconButton(
                    onClick = onPreviousClick,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronLeft,
                        contentDescription = "Mês anterior"
                    )
                }

                AnimatedContent(
                    targetState = displayedMonth,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "monthTitle",
                    modifier = Modifier.weight(1f)
                ) { month ->
                    Text(
                        text = CurrencyFormatter.formatMonthYear(month),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                FilledTonalIconButton(
                    onClick = onNextClick,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "Próximo mês"
                    )
                }
            }

            AnimatedVisibility(visible = showTodayChip) {
                AssistChip(
                    onClick = onTodayClick,
                    label = {
                        Text(
                            text = "Hoje",
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Today,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    shape = RoundedCornerShape(50),
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        labelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        leadingIconContentColor = MaterialTheme.colorScheme.primary
                    ),
                    border = null
                )
            }
        }
    }
}

@Composable
private fun MonthlyKpiSummary(
    summary: MonthlySummary,
    modifier: Modifier = Modifier
) {
    val semanticColors = MaterialTheme.poupOincColors
    val isPositiveOrZero = summary.netCents >= 0L
    val netColor = if (isPositiveOrZero) semanticColors.deposit else semanticColors.withdraw

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Row 1: Guardado no mês & Retirado no mês
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            KpiStatCard(
                label = "Guardado no mês",
                value = CurrencyFormatter.format(summary.depositedCents),
                icon = Icons.AutoMirrored.Rounded.TrendingUp,
                containerColor = semanticColors.depositContainer,
                labelColor = semanticColors.onDepositContainer.copy(alpha = 0.85f),
                valueColor = semanticColors.deposit,
                iconTint = semanticColors.deposit,
                modifier = Modifier.weight(1f)
            )

            KpiStatCard(
                label = "Retirado no mês",
                value = CurrencyFormatter.format(summary.withdrawnCents),
                icon = Icons.AutoMirrored.Rounded.TrendingDown,
                containerColor = semanticColors.withdrawContainer,
                labelColor = semanticColors.onWithdrawContainer.copy(alpha = 0.85f),
                valueColor = semanticColors.withdraw,
                iconTint = semanticColors.withdraw,
                modifier = Modifier.weight(1f)
            )
        }

        // Row 2: Balanço do mês
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalanceWallet,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                    Text(
                        text = "Balanço do mês",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = CurrencyFormatter.formatNet(summary.netCents),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = netColor
                )
            }
        }
    }
}

@Composable
private fun KpiStatCard(
    label: String,
    value: String,
    icon: ImageVector,
    containerColor: Color,
    labelColor: Color,
    valueColor: Color,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = containerColor,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = labelColor,
                    maxLines = 1
                )
            }

            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum"
                ),
                color = valueColor,
                maxLines = 1
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CalendarScreenPreview() {
    val zone = ZoneId.systemDefault()
    val month = YearMonth.of(2026, 11)
    val selectedDay = LocalDate.of(2026, 11, 26)
    val txTime = selectedDay.atTime(12, 47).atZone(zone).toInstant().toEpochMilli()
    val tx = PiggyTransaction(
        id = 1L,
        type = TransactionType.DEPOSIT,
        amountCents = 5_000L,
        reason = "Mesada",
        balanceAfterCents = 5_000L,
        timestampMillis = txTime
    )
    val dayData = CalendarDayData(
        date = selectedDay,
        depositedCents = 5_000L,
        withdrawnCents = 0L,
        transactions = listOf(tx)
    )

    PoupOincTheme(darkTheme = false, dynamicColor = false) {
        CalendarScreenContent(
            uiState = CalendarUiState(
                displayedMonth = month,
                today = LocalDate.of(2026, 11, 27),
                selectedDate = selectedDay,
                monthlySummary = MonthlySummary(
                    yearMonth = month,
                    depositedCents = 5_000L,
                    withdrawnCents = 0L,
                    netCents = 5_000L
                ),
                daysMap = mapOf(selectedDay to dayData),
                allTransactions = listOf(tx)
            )
        )
    }
}
