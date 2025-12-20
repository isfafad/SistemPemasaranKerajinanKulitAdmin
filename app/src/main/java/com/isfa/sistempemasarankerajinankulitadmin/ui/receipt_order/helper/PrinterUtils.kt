package com.isfa.sistempemasarankerajinankulitadmin.ui.receipt_order.helper

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.dantsu.escposprinter.EscPosPrinter
import com.dantsu.escposprinter.connection.bluetooth.BluetoothConnection
import com.dantsu.escposprinter.textparser.PrinterTextParserImg
import com.isfa.sistempemasarankerajinankulitadmin.R

object PrinterUtils {

    fun printReceiptWithLogo(
        context: Context,
        connection: BluetoothConnection,
        receiptText: String
    ) {
        val printer = EscPosPrinter(
            connection,
            203,    // DPI printer
            48f,    // Lebar mm (58mm)
            32      // Karakter per baris
        )

        val logo = BitmapFactory.decodeResource(
            context.resources,
            R.drawable.logo_psa
        )

        val resizedLogo = Bitmap.createScaledBitmap(
            logo,
            384,
            (logo.height * (384f / logo.width)).toInt(),
            false
        )

        val logoHex = PrinterTextParserImg.bitmapToHexadecimalString(
            printer,
            resizedLogo
        )

        printer.printFormattedText(
            "[C]<img>$logoHex</img>\n" +
                    receiptText
        )
    }
}
