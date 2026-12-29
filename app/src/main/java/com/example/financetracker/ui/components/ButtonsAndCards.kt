package com.example.financetracker.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.financetracker.ui.theme.Error
import com.example.financetracker.ui.theme.FinanceSizes
import com.example.financetracker.ui.theme.FinanceSpacing
import com.example.financetracker.ui.theme.OutlineVariant
import com.example.financetracker.ui.theme.Primary
import com.example.financetracker.ui.theme.SecondaryContainer
import com.example.financetracker.ui.theme.Surface

enum class FinanceButtonVariant {
    PRIMARY,
    TONAL,
    OUTLINED,
    DANGER,
    TEXT
}

@Composable
fun FinanceButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    variant: FinanceButtonVariant = FinanceButtonVariant.PRIMARY
) {
    val buttonModifier = modifier.heightIn(min = FinanceSizes.minimumTouchTarget)
    val content: @Composable RowScope.() -> Unit = {
        Text(text = label, style = MaterialTheme.typography.labelLarge)
    }

    when (variant) {
        FinanceButtonVariant.PRIMARY -> Button(
            onClick = onClick,
            modifier = buttonModifier,
            enabled = enabled,
            shape = MaterialTheme.shapes.small,
            contentPadding = ButtonDefaults.ContentPadding,
            content = content
        )

        FinanceButtonVariant.TONAL -> FilledTonalButton(
            onClick = onClick,
            modifier = buttonModifier,
            enabled = enabled,
            shape = MaterialTheme.shapes.small,
            contentPadding = ButtonDefaults.ContentPadding,
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = SecondaryContainer,
                contentColor = Primary
            ),
            content = content
        )

        FinanceButtonVariant.OUTLINED -> OutlinedButton(
            onClick = onClick,
            modifier = buttonModifier,
            enabled = enabled,
            shape = MaterialTheme.shapes.small,
            border = BorderStroke(1.dp, OutlineVariant),
            contentPadding = ButtonDefaults.ContentPadding,
            content = content
        )

        FinanceButtonVariant.DANGER -> Button(
            onClick = onClick,
            modifier = buttonModifier,
            enabled = enabled,
            shape = MaterialTheme.shapes.small,
            colors = ButtonDefaults.buttonColors(
                containerColor = Error,
                contentColor = Surface
            ),
            content = content
        )

        FinanceButtonVariant.TEXT -> TextButton(
            onClick = onClick,
            modifier = buttonModifier,
            enabled = enabled,
            content = content
        )
    }
}

enum class FinanceCardVariant {
    DEFAULT,
    AI_HINT
}

@Composable
fun FinanceCard(
    modifier: Modifier = Modifier,
    variant: FinanceCardVariant = FinanceCardVariant.DEFAULT,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = when (variant) {
                FinanceCardVariant.DEFAULT -> MaterialTheme.colorScheme.surface
                FinanceCardVariant.AI_HINT -> SecondaryContainer
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, OutlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(FinanceSpacing.large),
            content = content
        )
    }
}
