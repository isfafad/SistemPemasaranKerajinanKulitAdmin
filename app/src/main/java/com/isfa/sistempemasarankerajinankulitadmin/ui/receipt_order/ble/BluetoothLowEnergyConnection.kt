package com.isfa.sistempemasarankerajinankulitadmin.ui.receipt_order.ble

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.util.Log
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

class BluetoothLowEnergyConnection(
    private val context: Context,
    private val device: BluetoothDevice
) : com.dantsu.escposprinter.connection.DeviceConnection() {

    private var bluetoothGatt: BluetoothGatt? = null
    private var writeCharacteristic: BluetoothGattCharacteristic? = null
    private var connectionLatch: CountDownLatch? = null

    // UUID ISSC/Microchip sesuai screenshot nRF Connect Anda
    private val SERVICE_UUID = UUID.fromString("49535343-fe7d-4ae5-8fa9-9fafd205e455")
    private val CHARACTERISTIC_UUID = UUID.fromString("49535343-8841-43f4-a8d4-ecbe34729bb3")

    @SuppressLint("MissingPermission")
    override fun connect(): BluetoothLowEnergyConnection {
        disconnect() // Pastikan koneksi lama ditutup total (close)

        connectionLatch = CountDownLatch(1)

        bluetoothGatt = device.connectGatt(
            context,
            false,
            gattCallback,
            BluetoothDevice.TRANSPORT_LE
        )

        try {
            // Naikkan batas tunggu menjadi 20 detik agar tidak mendahului sistem Android
            if (!connectionLatch!!.await(20, TimeUnit.SECONDS)) {
                Log.e("BLE_DEBUG", "Aplikasi menyerah menunggu koneksi setelah 20 detik")
            }
        } catch (e: InterruptedException) {
            e.printStackTrace()
        }
        return this
    }

    private val gattCallback = object : BluetoothGattCallback() {
        @SuppressLint("MissingPermission")
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            Log.d("BLE_DEBUG", "Status: $status, NewState: $newState")

            if (status == BluetoothGatt.GATT_SUCCESS && newState == BluetoothProfile.STATE_CONNECTED) {
                Log.d("BLE_DEBUG", "Terhubung! Mencari service...")
                gatt.discoverServices()
            } else {
                Log.e("BLE_DEBUG", "Gagal koneksi atau terputus. Status: $status")
                writeCharacteristic = null
                connectionLatch?.countDown()
            }
        }

        @SuppressLint("MissingPermission")
        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                Log.d("BLE_DEBUG", "Service ditemukan. Mencari Characteristic...")

                // --- PERBAIKAN DI SINI ---
                val service = gatt.getService(SERVICE_UUID)
                writeCharacteristic = service?.getCharacteristic(CHARACTERISTIC_UUID)

                if (writeCharacteristic != null) {
                    Log.d("BLE_DEBUG", "Characteristic Write ditemukan! Printer siap.")
                } else {
                    Log.e("BLE_DEBUG", "Characteristic tidak ditemukan. Cek UUID!")
                }
                // -------------------------
            } else {
                Log.e("BLE_DEBUG", "onServicesDiscovered gagal status: $status")
            }
            connectionLatch?.countDown()
        }
    }

    @SuppressLint("MissingPermission")
    override fun write(bytes: ByteArray) {
        val char = writeCharacteristic ?: run {
            Log.e("BLE_DEBUG", "Gagal Write: Characteristic null")
            return
        }

        val mtu = 20
        var pos = 0
        while (pos < bytes.size) {
            val length = Math.min(bytes.size - pos, mtu)
            val chunk = bytes.copyOfRange(pos, pos + length)

            char.value = chunk
            char.writeType = BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE

            val success = bluetoothGatt?.writeCharacteristic(char) ?: false
            if (!success) Log.e("BLE_DEBUG", "Gagal menulis chunk pada posisi: $pos")

            pos += length
            Thread.sleep(40) // Jeda stabil untuk printer thermal BLE
        }
    }

    override fun isConnected(): Boolean = bluetoothGatt != null && writeCharacteristic != null

    @SuppressLint("MissingPermission")
    override fun disconnect(): BluetoothLowEnergyConnection {
        bluetoothGatt?.let { gatt ->
            gatt.disconnect()
            gatt.close()
        }
        bluetoothGatt = null
        writeCharacteristic = null
        return this
    }
}