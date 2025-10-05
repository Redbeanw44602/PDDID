package io.github.redbeanw44602.pddid.data

import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

import androidx.core.graphics.createBitmap
import androidx.core.graphics.set

import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

data class IDCode(
    val code: String,
    val expiryTime: LocalDateTime
) {

    fun isExpired(): Boolean {
        return LocalDateTime.now().isAfter(expiryTime)
    }

    fun generateQRCode(
        size: Int = 512,
        foregroundColor: Int = Color.BLACK,
        backgroundColor: Int = Color.WHITE
    ): ImageBitmap {
        val hints = hashMapOf<EncodeHintType, Any>().apply {
            put(EncodeHintType.CHARACTER_SET, "UTF-8")
            put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H)
            put(EncodeHintType.MARGIN, 1)
        }

        val bitMatrix = QRCodeWriter().encode(
            code,
            BarcodeFormat.QR_CODE,
            size,
            size,
            hints
        )

        val bitmap = createBitmap(size, size, Bitmap.Config.RGB_565)

        for (x in 0 until size) {
            for (y in 0 until size) {
                bitmap[x, y] = if (bitMatrix[x, y]) foregroundColor else backgroundColor
            }
        }

        return bitmap.asImageBitmap()
    }

    companion object {

        fun createWithMillis(code: String, millis: Long): IDCode {
            return IDCode(
                code = code,
                LocalDateTime.now().plus(millis, ChronoUnit.MILLIS)
            )
        }

    }

}