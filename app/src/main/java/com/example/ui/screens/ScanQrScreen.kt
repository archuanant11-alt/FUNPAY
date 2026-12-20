package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.local.UserProfileEntity
import com.example.ui.components.AmbientPurpleCanvas
import com.example.ui.components.GlassCard
import com.example.ui.components.SimulationChip
import com.example.ui.theme.CreditMint
import com.example.ui.theme.CrownGold
import com.example.ui.theme.DebitRose
import com.example.ui.theme.DebitRoseBg
import com.example.ui.theme.DemoAmberBg
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.PureWhite
import com.example.util.CurrencyFormat
import com.example.util.DemoQrCodec
import com.example.util.FunPayQrPayload
import com.example.util.QrDecodeResult
import com.example.util.ShareWatermarkHelper
import com.example.util.SoundEffects
import com.google.zxing.BinaryBitmap
import com.google.zxing.MultiFormatReader
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.common.HybridBinarizer
import java.util.concurrent.Executors

@Composable
fun ScanQrScreen(
    profile: UserProfileEntity,
    soundEnabled: Boolean,
    onPayDecodedQr: (FunPayQrPayload) -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Scan, 1 = My Demo QR
    var decodeResult by remember { mutableStateOf<QrDecodeResult?>(null) }
    var showPasteDialog by remember { mutableStateOf(false) }
    var pasteText by remember { mutableStateOf("") }
    var cameraEnabled by remember { mutableStateOf(false) }
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        cameraEnabled = granted
        if (!granted) {
            onShowToast("Camera permission denied. Use Pick Image, Paste, or Demo QR presets.")
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val bmp: Bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val source = ImageDecoder.createSource(context.contentResolver, uri)
                    ImageDecoder.decodeBitmap(source).copy(Bitmap.Config.ARGB_8888, false)
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }
                val text = DemoQrCodec.decodeBitmap(bmp)
                if (text != null) {
                    val parsed = DemoQrCodec.decodeText(text)
                    decodeResult = parsed
                    if (parsed is QrDecodeResult.ValidFunPay) SoundEffects.playSuccessChime(soundEnabled)
                    else SoundEffects.playBlockedBuzz(soundEnabled)
                } else {
                    decodeResult = QrDecodeResult.Invalid("No QR code found in the selected image.")
                    SoundEffects.playBlockedBuzz(soundEnabled)
                }
            }.onFailure {
                onShowToast("Could not read selected image.")
            }
        }
    }

    fun handleRawDecoded(raw: String) {
        val result = DemoQrCodec.decodeText(raw)
        decodeResult = result
        cameraEnabled = false
        if (result is QrDecodeResult.ValidFunPay) {
            SoundEffects.playSuccessChime(soundEnabled)
        } else {
            SoundEffects.playBlockedBuzz(soundEnabled)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AmbientPurpleCanvas()

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("scan_qr_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Demo QR Playground",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    SimulationChip(label = "FUNPAY ONLY", tint = CrownGold, bgColor = DemoAmberBg)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Only FUNPAY demo QR codes work here. Real UPI or bank QRs are automatically blocked.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Segmented Toggle: Scan vs Generate
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                ) {
                    Row(modifier = Modifier.padding(4.dp)) {
                        listOf("Scan Demo QR" to Icons.Rounded.QrCodeScanner, "My Demo QR" to Icons.Rounded.QrCode2)
                            .forEachIndexed { idx, (label, icon) ->
                                val selected = selectedTab == idx
                                Surface(
                                    onClick = { selectedTab = idx; cameraEnabled = false },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("qr_tab_$idx"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) ElectricPurple else Color.Transparent
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = if (selected) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                    }
                }
            }

            if (selectedTab == 0) {
                // Scanner viewport card
                item {
                    GlassCard(borderColor = NeonViolet.copy(alpha = 0.6f), modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1.15f)
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFF0B0617))
                                .border(2.dp, ElectricPurple.copy(alpha = 0.8f), RoundedCornerShape(20.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (cameraEnabled && hasCameraPermission) {
                                FunPayCameraPreview(
                                    onQrTextDetected = { detected -> handleRawDecoded(detected) }
                                )
                                Box(
                                    modifier = Modifier
                                        .size(180.dp)
                                        .border(2.5.dp, CrownGold, RoundedCornerShape(22.dp))
                                )
                            } else {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.QrCodeScanner,
                                        contentDescription = "QR Scanner",
                                        tint = NeonViolet,
                                        modifier = Modifier.size(56.dp)
                                    )
                                    Text(
                                        text = "Scan a FUNPAY Demo QR",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PureWhite,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "Use camera, pick a QR screenshot, paste a code, or tap a preset below.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = PureWhite.copy(alpha = 0.72f),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (hasCameraPermission) cameraEnabled = !cameraEnabled
                                    else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("qr_camera_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple)
                            ) {
                                Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (cameraEnabled) "Stop" else "Camera", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("qr_pick_image_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Gallery", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { showPasteDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("qr_paste_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.ContentPaste, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Paste", maxLines = 1)
                            }
                        }
                    }
                }

                // Decoded Result Card
                decodeResult?.let { result ->
                    item {
                        QrResultCard(
                            result = result,
                            onPayDemo = onPayDecodedQr,
                            onClear = { decodeResult = null }
                        )
                    }
                }

                // Interactive Presets for Instant Demo Testing (works on emulators too!)
                item {
                    Text(
                        text = "Instant Demo QR Presets",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                items(DemoQrCodec.presetDemoQrs) { preset ->
                    GlassCard(
                        onClick = { handleRawDecoded(DemoQrCodec.encodePayload(preset)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("preset_qr_${preset.handle}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.QrCode2,
                                contentDescription = null,
                                tint = NeonViolet,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(preset.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                Text("${preset.handle} • ${preset.note}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                text = preset.amountCents?.let { CurrencyFormat.formatCredits(it) } ?: "Open",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                                color = CrownGold
                            )
                        }
                    }
                }

                // Safety Test button to show real UPI blocking
                item {
                    OutlinedButton(
                        onClick = { handleRawDecoded("upi://pay?pa=example@bank&pn=RealMerchant&am=100") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("test_block_upi_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, DebitRose.copy(alpha = 0.6f))
                    ) {
                        Icon(Icons.Rounded.Block, contentDescription = null, tint = DebitRose, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Test Safety Block (Fake UPI Link)", color = DebitRose)
                    }
                }
            } else {
                // Generate Original FUNPAY Demo QR Tab
                item {
                    GenerateDemoQrCard(
                        profile = profile,
                        onTestScan = { encoded ->
                            selectedTab = 0
                            handleRawDecoded(encoded)
                        }
                    )
                }
            }
        }
    }

    if (showPasteDialog) {
        AlertDialog(
            onDismissRequest = { showPasteDialog = false },
            title = { Text("Decode FUNPAY Demo Code") },
            text = {
                OutlinedTextField(
                    value = pasteText,
                    onValueChange = { pasteText = it },
                    label = { Text("Paste FUNPAY://DEMO/v1?…") },
                    singleLine = false,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPasteDialog = false
                        handleRawDecoded(pasteText)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple)
                ) { Text("Decode") }
            },
            dismissButton = {
                TextButton(onClick = { showPasteDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun QrResultCard(
    result: QrDecodeResult,
    onPayDemo: (FunPayQrPayload) -> Unit,
    onClear: () -> Unit
) {
    when (result) {
        is QrDecodeResult.ValidFunPay -> {
            val payload = result.payload
            GlassCard(
                borderColor = CreditMint,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("qr_valid_result_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Verified, contentDescription = null, tint = CreditMint)
                    Text(
                        text = "Valid FUNPAY Demo QR",
                        style = MaterialTheme.typography.titleMedium,
                        color = CreditMint,
                        modifier = Modifier.weight(1f)
                    )
                    SimulationChip(label = "DEMO")
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(payload.name, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(payload.handle, style = MaterialTheme.typography.bodyMedium, color = NeonViolet)
                if (payload.note.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Note: ${payload.note}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                payload.amountCents?.let { cents ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Requested: ${CurrencyFormat.formatCredits(cents)}",
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFamily),
                        color = CrownGold
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onClear, modifier = Modifier.weight(1f).height(48.dp)) { Text("Dismiss") }
                    Button(
                        onClick = { onPayDemo(payload) },
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp)
                            .testTag("qr_send_demo_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Simulate Pay")
                    }
                }
            }
        }

        is QrDecodeResult.BlockedRealPayment -> {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("qr_blocked_card"),
                shape = RoundedCornerShape(20.dp),
                color = DebitRoseBg,
                border = BorderStroke(1.5.dp, DebitRose)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Block, contentDescription = null, tint = DebitRose)
                        Text("External / Real Payment QR Blocked", style = MaterialTheme.typography.titleMedium, color = DebitRose)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(result.reason, style = MaterialTheme.typography.bodyMedium, color = PureWhite)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Blocked preview: ${result.preview}",
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    TextButton(onClick = onClear) { Text("Dismiss", color = CrownGold) }
                }
            }
        }

        is QrDecodeResult.Invalid -> {
            GlassCard(borderColor = DebitRose.copy(alpha = 0.7f), modifier = Modifier.fillMaxWidth()) {
                Text("Invalid Demo QR", style = MaterialTheme.typography.titleMedium, color = DebitRose)
                Spacer(modifier = Modifier.height(4.dp))
                Text(result.message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                TextButton(onClick = onClear) { Text("Dismiss") }
            }
        }
    }
}

@Composable
private fun GenerateDemoQrCard(
    profile: UserProfileEntity,
    onTestScan: (String) -> Unit
) {
    val context = LocalContext.current
    var reqAmountText by remember { mutableStateOf("500") }
    var reqNote by remember { mutableStateOf("Demo coffee treat") }

    val amountCents = CurrencyFormat.parseToCents(reqAmountText)
    val payload = remember(profile.displayName, profile.username, amountCents, reqNote) {
        DemoQrCodec.encodePayload(
            FunPayQrPayload(
                name = profile.displayName,
                handle = profile.username,
                amountCents = amountCents,
                note = reqNote
            )
        )
    }
    val qrBitmap = remember(payload) {
        DemoQrCodec.generateQrBitmap(payload, sizePx = 640)
    }

    GlassCard(borderColor = NeonViolet, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SimulationChip(label = "DEMO QR — NO REAL MONEY", tint = CrownGold, bgColor = DemoAmberBg)
            Spacer(modifier = Modifier.height(10.dp))
            Text(profile.displayName, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(profile.username, style = MaterialTheme.typography.bodyMedium, color = NeonViolet)
            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .size(230.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(2.dp, ElectricPurple, RoundedCornerShape(22.dp))
                    .background(PureWhite)
                    .padding(6.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    bitmap = qrBitmap.asImageBitmap(),
                    contentDescription = "Your generated FUNPAY Demo QR code",
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = reqAmountText,
                onValueChange = { reqAmountText = it },
                label = { Text("Requested Demo Amount (FC, optional)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = reqNote,
                onValueChange = { reqNote = it },
                label = { Text("Demo Note") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        ShareWatermarkHelper.shareDemoQr(
                            context = context,
                            name = profile.displayName,
                            handle = profile.username,
                            qrBitmap = qrBitmap,
                            amountText = amountCents?.let { CurrencyFormat.formatCredits(it) }
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("share_qr_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share QR")
                }

                Button(
                    onClick = { onTestScan(payload) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("test_scan_own_qr_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple)
                ) {
                    Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Test Scan")
                }
            }
        }
    }
}

@Composable
private fun FunPayCameraPreview(
    onQrTextDetected: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val executor = remember { Executors.newSingleThreadExecutor() }
    val reader = remember { MultiFormatReader() }
    var alreadyFired by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose { executor.shutdown() }
    }

    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            val future = ProcessCameraProvider.getInstance(ctx)
            future.addListener({
                runCatching {
                    val provider = future.get()
                    val preview = Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }
                    val analysis = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()
                        .also { imageAnalysis ->
                            imageAnalysis.setAnalyzer(executor) { imageProxy ->
                                if (!alreadyFired) {
                                    val decoded = decodeYuvFrame(imageProxy, reader)
                                    if (!decoded.isNullOrBlank()) {
                                        alreadyFired = true
                                        previewView.post { onQrTextDetected(decoded) }
                                    }
                                }
                                imageProxy.close()
                            }
                        }
                    provider.unbindAll()
                    provider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        analysis
                    )
                }
            }, ContextCompat.getMainExecutor(ctx))
            previewView
        },
        modifier = Modifier.fillMaxSize()
    )
}

private fun decodeYuvFrame(imageProxy: ImageProxy, reader: MultiFormatReader): String? {
    return runCatching {
        val plane = imageProxy.planes.firstOrNull() ?: return null
        val buffer = plane.buffer
        val data = ByteArray(buffer.remaining())
        buffer.get(data)
        val source = PlanarYUVLuminanceSource(
            data,
            imageProxy.width,
            imageProxy.height,
            0,
            0,
            imageProxy.width,
            imageProxy.height,
            false
        )
        val bitmap = BinaryBitmap(HybridBinarizer(source))
        reader.decode(bitmap).text
    }.getOrNull().also {
        reader.reset()
    }
}
