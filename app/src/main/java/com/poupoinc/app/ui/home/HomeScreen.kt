package com.poupoinc.app.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.poupoinc.app.domain.model.MonthlySummary
import com.poupoinc.app.domain.model.PiggyBank
import com.poupoinc.app.domain.model.PiggyTransaction
import com.poupoinc.app.domain.model.TransactionType
import com.poupoinc.app.domain.util.CurrencyFormatter
import com.poupoinc.app.ui.components.AnimatedPiggyBank
import com.poupoinc.app.ui.components.ConfettiOverlay
import com.poupoinc.app.ui.components.ExpressiveTransactionRow
import com.poupoinc.app.ui.components.GoalProgressSection
import com.poupoinc.app.ui.theme.PoupOincTheme
import com.poupoinc.app.ui.theme.poupOincColors
import com.poupoinc.app.ui.theme.segmentedItemShape
import java.time.YearMonth
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onOpenExportSettings: () -> Unit,
    onNavigateToStatement: () -> Unit,
    onNavigateToCalendar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeScreenContent(
        uiState = uiState,
        soundEnabled = soundEnabled,
        onToggleSound = onToggleSound,
        onOpenExportSettings = onOpenExportSettings,
        onNavigateToStatement = onNavigateToStatement,
        onNavigateToCalendar = onNavigateToCalendar,
        onPiggyTapped = viewModel::onPiggyTapped,
        onSubmitTransaction = { type, amountCents, reason, onSuccess, onError ->
            viewModel.submitTransaction(
                type = type,
                amountCents = amountCents,
                reason = reason,
                onSuccess = onSuccess,
                onError = onError,
            )
        },
        onUpdateGoal = viewModel::updateGoal,
        onResetPiggyBank = viewModel::resetPiggyBank,
        onDismissConfetti = viewModel::dismissConfetti,
        onClearSnackbar = viewModel::clearSnackbar,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HomeScreenContent(
    uiState: HomeUiState,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onOpenExportSettings: () -> Unit,
    onNavigateToStatement: () -> Unit,
    onNavigateToCalendar: () -> Unit,
    onPiggyTapped: () -> Unit,
    onSubmitTransaction: (
        type: TransactionType,
        amountCents: Long,
        reason: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    ) -> Boolean,
    onUpdateGoal: (Long) -> Unit,
    onResetPiggyBank: () -> Unit,
    onDismissConfetti: () -> Unit,
    onClearSnackbar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var activeTransactionMode by rememberSaveable { mutableStateOf<TransactionType?>(null) }
    var showEditGoalSheet by rememberSaveable { mutableStateOf(false) }
    var showResetDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(uiState.snackbarMessage) {
        val message = uiState.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        onClearSnackbar()
    }

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                HomeTopBar(
                    piggyName = uiState.piggyBank.name,
                    soundEnabled = soundEnabled,
                    onToggleSound = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleSound()
                    },
                    onOpenExportSettings = onOpenExportSettings,
                    onRequestReset = { showResetDialog = true },
                )
            },
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = 28.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item(key = "hero_balance_card") {
                    HeroBalanceCard(
                        piggyBank = uiState.piggyBank,
                        bounceTrigger = uiState.bounceTrigger,
                        isDepositPulse = uiState.lastWasDeposit,
                        onPiggyTapped = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onPiggyTapped()
                        },
                        onEditGoalClick = { showEditGoalSheet = true },
                    )
                }

                item(key = "primary_actions") {
                    PrimaryActionButtonGroup(
                        hasBalance = uiState.piggyBank.balanceCents > 0L,
                        onDepositClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            activeTransactionMode = TransactionType.DEPOSIT
                        },
                        onWithdrawClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (uiState.piggyBank.balanceCents <= 0L) {
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(
                                        "Seu cofrinho está vazio! Guarde algum valor antes de retirar.",
                                    )
                                }
                            } else {
                                activeTransactionMode = TransactionType.WITHDRAW
                            }
                        },
                    )
                }

                item(key = "monthly_summary") {
                    MiniMonthlySummaryCard(
                        summary = uiState.currentMonthSummary,
                        onClick = onNavigateToCalendar,
                    )
                }

                item(key = "recent_transactions") {
                    RecentTransactionsSection(
                        transactions = uiState.recentTransactions,
                        totalCount = uiState.totalTransactionCount,
                        onViewAllClick = onNavigateToStatement,
                        onTransactionClick = { onNavigateToStatement() },
                    )
                }
            }
        }

        ConfettiOverlay(
            visible = uiState.showConfetti,
            onFinished = onDismissConfetti,
            modifier = Modifier.fillMaxSize(),
        )
    }

    activeTransactionMode?.let { initialMode ->
        TransactionBottomSheet(
            initialMode = initialMode,
            currentBalanceCents = uiState.piggyBank.balanceCents,
            recentReasons = uiState.recentReasons,
            onDismiss = { activeTransactionMode = null },
            onSubmit = { type, amountCents, reason, onError ->
                onSubmitTransaction(
                    type,
                    amountCents,
                    reason,
                    { activeTransactionMode = null },
                    onError,
                )
            },
        )
    }

    if (showEditGoalSheet) {
        EditGoalBottomSheet(
            currentGoalCents = uiState.piggyBank.goalCents,
            currentBalanceCents = uiState.piggyBank.balanceCents,
            onDismiss = { showEditGoalSheet = false },
            onSaveGoal = { newGoalCents ->
                onUpdateGoal(newGoalCents)
                showEditGoalSheet = false
            },
        )
    }

    if (showResetDialog) {
        ResetPiggyBankDialog(
            onDismiss = { showResetDialog = false },
            onConfirmReset = {
                showResetDialog = false
                onResetPiggyBank()
            },
            onExportBackupFirst = {
                showResetDialog = false
                onOpenExportSettings()
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeTopBar(
    piggyName: String,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onOpenExportSettings: () -> Unit,
    onRequestReset: () -> Unit,
) {
    val semanticColors = MaterialTheme.poupOincColors
    val soundCornerRadius by animateDpAsState(
        targetValue = if (soundEnabled) 14.dp else 24.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "sound_toggle_shape",
    )

    TopAppBar(
        windowInsets = WindowInsets.statusBars,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Savings,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column {
                    Text(
                        text = "PoupOinc",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = piggyName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        },
        actions = {
            FilledTonalIconToggleButton(
                checked = soundEnabled,
                onCheckedChange = { onToggleSound() },
                shape = RoundedCornerShape(soundCornerRadius),
                colors = IconButtonDefaults.filledTonalIconToggleButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            ) {
                Icon(
                    imageVector = if (soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                    contentDescription = if (soundEnabled) "Desativar sons" else "Ativar sons",
                    modifier = Modifier.size(20.dp),
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            FilledTonalIconButton(
                onClick = onOpenExportSettings,
                shape = RoundedCornerShape(14.dp),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = "Exportar e Configurações",
                    modifier = Modifier.size(20.dp),
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            FilledTonalButton(
                onClick = onRequestReset,
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = semanticColors.withdrawContainer,
                    contentColor = semanticColors.onWithdrawContainer,
                ),
                modifier = Modifier
                    .padding(end = 12.dp)
                    .height(40.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Zerar Cofrinho",
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Zerar",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
            }
        },
    )
}

@Composable
private fun HeroBalanceCard(
    piggyBank: PiggyBank,
    bounceTrigger: Int,
    isDepositPulse: Boolean,
    onPiggyTapped: () -> Unit,
    onEditGoalClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 2.dp,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AnimatedPiggyBank(
                modifier = Modifier.size(164.dp),
                bounceTrigger = bounceTrigger,
                isDepositPulse = isDepositPulse,
                onTap = onPiggyTapped,
            )

            Spacer(modifier = Modifier.height(6.dp))

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            ) {
                Text(
                    text = "SALDO ATUAL",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            AnimatedContent(
                targetState = piggyBank.balanceCents,
                transitionSpec = {
                    val direction = if (targetState >= initialState) 1 else -1
                    (slideInVertically(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow,
                        ),
                    ) { height -> direction * height / 2 } + fadeIn())
                        .togetherWith(
                            slideOutVertically { height -> -direction * height / 2 } + fadeOut(),
                        )
                        .using(SizeTransform(clip = false))
                },
                label = "animated_balance",
            ) { balanceCents ->
                Text(
                    text = CurrencyFormatter.format(balanceCents),
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontFeatureSettings = "tnum",
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
            )

            Spacer(modifier = Modifier.height(16.dp))

            GoalProgressSection(
                balanceCents = piggyBank.balanceCents,
                goalCents = piggyBank.goalCents,
                onEditGoalClick = onEditGoalClick,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun PrimaryActionButtonGroup(
    hasBalance: Boolean,
    onDepositClick: () -> Unit,
    onWithdrawClick: () -> Unit,
) {
    val semanticColors = MaterialTheme.poupOincColors

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Button(
            onClick = onDepositClick,
            modifier = Modifier
                .weight(1f)
                .height(56.dp),
            shape = RoundedCornerShape(
                topStart = 28.dp,
                bottomStart = 28.dp,
                topEnd = 12.dp,
                bottomEnd = 12.dp,
            ),
            contentPadding = PaddingValues(horizontal = 12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = semanticColors.deposit,
                contentColor = semanticColors.onDeposit,
            ),
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Guardar Dinheiro",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        FilledTonalButton(
            onClick = onWithdrawClick,
            modifier = Modifier
                .weight(1f)
                .height(56.dp),
            shape = RoundedCornerShape(
                topStart = 12.dp,
                bottomStart = 12.dp,
                topEnd = 28.dp,
                bottomEnd = 28.dp,
            ),
            contentPadding = PaddingValues(horizontal = 12.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = if (hasBalance) {
                    semanticColors.withdrawContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                },
                contentColor = if (hasBalance) {
                    semanticColors.onWithdrawContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            ),
        ) {
            Icon(
                imageVector = Icons.Rounded.Remove,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Retirar Dinheiro",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun MiniMonthlySummaryCard(
    summary: MonthlySummary,
    onClick: () -> Unit,
) {
    val semanticColors = MaterialTheme.poupOincColors
    val netPositive = summary.netCents >= 0L

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = CurrencyFormatter.formatMonthYear(summary.yearMonth),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Calendário",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MiniMetricTile(
                    label = "Guardado",
                    value = CurrencyFormatter.format(summary.depositedCents),
                    icon = Icons.AutoMirrored.Rounded.TrendingUp,
                    containerColor = semanticColors.depositContainer.copy(alpha = 0.7f),
                    contentColor = semanticColors.onDepositContainer,
                    accentColor = semanticColors.deposit,
                    modifier = Modifier.weight(1f),
                )
                MiniMetricTile(
                    label = "Retirado",
                    value = CurrencyFormatter.format(summary.withdrawnCents),
                    icon = Icons.AutoMirrored.Rounded.TrendingDown,
                    containerColor = semanticColors.withdrawContainer.copy(alpha = 0.7f),
                    contentColor = semanticColors.onWithdrawContainer,
                    accentColor = semanticColors.withdraw,
                    modifier = Modifier.weight(1f),
                )
                MiniMetricTile(
                    label = "Balanço",
                    value = CurrencyFormatter.formatNet(summary.netCents),
                    icon = Icons.Rounded.AccountBalanceWallet,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = if (netPositive) semanticColors.deposit else semanticColors.withdraw,
                    accentColor = if (netPositive) semanticColors.deposit else semanticColors.withdraw,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun MiniMetricTile(
    label: String,
    value: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFeatureSettings = "tnum",
                    fontWeight = FontWeight.Bold,
                ),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun RecentTransactionsSection(
    transactions: List<PiggyTransaction>,
    totalCount: Int,
    onViewAllClick: () -> Unit,
    onTransactionClick: (PiggyTransaction) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Últimas Movimentações",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                if (totalCount > 0) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Text(
                            text = totalCount.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }
            }

            TextButton(
                onClick = onViewAllClick,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Text(
                    text = "Ver tudo",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        if (transactions.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ReceiptLong,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Text(
                        text = "Nenhuma movimentação ainda",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "Toque em Guardar Dinheiro para fazer seu primeiro depósito no cofrinho.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                transactions.forEachIndexed { index, tx ->
                    ExpressiveTransactionRow(
                        transaction = tx,
                        shape = segmentedItemShape(index = index, count = transactions.size),
                        showTimeOnly = false,
                        onClick = { onTransactionClick(tx) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "HomeScreen - Light")
@Composable
private fun HomeScreenLightPreview() {
    PoupOincTheme(darkTheme = false) {
        HomeScreenContent(
            uiState = previewHomeUiState(),
            soundEnabled = true,
            onToggleSound = {},
            onOpenExportSettings = {},
            onNavigateToStatement = {},
            onNavigateToCalendar = {},
            onPiggyTapped = {},
            onSubmitTransaction = { _, _, _, _, _ -> true },
            onUpdateGoal = {},
            onResetPiggyBank = {},
            onDismissConfetti = {},
            onClearSnackbar = {},
        )
    }
}

@Preview(showBackground = true, name = "HomeScreen - Dark")
@Composable
private fun HomeScreenDarkPreview() {
    PoupOincTheme(darkTheme = true) {
        HomeScreenContent(
            uiState = previewHomeUiState(),
            soundEnabled = false,
            onToggleSound = {},
            onOpenExportSettings = {},
            onNavigateToStatement = {},
            onNavigateToCalendar = {},
            onPiggyTapped = {},
            onSubmitTransaction = { _, _, _, _, _ -> true },
            onUpdateGoal = {},
            onResetPiggyBank = {},
            onDismissConfetti = {},
            onClearSnackbar = {},
        )
    }
}

private fun previewHomeUiState(): HomeUiState {
    val now = 1_764_172_020_000L
    return HomeUiState(
        piggyBank = PiggyBank(
            id = 1L,
            name = "Meu Cofrinho",
            balanceCents = 85_000L,
            goalCents = 200_000L,
            createdAtMillis = now,
        ),
        recentTransactions = listOf(
            PiggyTransaction(
                id = 3L,
                type = TransactionType.DEPOSIT,
                amountCents = 5_000L,
                reason = "Mesada",
                balanceAfterCents = 85_000L,
                timestampMillis = now,
            ),
            PiggyTransaction(
                id = 2L,
                type = TransactionType.WITHDRAW,
                amountCents = 2_000L,
                reason = "Lanche",
                balanceAfterCents = 80_000L,
                timestampMillis = now - 86_400_000L,
            ),
            PiggyTransaction(
                id = 1L,
                type = TransactionType.DEPOSIT,
                amountCents = 82_000L,
                reason = "Economia",
                balanceAfterCents = 82_000L,
                timestampMillis = now - 172_800_000L,
            ),
        ),
        totalTransactionCount = 3,
        currentMonthSummary = MonthlySummary(
            yearMonth = YearMonth.of(2026, 11),
            depositedCents = 87_000L,
            withdrawnCents = 2_000L,
            netCents = 85_000L,
        ),
    )
}
