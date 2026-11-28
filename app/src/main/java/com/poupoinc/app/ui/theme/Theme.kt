package com.poupoinc.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

@Immutable
data class PoupOincSemanticColors(
    val deposit: Color,
    val onDeposit: Color,
    val depositContainer: Color,
    val onDepositContainer: Color,
    val withdraw: Color,
    val onWithdraw: Color,
    val withdrawContainer: Color,
    val onWithdrawContainer: Color,
)

val LocalPoupOincSemanticColors = staticCompositionLocalOf { LightSemanticColors }

val MaterialTheme.poupOincColors: PoupOincSemanticColors
    @Composable
    @ReadOnlyComposable
    get() = LocalPoupOincSemanticColors.current

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PoupOincTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> PoupOincDarkColorScheme
        else -> PoupOincLightColorScheme
    }

    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

    CompositionLocalProvider(LocalPoupOincSemanticColors provides semanticColors) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = MotionScheme.expressive(),
            shapes = PoupOincShapes,
            typography = PoupOincTypography,
            content = content,
        )
    }
}
