package com.poupoinc.app.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.poupoinc.app.domain.util.CurrencyFormatter
import com.poupoinc.app.ui.theme.PoupOincTheme

private const val MAX_CURRENCY_CENTS = 999_999_999L

@Composable
fun CurrencyTextField(
    cents: Long,
    onCentsChange: (Long) -> Unit,
    label: String = "Valor",
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    supportingText: String? = null,
) {
    val safeCents = cents.coerceIn(0L, MAX_CURRENCY_CENTS)
    val formattedText = CurrencyFormatter.format(safeCents)
    val currentDigits = formattedText.filter { it.isDigit() }

    val textFieldValue = TextFieldValue(
        text = formattedText,
        selection = TextRange(formattedText.length),
    )

    OutlinedTextField(
        value = textFieldValue,
        onValueChange = { incoming ->
            val incomingDigits = incoming.text.filter { it.isDigit() }
            val updatedCents = when {
                // Backspace deleted a formatting character (comma/dot/space) instead of a digit
                incoming.text.length < formattedText.length && incomingDigits == currentDigits -> {
                    safeCents / 10L
                }
                else -> {
                    val trimmed = incomingDigits.trimStart('0')
                    when {
                        trimmed.isEmpty() -> 0L
                        trimmed.length > 9 -> safeCents
                        else -> trimmed.toLongOrNull()?.coerceAtMost(MAX_CURRENCY_CENTS) ?: safeCents
                    }
                }
            }
            if (updatedCents != safeCents) {
                onCentsChange(updatedCents)
            }
        },
        modifier = modifier.fillMaxWidth(),
        label = { Text(text = label) },
        singleLine = true,
        isError = isError,
        textStyle = MaterialTheme.typography.headlineSmall.copy(
            fontFeatureSettings = "tnum",
        ),
        shape = RoundedCornerShape(20.dp),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.NumberPassword,
        ),
        trailingIcon = if (safeCents > 0L) {
            {
                IconButton(onClick = { onCentsChange(0L) }) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Limpar valor",
                    )
                }
            }
        } else {
            null
        },
        supportingText = supportingText?.let { message ->
            { Text(text = message) }
        },
    )
}

@Preview(showBackground = true)
@Composable
private fun CurrencyTextFieldPreview() {
    PoupOincTheme {
        Surface {
            CurrencyTextField(
                cents = 15_250L,
                onCentsChange = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
