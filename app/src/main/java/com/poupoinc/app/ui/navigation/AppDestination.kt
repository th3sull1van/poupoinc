package com.poupoinc.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.serialization.Serializable

@Serializable
sealed interface AppDestination {

    val routeKey: String
        get() = when (this) {
            Home -> "home"
            Statement -> "statement"
            Calendar -> "calendar"
        }

    val label: String
        get() = when (this) {
            Home -> "Cofrinho"
            Statement -> "Extrato"
            Calendar -> "Calendário"
        }

    val selectedIcon: ImageVector
        get() = when (this) {
            Home -> Icons.Rounded.Savings
            Statement -> Icons.AutoMirrored.Rounded.ReceiptLong
            Calendar -> Icons.Rounded.CalendarMonth
        }

    val unselectedIcon: ImageVector
        get() = when (this) {
            Home -> Icons.Outlined.Savings
            Statement -> Icons.AutoMirrored.Outlined.ReceiptLong
            Calendar -> Icons.Outlined.CalendarMonth
        }

    @Serializable
    data object Home : AppDestination

    @Serializable
    data object Statement : AppDestination

    @Serializable
    data object Calendar : AppDestination

    companion object {
        val topLevelDestinations: List<AppDestination>
            get() = listOf(Home, Statement, Calendar)

        fun fromRouteKey(key: String): AppDestination = when (key) {
            "statement" -> Statement
            "calendar" -> Calendar
            else -> Home
        }
    }
}
