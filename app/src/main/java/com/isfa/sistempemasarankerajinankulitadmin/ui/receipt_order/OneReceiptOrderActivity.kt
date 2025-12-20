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
import com.isfa.sistempemasarankerajinankulitadmin.ui.receipt_order.helper.PrinterUtils
import com.isfa.sistempemasarankerajinankulitadmin.ui.receipt_order.mapper.PrintItem
import com.isfa.sistempemasarankerajinankulitadmin.ui.receipt_order.mapper.PrintReceipt
import java.text.NumberFormat
import java.util.Locale

class OneReceiptOrderActivity : AppCompatActivity() {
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

        binding.btnCetakStruk.setOnClickListener {

            if (bluetoothConnection == null) {
                Toast.makeText(this, "Printer belum terhubung", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (printReceipt == null) {
                Toast.makeText(this, "Data struk belum siap", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            Thread {
                try {
                    PrinterUtils.printReceiptWithLogo(
                        applicationContext,
                        bluetoothConnection!!,
                        buildReceiptText(printReceipt!!)
                    )
                } catch (e: Exception) {
                    runOnUiThread {
                        Toast.makeText(this, "Gagal mencetak", Toast.LENGTH_SHORT).show()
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
            sb.append(it.name).append("\n")
            sb.append("${it.qty} x ${formatRupiah(it.price)}")
            val priceText = "${it.qty} x ${formatRupiah(it.price)}"
            val totalText = formatRupiah(it.total)
            val spaceCount = 32 - priceText.length - totalText.length

            sb.append(priceText)
                .append(spaces(spaceCount.coerceAtLeast(1)))
                .append(totalText)
                .append("\n")
                .append(formatRupiah(it.total))
                .append("\n")
        }

        sb.append("--------------------------------\n")
        sb.append("Ongkir     : ${formatRupiah(data.ongkir)}\n")
        sb.append("Subtotal   : ${formatRupiah(data.subtotal)}\n")
        sb.append("TOTAL      : ${formatRupiah(data.total)}\n")
        sb.append("Bayar      : ${data.metodePembayaran}\n")
        sb.append("\nTerima Kasih\n\n")

        return sb.toString()
    }


    private fun showRecyclerList(results: List<ItemPesananSelesaiItemOneReceiptOrder?>) {
        binding.rvStruk.layoutManager = LinearLayoutManager(binding.root.context)

        val adapter = ListDetailReceiptProduct()
        adapter.submitList(results)
        binding.rvStruk.adapter = adapter
    }

    private fun checkBluetoothPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH)
                != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.BLUETOOTH),
                    PERMISSION_BLUETOOTH
                )
                return
            }

            if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_ADMIN)
                != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.BLUETOOTH_ADMIN),
                    PERMISSION_BLUETOOTH_ADMIN
                )
                return
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT)
                != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.BLUETOOTH_CONNECT),
                    PERMISSION_BLUETOOTH_CONNECT
                )
                return
            }

            if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_SCAN)
                != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.BLUETOOTH_SCAN),
                    PERMISSION_BLUETOOTH_SCAN
                )
                return
            }
        }

        // Kalau sudah lolos semua
        Thread {
            connectToPrinter()
        }.start()
    }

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

                val device = getLastPrinter() ?: bluetoothAdapter.bondedDevices.firstOrNull()
                if (device == null) {
                    runOnUiThread {
                        Toast.makeText(this, "Printer belum dipair", Toast.LENGTH_SHORT).show()
                    }
                    return@Thread
                }

                saveLastPrinter(device)

                bluetoothConnection?.disconnect()
                bluetoothConnection = BluetoothConnection(device)

                // CONNECT (blocking, TAPI AMAN karena di background thread)
                bluetoothConnection!!.connect()

                runOnUiThread {
                    Toast.makeText(this, "Printer siap digunakan", Toast.LENGTH_SHORT).show()
                }

            } catch (e: Exception) {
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
            checkBluetoothPermission()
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


    companion object {
        const val EXTRAIDHISTORY = "extra_id_history"

        const val PERMISSION_BLUETOOTH = 100
        const val PERMISSION_BLUETOOTH_ADMIN = 101
        const val PERMISSION_BLUETOOTH_CONNECT = 102
        const val PERMISSION_BLUETOOTH_SCAN = 103
    }

}