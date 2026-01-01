package com.isfa.sistempemasarankerajinankulitadmin.ui.receipt_order.ble

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import androidx.annotation.DrawableRes
import java.io.ByteArrayOutputStream

object EscPosBuilder {

    fun buildText(text: String): ByteArray {
        return text.toByteArray(Charsets.UTF_8)
    }

    fun buildLogo(context: Context, @DrawableRes resId: Int): ByteArray {
        val bitmap = BitmapFactory.decodeResource(context.resources, resId)
        return EscPosImage.bitmapToBytes(bitmap)
    }
}

object EscPosImage {

    fun bitmapToBytes(bitmap: Bitmap): ByteArray {
        val resized = Bitmap.createScaledBitmap(bitmap, 384, bitmap.height, true)
        val bytes = ByteArrayOutputStream()

        bytes.write(byteArrayOf(0x1B, 0x40)) // init
        bytes.write(byteArrayOf(0x1B, 0x61, 0x01)) // center

        val widthBytes = resized.width / 8
        val height = resized.height

        bytes.write(byteArrayOf(
            0x1D, 0x76, 0x30, 0x00,
            widthBytes.toByte(), 0x00,
            (height % 256).toByte(), (height / 256).toByte()
        ))

        for (y in 0 until height) {
            for (x in 0 until widthBytes * 8 step 8) {
                var byte = 0
                for (bit in 0 until 8) {
                    val pixel = resized.getPixel(x + bit, y)
                    if (Color.red(pixel) < 128) {
                        byte = byte or (1 shl (7 - bit))
                    }
                }
                bytes.write(byte)
            }
        }

        bytes.write(byteArrayOf(0x0A, 0x0A))
        return bytes.toByteArray()
    }
}
