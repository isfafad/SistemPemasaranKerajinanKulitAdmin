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
import java.util.UUID

//Tidak dipakai
class OneReceiptOrderActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOneReceiptOrderBinding
    private lateinit var oneReceiptOrderViewModel: OneReceiptOrderViewModel
    private var idHistory: Int? = null
    private var printReceipt: PrintReceipt? = null
    private var bluetoothConnection: BluetoothConnection? = null
//    private var bleConnection: BluetoothLowEnergyConnection? = null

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

        //Classic Printer
        binding.btnCetakStruk.setOnClickListener {
            if (bluetoothConnection == null) {
                Toast.makeText(this, "Printer belum terhubung", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (printReceipt == null) {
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

        //BLE Printer
//        binding.btnCetakStruk.setOnClickListener {
//            // 1. Cek jika data struk sudah ada
//            if (printReceipt == null) {
//                Toast.makeText(this, "Data struk belum siap", Toast.LENGTH_SHORT).show()
//                return@setOnClickListener
//            }
//
//            Thread {
//                try {
//                    // 2. Jika koneksi null atau tidak terhubung, coba hubungkan dulu
//                    if (bleConnection == null || !bleConnection!!.isConnected) {
//                        runOnUiThread { Toast.makeText(this, "Menghubungkan ke printer...", Toast.LENGTH_SHORT).show() }
//                        connectToPrinterSync() // Gunakan fungsi sync agar menunggu
//                    }
//
//                    // 3. Jika setelah dicoba tetap gagal
//                    if (bleConnection == null || !bleConnection!!.isConnected) {
//                        runOnUiThread { Toast.makeText(this, "Printer tidak merespon (Status 255)", Toast.LENGTH_SHORT).show() }
//                        return@Thread
//                    }
//
//                    // 4. Proses Cetak
//                    PrinterUtils.printReceiptWithLogo(
//                        applicationContext,
//                        bleConnection!!,
//                        buildReceiptText(printReceipt!!)
//                    )
//                } catch (e: Exception) {
//                    runOnUiThread { Toast.makeText(this, "Gagal mencetak: ${e.message}", Toast.LENGTH_SHORT).show() }
//                }
//            }.start()
//        }
    }

    // Fungsi koneksi versi synchronous (untuk dipanggil dalam Thread)
    // BLE Printer
//    private fun connectToPrinterSync() {
//        val bluetoothManager = getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
//        val bluetoothAdapter = bluetoothManager.adapter
//        val prefs = getSharedPreferences("printer_pref", Context.MODE_PRIVATE)
//        val address = prefs.getString("printer_address", null)
//
//        if (address != null) {
//            val device = bluetoothAdapter.getRemoteDevice(address)
//            // Tutup koneksi lama jika ada
//            bleConnection?.disconnect()
//            bleConnection = BluetoothLowEnergyConnection(this, device)
//            bleConnection!!.connect() // Ini akan menunggu 15 detik sesuai CountDownLatch kita
//        }
//    }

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

//    fun buildReceiptText(data: PrintReceipt): String {
//        val sb = StringBuilder()
//
//        sb.append("\n")
//        sb.append("[C]<b>${data.companyName}</b>\n")
//        sb.append("[C]${data.companyAddress}\n")
//        sb.append("--------------------------------\n")
//        sb.append("Tgl : ${data.date}\n")
//        sb.append("Jam : ${data.time}\n")
//        sb.append("--------------------------------\n")
//
//        data.items.forEach {
//            sb.append(it.name).append("\n")
//            sb.append("${it.qty} x ${formatRupiah(it.price)}")
//            val priceText = "${it.qty} x ${formatRupiah(it.price)}"
//            val totalText = formatRupiah(it.total)
//            val spaceCount = 32 - priceText.length - totalText.length
//
//            sb.append(priceText)
//                .append(spaces(spaceCount.coerceAtLeast(1)))
//                .append(totalText)
//                .append("\n")
//                .append(formatRupiah(it.total))
//                .append("\n")
//        }
//
//        sb.append("--------------------------------\n")
//        sb.append("Ongkir     : ${formatRupiah(data.ongkir)}\n")
//        sb.append("Subtotal   : ${formatRupiah(data.subtotal)}\n")
//        sb.append("TOTAL      : ${formatRupiah(data.total)}\n")
//        sb.append("Bayar      : ${data.metodePembayaran}\n")
//        sb.append("\nTerima Kasih\n\n")
//
//        return sb.toString()
//    }

    fun buildReceiptText(data: PrintReceipt): String {
        val sb = StringBuilder()

        sb.append("\n")
        sb.append("[C]<b>${data.companyName}</b>\n")
        sb.append("[C]${data.companyAddress}\n")
        sb.append("--------------------------------\n")
        sb.append("Tgl : ${data.date}\n")
        sb.append("Jam : ${data.time}\n")
        sb.append("--------------------------------\n")

        data.items.forEach {
            // Nama produk
            sb.append(it.name).append("\n")

            // Qty x Harga satuan dan Total (align kanan)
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
        sb.append("[C]<b>TOTAL: ${formatRupiah(data.total)}</b>\n")
        sb.append("--------------------------------\n")
        sb.append("Bayar      : ${data.metodePembayaran}\n")
        sb.append("\n[C]Terima Kasih\n")
        sb.append("[C]Selamat Berbelanja Kembali\n\n\n")

        return sb.toString()
    }

    private fun showRecyclerList(results: List<ItemPesananSelesaiItemOneReceiptOrder?>) {
        binding.rvStruk.layoutManager = LinearLayoutManager(binding.root.context)

        val adapter = ListDetailReceiptProduct()
        adapter.submitList(results)
        binding.rvStruk.adapter = adapter
    }

    // BLE Printer
//    private fun checkBluetoothPermission() {
//        val permissions = mutableListOf<String>()
//
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
//            // Android 12+
//            permissions.add(Manifest.permission.BLUETOOTH_SCAN)
//            permissions.add(Manifest.permission.BLUETOOTH_CONNECT)
//            // Opsional tapi disarankan jika printer tidak ditemukan
//            permissions.add(Manifest.permission.ACCESS_FINE_LOCATION)
//        } else {
//            // Android 11 ke bawah (WAJIB LOKASI)
//            permissions.add(Manifest.permission.ACCESS_FINE_LOCATION)
//            permissions.add(Manifest.permission.BLUETOOTH)
//            permissions.add(Manifest.permission.BLUETOOTH_ADMIN)
//        }
//
//        val deniedPermissions = permissions.filter {
//            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
//        }
//
//        if (deniedPermissions.isNotEmpty()) {
//            ActivityCompat.requestPermissions(this, deniedPermissions.toTypedArray(), 101)
//        } else {
//            // Pastikan GPS Aktif
//            if (isLocationEnabled()) {
//                connectToPrinter()
//            } else {
//                Toast.makeText(this, "Mohon aktifkan GPS/Lokasi di HP Anda", Toast.LENGTH_LONG).show()
//            }
//        }
//    }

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

//    // Fungsi tambahan untuk cek apakah toggle GPS di HP menyala
//    private fun isLocationEnabled(): Boolean {
//        val locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
//        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
//                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
//    }



    // BLE Printer
//    @SuppressLint("MissingPermission")
//    private fun connectToPrinter() {
//        val bluetoothManager = getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
//        val bluetoothAdapter = bluetoothManager.adapter
//
//        // Ambil alamat dari SharedPreferences (seperti kode Anda sebelumnya)
//        val prefs = getSharedPreferences("printer_pref", Context.MODE_PRIVATE)
//        val address = prefs.getString("printer_address", null)
//
//        if (address != null) {
//            val device = bluetoothAdapter.getRemoteDevice(address)
//            bleConnection = BluetoothLowEnergyConnection(this, device)
//
//            // BLE connect biasanya tidak blocking, tapi kita ikuti pola Anda
//            Thread {
//                try {
//                    bleConnection!!.connect()
//                    runOnUiThread {
//                        Toast.makeText(this, "Printer BLE Terhubung", Toast.LENGTH_SHORT).show()
//                    }
//                } catch (e: Exception) {
//                    Log.e("BLE", "Koneksi Gagal", e)
//                }
//            }.start()
//        }
//    }

    @SuppressLint("MissingPermission")
    private fun connectToPrinter() {
        Thread {
            try {
                val bluetoothManager =
                    getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
                val bluetoothAdapter = bluetoothManager.adapter

                if (!bluetoothAdapter.isEnabled) {
                    runOnUiThread {
                        Toast.makeText(this, "Bluetooth belum aktif", Toast.LENGTH_SHORT).show()
                    }
                    return@Thread
                }

                if (bluetoothAdapter.isDiscovering) {
                    bluetoothAdapter.cancelDiscovery()
                }

                val device = getLastPrinter()
                    ?: bluetoothAdapter.bondedDevices.firstOrNull()

                if (device == null) {
                    runOnUiThread {
                        Toast.makeText(this, "Printer belum dipair", Toast.LENGTH_SHORT).show()
                    }
                    return@Thread
                }

                Log.d("BT", "Connecting to ${device.name} ${device.address}")

                Thread.sleep(1500)

                bluetoothConnection?.disconnect()
                bluetoothConnection = BluetoothConnection(device)

                bluetoothConnection!!.connect()

                runOnUiThread {
                    Toast.makeText(this, "Printer siap digunakan", Toast.LENGTH_SHORT).show()
                }

            } catch (e: Exception) {
                e.printStackTrace()
                bluetoothConnection = null
                runOnUiThread {
                    Toast.makeText(this, "Gagal koneksi printer", Toast.LENGTH_SHORT).show()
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

        if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            connectToPrinter()
        } else {
            Toast.makeText(this, "Permission Bluetooth ditolak", Toast.LENGTH_SHORT).show()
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