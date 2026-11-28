package com.poupoinc.app.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.poupoinc.app.di.AppContainer
import com.poupoinc.app.domain.model.PiggyBank
import com.poupoinc.app.domain.model.UserPreferences
import com.poupoinc.app.ui.calendar.CalendarScreen
import com.poupoinc.app.ui.calendar.CalendarViewModel
import com.poupoinc.app.ui.home.HomeScreen
import com.poupoinc.app.ui.home.HomeViewModel
import com.poupoinc.app.ui.home.ResetPiggyBankDialog
import com.poupoinc.app.ui.settings.ExportAndSettingsSheet
import com.poupoinc.app.ui.statement.StatementScreen
import com.poupoinc.app.ui.statement.StatementViewModel
import java.io.IOException
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val EXPORT_TIMESTAMP_FORMATTER: DateTimeFormatter =
    DateTimeFormatter.ofPattern("yyyyMMdd_HHmm")

@Composable
fun PoupOincNavShell(
    appContainer: AppContainer,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val homeViewModel: HomeViewModel = viewModel(
        factory = HomeViewModel.factory(appContainer)
    )
    val statementViewModel: StatementViewModel = viewModel(
        factory = StatementViewModel.factory(appContainer)
    )
    val calendarViewModel: CalendarViewModel = viewModel(
        factory = CalendarViewModel.factory(appContainer)
    )

    val preferences by appContainer.userPreferencesRepository.preferences
        .collectAsStateWithLifecycle(initialValue = UserPreferences())
    val piggyBank by appContainer.piggyBankRepository.piggyBank
        .collectAsStateWithLifecycle(initialValue = PiggyBank())
    val transactions by appContainer.piggyBankRepository.transactions
        .collectAsStateWithLifecycle(initialValue = emptyList())

    var selectedRouteKey by rememberSaveable { mutableStateOf(AppDestination.Home.routeKey) }
    val currentDestination = AppDestination.fromRouteKey(selectedRouteKey)

    var showExportSettingsSheet by rememberSaveable { mutableStateOf(false) }
    var showResetDialog by rememberSaveable { mutableStateOf(false) }

    val globalSnackbarHostState = remember { SnackbarHostState() }

    fun showGlobalMessage(message: String) {
        scope.launch {
            globalSnackbarHostState.currentSnackbarData?.dismiss()
            globalSnackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
        }
    }

    // SAF Launcher: Export CSV
    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val result = runCatching {
                val csvContent = appContainer.piggyBankRepository.exportCsv()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { stream ->
                        stream.write(csvContent.toByteArray(Charsets.UTF_8))
                        stream.flush()
                    } ?: throw IOException("Não foi possível abrir o arquivo para escrita.")
                }
            }
            if (result.isSuccess) {
                showGlobalMessage("Extrato CSV exportado com sucesso!")
            } else {
                showGlobalMessage("Erro ao exportar CSV: ${result.exceptionOrNull()?.localizedMessage ?: "tente novamente"}")
            }
        }
    }

    // SAF Launcher: Export PDF
    val exportPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val bankSnapshot = piggyBank
        val txSnapshot = transactions
        scope.launch {
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { stream ->
                        appContainer.pdfReportGenerator.generateStatementPdf(
                            piggyBank = bankSnapshot,
                            transactions = txSnapshot,
                            outputStream = stream
                        )
                        stream.flush()
                    } ?: throw IOException("Não foi possível abrir o arquivo PDF.")
                }
            }
            if (result.isSuccess) {
                showGlobalMessage("Relatório PDF salvo com sucesso!")
            } else {
                showGlobalMessage("Erro ao gerar PDF: ${result.exceptionOrNull()?.localizedMessage ?: "tente novamente"}")
            }
        }
    }

    // SAF Launcher: Export JSON Backup
    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val result = runCatching {
                val jsonContent = appContainer.piggyBankRepository.exportJsonBackup()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { stream ->
                        stream.write(jsonContent.toByteArray(Charsets.UTF_8))
                        stream.flush()
                    } ?: throw IOException("Não foi possível salvar o backup.")
                }
            }
            if (result.isSuccess) {
                showGlobalMessage("Backup JSON salvo com sucesso!")
            } else {
                showGlobalMessage("Erro ao salvar backup: ${result.exceptionOrNull()?.localizedMessage ?: "tente novamente"}")
            }
        }
    }

    // SAF Launcher: Import JSON Backup
    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val readResult = runCatching {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                        it.readText()
                    } ?: throw IOException("Não foi possível ler o arquivo selecionado.")
                }
            }
            readResult.fold(
                onSuccess = { jsonText ->
                    val importResult = appContainer.piggyBankRepository.importJsonBackup(jsonText)
                    importResult.fold(
                        onSuccess = { count ->
                            val countLabel = if (count == 1) "1 movimentação" else "$count movimentações"
                            showGlobalMessage("Backup restaurado! $countLabel importadas.")
                        },
                        onFailure = { error ->
                            showGlobalMessage("Backup inválido: ${error.localizedMessage ?: "verifique o arquivo"}")
                        }
                    )
                },
                onFailure = { error ->
                    showGlobalMessage("Erro ao abrir arquivo: ${error.localizedMessage ?: "tente novamente"}")
                }
            )
        }
    }

    fun launchCsvExport() {
        val stamp = LocalDateTime.now().format(EXPORT_TIMESTAMP_FORMATTER)
        exportCsvLauncher.launch("poupOinc_extrato_$stamp.csv")
    }

    fun launchPdfExport() {
        val stamp = LocalDateTime.now().format(EXPORT_TIMESTAMP_FORMATTER)
        exportPdfLauncher.launch("poupOinc_relatorio_$stamp.pdf")
    }

    fun launchJsonBackupExport() {
        val stamp = LocalDateTime.now().format(EXPORT_TIMESTAMP_FORMATTER)
        exportJsonLauncher.launch("poupOinc_backup_$stamp.json")
    }

    fun launchJsonBackupImport() {
        importJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
    }

    BackHandler(enabled = currentDestination != AppDestination.Home) {
        selectedRouteKey = AppDestination.Home.routeKey
    }

    val navSuiteColors = NavigationSuiteDefaults.colors(
        navigationBarContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        navigationRailContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
    )

    NavigationSuiteScaffold(
        modifier = modifier.fillMaxSize(),
        navigationSuiteColors = navSuiteColors,
        navigationSuiteItems = {
            AppDestination.topLevelDestinations.forEach { destination ->
                val isSelected = currentDestination == destination
                item(
                    selected = isSelected,
                    onClick = {
                        if (!isSelected) {
                            if (preferences.hapticsEnabled) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            selectedRouteKey = destination.routeKey
                        }
                    },
                    icon = {
                        Icon(
                            imageVector = if (isSelected) {
                                destination.selectedIcon
                            } else {
                                destination.unselectedIcon
                            },
                            contentDescription = destination.label
                        )
                    },
                    label = {
                        Text(
                            text = destination.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                )
            }
        }
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = globalSnackbarHostState) }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                AnimatedContent(
                    targetState = currentDestination,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(200)) togetherWith
                            fadeOut(animationSpec = tween(160))
                    },
                    label = "tabTransition"
                ) { destination ->
                    when (destination) {
                        AppDestination.Home -> {
                            HomeScreen(
                                viewModel = homeViewModel,
                                soundEnabled = preferences.soundEnabled,
                                onToggleSound = {
                                    scope.launch {
                                        appContainer.userPreferencesRepository.setSoundEnabled(
                                            !preferences.soundEnabled
                                        )
                                    }
                                },
                                onOpenExportSettings = { showExportSettingsSheet = true },
                                onNavigateToStatement = {
                                    selectedRouteKey = AppDestination.Statement.routeKey
                                },
                                onNavigateToCalendar = {
                                    selectedRouteKey = AppDestination.Calendar.routeKey
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        AppDestination.Statement -> {
                            StatementScreen(
                                viewModel = statementViewModel,
                                onOpenExportSettings = { showExportSettingsSheet = true },
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        AppDestination.Calendar -> {
                            CalendarScreen(
                                viewModel = calendarViewModel,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }
    }

    if (showExportSettingsSheet) {
        ExportAndSettingsSheet(
            piggyBank = piggyBank,
            transactions = transactions,
            preferences = preferences,
            onDismiss = { showExportSettingsSheet = false },
            onExportCsv = {
                showExportSettingsSheet = false
                launchCsvExport()
            },
            onExportPdf = {
                showExportSettingsSheet = false
                launchPdfExport()
            },
            onExportBackupJson = {
                showExportSettingsSheet = false
                launchJsonBackupExport()
            },
            onImportBackupJson = {
                showExportSettingsSheet = false
                launchJsonBackupImport()
            },
            onSetThemeMode = { mode ->
                scope.launch {
                    appContainer.userPreferencesRepository.setThemeMode(mode)
                }
            },
            onSetDynamicColor = { enabled ->
                scope.launch {
                    appContainer.userPreferencesRepository.setDynamicColor(enabled)
                }
            },
            onSetSoundEnabled = { enabled ->
                scope.launch {
                    appContainer.userPreferencesRepository.setSoundEnabled(enabled)
                }
            },
            onSetHapticsEnabled = { enabled ->
                scope.launch {
                    appContainer.userPreferencesRepository.setHapticsEnabled(enabled)
                }
            },
            onRequestReset = {
                showExportSettingsSheet = false
                showResetDialog = true
            }
        )
    }

    if (showResetDialog) {
        ResetPiggyBankDialog(
            onDismiss = { showResetDialog = false },
            onConfirmReset = {
                showResetDialog = false
                scope.launch {
                    appContainer.piggyBankRepository.resetPiggyBank()
                    showGlobalMessage("Cofrinho zerado com sucesso.")
                }
            },
            onExportBackupFirst = {
                showResetDialog = false
                launchJsonBackupExport()
            }
        )
    }
}
