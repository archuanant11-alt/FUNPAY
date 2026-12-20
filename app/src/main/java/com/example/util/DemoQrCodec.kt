package com.example.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.net.Uri
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.EncodeHintType
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

data class FunPayQrPayload(
    val name: String,
    val handle: String,
    val amountCents: Long? = null,
    val note: String = ""
)

sealed class QrDecodeResult {
    data class ValidFunPay(val payload: FunPayQrPayload, val raw: String) : QrDecodeResult()
    data class BlockedRealPayment(val reason: String, val preview: String) : QrDecodeResult()
    data class Invalid(val message: String) : QrDecodeResult()
}

object DemoQrCodec {
    const val SCHEME_PREFIX = "FUNPAY://DEMO/v1?"

    fun encodePayload(payload: FunPayQrPayload): String {
        val builder = StringBuilder(SCHEME_PREFIX)
        builder.append("name=").append(Uri.encode(payload.name.trim()))
        builder.append("&handle=").append(Uri.encode(payload.handle.trim()))
        if (payload.amountCents != null && payload.amountCents > 0L) {
            builder.append("&amount=").append(payload.amountCents)
        }
        if (payload.note.isNotBlank()) {
            builder.append("&note=").append(Uri.encode(payload.note.trim()))
        }
        builder.append("&sim=1")
        return builder.toString()
    }

    fun decodeText(rawInput: String): QrDecodeResult {
        val raw = rawInput.trim()
        if (raw.isEmpty()) {
            return QrDecodeResult.Invalid("Empty QR content.")
        }
        val lower = raw.lowercase()
        // Explicitly reject real payment URIs and web links for safety
        if (
            lower.startsWith("upi://") ||
            lower.startsWith("paytm") ||
            lower.startsWith("phonepe") ||
            lower.startsWith("gpay") ||
            lower.startsWith("bitcoin:") ||
            lower.startsWith("ethereum:") ||
            lower.startsWith("http://") ||
            lower.startsWith("https://")
        ) {
            return QrDecodeResult.BlockedRealPayment(
                reason = "Real payment & external QR codes are blocked. FunPay only scans FUNPAY DEMO QR codes.",
                preview = raw.take(48)
            )
        }
        if (!raw.startsWith(SCHEME_PREFIX)) {
            return QrDecodeResult.Invalid("Not a FUNPAY Demo QR code. Generate one inside the QR Playground tab.")
        }
        return try {
            val uri = Uri.parse(raw)
            val name = uri.getQueryParameter("name")?.trim().orEmpty()
            val handle = uri.getQueryParameter("handle")?.trim().orEmpty()
            val amount = uri.getQueryParameter("amount")?.toLongOrNull()
            val note = uri.getQueryParameter("note")?.trim().orEmpty()
            if (name.isBlank()) {
                QrDecodeResult.Invalid("FUNPAY Demo QR is missing recipient display name.")
            } else {
                QrDecodeResult.ValidFunPay(
                    payload = FunPayQrPayload(
                        name = name,
                        handle = handle.ifBlank { "@funpay.demo" },
                        amountCents = amount?.takeIf { it > 0L },
                        note = note
                    ),
                    raw = raw
                )
            }
        } catch (_: Exception) {
            QrDecodeResult.Invalid("Could not parse FUNPAY Demo QR payload.")
        }
    }

    /** Generates a crisp stylized purple-accented FUNPAY Demo QR bitmap using ZXing offline. */
    fun generateQrBitmap(content: String, sizePx: Int = 720): Bitmap {
        val hints = mapOf(
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.H,
            EncodeHintType.MARGIN to 2,
            EncodeHintType.CHARACTER_SET to "UTF-8"
        )
        val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Crisp white quiet-zone card for reliable camera scanning
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawRoundRect(RectF(0f, 0f, sizePx.toFloat(), sizePx.toFloat()), 48f, 48f, bgPaint)

        // Deep electric-purple gradient modules
        val fgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, sizePx.toFloat(), sizePx.toFloat(),
                intArrayOf(
                    Color.parseColor("#21004C"),
                    Color.parseColor("#7800FF"),
                    Color.parseColor("#350078")
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        val pixels = IntArray(sizePx * sizePx)
        val moduleBitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        for (y in 0 until sizePx) {
            val offset = y * sizePx
            for (x in 0 until sizePx) {
                pixels[offset + x] = if (matrix.get(x, y)) Color.parseColor("#1D0042") else Color.WHITE
            }
        }
        moduleBitmap.setPixels(pixels, 0, sizePx, 0, 0, sizePx, sizePx)

        // Draw QR bitmap slightly inset to preserve rounded outer badge styling
        val pad = 16f
        canvas.drawBitmap(moduleBitmap, null, RectF(pad, pad, sizePx - pad, sizePx - pad), fgPaint)
        moduleBitmap.recycle()

        // Center FUNPAY crown badge (safe inside EC Level H ~30% tolerance)
        val badgeSize = sizePx * 0.21f
        val left = (sizePx - badgeSize) / 2f
        val top = (sizePx - badgeSize) / 2f
        val rect = RectF(left, top, left + badgeSize, top + badgeSize)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawRoundRect(
            RectF(rect.left - 10f, rect.top - 10f, rect.right + 10f, rect.bottom + 10f),
            34f, 34f, borderPaint
        )
        val badgeBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                rect.left, rect.top, rect.right, rect.bottom,
                Color.parseColor("#7800FF"),
                Color.parseColor("#080611"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, 28f, 28f, badgeBg)

        // Gold crown triangle motif
        val goldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F5C542")
            style = Paint.Style.FILL
        }
        val cx = rect.centerX()
        val cy = rect.top + badgeSize * 0.28f
        val cw = badgeSize * 0.42f
        val ch = badgeSize * 0.16f
        val crownPath = android.graphics.Path().apply {
            moveTo(cx - cw / 2f, cy + ch / 2f)
            lineTo(cx - cw * 0.45f, cy - ch * 0.4f)
            lineTo(cx - cw * 0.15f, cy + ch * 0.05f)
            lineTo(cx, cy - ch * 0.65f)
            lineTo(cx + cw * 0.15f, cy + ch * 0.05f)
            lineTo(cx + cw * 0.45f, cy - ch * 0.4f)
            lineTo(cx + cw / 2f, cy + ch / 2f)
            close()
        }
        canvas.drawPath(crownPath, goldPaint)

        // Crisp "F" letter
        val letterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = badgeSize * 0.48f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        canvas.drawText("F", cx, rect.bottom - badgeSize * 0.18f, letterPaint)

        return bitmap
    }

    /** Offline QR decoding from any Android Bitmap using ZXing QRCodeReader. */
    fun decodeBitmap(bitmap: Bitmap): String? {
        return try {
            val width = bitmap.width
            val height = bitmap.height
            val pixels = IntArray(width * height)
            bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
            val source = RGBLuminanceSource(width, height, pixels)
            val binaryBitmap = BinaryBitmap(HybridBinarizer(source))
            val hints = mapOf(
                DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE),
                DecodeHintType.TRY_HARDER to true
            )
            QRCodeReader().decode(binaryBitmap, hints).text
        } catch (_: Exception) {
            null
        }
    }

    val presetDemoQrs: List<FunPayQrPayload> = listOf(
        FunPayQrPayload(
            name = "Nebula Arcade Cafe",
            handle = "@nebula.arcade",
            amountCents = 45000L,
            note = "2x VR Lounge Tokens (DEMO)"
        ),
        FunPayQrPayload(
            name = "Starlight Cinema Club",
            handle = "@starlight.movies",
            amountCents = 80000L,
            note = "Sci-Fi Double Feature (DEMO)"
        ),
        FunPayQrPayload(
            name = "Rohan Mehta",
            handle = "@rohan.demo",
            amountCents = 25000L,
            note = "Board game night split (DEMO)"
        ),
        FunPayQrPayload(
            name = "Synth Boba Bar",
            handle = "@synthboba.demo",
            amountCents = 15000L,
            note = "Purple taro demo treat"
        )
    )
}
