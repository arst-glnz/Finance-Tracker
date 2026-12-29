package com.example.financetracker.ui.ai_assistant

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.composables.icons.lucide.R as LucideR
import com.example.financetracker.ui.components.DemoDataNotice
import com.example.financetracker.ui.components.FinanceButton
import com.example.financetracker.ui.components.FinanceCard
import com.example.financetracker.ui.components.FinanceCardVariant
import com.example.financetracker.ui.components.FinanceChip
import com.example.financetracker.ui.components.FinanceScreenColumn
import com.example.financetracker.ui.components.FinanceTextField
import com.example.financetracker.ui.components.FinanceTopBar
import com.example.financetracker.ui.components.formatCurrency
import com.example.financetracker.ui.main.FinanceUiState
import com.example.financetracker.ui.theme.FinanceSpacing
import com.example.financetracker.ui.theme.FinanceTrackerTheme
import com.example.financetracker.ui.theme.OnSurfaceVariant
import com.example.financetracker.ui.theme.Primary

private data class ChatMessage(val text: String, val fromAssistant: Boolean)

@Composable
fun AiAssistantScreen(
    state: FinanceUiState,
    onOpenForecast: () -> Unit,
    onOpenBudgets: () -> Unit
) {
    val currency = state.selectedCurrencyCode
    val messages = remember(currency) {
        mutableStateListOf(
            ChatMessage("Уложусь ли я в бюджет в декабре?", false),
            ChatMessage(
                "Пока нет. При текущем темпе расходы составят около ${
                    formatCurrency(com.example.financetracker.data.demo.FinanceDemoData.projectedExpenses, currency)
                }, это на ${
                    formatCurrency(
                        com.example.financetracker.data.demo.FinanceDemoData.projectedExpenses
                            .subtract(com.example.financetracker.data.demo.FinanceDemoData.monthlyBudget),
                        currency
                    )
                } выше бюджета.",
                true
            )
        )
    }
    var question by remember { mutableStateOf("") }

    fun sendQuestion(text: String) {
        if (text.isBlank()) return
        messages += ChatMessage(text.trim(), false)
        messages += ChatMessage(
            "Это демонстрационный ответ. Подключение AI-помощника появится позже.",
            true
        )
        question = ""
    }

    FinanceScreenColumn {
        FinanceTopBar(title = "AI-помощник")
        DemoDataNotice()
        Text("Сегодня", style = MaterialTheme.typography.labelMedium, color = OnSurfaceVariant)
        messages.forEach { message ->
            FinanceCard(
                variant = if (message.fromAssistant) FinanceCardVariant.AI_HINT
                else FinanceCardVariant.DEFAULT
            ) {
                if (message.fromAssistant) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(FinanceSpacing.small)
                    ) {
                        Icon(
                            painter = painterResource(LucideR.drawable.lucide_ic_sparkles),
                            contentDescription = null,
                            tint = Primary
                        )
                        Text(
                            "AI-помощник",
                            style = MaterialTheme.typography.labelLarge,
                            color = Primary
                        )
                    }
                }
                Text(message.text, style = MaterialTheme.typography.bodyMedium)
                if (message.fromAssistant && message.text.startsWith("Пока нет")) {
                    androidx.compose.material3.TextButton(onClick = onOpenForecast) {
                        Text("Открыть прогноз →")
                    }
                }
            }
        }

        FinanceCard(variant = FinanceCardVariant.AI_HINT) {
            Text("Персональная рекомендация", style = MaterialTheme.typography.titleMedium)
            Text(
                "Ограничьте повседневные траты до ${
                    formatCurrency(
                        com.example.financetracker.data.demo.FinanceDemoData.dailyTarget,
                        currency
                    )
                } в день. Начать проще всего с кафе.",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                "Кафе: ${
                    formatCurrency(java.math.BigDecimal("4300"), currency)
                } при лимите ${
                    formatCurrency(java.math.BigDecimal("4000"), currency)
                } · на ${
                    formatCurrency(java.math.BigDecimal("1200"), currency)
                } больше, чем в прошлом месяце",
                style = MaterialTheme.typography.bodySmall,
                color = OnSurfaceVariant
            )
            androidx.compose.material3.TextButton(onClick = onOpenBudgets) {
                Text("Открыть бюджет «Кафе»")
            }
        }
        Text(
            "Совет создан на демонстрационных данных. Подключения AI API нет.",
            style = MaterialTheme.typography.bodySmall,
            color = OnSurfaceVariant
        )

        Row(horizontalArrangement = Arrangement.spacedBy(FinanceSpacing.small)) {
            FinanceChip(
                "Где я трачу больше?",
                selected = false,
                onClick = { sendQuestion("Где я трачу больше?") }
            )
            FinanceChip(
                "Как накопить на отпуск?",
                selected = false,
                onClick = { sendQuestion("Как накопить на отпуск?") }
            )
        }
        FinanceChip(
            "Итоги недели",
            selected = false,
            onClick = { sendQuestion("Покажи итоги недели") }
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(FinanceSpacing.small)
        ) {
            FinanceTextField(
                value = question,
                onValueChange = { question = it },
                label = "Спросите о своих финансах",
                modifier = Modifier.weight(1f)
            )
            FinanceButton(
                label = "Отправить",
                onClick = { sendQuestion(question) }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AiAssistantScreenPreview() {
    FinanceTrackerTheme {
        AiAssistantScreen(
            state = FinanceUiState(),
            onOpenForecast = {},
            onOpenBudgets = {}
        )
    }
}
