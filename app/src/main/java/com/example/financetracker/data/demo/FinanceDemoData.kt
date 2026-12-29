package com.example.financetracker.data.demo

import com.composables.icons.lucide.R as LucideR
import com.example.financetracker.ui.theme.FinanceCategoryStyle
import com.example.financetracker.ui.theme.FinanceCategoryStyles
import java.math.BigDecimal

enum class OperationType {
    EXPENSE,
    INCOME
}

data class FinanceCategory(
    val id: String,
    val name: String,
    val iconRes: Int,
    val style: FinanceCategoryStyle,
    val monthlyLimit: BigDecimal? = null,
    val monthlySpent: BigDecimal = BigDecimal.ZERO
)

data class FinanceOperation(
    val id: String,
    val title: String,
    val categoryId: String,
    val categoryName: String,
    val amount: BigDecimal,
    val type: OperationType,
    val dateLabel: String,
    val comment: String = ""
)

data class FinanceGoal(
    val id: String,
    val name: String,
    val targetAmount: BigDecimal,
    val savedAmount: BigDecimal,
    val targetDate: String,
    val monthlyContribution: BigDecimal
)

object FinanceDemoData {
    val categories = listOf(
        FinanceCategory(
            id = "housing",
            name = "Жильё",
            iconRes = LucideR.drawable.lucide_ic_house,
            style = FinanceCategoryStyles.housing,
            monthlyLimit = BigDecimal("12000"),
            monthlySpent = BigDecimal("9000")
        ),
        FinanceCategory(
            id = "groceries",
            name = "Продукты",
            iconRes = LucideR.drawable.lucide_ic_carrot,
            style = FinanceCategoryStyles.groceries,
            monthlyLimit = BigDecimal("10000"),
            monthlySpent = BigDecimal("8200")
        ),
        FinanceCategory(
            id = "cafes",
            name = "Кафе и рестораны",
            iconRes = LucideR.drawable.lucide_ic_coffee,
            style = FinanceCategoryStyles.cafes,
            monthlyLimit = BigDecimal("4000"),
            monthlySpent = BigDecimal("4300")
        ),
        FinanceCategory(
            id = "transport",
            name = "Транспорт",
            iconRes = LucideR.drawable.lucide_ic_bus,
            style = FinanceCategoryStyles.transport,
            monthlyLimit = BigDecimal("4000"),
            monthlySpent = BigDecimal("2600")
        ),
        FinanceCategory(
            id = "entertainment",
            name = "Развлечения",
            iconRes = LucideR.drawable.lucide_ic_clapperboard,
            style = FinanceCategoryStyles.entertainment,
            monthlyLimit = BigDecimal("4000"),
            monthlySpent = BigDecimal("2400")
        ),
        FinanceCategory(
            id = "shopping",
            name = "Покупки",
            iconRes = LucideR.drawable.lucide_ic_shopping_bag,
            style = FinanceCategoryStyles.shopping,
            monthlyLimit = BigDecimal("6000"),
            monthlySpent = BigDecimal("2000")
        )
    )

    val operations = listOf(
        FinanceOperation(
            "market-1", "Супермаркет у дома", "groceries", "Продукты",
            BigDecimal("860"), OperationType.EXPENSE, "Вчера, 17 декабря"
        ),
        FinanceOperation(
            "cafe-1", "Кофейня «Утро»", "cafes", "Кафе и рестораны",
            BigDecimal("320"), OperationType.EXPENSE, "Вчера, 17 декабря",
            "Кофе перед работой"
        ),
        FinanceOperation(
            "taxi-1", "Такси", "transport", "Транспорт",
            BigDecimal("450"), OperationType.EXPENSE, "16 декабря"
        ),
        FinanceOperation(
            "cinema-1", "Кинотеатр", "entertainment", "Развлечения",
            BigDecimal("900"), OperationType.EXPENSE, "16 декабря"
        ),
        FinanceOperation(
            "market-2", "Супермаркет у дома", "groceries", "Продукты",
            BigDecimal("1240"), OperationType.EXPENSE, "15 декабря"
        ),
        FinanceOperation(
            "freelance-1", "Проект на фрилансе", "salary", "Подработка",
            BigDecimal("5000"), OperationType.INCOME, "12 декабря"
        ),
        FinanceOperation(
            "salary-1", "Зарплата", "salary", "Зарплата",
            BigDecimal("40000"), OperationType.INCOME, "5 декабря"
        ),
        FinanceOperation(
            "rent-1", "Аренда и ЖКУ", "housing", "Жильё",
            BigDecimal("9000"), OperationType.EXPENSE, "1 декабря"
        )
    )

    val goals = listOf(
        FinanceGoal(
            "emergency", "Подушка безопасности", BigDecimal("100000"),
            BigDecimal("35000"), "декабрь 2027", BigDecimal("5420")
        ),
        FinanceGoal(
            "vacation", "Отпуск", BigDecimal("60000"),
            BigDecimal("15000"), "июль 2027", BigDecimal("6430")
        ),
        FinanceGoal(
            "laptop", "Ноутбук", BigDecimal("70000"),
            BigDecimal("21000"), "декабрь 2027", BigDecimal("4090")
        )
    )

    val totalIncome = BigDecimal("45000")
    val totalExpenses = BigDecimal("28500")
    val monthlyBudget = BigDecimal("40000")
    val balance = BigDecimal("84250")
    val dailyTarget = BigDecimal("821")
    val projectedExpenses = BigDecimal("44560")
    val expenseValuesByPeriod = mapOf(
        "Неделя" to listOf(750f, 1150f, 900f, 1700f, 840f, 1250f, 680f),
        "Месяц" to listOf(
            1300f, 900f, 1600f, 1100f, 2100f, 800f, 1450f,
            1000f, 1900f, 850f, 1250f, 1600f, 950f, 1800f, 1147f, 1200f, 750f
        ),
        "Год" to listOf(
            25000f, 27000f, 24500f, 30000f, 28500f, 26000f,
            31000f, 29000f, 32500f, 28000f, 29500f, 28500f
        )
    )
}
