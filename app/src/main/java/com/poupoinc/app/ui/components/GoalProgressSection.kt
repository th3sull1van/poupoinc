package com.poupoinc.app.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.poupoinc.app.domain.util.CurrencyFormatter
import com.poupoinc.app.ui.theme.PoupOincTheme
import com.poupoinc.app.ui.theme.poupOincColors

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun GoalProgressSection(
    balanceCents: Long,
    goalCents: Long,
    onEditGoalClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val safeBalance = balanceCents.coerceAtLeast(0L)
    val hasGoal = goalCents > 0L
    val targetProgress = if (hasGoal) {
        (safeBalance.toFloat() / goalCents.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val percentReached = if (hasGoal) {
        ((safeBalance * 100L) / goalCents).coerceAtLeast(0L)
    } else {
        0L
    }
    val isGoalReached = hasGoal && safeBalance >= goalCents
    val remainingCents = if (hasGoal) (goalCents - safeBalance).coerceAtLeast(0L) else 0L

    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "goalProgress",
    )

    val strokeWidthPx = with(LocalDensity.current) { 8.dp.toPx() }
    val wavyStroke = remember(strokeWidthPx) {
        Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
    }

    val semanticColors = MaterialTheme.poupOincColors
    val indicatorColor = if (isGoalReached) semanticColors.deposit else MaterialTheme.colorScheme.primary
    val trackColor = if (isGoalReached) {
        semanticColors.depositContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerHighest
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Flag,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = indicatorColor,
                )
                Text(
                    text = if (hasGoal) {
                        "Meta: ${CurrencyFormatter.format(goalCents)}"
                    } else {
                        "Sem meta definida"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            TextButton(
                onClick = onEditGoalClick,
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Alterar meta",
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }

        LinearWavyProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp),
            color = indicatorColor,
            trackColor = trackColor,
            stroke = wavyStroke,
            trackStroke = wavyStroke,
            amplitude = { p -> if (p in 0.01f..0.99f) 1f else 0f },
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${percentReached}% alcançado",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = indicatorColor,
            )

            Text(
                text = when {
                    isGoalReached -> "Meta atingida! 🎉"
                    hasGoal -> "Faltam ${CurrencyFormatter.format(remainingCents)}"
                    else -> "Toque em alterar meta"
                },
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (isGoalReached) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (isGoalReached) {
                    semanticColors.deposit
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GoalProgressInProgressPreview() {
    PoupOincTheme {
        Surface {
            GoalProgressSection(
                balanceCents = 75_000L,
                goalCents = 200_000L,
                onEditGoalClick = {},
                modifier = Modifier.padding(20.dp),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GoalProgressReachedPreview() {
    PoupOincTheme {
        Surface {
            GoalProgressSection(
                balanceCents = 220_000L,
                goalCents = 200_000L,
                onEditGoalClick = {},
                modifier = Modifier.padding(20.dp),
            )
        }
    }
}
