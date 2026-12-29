package com.example.financetracker.ui.operations

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.financetracker.data.demo.FinanceDemoData
import com.example.financetracker.data.demo.FinanceOperation
import com.example.financetracker.data.demo.OperationType
import com.example.financetracker.ui.components.CategoryIcon
import com.example.financetracker.ui.components.MoneyAmount
import com.example.financetracker.ui.theme.FinanceSpacing
import com.example.financetracker.ui.theme.OnSurfaceVariant
import com.example.financetracker.ui.theme.Success
import java.math.BigDecimal

@Composable
fun OperationRow(
    operation: FinanceOperation,
    currencyCode: String = "RUB",
    onClick: (() -> Unit)? = null
) {
    val category = FinanceDemoData.categories.firstOrNull {
        it.id == operation.categoryId
    } ?: FinanceDemoData.categories.last()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick == null) Modifier else Modifier.clickable(onClick = onClick))
            .then(
                if (onClick == null) Modifier else Modifier.semantics(mergeDescendants = true) {
                    role = Role.Button
                }
            )
            .padding(vertical = FinanceSpacing.small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(FinanceSpacing.medium)
    ) {
        CategoryIcon(icon = category.iconRes, style = category.style)
        androidx.compose.foundation.layout.Column(modifier = Modifier.weight(1f)) {
            Text(
                text = operation.title,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "${operation.categoryName} · ${operation.dateLabel}",
                style = MaterialTheme.typography.bodySmall,
                color = OnSurfaceVariant
            )
        }
        MoneyAmount(
            amount = if (operation.type == OperationType.EXPENSE) {
                operation.amount.negate()
            } else {
                operation.amount
            },
            currencyCode = currencyCode,
            style = MaterialTheme.typography.titleSmall,
            color = if (operation.type == OperationType.INCOME) Success else Color.Unspecified
        )
    }
}

@Composable
fun FinanceMetric(
    label: String,
    amount: BigDecimal,
    currencyCode: String,
    modifier: Modifier = Modifier,
    amountColor: Color = Color.Unspecified,
    compact: Boolean = false
) {
    androidx.compose.foundation.layout.Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = OnSurfaceVariant)
        MoneyAmount(
            amount = amount,
            currencyCode = currencyCode,
            style = if (compact) MaterialTheme.typography.titleMedium
            else MaterialTheme.typography.titleLarge,
            color = amountColor
        )
    }
}
