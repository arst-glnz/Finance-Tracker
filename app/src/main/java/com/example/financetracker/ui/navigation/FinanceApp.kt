package com.example.financetracker.ui.navigation

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.composables.icons.lucide.R as LucideR
import com.example.financetracker.data.demo.OperationType
import com.example.financetracker.ui.analytics.AnalyticsScreen
import com.example.financetracker.ui.ai_assistant.AiAssistantScreen
import com.example.financetracker.ui.add_operation.AddOperationScreen
import com.example.financetracker.ui.budgets.BudgetsScreen
import com.example.financetracker.ui.forecast.ForecastScreen
import com.example.financetracker.ui.goals.GoalsScreen
import com.example.financetracker.ui.main.FinanceViewModel
import com.example.financetracker.ui.main.MainScreen
import com.example.financetracker.ui.operations.OperationDetailScreen
import com.example.financetracker.ui.operations.OperationsScreen
import com.example.financetracker.ui.profile.ProfileScreen
import com.example.financetracker.ui.theme.Background
import com.example.financetracker.ui.theme.FinanceSizes
import com.example.financetracker.ui.theme.OnSurfaceVariant
import com.example.financetracker.ui.theme.Primary

object FinanceRoutes {
    const val HOME = "home"
    const val ANALYTICS = "analytics"
    const val ADD_OPERATION = "add"
    const val BUDGETS = "budgets"
    const val AI_ASSISTANT = "assistant"
    const val OPERATIONS = "operations"
    const val GOALS = "goals"
    const val FORECAST = "forecast"
    const val PROFILE = "profile"
    const val OPERATION_DETAIL = "operation/{operationId}"
    const val ADD_OPERATION_WITH_ID = "add?operationId={operationId}"

    fun operationDetail(operationId: String): String =
        "operation/${Uri.encode(operationId)}"
}

@Composable
fun FinanceApp() {
    val navController = rememberNavController()
    val viewModel: FinanceViewModel = viewModel()
    val state by viewModel.state.collectAsState()
    val entry by navController.currentBackStackEntryAsState()
    val currentRoute = entry?.destination?.route
    val bottomRoutes = setOf(
        FinanceRoutes.HOME,
        FinanceRoutes.ANALYTICS,
        FinanceRoutes.ADD_OPERATION_WITH_ID,
        FinanceRoutes.BUDGETS,
        FinanceRoutes.AI_ASSISTANT
    )

    Scaffold(
        containerColor = Background,
        bottomBar = {
            if (currentRoute in bottomRoutes) {
                FinanceBottomNavigation(
                    currentRoute = currentRoute,
                    onSelect = { route ->
                        if (route == FinanceRoutes.ADD_OPERATION) {
                            viewModel.beginNewOperation()
                        }
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { contentPadding ->
        NavHost(
            navController = navController,
            startDestination = FinanceRoutes.HOME,
            modifier = Modifier.padding(contentPadding)
        ) {
            composable(FinanceRoutes.HOME) {
                MainScreen(
                    state = state,
                    onOpenOperations = { navController.navigate(FinanceRoutes.OPERATIONS) },
                    onOpenOperation = { id ->
                        navController.navigate(FinanceRoutes.operationDetail(id))
                    },
                    onOpenAnalytics = { navController.navigate(FinanceRoutes.ANALYTICS) },
                    onOpenProfile = { navController.navigate(FinanceRoutes.PROFILE) },
                    onOpenForecast = { navController.navigate(FinanceRoutes.FORECAST) },
                    onAddOperation = {
                        viewModel.beginNewOperation()
                        navController.navigate(FinanceRoutes.ADD_OPERATION)
                    }
                )
            }
            composable(FinanceRoutes.ANALYTICS) {
                AnalyticsScreen(
                    state = state,
                    viewModel = viewModel,
                    onOpenForecast = { navController.navigate(FinanceRoutes.FORECAST) }
                )
            }
            composable(
                route = FinanceRoutes.ADD_OPERATION_WITH_ID,
                arguments = listOf(
                    navArgument("operationId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val operationId = backStackEntry.arguments?.getString("operationId")
                AddOperationScreen(
                    viewModel = viewModel,
                    operationId = operationId,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
            composable(FinanceRoutes.BUDGETS) {
                BudgetsScreen(
                    state = state,
                    onOpenGoals = { navController.navigate(FinanceRoutes.GOALS) }
                )
            }
            composable(FinanceRoutes.AI_ASSISTANT) {
                AiAssistantScreen(
                    state = state,
                    onOpenForecast = { navController.navigate(FinanceRoutes.FORECAST) },
                    onOpenBudgets = { navController.navigate(FinanceRoutes.BUDGETS) }
                )
            }
            composable(FinanceRoutes.OPERATIONS) {
                OperationsScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onOpenOperation = { id ->
                        navController.navigate(FinanceRoutes.operationDetail(id))
                    },
                    onAddOperation = {
                        viewModel.beginNewOperation()
                        navController.navigate(FinanceRoutes.ADD_OPERATION)
                    }
                )
            }
            composable(FinanceRoutes.GOALS) {
                GoalsScreen(
                    state = state,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(FinanceRoutes.FORECAST) {
                ForecastScreen(
                    state = state,
                    onBack = { navController.popBackStack() },
                    onOpenBudget = { navController.navigate(FinanceRoutes.BUDGETS) }
                )
            }
            composable(FinanceRoutes.PROFILE) {
                ProfileScreen(
                    state = state,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = FinanceRoutes.OPERATION_DETAIL,
                arguments = listOf(navArgument("operationId") { type = NavType.StringType })
            ) { backStackEntry ->
                val operationId = Uri.decode(
                    backStackEntry.arguments?.getString("operationId").orEmpty()
                )
                OperationDetailScreen(
                    operation = viewModel.operationById(operationId),
                    currencyCode = state.selectedCurrencyCode,
                    onBack = { navController.popBackStack() },
                    onEdit = { operation ->
                        viewModel.beginEditingOperation(operation)
                        navController.navigate(
                            "add?operationId=${Uri.encode(operation.id)}"
                        )
                    },
                    onDelete = {
                        viewModel.deleteOperation(operationId)
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}

private data class BottomDestination(
    val route: String,
    val label: String,
    val iconRes: Int
)

@Composable
private fun FinanceBottomNavigation(
    currentRoute: String?,
    onSelect: (String) -> Unit
) {
    val destinations = listOf(
        BottomDestination(FinanceRoutes.HOME, "Главная", LucideR.drawable.lucide_ic_house),
        BottomDestination(
            FinanceRoutes.ANALYTICS,
            "Аналитика",
            LucideR.drawable.lucide_ic_chart_no_axes_column
        ),
        BottomDestination(FinanceRoutes.ADD_OPERATION, "Добавить", LucideR.drawable.lucide_ic_plus),
        BottomDestination(FinanceRoutes.BUDGETS, "Бюджеты", LucideR.drawable.lucide_ic_wallet),
        BottomDestination(
            FinanceRoutes.AI_ASSISTANT,
            "AI-помощник",
            LucideR.drawable.lucide_ic_sparkles
        )
    )
    val selectedRoute = when (currentRoute) {
        FinanceRoutes.ADD_OPERATION_WITH_ID -> FinanceRoutes.ADD_OPERATION
        else -> currentRoute
    }

    NavigationBar(containerColor = Color.White) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            destinations.forEachIndexed { index, destination ->
                if (index == 2) {
                    Column(
                        modifier = Modifier
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        FloatingActionButton(
                            onClick = { onSelect(destination.route) },
                            modifier = Modifier.size(FinanceSizes.minimumTouchTarget),
                            containerColor = Primary,
                            contentColor = Color.White
                        ) {
                            Icon(
                                painter = painterResource(destination.iconRes),
                                contentDescription = destination.label
                            )
                        }
                        Text(
                            text = destination.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = OnSurfaceVariant
                        )
                    }
                } else {
                    val isSelected = selectedRoute == destination.route
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(64.dp)
                            .clickable { onSelect(destination.route) }
                            .semantics(mergeDescendants = true) {
                                contentDescription = destination.label
                                role = Role.Tab
                                selected = isSelected
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            painter = painterResource(destination.iconRes),
                            contentDescription = null,
                            modifier = Modifier.size(22.dp),
                            tint = if (isSelected) Primary else OnSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = destination.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) Primary else OnSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
