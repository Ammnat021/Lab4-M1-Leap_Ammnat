package com.example.lab4_m1__leap_ammnat

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import java.time.YearMonth
import java.util.Locale

private const val KHR_PER_USD = 4100.0   // fixed rate, only used to compare bar sizes

private fun Expense.inUsd() = if (currency == "USD") amount else amount / KHR_PER_USD

@StringRes
private fun categoryRes(key: String): Int = when (key) {
    "food" -> R.string.cat_food
    "transport" -> R.string.cat_transport
    "bills" -> R.string.cat_bills
    "shopping" -> R.string.cat_shopping
    "health" -> R.string.cat_health
    else -> R.string.cat_other
}

@Composable
private fun formatAmount(amount: Double, currency: String): String =
    if (currency == "USD") stringResource(R.string.amount_usd, String.format(Locale.US, "%,.2f", amount))
    else stringResource(R.string.amount_khr, String.format(Locale.US, "%,.0f", amount))

// STATELESS: gets the list and the event, owns no state.
@Composable
fun DashboardScreen(
    expenses: List<Expense>,
    onDelete: (Expense) -> Unit,
    modifier: Modifier = Modifier
) {
    // Plain vals, recomputed from the list. No second state.
    val thisMonth = expenses.filter { YearMonth.from(it.date) == YearMonth.now() }
    val totalUsd = thisMonth.filter { it.currency == "USD" }.sumOf { it.amount }
    val totalKhr = thisMonth.filter { it.currency == "KHR" }.sumOf { it.amount }
    val byCategory = thisMonth.groupBy { it.category }
        .mapValues { (_, l) -> l.sumOf { it.inUsd() } }
        .toList().sortedByDescending { it.second }
    val maxValue = byCategory.maxOfOrNull { it.second } ?: 1.0

    // Changes less often than the list itself.
    val isEmpty by remember(expenses) { derivedStateOf { expenses.isEmpty() } }

    LazyColumn(
        modifier = modifier.padding(horizontal = dimensionResource(R.dimen.space_m)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_m))
    ) {
        // D1: summary card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(dimensionResource(R.dimen.space_m))) {
                    Text(stringResource(R.string.month_total), style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(formatAmount(totalUsd, "USD"), style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(formatAmount(totalKhr, "KHR"), style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
        }

        // D2: horizontal bars
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    Modifier.padding(dimensionResource(R.dimen.space_m)),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_s))
                ) {
                    Text(stringResource(R.string.by_category), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.by_category_note), style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    byCategory.forEach { (cat, sum) ->
                        Column {
                            Row {
                                Text(stringResource(categoryRes(cat)), Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodyMedium)
                                Text(formatAmount(sum, "USD"), style = MaterialTheme.typography.bodyMedium)
                            }
                            Box(
                                Modifier.fillMaxWidth().height(dimensionResource(R.dimen.bar_height))
                                    .clip(CircleShape).background(MaterialTheme.colorScheme.surface)
                            ) {
                                Box(
                                    Modifier.fillMaxWidth((sum / maxValue).toFloat().coerceIn(0.03f, 1f))
                                        .fillMaxHeight().clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recent expenses, or the empty message in its place
        if (isEmpty) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.no_expenses),
                        Modifier.padding(dimensionResource(R.dimen.space_m)),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            item { Text(stringResource(R.string.recent_expenses), style = MaterialTheme.typography.titleMedium) }
            items(expenses, key = { it.id }) { e -> ExpenseRow(e, onDelete = { onDelete(e) }) }
        }

        // room so the FAB never covers the last row
        item { Spacer(Modifier.height(dimensionResource(R.dimen.space_l) * 3)) }
    }
}

// D3: leading circle, two lines, amount, then the trash button
@Composable
fun ExpenseRow(expense: Expense, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    val label = stringResource(categoryRes(expense.category))
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.padding(dimensionResource(R.dimen.space_s)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(dimensionResource(R.dimen.circle_size)).clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(label.take(1), style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer)
            }
            Spacer(Modifier.width(dimensionResource(R.dimen.space_s)))
            Column(Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.titleMedium)
                Text(expense.date.toString(), style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(formatAmount(expense.amount, expense.currency), style = MaterialTheme.typography.bodyLarge)
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.delete),
                    tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}
