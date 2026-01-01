package com.isfa.sistempemasarankerajinankulitadmin.ui.receipt_order

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.dantsu.escposprinter.connection.bluetooth.BluetoothConnection
import com.isfa.sistempemasarankerajinankulitadmin.R
import com.isfa.sistempemasarankerajinankulitadmin.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulitadmin.data.response.ItemPesananSelesaiItemOneReceiptOrder
import com.isfa.sistempemasarankerajinankulitadmin.data.response.ResultsGetOneReceiptOrder
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiConfig
import com.isfa.sistempemasarankerajinankulitadmin.databinding.ActivityOneReceiptOrderBinding
import com.isfa.sistempemasarankerajinankulitadmin.ui.ViewModelFactory
import com.isfa.sistempemasarankerajinankulitadmin.ui.receipt_order.helper.PrinterUtils2
import com.isfa.sistempemasarankerajinankulitadmin.ui.receipt_order.mapper.PrintItem
import com.isfa.sistempemasarankerajinankulitadmin.ui.receipt_order.mapper.PrintReceipt
import java.text.NumberFormat
import java.util.Locale

class OneReceiptOrderActivity2 : AppCompatActivity() {
    private lateinit var binding: ActivityOneReceiptOrderBinding
    private lateinit var oneReceiptOrderViewModel: OneReceiptOrderViewModel
    private var idHistory: Int? = null
    private var printReceipt: PrintReceipt? = null
    private var bluetoothConnection: BluetoothConnection? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityOneReceiptOrderBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.hide()

        val apiService = ApiConfig.getApiService()
        val repository = DataRepository.getInstance(apiService)
        val factory = ViewModelFactory(repository)
        oneReceiptOrderViewModel = ViewModelProvider(this, factory).get(OneReceiptOrderViewModel::class.java)

        getOneReceiptOrder()
        observeViewModel()
        showPairedDevices()

        // ============= TEST PRINT SEDERHANA =============
//        binding.btnCetakStruk.setOnClickListener {
//            if (bluetoothConnection == null) {
//                Toast.makeText(this, "Printer belum terhubung", Toast.LENGTH_SHORT).show()
//                return@setOnClickListener
//            }
//
//            // Disable button sementara
//            binding.btnCetakStruk.isEnabled = false
//
//            Thread {
//                try {
//                    // TESTING: Print 3 kalimat sederhana
//                    PrinterUtilsTest.printSimpleTest(bluetoothConnection!!)
//
//                    runOnUiThread {
//                        Toast.makeText(this, "Test print berhasil!", Toast.LENGTH_SHORT).show()
//                        binding.btnCetakStruk.isEnabled = true
//                    }
//                } catch (e: Exception) {
//                    Log.e("TestPrint", "Error: ${e.message}", e)
//                    runOnUiThread {
//                        Toast.makeText(
//                            this,
//                            "Gagal print: ${e.message}",
//                            Toast.LENGTH_LONG
//                        ).show()
//                        binding.btnCetakStruk.isEnabled = true
//                    }
//                }
//            }.start()
//        }

        binding.btnCetakStruk.setOnClickListener {
            Log.d("OneReceiptOrder", "Print button clicked")
            Log.d("OneReceiptOrder", "Bluetooth connection: ${bluetoothConnection != null}")
            Log.d("OneReceiptOrder", "PrintReceipt data: ${printReceipt != null}")

            if (bluetoothConnection == null) {
                Toast.makeText(this, "Printer belum terhubung", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (printReceipt == null) {
                Log.e("OneReceiptOrder", "PrintReceipt is null when trying to print!")
                Toast.makeText(this, "Data struk belum siap", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Tampilkan loading
            binding.btnCetakStruk.isEnabled = false

            Thread {
                try {
                    PrinterUtils2.printReceiptWithLogo(
                        applicationContext,
                        bluetoothConnection!!,
                        buildReceiptText(printReceipt!!)
                    )
                    runOnUiThread {
                        Toast.makeText(this, "Struk berhasil dicetak", Toast.LENGTH_SHORT).show()
                        binding.btnCetakStruk.isEnabled = true
                    }
                } catch (e: Exception) {
                    Log.e("OneReceiptOrder", "Print error: ${e.message}", e)
                    runOnUiThread {
                        Toast.makeText(
                            this,
                            "Gagal mencetak: ${e.message ?: "Unknown error"}",
                            Toast.LENGTH_LONG
                        ).show()
                        binding.btnCetakStruk.isEnabled = true
                    }
                }
            }.start()
        }

    }

    override fun onStart() {
        super.onStart()
        checkBluetoothPermission()
    }

    private fun getOneReceiptOrder() {
        idHistory = intent.getIntExtra(EXTRAIDHISTORY, 0)

        val sharedPrefToken = this.getSharedPreferences("TokenAdminPref", Context.MODE_PRIVATE)
        val token = sharedPrefToken.getString("token", null)
        if (token != null){
            oneReceiptOrderViewModel.getOneReceiptOrder("Bearer $token", idHistory!! )
        } else {
            Toast.makeText(this, "Token atau Id product tidak ditemukan", Toast.LENGTH_SHORT).show()
            return
        }
    }

    private fun observeViewModel() {
        oneReceiptOrderViewModel.loading.observe(this) { isLoading ->
            showLoading(isLoading)
        }
        oneReceiptOrderViewModel.dataOneReceiptOrder.observe(this) { results ->
            if (results != null) {
                setData(results)
                printReceipt = results.toPrintReceipt()
                Log.d("OneReceiptOrder", "PrintReceipt data loaded: ${printReceipt?.items?.size} items")
            } else {
                Log.e("OneReceiptOrder", "Results is null!")
            }
        }

        oneReceiptOrderViewModel.dataItemProduk.observe(this){ data ->
            showRecyclerList(data)
        }

        oneReceiptOrderViewModel.message.observe(this) { message ->
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        }
        oneReceiptOrderViewModel.error.observe(this) { errorMsg ->
            Log.e("DetailProductActivity", "Error: $errorMsg")
        }
    }

    private fun setData(data: ResultsGetOneReceiptOrder?) {
        binding.tvStrukTanggal.text = data?.date
        binding.tvStrukWaktu.text = data?.createdAt

        val formatSubtotal = binding.root.context.getString(
            R.string.struk_string_format_subtotal,
            formatRupiah(data?.totalBarang?:0)
        )
        binding.tvStrukHargaSubtotal.text = formatSubtotal

        val formatHargaOngkir = binding.root.context.getString(
            R.string.struk_string_format_ongkir,
            formatRupiah(data?.totalOngkir?:0)
        )
        binding.tvStrukHargaOngkir.text = formatHargaOngkir

        val formatHargaTotal = binding.root.context.getString(
            R.string.struk_string_format_subtotal,
            formatRupiah(data?.totalBayar?:0)
        )
        binding.tvStrukHargaTotal.text = formatHargaTotal

        binding.tvStrukIsiMetodePemb.text = data?.metodePembayaran
    }

    @SuppressLint("MissingPermission")
    private fun showPairedDevices() {
        try {
            val bluetoothManager = getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
            val bluetoothAdapter = bluetoothManager.adapter
            val devices = bluetoothAdapter.bondedDevices

            devices.forEach {
                Log.d("BT_DEVICES", "Name: ${it.name}, MAC: ${it.address}")
            }
        } catch (e: Exception) {
            Log.e("BT_DEVICES", "Error: ${e.message}")
        }
    }

    fun ResultsGetOneReceiptOrder.toPrintReceipt(): PrintReceipt {
        return PrintReceipt(
            companyName = getString(R.string.company_name),
            companyAddress = getString(R.string.company_alamat),
            date = this.date ?: "-",
            time = this.createdAt ?: "-",
            items = this.itemPesananSelesai?.map {
                PrintItem(
                    name = it?.name ?: "",
                    qty = it?.jumlah ?: 0,
                    price = it?.hargaSatuan ?: 0,
                    total = (it?.jumlah ?: 0) * (it?.hargaSatuan ?: 0)
                )
            } ?: emptyList(),
            ongkir = this.totalOngkir ?: 0,
            subtotal = this.totalBarang ?: 0,
            total = this.totalBayar ?: 0,
            metodePembayaran = this.metodePembayaran ?: "-"
        )
    }

    fun buildReceiptText(data: PrintReceipt): String {
        val sb = StringBuilder()

        sb.append("\n")
        sb.append("[C]${data.companyName}\n")
        sb.append("[C]${data.companyAddress}\n")
        sb.append("--------------------------------\n")
        sb.append("Tgl : ${data.date}\n")
        sb.append("Jam : ${data.time}\n")
        sb.append("--------------------------------\n")

        data.items.forEach {
            sb.append(it.name).append("\n")
            val priceText = "${it.qty} x ${formatRupiah(it.price)}"
            val totalText = formatRupiah(it.total)
            val spaceCount = 32 - priceText.length - totalText.length

            sb.append(priceText)
                .append(spaces(spaceCount.coerceAtLeast(1)))
                .append(totalText)
                .append("\n")
        }

        sb.append("--------------------------------\n")
        sb.append("Ongkir     : ${formatRupiah(data.ongkir)}\n")
        sb.append("Subtotal   : ${formatRupiah(data.subtotal)}\n")
        sb.append("TOTAL      : ${formatRupiah(data.total)}\n")
        sb.append("Bayar      : ${data.metodePembayaran}\n")
        sb.append("\n[C]Terima Kasih\n\n")

        return sb.toString()
    }


    private fun showRecyclerList(results: List<ItemPesananSelesaiItemOneReceiptOrder?>) {
        binding.rvStruk.layoutManager = LinearLayoutManager(binding.root.context)

        val adapter = ListDetailReceiptProduct()
        adapter.submitList(results)
        binding.rvStruk.adapter = adapter
    }

    private fun checkBluetoothPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {

            val needConnect = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.BLUETOOTH_CONNECT
            ) != PackageManager.PERMISSION_GRANTED

            val needScan = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.BLUETOOTH_SCAN
            ) != PackageManager.PERMISSION_GRANTED

            if (needConnect || needScan) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(
                        Manifest.permission.BLUETOOTH_CONNECT,
                        Manifest.permission.BLUETOOTH_SCAN
                    ),
                    PERMISSION_BLUETOOTH_CONNECT
                )
                return
            }
        }

        connectToPrinter()
    }

    @SuppressLint("MissingPermission")
    private fun connectToPrinter() {
        Thread {
            try {
                val bluetoothManager = getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
                val bluetoothAdapter = bluetoothManager.adapter

                if (!bluetoothAdapter.isEnabled) {
                    runOnUiThread {
                        Toast.makeText(this, "Aktifkan Bluetooth dulu", Toast.LENGTH_SHORT).show()
                    }
                    return@Thread
                }

                if (bluetoothAdapter.isDiscovering) {
                    bluetoothAdapter.cancelDiscovery()
                }

                // MAC Address printer dari test print
                val printerMAC = "86:67:7a:e7:e5:b8"

                val pairedDevices = bluetoothAdapter.bondedDevices
                Log.d("BT", "Total paired devices: ${pairedDevices.size}")

                pairedDevices.forEach {
                    Log.d("BT", "Device: ${it.name} - ${it.address}")
                }

                val device = pairedDevices.firstOrNull {
                    it.address.equals(printerMAC, ignoreCase = true) ||
                            it.name?.contains("RPP02", ignoreCase = true) == true
                }

                if (device == null) {
                    runOnUiThread {
                        Toast.makeText(
                            this,
                            "Printer RPP02 tidak ditemukan.\nPastikan sudah dipair di Bluetooth Settings",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                    return@Thread
                }

                Log.d("BT", "Found printer: ${device.name} (${device.address})")

                // Disconnect koneksi lama
                try {
                    bluetoothConnection?.disconnect()
                } catch (e: Exception) {
                    Log.e("BT", "Error disconnecting old connection: ${e.message}")
                }
                bluetoothConnection = null

                Thread.sleep(1000)

                // Coba connect dengan retry mechanism
                var connected = false
                var lastError: Exception? = null

                for (attempt in 1..3) {
                    try {
                        Log.d("BT", "Connection attempt $attempt/3")

                        bluetoothConnection = BluetoothConnection(device)
                        bluetoothConnection!!.connect()

                        connected = true
                        saveLastPrinter(device)

                        runOnUiThread {
                            Toast.makeText(
                                this,
                                "Printer RPP02 terhubung!",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        break

                    } catch (e: Exception) {
                        lastError = e
                        Log.e("BT", "Attempt $attempt failed: ${e.message}")
                        bluetoothConnection = null

                        if (attempt < 3) {
                            Thread.sleep(2000)
                        }
                    }
                }

                if (!connected) {
                    runOnUiThread {
                        Toast.makeText(
                            this,
                            "Gagal koneksi ke printer!\n\n" +
                                    "Langkah troubleshooting:\n" +
                                    "1. Matikan printer, tunggu 5 detik\n" +
                                    "2. Hidupkan printer lagi\n" +
                                    "3. Tunggu lampu stabil (tidak kedip)\n" +
                                    "4. Coba lagi\n\n" +
                                    "Error: ${lastError?.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

            } catch (e: Exception) {
                e.printStackTrace()
                Log.e("BT", "Fatal error: ${e.message}", e)
                bluetoothConnection = null
                runOnUiThread {
                    Toast.makeText(
                        this,
                        "Error: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }.start()
    }



    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == PERMISSION_BLUETOOTH_CONNECT) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                connectToPrinter()
            } else {
                Toast.makeText(this, "Permission Bluetooth ditolak", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun saveLastPrinter(device: BluetoothDevice) {
        val prefs = getSharedPreferences("printer_pref", Context.MODE_PRIVATE)
        prefs.edit()
            .putString("printer_address", device.address)
            .apply()
    }

    @SuppressLint("MissingPermission")
    private fun getLastPrinter(): BluetoothDevice? {
        return try {
            val prefs = getSharedPreferences("printer_pref", Context.MODE_PRIVATE)
            val address = prefs.getString("printer_address", null) ?: return null

            val bluetoothManager =
                getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
            val bluetoothAdapter = bluetoothManager.adapter

            bluetoothAdapter.bondedDevices.firstOrNull {
                it.address == address
            }
        } catch (e: SecurityException) {
            null
        }
    }

    private fun spaces(count: Int): String {
        return " ".repeat(count)
    }

    override fun onDestroy() {
        super.onDestroy()

        Thread {
            try {
                bluetoothConnection?.disconnect()
                bluetoothConnection = null
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }.start()
    }

    private fun showLoading(isLoading: Boolean) {
        if (isLoading) {
            binding.progressBar.visibility = View.VISIBLE
        } else {
            binding.progressBar.visibility = View.GONE
        }
    }

    private fun formatRupiah(harga: Int): String {
        val formatter = NumberFormat.getInstance(Locale("id", "ID"))
        return formatter.format(harga)
    }

    companion object {
        const val EXTRAIDHISTORY = "extra_id_history"
        const val PERMISSION_BLUETOOTH = 100
        const val PERMISSION_BLUETOOTH_ADMIN = 101
        const val PERMISSION_BLUETOOTH_CONNECT = 102
        const val PERMISSION_BLUETOOTH_SCAN = 103
    }
}