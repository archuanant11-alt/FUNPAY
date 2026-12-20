package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.TransactionEntity
import com.example.data.local.TxType
import com.example.ui.components.AmbientPurpleCanvas
import com.example.ui.components.GlassCard
import com.example.ui.components.SimulationChip
import com.example.ui.components.TransactionRow
import com.example.ui.theme.CrownGold
import com.example.ui.theme.DebitRose
import com.example.ui.theme.DemoAmberBg
import com.example.ui.theme.NeonViolet
import com.example.util.AppStrings
import com.example.util.CurrencyFormat

@Composable
fun HistoryScreen(
    transactions: List<TransactionEntity>,
    strings: AppStrings,
    onSelectTransaction: (TransactionEntity) -> Unit,
    onClearHistory: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf("ALL") }
    var showClearDialog by remember { mutableStateOf(false) }

    val filtered = remember(transactions, searchQuery, activeFilter) {
        val q = searchQuery.trim().lowercase()
        transactions.filter { tx ->
            val matchesFilter = when (activeFilter) {
                "SENT" -> tx.type == TxType.SENT
                "RECEIVED" -> tx.type == TxType.RECEIVED
                "TOP_UP" -> tx.type == TxType.TOP_UP || tx.type == TxType.RESET
                "REWARD" -> tx.type == TxType.REWARD
                else -> true
            }
            val matchesQuery = q.isEmpty() ||
                tx.counterpartyName.lowercase().contains(q) ||
                tx.counterpartyHandle.lowercase().contains(q) ||
                tx.message.lowercase().contains(q) ||
                tx.txCode.lowercase().contains(q)
            matchesFilter && matchesQuery
        }
    }

    val grouped = remember(filtered) {
        filtered.groupBy { CurrencyFormat.formatDateHeader(it.timestampMillis) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AmbientPurpleCanvas()

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("history_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.historyTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        SimulationChip(label = "ALL RECORDS SIMULATED", tint = CrownGold, bgColor = DemoAmberBg)
                    }
                    if (transactions.isNotEmpty()) {
                        IconButton(
                            onClick = { showClearDialog = true },
                            modifier = Modifier.testTag("history_clear_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteSweep,
                                contentDescription = strings.clearHistory,
                                tint = DebitRose
                            )
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(strings.searchHint) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = if (searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                            }
                        }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("history_search_input")
                )
            }

            item {
                val filters = listOf(
                    "ALL" to "All",
                    "SENT" to "Sent",
                    "RECEIVED" to "Received",
                    "TOP_UP" to "Top-Up",
                    "REWARD" to "Rewards"
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filters) { (key, label) ->
                        FilterChip(
                            selected = activeFilter == key,
                            onClick = { activeFilter = key },
                            label = { Text(label) },
                            modifier = Modifier.testTag("history_filter_$key")
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ReceiptLong,
                                contentDescription = null,
                                tint = NeonViolet,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "No matching demo transactions",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Try clearing your search filter or run a new simulation.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                grouped.forEach { (dateLabel, groupItems) ->
                    item(key = "header_$dateLabel") {
                        Text(
                            text = dateLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonViolet,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                    items(groupItems, key = { it.id }) { tx ->
                        TransactionRow(
                            tx = tx,
                            onClick = { onSelectTransaction(tx) }
                        )
                    }
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear Demo History?") },
            text = { Text("All simulated transactions will be removed from this device. Your wallet balance stays unchanged.") },
            confirmButton = {
                Button(
                    onClick = {
                        onClearHistory()
                        showClearDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DebitRose),
                    modifier = Modifier.testTag("confirm_clear_history_button")
                ) { Text("Clear All") }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text("Cancel") }
            }
        )
    }
}
