package com.example.financetracker.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.clickable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.financetracker.ui.components.DemoDataNotice
import com.example.financetracker.ui.components.FinanceCard
import com.example.financetracker.ui.components.FinanceScreenColumn
import com.example.financetracker.ui.components.FinanceSectionHeader
import com.example.financetracker.ui.components.FinanceTopBar
import com.example.financetracker.ui.main.FinanceUiState
import com.example.financetracker.ui.main.FinanceViewModel
import com.example.financetracker.ui.theme.FinanceSpacing
import com.example.financetracker.ui.theme.FinanceTrackerTheme
import com.example.financetracker.ui.theme.OnSurfaceVariant

private val currencyOptions = listOf(
    "RUB" to "Российский рубль, ₽",
    "USD" to "Доллар США, $",
    "EUR" to "Евро, €"
)

@Composable
fun ProfileScreen(
    state: FinanceUiState,
    viewModel: FinanceViewModel,
    onBack: () -> Unit
) {
    var showCurrencyDialog by remember { mutableStateOf(false) }
    var notificationsEnabled by remember { mutableStateOf(true) }
    var limitNotificationsEnabled by remember { mutableStateOf(true) }
    var weeklySummaryEnabled by remember { mutableStateOf(true) }
    var aiAdviceEnabled by remember { mutableStateOf(true) }
    var infoDialog by remember { mutableStateOf<Pair<String, String>?>(null) }
    val currencyLabel = currencyOptions.firstOrNull {
        it.first == state.selectedCurrencyCode
    }?.second ?: state.selectedCurrencyCode

    FinanceScreenColumn {
        FinanceTopBar(title = "Профиль", onBack = onBack)
        DemoDataNotice()
        FinanceCard {
            Text(
                "ДП",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text("Демо Пользователь", style = MaterialTheme.typography.titleLarge)
            Text("demo@example.com", color = OnSurfaceVariant)
        }

        FinanceSectionHeader("Финансы")
        FinanceCard {
            ProfileSettingRow(
                title = "Валюта",
                subtitle = currencyLabel,
                onClick = { showCurrencyDialog = true }
            )
            ProfileSettingRow(
                title = "Категории",
                subtitle = "Настройки категорий",
                onClick = {
                    infoDialog = "Категории" to
                        "Управление категориями будет доступно на следующем этапе."
                }
            )
            ProfileSettingRow(
                title = "Экспорт данных",
                subtitle = "CSV · демонстрационный экран",
                onClick = {
                    infoDialog = "Экспорт данных" to
                        "Экспорт станет доступен после подключения постоянного хранилища."
                }
            )
        }

        FinanceSectionHeader("Уведомления")
        FinanceCard {
            ProfileSwitchRow(
                "Уведомления",
                notificationsEnabled,
                onCheckedChange = { notificationsEnabled = it }
            )
            ProfileSwitchRow(
                "Превышение лимита",
                limitNotificationsEnabled,
                enabled = notificationsEnabled,
                onCheckedChange = { limitNotificationsEnabled = it }
            )
            ProfileSwitchRow(
                "Итоги недели",
                weeklySummaryEnabled,
                onCheckedChange = { weeklySummaryEnabled = it }
            )
            ProfileSwitchRow(
                "Советы AI",
                aiAdviceEnabled,
                onCheckedChange = { aiAdviceEnabled = it }
            )
        }

        FinanceSectionHeader("Аккаунт")
        FinanceCard {
            ProfileSettingRow(
                "Безопасность",
                "Настройки безопасности",
                onClick = {
                    infoDialog = "Безопасность" to
                        "Управление аккаунтом не подключено в демонстрационной версии."
                }
            )
            ProfileSettingRow(
                "Данные для AI",
                "Демонстрационные настройки",
                onClick = {
                    infoDialog = "Данные для AI" to
                        "Интеграции с AI API пока нет."
                }
            )
            ProfileSettingRow(
                "Выйти",
                "Недоступно в демо-режиме",
                onClick = {
                    infoDialog = "Аккаунт" to
                        "Авторизация не подключена в демонстрационной версии."
                }
            )
            TextButton(
                onClick = {
                    infoDialog = "Удаление аккаунта" to
                        "Аккаунт и серверные данные в демо-версии не создаются."
                }
            ) {
                Text("Удалить аккаунт", color = MaterialTheme.colorScheme.error)
            }
        }
        Text(
            "Настройки валюты и уведомлений пока действуют только до закрытия приложения.",
            style = MaterialTheme.typography.bodySmall,
            color = OnSurfaceVariant
        )
    }

    if (showCurrencyDialog) {
        AlertDialog(
            onDismissRequest = { showCurrencyDialog = false },
            title = { Text("Валюта") },
            text = {
                androidx.compose.foundation.layout.Column(
                    verticalArrangement = Arrangement.spacedBy(FinanceSpacing.small)
                ) {
                    currencyOptions.forEach { (code, label) ->
                        TextButton(
                            onClick = {
                                viewModel.selectCurrency(code)
                                showCurrencyDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (state.selectedCurrencyCode == code) "✓ $label"
                                else label,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        infoDialog?.let { (title, message) ->
                            AlertDialog(
                                onDismissRequest = { infoDialog = null },
                                title = { Text(title) },
                                text = { Text(message) },
                                confirmButton = {
                                    TextButton(onClick = { infoDialog = null }) { Text("Понятно") }
                                }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCurrencyDialog = false }) { Text("Закрыть") }
            }
        )
    }
}

@Composable
private fun ProfileSettingRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    androidx.compose.material3.ListItem(
        headlineContent = { Text(title, style = MaterialTheme.typography.bodyLarge) },
        supportingContent = {
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
        },
        trailingContent = {
            androidx.compose.material3.Icon(
                painter = androidx.compose.ui.res.painterResource(
                    com.composables.icons.lucide.R.drawable.lucide_ic_chevron_right
                ),
                contentDescription = null
            )
        },
        modifier = Modifier.clickable(onClick = onClick),
        colors = androidx.compose.material3.ListItemDefaults.colors(
            containerColor = androidx.compose.ui.graphics.Color.Transparent
        )
    )
}

@Composable
private fun ProfileSwitchRow(
    title: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, style = MaterialTheme.typography.bodyMedium)
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileScreenPreview() {
    FinanceTrackerTheme {
        val viewModel = remember { FinanceViewModel() }
        val state by viewModel.state.collectAsState()
        ProfileScreen(state, viewModel, onBack = {})
    }
}
