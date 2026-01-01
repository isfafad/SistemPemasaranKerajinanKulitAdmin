package com.isfa.sistempemasarankerajinankulitadmin.ui.receipt_order.helper

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.util.Log
import com.dantsu.escposprinter.EscPosPrinter
import com.dantsu.escposprinter.connection.bluetooth.BluetoothConnection
import com.dantsu.escposprinter.textparser.PrinterTextParserImg
import com.isfa.sistempemasarankerajinankulitadmin.R

object PrinterUtils2 {

    fun printReceiptWithLogo(
        context: Context,
        connection: BluetoothConnection,
        receiptText: String
    ) {
        try {
            val printer = EscPosPrinter(
                connection,
                203,    // DPI printer
                58f,    // Lebar mm (58mm)
                32      // Karakter per baris
            )

            val logo = BitmapFactory.decodeResource(
                context.resources,
                R.drawable.logo_psa
            )

            // Resize logo untuk printer 58mm
            // Printer 58mm @ 203 DPI = ~384px width
            // 30dp margin kanan ≈ 30px
            // Gunakan 260px untuk logo, sisanya untuk margin kanan
            val targetWidth = 260
            val resizedLogo = Bitmap.createScaledBitmap(
                logo,
                targetWidth,
                (logo.height * (targetWidth.toFloat() / logo.width)).toInt(),
                true
            )

            // Optimasi gambar: tingkatkan contrast dan brightness
            val optimizedLogo = optimizeImageForThermalPrinter(resizedLogo)

            // Tambahkan margin kanan dengan membuat bitmap baru yang lebih lebar
            val marginRightPx = 80  // ~30dp untuk margin kanan (2x karena @203 DPI)
            val logoWithMargin = Bitmap.createBitmap(
                targetWidth + marginRightPx,
                optimizedLogo.height,
                Bitmap.Config.ARGB_8888
            )

            // Fill dengan putih (background)
            logoWithMargin.eraseColor(Color.WHITE)

            // Copy logo ke sisi kiri (margin kanan otomatis jadi putih)
            val canvas = android.graphics.Canvas(logoWithMargin)
            canvas.drawBitmap(optimizedLogo, 0f, 0f, null)

            val logoHex = PrinterTextParserImg.bitmapToHexadecimalString(
                printer,
                logoWithMargin
            )

            // Gunakan font size kecil untuk teks
            printer.printFormattedText(
                "[C]<img>$logoHex</img>\n" +
                        "[L]<font size='small'>" + receiptText + "</font>"
            )

            // Recycle semua bitmap
            logoWithMargin.recycle()

            // Recycle bitmap untuk free memory
            logo.recycle()
            resizedLogo.recycle()
            optimizedLogo.recycle()

        } catch (e: Exception) {
            Log.e("PrinterUtils2", "Error printing: ${e.message}", e)
            throw e
        }
    }

    /**
     * Optimasi gambar untuk thermal printer:
     * - Handle transparent background (PNG dengan alpha channel)
     * - Inverse detection (detect jika logo putih di background hitam)
     * - Floyd-Steinberg dithering untuk hasil lebih smooth
     */
    private fun optimizeImageForThermalPrinter(bitmap: Bitmap): Bitmap {
        val width = bitmap.width
        val height = bitmap.height

        // Konversi ke grayscale dengan alpha handling
        val grayscale = Array(height) { IntArray(width) }
        var blackPixelCount = 0
        var whitePixelCount = 0

        for (y in 0 until height) {
            for (x in 0 until width) {
                val pixel = bitmap.getPixel(x, y)
                val alpha = Color.alpha(pixel)

                // Jika transparan, anggap sebagai putih (background)
                if (alpha < 128) {
                    grayscale[y][x] = 255
                    whitePixelCount++
                } else {
                    val r = Color.red(pixel)
                    val g = Color.green(pixel)
                    val b = Color.blue(pixel)

                    // Convert ke grayscale
                    val gray = (0.299 * r + 0.587 * g + 0.114 * b).toInt()
                    grayscale[y][x] = gray

                    if (gray < 128) blackPixelCount++ else whitePixelCount++
                }
            }
        }

        // Deteksi inverse: jika area hitam > 60%, kemungkinan logo inverted
        val totalPixels = width * height
        val blackRatio = blackPixelCount.toFloat() / totalPixels
        val shouldInvert = blackRatio > 0.6f

        Log.d("PrinterUtils2", "Black ratio: $blackRatio, Should invert: $shouldInvert")

        // Jika perlu inverse, balik nilai
        if (shouldInvert) {
            for (y in 0 until height) {
                for (x in 0 until width) {
                    grayscale[y][x] = 255 - grayscale[y][x]
                }
            }
        }

        // Apply Floyd-Steinberg dithering untuk hasil lebih smooth
        val dithered = applyFloydSteinbergDithering(grayscale, width, height)

        // Convert ke Bitmap
        val optimized = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        for (y in 0 until height) {
            for (x in 0 until width) {
                optimized.setPixel(x, y, dithered[y][x])
            }
        }

        return optimized
    }

    /**
     * Floyd-Steinberg dithering untuk hasil lebih natural
     * Algoritma ini menyebarkan error quantization ke pixel tetangga
     */
    private fun applyFloydSteinbergDithering(
        grayscale: Array<IntArray>,
        width: Int,
        height: Int
    ): Array<IntArray> {
        // Copy array agar tidak merusak original
        val result = Array(height) { y -> grayscale[y].clone() }

        for (y in 0 until height) {
            for (x in 0 until width) {
                val oldPixel = result[y][x]

                // Threshold sederhana: > 127 = putih, <= 127 = hitam
                val newPixel = if (oldPixel > 127) 255 else 0
                result[y][x] = newPixel

                // Hitung quantization error
                val error = oldPixel - newPixel

                // Distribusi error ke pixel tetangga
                // [current] [7/16 ->]
                // [3/16]    [5/16]    [1/16]

                if (x + 1 < width) {
                    result[y][x + 1] = (result[y][x + 1] + error * 7 / 16).coerceIn(0, 255)
                }
                if (y + 1 < height) {
                    if (x > 0) {
                        result[y + 1][x - 1] = (result[y + 1][x - 1] + error * 3 / 16).coerceIn(0, 255)
                    }
                    result[y + 1][x] = (result[y + 1][x] + error * 5 / 16).coerceIn(0, 255)
                    if (x + 1 < width) {
                        result[y + 1][x + 1] = (result[y + 1][x + 1] + error * 1 / 16).coerceIn(0, 255)
                    }
                }
            }
        }

        // Convert to Color
        val colorResult = Array(height) { IntArray(width) }
        for (y in 0 until height) {
            for (x in 0 until width) {
                colorResult[y][x] = if (result[y][x] > 127) Color.WHITE else Color.BLACK
            }
        }

        return colorResult
    }
}