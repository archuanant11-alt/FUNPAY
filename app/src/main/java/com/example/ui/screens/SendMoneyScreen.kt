package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WarningAmber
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.TransactionEntity
import com.example.data.local.WalletAccountEntity
import com.example.ui.components.AmbientPurpleCanvas
import com.example.ui.components.FunPayLogoMark
import com.example.ui.components.GlassCard
import com.example.ui.components.SimulationChip
import com.example.ui.theme.CreditMint
import com.example.ui.theme.CrownGold
import com.example.ui.theme.DemoAmber
import com.example.ui.theme.DemoAmberBg
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.PureWhite
import com.example.ui.viewmodel.SendDraft
import com.example.util.AppStrings
import com.example.util.CurrencyFormat
import com.example.util.ShareWatermarkHelper
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private enum class SendStep { FORM, PREVIEW, PROCESSING, RESULT }

@Composable
fun SendMoneyScreen(
    wallet: WalletAccountEntity,
    initialDraft: SendDraft,
    strings: AppStrings,
    onConsumeDraft: () -> Unit,
    onExecuteSend: (
        name: String,
        handle: String,
        amountCents: Long,
        message: String,
        onResult: (Result<TransactionEntity>) -> Unit
    ) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var step by remember { mutableStateOf(SendStep.FORM) }
    var recipientName by remember { mutableStateOf(initialDraft.recipientName) }
    var recipientHandle by remember { mutableStateOf(initialDraft.recipientHandle) }
    var amountText by remember { mutableStateOf(initialDraft.amountText) }
    var message by remember { mutableStateOf(initialDraft.message) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var completedTx by remember { mutableStateOf<TransactionEntity?>(null) }

    val parsedAmountCents = CurrencyFormat.parseToCents(amountText) ?: 0L

    LaunchedEffect(Unit) {
        if (initialDraft.recipientName.isNotBlank() || initialDraft.amountText.isNotBlank()) {
            onConsumeDraft()
        }
    }

    LaunchedEffect(step) {
        if (step == SendStep.PROCESSING) {
            delay(1750L)
            onExecuteSend(recipientName, recipientHandle, parsedAmountCents, message) { result ->
                result.onSuccess { tx ->
                    completedTx = tx
                    step = SendStep.RESULT
                }.onFailure { err ->
                    errorMsg = err.message ?: "Demo transfer failed."
                    step = SendStep.FORM
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AmbientPurpleCanvas()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag("send_money_screen")
        ) {
            if (step == SendStep.FORM || step == SendStep.PREVIEW) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            if (step == SendStep.PREVIEW) step = SendStep.FORM else onBack()
                        },
                        modifier = Modifier.testTag("send_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = if (step == SendStep.FORM) "Demo Send Money" else "Preview Simulation",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    SimulationChip(label = "DEMO", tint = CrownGold, bgColor = DemoAmberBg)
                    Spacer(modifier = Modifier.width(8.dp))
                }
            }

            AnimatedContent(
                targetState = step,
                transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(200)) },
                label = "send_step_anim",
                modifier = Modifier.weight(1f)
            ) { currentStep ->
                when (currentStep) {
                    SendStep.FORM -> SendFormContent(
                        wallet = wallet,
                        recipientName = recipientName,
                        recipientHandle = recipientHandle,
                        amountText = amountText,
                        message = message,
                        errorMsg = errorMsg,
                        disclaimerText = strings.txDisclaimer,
                        onNameChange = { recipientName = it; errorMsg = null },
                        onHandleChange = { recipientHandle = it },
                        onAmountChange = { amountText = it; errorMsg = null },
                        onMessageChange = { message = it },
                        onPickFriend = { name, handle ->
                            recipientName = name
                            recipientHandle = handle
                            errorMsg = null
                        },
                        onContinue = {
                            val cents = CurrencyFormat.parseToCents(amountText)
                            when {
                                recipientName.trim().length < 2 ->
                                    errorMsg = "Enter a recipient display name (at least 2 characters)."
                                cents == null || cents <= 0L ->
                                    errorMsg = "Enter a valid fictional amount greater than 0."
                                cents > wallet.balanceCents ->
                                    errorMsg = "Insufficient demo balance (${CurrencyFormat.formatCredits(wallet.balanceCents)})."
                                else -> {
                                    errorMsg = null
                                    step = SendStep.PREVIEW
                                }
                            }
                        }
                    )

                    SendStep.PREVIEW -> SendPreviewContent(
                        wallet = wallet,
                        recipientName = recipientName.trim(),
                        recipientHandle = recipientHandle.trim().ifBlank { "@funpay.demo" },
                        amountCents = parsedAmountCents,
                        message = message.trim(),
                        disclaimerText = strings.txDisclaimer,
                        onEdit = { step = SendStep.FORM },
                        onConfirm = { step = SendStep.PROCESSING }
                    )

                    SendStep.PROCESSING -> SendProcessingContent(
                        recipientName = recipientName.trim(),
                        amountCents = parsedAmountCents
                    )

                    SendStep.RESULT -> completedTx?.let { tx ->
                        SendResultContent(
                            tx = tx,
                            disclaimerText = strings.txDisclaimer,
                            onShare = { ShareWatermarkHelper.shareDemoReceipt(context, tx) },
                            onSendAgain = {
                                completedTx = null
                                amountText = ""
                                message = ""
                                step = SendStep.FORM
                            },
                            onDone = onBack
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SendFormContent(
    wallet: WalletAccountEntity,
    recipientName: String,
    recipientHandle: String,
    amountText: String,
    message: String,
    errorMsg: String?,
    disclaimerText: String,
    onNameChange: (String) -> Unit,
    onHandleChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onMessageChange: (String) -> Unit,
    onPickFriend: (String, String) -> Unit,
    onContinue: () -> Unit
) {
    val quickFriends = listOf(
        "Maya Lin" to "@maya.funpay",
        "Rohan Mehta" to "@rohan.demo",
        "Nebula Arcade" to "@nebula.arcade"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Persistent non-money banner
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = DemoAmberBg,
            border = BorderStroke(1.dp, DemoAmber.copy(alpha = 0.55f))
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = CrownGold, modifier = Modifier.size(18.dp))
                Text(
                    text = disclaimerText,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFFFDE68A)
                )
            }
        }

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Quick Demo Recipients",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickFriends.forEach { (name, handle) ->
                    FilterChip(
                        selected = recipientName == name,
                        onClick = { onPickFriend(name, handle) },
                        label = { Text(name.substringBefore(" "), maxLines = 1) },
                        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = recipientName,
                onValueChange = onNameChange,
                label = { Text("Recipient Display Name") },
                placeholder = { Text("e.g. Jordan Rivera") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("send_recipient_input")
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = recipientHandle,
                onValueChange = onHandleChange,
                label = { Text("Demo Handle (optional)") },
                placeholder = { Text("@friend.demo") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = amountText,
                onValueChange = onAmountChange,
                label = { Text("Fictional Amount (FC)") },
                placeholder = { Text("0.00") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("send_amount_input")
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Available demo credits: ${CurrencyFormat.formatCredits(wallet.balanceCents)}",
                style = MaterialTheme.typography.bodyMedium,
                color = NeonViolet
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("100", "250", "500", "1000").forEach { preset ->
                    FilterChip(
                        selected = amountText == preset,
                        onClick = { onAmountChange(preset) },
                        label = { Text(preset, maxLines = 1) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = message,
                onValueChange = onMessageChange,
                label = { Text("Optional Note") },
                placeholder = { Text("Game tokens, movie split…") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("send_note_input")
            )

            if (errorMsg != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = errorMsg,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = onContinue,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("send_preview_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple)
            ) {
                Text("Preview Demo Transaction", fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun SendPreviewContent(
    wallet: WalletAccountEntity,
    recipientName: String,
    recipientHandle: String,
    amountCents: Long,
    message: String,
    disclaimerText: String,
    onEdit: () -> Unit,
    onConfirm: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = DemoAmberBg,
            border = BorderStroke(1.dp, DemoAmber)
        ) {
            Text(
                text = disclaimerText,
                color = Color(0xFFFDE68A),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier.padding(14.dp),
                textAlign = TextAlign.Center
            )
        }

        GlassCard(borderColor = ElectricPurple, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Simulated Transfer Amount",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = CurrencyFormat.formatCredits(amountCents),
                style = MaterialTheme.typography.displayLarge.copy(fontFamily = JetBrainsMonoFamily),
                color = NeonViolet
            )
            Spacer(modifier = Modifier.height(16.dp))
            PreviewRow("To", recipientName)
            PreviewRow("Handle", recipientHandle)
            PreviewRow("Message", message.ifBlank { "Simulated FunPay transfer" })
            PreviewRow("Current Balance", CurrencyFormat.formatCredits(wallet.balanceCents), mono = true)
            PreviewRow("Balance After Demo", CurrencyFormat.formatCredits(wallet.balanceCents - amountCents), mono = true)
            PreviewRow("Fee", "FC 0.00 (Free Forever)")
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onEdit,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) { Text("Edit") }

            Button(
                onClick = onConfirm,
                modifier = Modifier
                    .weight(1.4f)
                    .height(52.dp)
                    .testTag("send_confirm_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple)
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Confirm Demo", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun PreviewRow(label: String, value: String, mono: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontFamily = if (mono) JetBrainsMonoFamily else MaterialTheme.typography.bodyMedium.fontFamily
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun SendProcessingContent(
    recipientName: String,
    amountCents: Long
) {
    val infinite = rememberInfiniteTransition(label = "pay_wave")
    val wave1 by infinite.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "w1"
    )
    val alpha1 by infinite.animateFloat(
        initialValue = 0.75f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Restart),
        label = "a1"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(220.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = NeonViolet.copy(alpha = alpha1),
                    radius = (size.minDimension / 3f) * wave1,
                    style = Stroke(width = 4.dp.toPx())
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(ElectricPurple.copy(alpha = 0.4f), Color.Transparent)
                    ),
                    radius = size.minDimension * 0.48f
                )
            }
            FunPayLogoMark(size = 96.dp, glowIntensity = 0.9f)
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Playing Demo Animation…",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Simulating ${CurrencyFormat.formatCredits(amountCents)} to $recipientName",
            style = MaterialTheme.typography.bodyLarge,
            color = NeonViolet,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(14.dp))
        SimulationChip(label = "NO REAL MONEY MOVED")
    }
}

@Composable
private fun SendResultContent(
    tx: TransactionEntity,
    disclaimerText: String,
    onShare: () -> Unit,
    onSendAgain: () -> Unit,
    onDone: () -> Unit
) {
    val popScale = remember { Animatable(0.4f) }
    val burstProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        popScale.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 240f))
        burstProgress.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
            .testTag("send_result_screen"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Prominent mandatory confirmation disclaimer
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = DemoAmberBg,
            border = BorderStroke(1.5.dp, DemoAmber)
        ) {
            Text(
                text = disclaimerText,
                color = Color(0xFFFDE68A),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier.padding(14.dp),
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Box(modifier = Modifier.size(160.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val p = burstProgress.value
                val colors = listOf(CrownGold, NeonViolet, CreditMint, ElectricPurple)
                for (i in 0 until 12) {
                    val angle = (i * 30.0) * PI / 180.0
                    val dist = size.minDimension * (0.22f + 0.28f * p)
                    val cx = center.x + (cos(angle) * dist).toFloat()
                    val cy = center.y + (sin(angle) * dist).toFloat()
                    drawCircle(
                        color = colors[i % colors.size].copy(alpha = 1f - p * 0.7f),
                        radius = (7.dp.toPx()) * (1f - p * 0.4f),
                        center = Offset(cx, cy)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .scale(popScale.value)
                    .size(92.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(ElectricPurple, NeonViolet))),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Simulation completed",
                    tint = PureWhite,
                    modifier = Modifier.size(56.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        SimulationChip(label = "DEMO COMPLETE", tint = CrownGold, bgColor = DemoAmberBg)
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = CurrencyFormat.formatCredits(tx.amountCents),
            style = MaterialTheme.typography.displayLarge.copy(fontFamily = JetBrainsMonoFamily),
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Simulated send to ${tx.counterpartyName}",
            style = MaterialTheme.typography.titleMedium,
            color = NeonViolet
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "${tx.txCode} • ${CurrencyFormat.formatDateTime(tx.timestampMillis)}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedButton(
            onClick = onShare,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("result_share_button"),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, NeonViolet)
        ) {
            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Share Watermarked Demo Receipt")
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onSendAgain,
                modifier = Modifier.weight(1f).height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) { Text("Send Again") }
            Button(
                onClick = onDone,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("result_done_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple)
            ) { Text("Back Home") }
        }
    }
}
