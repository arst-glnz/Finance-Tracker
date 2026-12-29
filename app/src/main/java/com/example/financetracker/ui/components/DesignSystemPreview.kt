package com.example.financetracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.R as LucideR
import com.example.financetracker.ui.theme.Background
import com.example.financetracker.ui.theme.FinanceCategoryStyles
import com.example.financetracker.ui.theme.FinanceSpacing
import com.example.financetracker.ui.theme.FinanceTrackerTheme
import com.example.financetracker.ui.theme.OnSurfaceVariant
import com.example.financetracker.ui.theme.Primary
import java.math.BigDecimal

@Preview(
    name = "Finance design system",
    showBackground = true,
    widthDp = 390,
    heightDp = 1600
)
@Composable
fun FinanceDesignSystemPreview() {
    FinanceTrackerTheme {
        var amount by remember { mutableStateOf("") }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Background)
                .verticalScroll(rememberScrollState())
                .padding(FinanceSpacing.large),
            verticalArrangement = Arrangement.spacedBy(FinanceSpacing.xLarge)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(FinanceSpacing.small)) {
                Text("Modern Blue Fintech", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Компоненты дизайн-системы",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceVariant
                )
            }

            PreviewSection(title = "Типографика и суммы") {
                MoneyAmount(
                    amount = BigDecimal("84250"),
                    style = MaterialTheme.typography.headlineLarge
                )
                MoneyAmount(
                    amount = BigDecimal("11500"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Primary
                )
                Text("Заголовок раздела", style = MaterialTheme.typography.titleLarge)
                Text("Основной текст и подписи", style = MaterialTheme.typography.bodyMedium)
            }

            PreviewSection(title = "Кнопки") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(FinanceSpacing.small)
                ) {
                    FinanceButton(
                        "Основная",
                        onClick = {},
                        modifier = Modifier.weight(1f)
                    )
                    FinanceButton(
                        "Тональная",
                        onClick = {},
                        modifier = Modifier.weight(1f),
                        variant = FinanceButtonVariant.TONAL
                    )
                    FinanceButton(
                        "Контурная",
                        onClick = {},
                        modifier = Modifier.weight(1f),
                        variant = FinanceButtonVariant.OUTLINED
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(FinanceSpacing.small)
                ) {
                    FinanceButton(
                        "Опасная",
                        onClick = {},
                        modifier = Modifier.weight(1f),
                        variant = FinanceButtonVariant.DANGER
                    )
                    FinanceButton(
                        "Текстовая",
                        onClick = {},
                        modifier = Modifier.weight(1f),
                        variant = FinanceButtonVariant.TEXT
                    )
                    FinanceButton(
                        "Недоступна",
                        onClick = {},
                        modifier = Modifier.weight(1f),
                        enabled = false
                    )
                }
            }

            PreviewSection(title = "Карточки") {
                FinanceCard {
                    Text("Обычная карточка", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Тонкая граница, белый фон, без тени.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                FinanceCard(variant = FinanceCardVariant.AI_HINT) {
                    Text("Подсказка", style = MaterialTheme.typography.titleMedium)
                    Text("Спокойный синий фон для AI-блока.")
                }
            }

            PreviewSection(title = "Поля ввода") {
                FinanceTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = "Сумма",
                    placeholder = "0 ₽",
                    leadingIcon = {
                        Icon(
                            painter = painterResource(LucideR.drawable.lucide_ic_wallet),
                            contentDescription = null
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                FinanceTextField(
                    value = "0 ₽",
                    onValueChange = {},
                    label = "Сумма",
                    isError = true,
                    supportingText = "Введите сумму больше нуля",
                    modifier = Modifier.fillMaxWidth()
                )
            }

            PreviewSection(title = "Чипы и статусы") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(FinanceSpacing.small),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FinanceChip("Неделя", selected = true, onClick = {})
                    FinanceChip("Месяц", selected = false, onClick = {})
                }
                StatusBadge(BudgetStatus.WITHIN_LIMIT)
                StatusBadge(BudgetStatus.NEAR_LIMIT)
                StatusBadge(BudgetStatus.EXCEEDED)
            }

            PreviewSection(title = "Прогресс и категории") {
                FinanceProgressIndicator(
                    progress = 0.68f,
                    modifier = Modifier.fillMaxWidth()
                )
                CategoryItem(
                    "Жильё",
                    LucideR.drawable.lucide_ic_house,
                    FinanceCategoryStyles.housing
                )
                CategoryItem(
                    "Продукты",
                    LucideR.drawable.lucide_ic_carrot,
                    FinanceCategoryStyles.groceries
                )
                CategoryItem(
                    "Кафе и рестораны",
                    LucideR.drawable.lucide_ic_coffee,
                    FinanceCategoryStyles.cafes
                )
                CategoryItem(
                    "Развлечения",
                    LucideR.drawable.lucide_ic_clapperboard,
                    FinanceCategoryStyles.entertainment
                )
                CategoryItem(
                    "Покупки",
                    LucideR.drawable.lucide_ic_shopping_bag,
                    FinanceCategoryStyles.shopping
                )
            }

            PreviewSection(title = "Графики") {
                FinanceBarChart(values = listOf(0.35f, 0.68f, 0.52f, 0.9f, 0.7f))
                FinanceLineChart(
                    values = listOf(0.35f, 0.48f, 0.4f, 0.62f, 0.75f, 0.68f),
                    forecastStartIndex = 4
                )
            }
        }
    }
}

@Composable
private fun PreviewSection(
    title: String,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(FinanceSpacing.medium)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Column(verticalArrangement = Arrangement.spacedBy(FinanceSpacing.medium)) {
            content()
        }
    }
}
