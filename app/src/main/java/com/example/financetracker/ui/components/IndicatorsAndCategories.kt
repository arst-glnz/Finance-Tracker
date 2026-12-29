package com.example.financetracker.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.R as LucideR
import com.example.financetracker.ui.theme.Error
import com.example.financetracker.ui.theme.ErrorContainer
import com.example.financetracker.ui.theme.FinanceCategoryStyle
import com.example.financetracker.ui.theme.FinanceSizes
import com.example.financetracker.ui.theme.FinanceSpacing
import com.example.financetracker.ui.theme.OnSurface
import com.example.financetracker.ui.theme.OutlineVariant
import com.example.financetracker.ui.theme.Success
import com.example.financetracker.ui.theme.SuccessContainer
import com.example.financetracker.ui.theme.SurfaceVariant
import com.example.financetracker.ui.theme.Warning
import com.example.financetracker.ui.theme.WarningContainer

enum class BudgetStatus {
    WITHIN_LIMIT,
    NEAR_LIMIT,
    EXCEEDED
}

@Composable
fun StatusBadge(
    status: BudgetStatus,
    modifier: Modifier = Modifier
) {
    val (label, icon, contentColor, containerColor) = when (status) {
        BudgetStatus.WITHIN_LIMIT -> StatusPresentation(
            "В пределах",
            LucideR.drawable.lucide_ic_circle_check,
            Success,
            SuccessContainer
        )

        BudgetStatus.NEAR_LIMIT -> StatusPresentation(
            "Близко к лимиту",
            LucideR.drawable.lucide_ic_triangle_alert,
            Warning,
            WarningContainer
        )

        BudgetStatus.EXCEEDED -> StatusPresentation(
            "Превышение",
            LucideR.drawable.lucide_ic_circle_x,
            Error,
            ErrorContainer
        )
    }

    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraSmall,
        color = containerColor,
        contentColor = contentColor
    ) {
        Row(
            modifier = Modifier
                .padding(
                    horizontal = FinanceSpacing.medium,
                    vertical = FinanceSpacing.small
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(FinanceSizes.smallIcon),
                tint = contentColor
            )
            Text(
                text = label,
                modifier = Modifier.padding(start = FinanceSpacing.small),
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

private data class StatusPresentation(
    val label: String,
    @param:DrawableRes val icon: Int,
    val contentColor: Color,
    val containerColor: Color
)

@Composable
fun FinanceProgressIndicator(
    progress: Float,
    modifier: Modifier = Modifier.fillMaxWidth(),
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = SurfaceVariant
) {
    val normalizedProgress = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .height(FinanceSizes.progressIndicatorHeight)
            .clip(RoundedCornerShape(percent = 50))
            .background(trackColor)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(
                    normalizedProgress,
                    0f..1f
                )
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(normalizedProgress)
                .clip(RoundedCornerShape(percent = 50))
                .background(color)
        )
    }
}

@Composable
fun CategoryIcon(
    @DrawableRes icon: Int,
    style: FinanceCategoryStyle,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(FinanceSizes.categoryIcon)
            .clip(RoundedCornerShape(12.dp))
            .background(style.container),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(FinanceSizes.mediumIcon),
            tint = style.content
        )
    }
}

@Composable
fun CategoryItem(
    name: String,
    @DrawableRes icon: Int,
    style: FinanceCategoryStyle,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CategoryIcon(icon = icon, style = style)
        Text(
            text = name,
            modifier = Modifier.padding(start = FinanceSpacing.medium),
            style = MaterialTheme.typography.bodyMedium,
            color = OnSurface
        )
    }
}
