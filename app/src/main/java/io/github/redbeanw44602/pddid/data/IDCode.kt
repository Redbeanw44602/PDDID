package io.github.redbeanw44602.pddid.data

import android.graphics.Bitmap
import android.graphics.Color
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

import androidx.core.graphics.createBitmap
import androidx.core.graphics.set

import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

enum class CodeType {
    QR_CODE, BAR_CODE
}

data class IDCode(
    val code: String,
    val expiryTime: LocalDateTime
) {

    fun isExpired(): Boolean {
        return LocalDateTime.now().isAfter(expiryTime)
    }

    suspend fun generateImage(
        codeType: CodeType,
        width: Int,
        height: Int,
        foregroundColor: Int = Color.BLACK,
        backgroundColor: Int = Color.WHITE
    ): Bitmap {
        val cacheKey = "${width}_${height}_${codeType}_${foregroundColor}_${backgroundColor}"
        
        bitmapCache.get(cacheKey)?.let {
            return it
        }

        return withContext(Dispatchers.Default) {
            val hints = hashMapOf<EncodeHintType, Any>().apply {
                put(EncodeHintType.CHARACTER_SET, "UTF-8")
                put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H)
                put(EncodeHintType.MARGIN, 1)
            }

            val bitMatrix = MultiFormatWriter().encode(
                code,
                if (codeType == CodeType.QR_CODE) BarcodeFormat.QR_CODE else BarcodeFormat.CODE_128,
                width,
                height,
                hints
            )

            val bitmap = createBitmap(width, height, Bitmap.Config.RGB_565)

            for (x in 0 until width) {
                for (y in 0 until height) {
                    bitmap[x, y] = if (bitMatrix[x, y]) foregroundColor else backgroundColor
                }
            }

            bitmapCache.put(cacheKey, bitmap)

            bitmap
        }
    }

    companion object {

        private val maxMemory = (Runtime.getRuntime().maxMemory() / 1024).toInt()
        private val cacheSize = maxMemory / 32

        private val bitmapCache = object : LruCache<String, Bitmap>(cacheSize) {
            override fun sizeOf(key: String, bitmap: Bitmap): Int {
                return bitmap.byteCount / 1024
            }
        }

        fun createWithMillis(code: String, millis: Long): IDCode {
            return IDCode(
                code = code,
                LocalDateTime.now().plus(millis, ChronoUnit.MILLIS)
            )
        }

    }

}