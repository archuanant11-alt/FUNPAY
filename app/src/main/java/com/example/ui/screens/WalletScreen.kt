package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddCard
import androidx.compose.material.icons.rounded.CallReceived
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.TransactionEntity
import com.example.data.local.TxType
import com.example.data.local.WalletAccountEntity
import com.example.ui.components.AmbientPurpleCanvas
import com.example.ui.components.GlassCard
import com.example.ui.components.SimulationChip
import com.example.ui.components.TransactionRow
import com.example.ui.theme.CreditMint
import com.example.ui.theme.CrownGold
import com.example.ui.theme.DebitRose
import com.example.ui.theme.DemoAmberBg
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonViolet
import com.example.util.CurrencyFormat

@Composable
fun WalletScreen(
    wallet: WalletAccountEntity,
    transactions: List<TransactionEntity>,
    onBack: () -> Unit,
    onAddCredits: (Long, String) -> Unit,
    onSimulateReceive: (String, Long, String) -> Unit,
    onResetBalance: () -> Unit,
    onSelectTransaction: (TransactionEntity) -> Unit
) {
    var amountInput by remember { mutableStateOf("2500") }
    var noteInput by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }
    var showResetDialog by remember { mutableStateOf(false) }

    val walletHistory = remember(transactions) {
        transactions.filter {
            it.type == TxType.TOP_UP || it.type == TxType.RESET || it.type == TxType.RECEIVED || it.type == TxType.REWARD
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AmbientPurpleCanvas()

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("wallet_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("wallet_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "Virtual Demo Wallet",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    SimulationChip(label = "OFFLINE", tint = CrownGold, bgColor = DemoAmberBg)
                }
            }

            // Available Credits Summary
            item {
                GlassCard(
                    borderColor = ElectricPurple.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Available Fictional Credits",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = CurrencyFormat.formatCredits(wallet.balanceCents),
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = JetBrainsMonoFamily
                        ),
                        color = NeonViolet
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WalletStatChip("Added", CurrencyFormat.formatCredits(wallet.totalAddedCents), CreditMint, Modifier.weight(1f))
                        WalletStatChip("Sent", CurrencyFormat.formatCredits(wallet.totalSentCents), DebitRose, Modifier.weight(1f))
                        WalletStatChip("Received", CurrencyFormat.formatCredits(wallet.totalReceivedCents), CrownGold, Modifier.weight(1f))
                    }
                }
            }

            // Add Demo Credits Form
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Add Virtual Demo Credits",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Instant fictional credits for entertainment. Never connected to any bank.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("500", "2500", "5000", "10000").forEach { preset ->
                            FilterChip(
                                selected = amountInput == preset,
                                onClick = {
                                    amountInput = preset
                                    errorText = null
                                },
                                label = { Text("+$preset", maxLines = 1) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = {
                            amountInput = it
                            errorText = null
                        },
                        label = { Text("Demo Credit Amount (FC)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        isError = errorText != null,
                        supportingText = errorText?.let { msg -> { Text(msg) } },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("wallet_amount_input")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = noteInput,
                        onValueChange = { noteInput = it },
                        label = { Text("Optional Note") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val cents = CurrencyFormat.parseToCents(amountInput)
                                if (cents == null || cents <= 0L) {
                                    errorText = "Enter a valid positive amount (e.g. 1500)."
                                } else {
                                    onAddCredits(cents, noteInput.ifBlank { "Manual virtual credit top-up" })
                                    noteInput = ""
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("wallet_add_submit_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple)
                        ) {
                            Icon(Icons.Rounded.AddCard, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Credits", maxLines = 1)
                        }

                        OutlinedButton(
                            onClick = {
                                val cents = CurrencyFormat.parseToCents(amountInput) ?: 50000L
                                onSimulateReceive("Alex (Demo Friend)", cents, noteInput.ifBlank { "Simulated incoming gift" })
                                noteInput = ""
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("wallet_simulate_receive_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, CreditMint)
                        ) {
                            Icon(Icons.Rounded.CallReceived, contentDescription = null, tint = CreditMint)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Sim Receive", color = CreditMint, maxLines = 1)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = { showResetDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("wallet_reset_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reset Demo Balance to FC 25,000.00")
                    }
                }
            }

            item {
                Text(
                    text = "Balance & Credit History",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            items(walletHistory, key = { it.id }) { tx ->
                TransactionRow(tx = tx, onClick = { onSelectTransaction(tx) })
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset Balance?") },
            text = { Text("Your demo wallet balance will be reset to FC 25,000.00.") },
            confirmButton = {
                Button(
                    onClick = {
                        onResetBalance()
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple)
                ) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun WalletStatChip(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = accent,
                maxLines = 1
            )
        }
    }
}
