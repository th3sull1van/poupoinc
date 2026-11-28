package com.poupoinc.app.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Vibrant PoupOinc brand palette
val PinkPrimaryLight = Color(0xFFD81B60)
val PinkOnPrimaryLight = Color(0xFFFFFFFF)
val PinkPrimaryContainerLight = Color(0xFFFFD9E2)
val PinkOnPrimaryContainerLight = Color(0xFF3E001D)

val CoralSecondaryLight = Color(0xFFF4511E)
val CoralOnSecondaryLight = Color(0xFFFFFFFF)
val CoralSecondaryContainerLight = Color(0xFFFFDBD0)
val CoralOnSecondaryContainerLight = Color(0xFF3A0B00)

val AmberTertiaryLight = Color(0xFFFB8C00)
val AmberOnTertiaryLight = Color(0xFFFFFFFF)
val AmberTertiaryContainerLight = Color(0xFFFFE0B2)
val AmberOnTertiaryContainerLight = Color(0xFF311B00)

val SurfaceLight = Color(0xFFFFF8F9)
val OnSurfaceLight = Color(0xFF22191C)
val SurfaceVariantLight = Color(0xFFF5DDE2)
val OnSurfaceVariantLight = Color(0xFF534247)
val SurfaceContainerLowestLight = Color(0xFFFFFFFF)
val SurfaceContainerLowLight = Color(0xFFFFF0F3)
val SurfaceContainerLight = Color(0xFFFCE8ED)
val SurfaceContainerHighLight = Color(0xFFF6E1E7)
val SurfaceContainerHighestLight = Color(0xFFF0DBE1)
val OutlineLight = Color(0xFF857277)
val OutlineVariantLight = Color(0xFFD8C1C6)

val PinkPrimaryDark = Color(0xFFFF80AB)
val PinkOnPrimaryDark = Color(0xFF5E0028)
val PinkPrimaryContainerDark = Color(0xFF8E003B)
val PinkOnPrimaryContainerDark = Color(0xFFFFD9E2)

val CoralSecondaryDark = Color(0xFFFFAB91)
val CoralOnSecondaryDark = Color(0xFF5B1B05)
val CoralSecondaryContainerDark = Color(0xFF832A0B)
val CoralOnSecondaryContainerDark = Color(0xFFFFDBD0)

val AmberTertiaryDark = Color(0xFFFFB74D)
val AmberOnTertiaryDark = Color(0xFF4B2800)
val AmberTertiaryContainerDark = Color(0xFF6E3D00)
val AmberOnTertiaryContainerDark = Color(0xFFFFE0B2)

val SurfaceDark = Color(0xFF191114)
val OnSurfaceDark = Color(0xFFF0DFE3)
val SurfaceVariantDark = Color(0xFF534247)
val OnSurfaceVariantDark = Color(0xFFD8C1C6)
val SurfaceContainerLowestDark = Color(0xFF140C0F)
val SurfaceContainerLowDark = Color(0xFF22191C)
val SurfaceContainerDark = Color(0xFF261D20)
val SurfaceContainerHighDark = Color(0xFF31272B)
val SurfaceContainerHighestDark = Color(0xFF3C3236)
val OutlineDark = Color(0xFFA08C91)
val OutlineVariantDark = Color(0xFF534247)

// Semantic financial colors
val DepositEmeraldLight = Color(0xFF059669)
val OnDepositEmeraldLight = Color(0xFFFFFFFF)
val DepositContainerLight = Color(0xFFD1FAE5)
val OnDepositContainerLight = Color(0xFF064E3B)

val WithdrawRoseLight = Color(0xFFE11D48)
val OnWithdrawRoseLight = Color(0xFFFFFFFF)
val WithdrawContainerLight = Color(0xFFFFE4E6)
val OnWithdrawContainerLight = Color(0xFF881337)

val DepositEmeraldDark = Color(0xFF34D399)
val OnDepositEmeraldDark = Color(0xFF022C22)
val DepositContainerDark = Color(0xFF064E3B)
val OnDepositContainerDark = Color(0xFFD1FAE5)

val WithdrawRoseDark = Color(0xFFFB7185)
val OnWithdrawRoseDark = Color(0xFF4C0519)
val WithdrawContainerDark = Color(0xFF881337)
val OnWithdrawContainerDark = Color(0xFFFFE4E6)

// Piggy bank illustration accents
val PiggyBodyPink = Color(0xFFFF6B9D)
val PiggyBodyLight = Color(0xFFFF9EC0)
val PiggyBodyShadow = Color(0xFFE8467F)
val PiggySnoutPink = Color(0xFFFF8BB3)
val PiggyDarkFeature = Color(0xFF4A102A)
val PiggyBlush = Color(0xFFFF4D88)
val CoinGoldLight = Color(0xFFFFE066)
val CoinGold = Color(0xFFFFB703)
val CoinGoldBorder = Color(0xFFD97706)

val PoupOincLightColorScheme = lightColorScheme(
    primary = PinkPrimaryLight,
    onPrimary = PinkOnPrimaryLight,
    primaryContainer = PinkPrimaryContainerLight,
    onPrimaryContainer = PinkOnPrimaryContainerLight,
    secondary = CoralSecondaryLight,
    onSecondary = CoralOnSecondaryLight,
    secondaryContainer = CoralSecondaryContainerLight,
    onSecondaryContainer = CoralOnSecondaryContainerLight,
    tertiary = AmberTertiaryLight,
    onTertiary = AmberOnTertiaryLight,
    tertiaryContainer = AmberTertiaryContainerLight,
    onTertiaryContainer = AmberOnTertiaryContainerLight,
    background = SurfaceLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    surfaceContainerLowest = SurfaceContainerLowestLight,
    surfaceContainerLow = SurfaceContainerLowLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
    surfaceContainerHighest = SurfaceContainerHighestLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,
    error = WithdrawRoseLight,
    onError = OnWithdrawRoseLight,
    errorContainer = WithdrawContainerLight,
    onErrorContainer = OnWithdrawContainerLight,
)

val PoupOincDarkColorScheme = darkColorScheme(
    primary = PinkPrimaryDark,
    onPrimary = PinkOnPrimaryDark,
    primaryContainer = PinkPrimaryContainerDark,
    onPrimaryContainer = PinkOnPrimaryContainerDark,
    secondary = CoralSecondaryDark,
    onSecondary = CoralOnSecondaryDark,
    secondaryContainer = CoralSecondaryContainerDark,
    onSecondaryContainer = CoralOnSecondaryContainerDark,
    tertiary = AmberTertiaryDark,
    onTertiary = AmberOnTertiaryDark,
    tertiaryContainer = AmberTertiaryContainerDark,
    onTertiaryContainer = AmberOnTertiaryContainerDark,
    background = SurfaceDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    surfaceContainerLowest = SurfaceContainerLowestDark,
    surfaceContainerLow = SurfaceContainerLowDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    surfaceContainerHighest = SurfaceContainerHighestDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    error = WithdrawRoseDark,
    onError = OnWithdrawRoseDark,
    errorContainer = WithdrawContainerDark,
    onErrorContainer = OnWithdrawContainerDark,
)

val LightSemanticColors = PoupOincSemanticColors(
    deposit = DepositEmeraldLight,
    onDeposit = OnDepositEmeraldLight,
    depositContainer = DepositContainerLight,
    onDepositContainer = OnDepositContainerLight,
    withdraw = WithdrawRoseLight,
    onWithdraw = OnWithdrawRoseLight,
    withdrawContainer = WithdrawContainerLight,
    onWithdrawContainer = OnWithdrawContainerLight,
)

val DarkSemanticColors = PoupOincSemanticColors(
    deposit = DepositEmeraldDark,
    onDeposit = OnDepositEmeraldDark,
    depositContainer = DepositContainerDark,
    onDepositContainer = OnDepositContainerDark,
    withdraw = WithdrawRoseDark,
    onWithdraw = OnWithdrawRoseDark,
    withdrawContainer = WithdrawContainerDark,
    onWithdrawContainer = OnWithdrawContainerDark,
)
