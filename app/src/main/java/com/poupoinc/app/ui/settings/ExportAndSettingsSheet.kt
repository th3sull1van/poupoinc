package com.poupoinc.app.ui.settings

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.poupoinc.app.domain.model.PiggyBank
import com.poupoinc.app.domain.model.PiggyTransaction
import com.poupoinc.app.domain.model.ThemeMode
import com.poupoinc.app.domain.model.UserPreferences
import com.poupoinc.app.domain.util.CurrencyFormatter
import com.poupoinc.app.ui.theme.poupOincColors
import com.poupoinc.app.ui.theme.segmentedItemShape

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportAndSettingsSheet(
    piggyBank: PiggyBank,
    transactions: List<PiggyTransaction>,
    preferences: UserPreferences,
    onDismiss: () -> Unit,
    onExportCsv: () -> Unit,
    onExportPdf: () -> Unit,
    onExportBackupJson: () -> Unit,
    onImportBackupJson: () -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSetSoundEnabled: (Boolean) -> Unit,
    onSetHapticsEnabled: (Boolean) -> Unit,
    onRequestReset: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val semanticColors = MaterialTheme.poupOincColors
    val supportsDynamicColor = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val txLabel = if (transactions.size == 1) "1 movimentação" else "${transactions.size} movimentações"

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Exportar & Configurações",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Saldo: ${CurrencyFormatter.format(piggyBank.balanceCents)} • $txLabel",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFeatureSettings = "tnum",
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Fechar",
                    )
                }
            }

            // Section 1: Exportar & Backup
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionLabel(text = "EXPORTAR & BACKUP")

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    SettingsActionRow(
                        title = "Exportar CSV",
                        subtitle = "Planilha compatível com Excel e Google Sheets",
                        icon = Icons.Rounded.TableChart,
                        iconContainerColor = semanticColors.depositContainer,
                        iconTint = semanticColors.onDepositContainer,
                        shape = segmentedItemShape(index = 0, count = 4),
                        onClick = onExportCsv,
                    )
                    SettingsActionRow(
                        title = "Exportar Relatório PDF",
                        subtitle = "Extrato A4 formatado para imprimir ou compartilhar",
                        icon = Icons.Rounded.PictureAsPdf,
                        iconContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                        shape = segmentedItemShape(index = 1, count = 4),
                        onClick = onExportPdf,
                    )
                    SettingsActionRow(
                        title = "Salvar Backup JSON",
                        subtitle = "Guarde uma cópia completa do cofrinho",
                        icon = Icons.Rounded.Backup,
                        iconContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                        shape = segmentedItemShape(index = 2, count = 4),
                        onClick = onExportBackupJson,
                    )
                    SettingsActionRow(
                        title = "Restaurar Backup JSON",
                        subtitle = "Importe dados de um arquivo salvo anteriormente",
                        icon = Icons.Rounded.Restore,
                        iconContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                        shape = segmentedItemShape(index = 3, count = 4),
                        onClick = onImportBackupJson,
                    )
                }
            }

            // Section 2: Aparência & Feedback
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionLabel(text = "APARÊNCIA & FEEDBACK")

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "Tema do aplicativo",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )

                        val themeModes = listOf(
                            Triple(ThemeMode.SYSTEM, "Sistema", Icons.Rounded.BrightnessAuto),
                            Triple(ThemeMode.LIGHT, "Claro", Icons.Rounded.LightMode),
                            Triple(ThemeMode.DARK, "Escuro", Icons.Rounded.DarkMode),
                        )

                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            themeModes.forEachIndexed { index, (mode, label, icon) ->
                                SegmentedButton(
                                    selected = preferences.themeMode == mode,
                                    onClick = { onSetThemeMode(mode) },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = themeModes.size,
                                    ),
                                    icon = {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                )
                            }
                        }
                    }
                }

                val toggleCount = if (supportsDynamicColor) 3 else 2
                var toggleIndex = 0

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    if (supportsDynamicColor) {
                        SettingsSwitchRow(
                            title = "Dynamic Color (Material You)",
                            subtitle = "Adapta as cores do app ao seu papel de parede",
                            icon = Icons.Rounded.Palette,
                            checked = preferences.dynamicColor,
                            onCheckedChange = onSetDynamicColor,
                            shape = segmentedItemShape(index = toggleIndex++, count = toggleCount),
                        )
                    }

                    SettingsSwitchRow(
                        title = "Efeitos Sonoros",
                        subtitle = "Sons de moeda, retirada, oinc e meta atingida",
                        icon = Icons.Rounded.VolumeUp,
                        checked = preferences.soundEnabled,
                        onCheckedChange = onSetSoundEnabled,
                        shape = segmentedItemShape(index = toggleIndex++, count = toggleCount),
                    )

                    SettingsSwitchRow(
                        title = "Vibração (Háptico)",
                        subtitle = "Retorno tátil suave nos botões e no porquinho",
                        icon = Icons.Rounded.Vibration,
                        checked = preferences.hapticsEnabled,
                        onCheckedChange = onSetHapticsEnabled,
                        shape = segmentedItemShape(index = toggleIndex, count = toggleCount),
                    )
                }
            }

            // Section 3: Zona de Perigo
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionLabel(
                    text = "ZONA DE PERIGO",
                    color = semanticColors.withdraw,
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = semanticColors.withdrawContainer.copy(alpha = 0.55f),
                    border = BorderStroke(
                        width = 1.dp,
                        color = semanticColors.withdraw.copy(alpha = 0.35f),
                    ),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "Apague o saldo e todas as movimentações para começar um novo ciclo.",
                            style = MaterialTheme.typography.bodySmall,
                            color = semanticColors.onWithdrawContainer,
                        )

                        Button(
                            onClick = onRequestReset,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = semanticColors.withdraw,
                                contentColor = semanticColors.onWithdraw,
                            ),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteForever,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Zerar Cofrinho",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(
    text: String,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.ExtraBold,
        color = color,
        modifier = Modifier.padding(start = 4.dp),
    )
}

@Composable
private fun SettingsActionRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconContainerColor: Color,
    iconTint: Color,
    shape: Shape,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconContainerColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp),
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    shape: Shape,
) {
    Surface(
        onClick = { onCheckedChange(!checked) },
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
            )
        }
    }
}
