package com.isfa.sistempemasarankerajinankulitadmin.ui.receipt_order.ble

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.dantsu.escposprinter.EscPosPrinter
import com.dantsu.escposprinter.textparser.PrinterTextParserImg
import com.isfa.sistempemasarankerajinankulitadmin.R

object PrinterUtils {

    // Di dalam PrinterUtils.kt
    fun printReceiptWithLogo(context: Context, connection: BluetoothLowEnergyConnection, receiptText: String) {
        val printer = EscPosPrinter(connection, 203, 48f, 32)

        // 1. Kirim LOGO dulu
        val logo = BitmapFactory.decodeResource(context.resources, R.drawable.logo_psa)
        val resizedLogo = Bitmap.createScaledBitmap(logo, 200, (logo.height * (200f / logo.width)).toInt(), false)
        val logoHex = PrinterTextParserImg.bitmapToHexadecimalString(printer, resizedLogo)

        printer.printFormattedText("[C]<img>$logoHex</img>\n")

        // 2. Beri jeda 1 detik agar printer selesai memproses gambar
        Thread.sleep(1000)

        // 3. Baru kirim TEKS struknya
        printer.printFormattedText(receiptText)
    }
}
