package com.example.financetracker.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.financetracker.ui.theme.Error
import com.example.financetracker.ui.theme.FinanceSizes
import com.example.financetracker.ui.theme.OnSurface
import com.example.financetracker.ui.theme.OnSurfaceVariant
import com.example.financetracker.ui.theme.OutlineVariant
import com.example.financetracker.ui.theme.Primary
import com.example.financetracker.ui.theme.PrimaryContainer
import com.example.financetracker.ui.theme.Surface

@Composable
fun FinanceTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    isError: Boolean = false,
    supportingText: String? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    singleLine: Boolean = true,
    readOnly: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.heightIn(min = FinanceSizes.minimumTouchTarget),
        label = { Text(label) },
        placeholder = placeholder?.let { text -> { Text(text) } },
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        supportingText = if (supportingText == null) {
            null
        } else {
            {
                Text(
                    text = supportingText,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isError) Error else OnSurfaceVariant
                )
            }
        },
        isError = isError,
        singleLine = singleLine,
        readOnly = readOnly,
        shape = MaterialTheme.shapes.small,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = OnSurface,
            unfocusedTextColor = OnSurface,
            focusedBorderColor = Primary,
            unfocusedBorderColor = OutlineVariant,
            errorBorderColor = Error,
            focusedLabelColor = Primary,
            unfocusedLabelColor = OnSurfaceVariant,
            errorLabelColor = Error,
            cursorColor = Primary
        )
    )
}

@Composable
fun FinanceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: @Composable (() -> Unit)? = null
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        modifier = modifier.heightIn(min = FinanceSizes.minimumTouchTarget),
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium
            )
        },
        leadingIcon = leadingIcon,
        shape = MaterialTheme.shapes.extraSmall,
        border = BorderStroke(1.dp, if (selected) Primary else OutlineVariant),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = Surface,
            labelColor = OnSurfaceVariant,
            selectedContainerColor = PrimaryContainer,
            selectedLabelColor = Primary
        )
    )
}
