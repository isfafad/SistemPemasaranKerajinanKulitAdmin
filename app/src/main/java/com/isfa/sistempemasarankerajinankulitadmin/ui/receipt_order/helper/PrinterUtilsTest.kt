package com.isfa.sistempemasarankerajinankulitadmin.ui.receipt_order.helper

import android.util.Log
import com.dantsu.escposprinter.EscPosPrinter
import com.dantsu.escposprinter.connection.bluetooth.BluetoothConnection

object PrinterUtilsTest {

    fun printSimpleTest(connection: BluetoothConnection) {
        try {
            val printer = EscPosPrinter(
                connection,
                203,    // DPI printer
                58f,    // Lebar mm (58mm)
                32      // Karakter per baris
            )

            // Test print 3 kalimat sederhana
            val testText = """
                [C]<b>TEST PRINTER</b>
                [C]Ini adalah test print
                [C]EPPOS Plus POS58L
                
                
                
            """.trimIndent()

            printer.printFormattedText(testText)

            Log.d("PrinterTest", "Print test berhasil")

        } catch (e: Exception) {
            Log.e("PrinterTest", "Error printing test: ${e.message}", e)
            throw e
        }
    }
}