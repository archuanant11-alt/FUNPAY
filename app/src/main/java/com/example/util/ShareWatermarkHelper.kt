package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import androidx.core.content.FileProvider
import com.example.data.local.TransactionEntity
import java.io.File
import java.io.FileOutputStream

/**
 * Generates unmistakably watermarked PNG screenshots for simulated FunPay receipts and demo QR codes
 * so exported images can never be mistaken for real bank or payment proofs.
 */
object ShareWatermarkHelper {

    fun shareDemoReceipt(context: Context, tx: TransactionEntity) {
        val bitmap = renderWatermarkedReceipt(tx)
        shareBitmap(
            context = context,
            bitmap = bitmap,
            fileName = "funpay_demo_receipt_${tx.txCode}.png",
            subject = "FUNPAY Simulated Receipt (${tx.txCode}) — NO REAL MONEY"
        )
    }

    fun shareDemoQr(context: Context, name: String, handle: String, qrBitmap: Bitmap, amountText: String?) {
        val bitmap = renderWatermarkedQrCard(name, handle, qrBitmap, amountText)
        shareBitmap(
            context = context,
            bitmap = bitmap,
            fileName = "funpay_demo_qr.png",
            subject = "FUNPAY Demo QR Code — Entertainment Simulator Only"
        )
    }

    private fun shareBitmap(context: Context, bitmap: Bitmap, fileName: String, subject: String) {
        runCatching {
            val exportDir = File(context.cacheDir, "demo_exports").apply { mkdirs() }
            val file = File(exportDir, fileName)
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, "$subject\nCreated with FunPay (Entertainment Simulator — NO REAL MONEY).")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share Watermarked Demo Image"))
        }
    }

    private fun renderWatermarkedReceipt(tx: TransactionEntity): Bitmap {
        val w = 960
        val h = 1280
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Deep obsidian-purple background
        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                intArrayOf(Color.parseColor("#080611"), Color.parseColor("#1B063B"), Color.parseColor("#080611")),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        // Top warning banner
        val warnPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F59E0B") }
        canvas.drawRoundRect(RectF(60f, 56f, w - 60f, 136f), 28f, 28f, warnPaint)
        val warnText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#080611")
            textSize = 30f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        canvas.drawText("DEMO APP — NO REAL MONEY", w / 2f, 108f, warnText)

        // Card container
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#140D26") }
        val cardStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#7800FF")
            style = Paint.Style.STROKE
            strokeWidth = 4f
        }
        val cardRect = RectF(60f, 180f, w - 60f, h - 180f)
        canvas.drawRoundRect(cardRect, 48f, 48f, cardPaint)
        canvas.drawRoundRect(cardRect, 48f, 48f, cardStroke)

        // Brand title
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 56f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        canvas.drawText("FUNPAY SIMULATION", w / 2f, 290f, brandPaint)

        val amountPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B45CFF")
            textSize = 82f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        canvas.drawText(CurrencyFormat.formatCredits(tx.amountCents), w / 2f, 430f, amountPaint)

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#A79BC2")
            textSize = 30f
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 34f
            isFakeBoldText = true
        }
        val rows = listOf(
            "Status" to "SIMULATED (NOT REAL)",
            "Type" to tx.type,
            "Name" to tx.counterpartyName,
            "Handle" to tx.counterpartyHandle,
            "Demo Code" to tx.txCode,
            "Date" to CurrencyFormat.formatDateTime(tx.timestampMillis),
            "Note" to tx.message.ifBlank { "—" }
        )
        var y = 540f
        for ((label, value) in rows) {
            canvas.drawText(label, 120f, y, labelPaint)
            canvas.drawText(value.take(30), 120f, y + 42f, valuePaint)
            y += 90f
        }

        // Bold diagonal watermark across the card so it can never be misused
        canvas.save()
        canvas.rotate(-26f, w / 2f, h / 2f)
        val wmPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(46, 245, 197, 66)
            textSize = 84f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        canvas.drawText("SIMULATION ONLY", w / 2f, h / 2f - 100f, wmPaint)
        canvas.drawText("NO REAL MONEY", w / 2f, h / 2f + 120f, wmPaint)
        canvas.restore()

        // Bottom mandatory disclaimer
        val footPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FDE68A")
            textSize = 27f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        canvas.drawText("SIMULATED TRANSACTION — NO MONEY TRANSFERRED", w / 2f, h - 100f, footPaint)
        val subFoot = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#C4B5FD")
            textSize = 24f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Entertainment only • Pay • Send • Enjoy", w / 2f, h - 60f, subFoot)
        return bitmap
    }

    private fun renderWatermarkedQrCard(name: String, handle: String, qrBitmap: Bitmap, amountText: String?): Bitmap {
        val w = 960
        val h = 1180
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                intArrayOf(Color.parseColor("#080611"), Color.parseColor("#2A0063"), Color.parseColor("#080611")),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        val warnPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F59E0B") }
        canvas.drawRoundRect(RectF(60f, 52f, w - 60f, 130f), 28f, 28f, warnPaint)
        val warnText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#080611")
            textSize = 29f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        canvas.drawText("FUNPAY DEMO QR — NOT FOR REAL PAYMENTS", w / 2f, 102f, warnText)

        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 48f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        canvas.drawText(name, w / 2f, 220f, namePaint)

        val handlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B45CFF")
            textSize = 32f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(handle, w / 2f, 270f, handlePaint)

        val qrSize = 620f
        val left = (w - qrSize) / 2f
        val top = 320f
        canvas.drawBitmap(qrBitmap, null, RectF(left, top, left + qrSize, top + qrSize), null)

        if (!amountText.isNullOrBlank()) {
            val amtPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#F5C542")
                textSize = 42f
                textAlign = Paint.Align.CENTER
                isFakeBoldText = true
            }
            canvas.drawText("Requested Demo: $amountText", w / 2f, 1015f, amtPaint)
        }

        val footPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#C4B5FD")
            textSize = 28f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Scan only inside FunPay • NO REAL MONEY", w / 2f, h - 75f, footPaint)
        return bitmap
    }
}
