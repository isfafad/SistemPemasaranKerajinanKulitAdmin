package com.isfa.sistempemasarankerajinankulitadmin.ui.givestatus

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.isfa.sistempemasarankerajinankulitadmin.MainActivity
import com.isfa.sistempemasarankerajinankulitadmin.R
import com.isfa.sistempemasarankerajinankulitadmin.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulitadmin.data.response.ResultsGetOrderStatus
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiConfig
import com.isfa.sistempemasarankerajinankulitadmin.databinding.ActivityGiveStatusBinding
import com.isfa.sistempemasarankerajinankulitadmin.ui.ViewModelFactory

class GiveStatusActivity : AppCompatActivity() {
    private lateinit var binding: ActivityGiveStatusBinding
    private lateinit var giveStatusViewModel: GiveStatusViewModel
    private var idOrder: Int? = null
    private var currentStatus: String? = null // Tambahkan variable untuk track status

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGiveStatusBinding.inflate(layoutInflater)
        setContentView(binding.root)
        enableEdgeToEdge()
        supportActionBar?.hide()

        setupViewModel()
        getOrderStatus()
        observeViewModel()
        setupListeners()
    }

    private fun setupViewModel() {
        val apiService = ApiConfig.getApiService()
        val repository = DataRepository.getInstance(apiService)
        val factory = ViewModelFactory(repository)
        giveStatusViewModel = ViewModelProvider(this, factory).get(GiveStatusViewModel::class.java)
    }

    private fun setupListeners() {
        binding.btnPesananGagal.setOnClickListener{
            if (currentStatus.isNullOrEmpty() ||
                (!currentStatus.equals("Diterima", ignoreCase = true) &&
                        !currentStatus.equals("Gagal", ignoreCase = true))) {
                failedOrder()
            } else {
                showToast("Pesanan sudah memiliki status: $currentStatus")
            }
        }

        binding.btnPesananDiterima.setOnClickListener{
            if (currentStatus.isNullOrEmpty() ||
                (!currentStatus.equals("Diterima", ignoreCase = true) &&
                        !currentStatus.equals("Gagal", ignoreCase = true))) {
                successOrder()
            } else {
                showToast("Pesanan sudah memiliki status: $currentStatus")
            }
        }
    }

    private fun observeViewModel() {
        giveStatusViewModel.loading.observe(this) { isLoading ->
            showLoading(isLoading)
        }

        giveStatusViewModel.data.observe(this) { results ->
            if (results != null) {
                setData(results)
            }
        }

        giveStatusViewModel.message.observe(this) { message ->
            showToast(message)
        }

        giveStatusViewModel.error.observe(this) { errorMsg ->
            Log.e("GiveStatusActivity", "Error: $errorMsg")
        }

        giveStatusViewModel.messageStatus.observe(this){
            showToast(it)
        }
    }

    private fun getOrderStatus() {
        idOrder = intent.getIntExtra(EXTRAIDORDER, 0)

        val sharedPrefToken = getSharedPreferences("TokenAdminPref", Context.MODE_PRIVATE)
        val token = sharedPrefToken.getString("token", null)

        if (token != null && idOrder != 0) {
            giveStatusViewModel.getOrderStatus("Bearer $token", idOrder!!)
        } else {
            showToast("Token atau ID pesanan tidak ditemukan")
            finish()
        }
    }

    private fun setData(data: ResultsGetOrderStatus?) {

        idOrder = intent.getIntExtra(EXTRAIDORDER, 0)
        binding.ivContentIdPesanan.text = getString(R.string.id_order_default, idOrder.toString())
        binding.ivContentStatusTanggal.text = data?.tanggal ?: "-"
        binding.ivContentStatusNamaUser.text = data?.fullname ?: "-"

        currentStatus = data?.status?.trim()

        Log.d("GiveStatusActivity", "Current Status dari API: '$currentStatus'")

        when {
            currentStatus.equals("Diterima", ignoreCase = true) -> {
                binding.tvStatusSelesai.text = "Pesanan ini Sudah Diterima"
                binding.tvStatusSelesai.visibility = View.VISIBLE
                binding.llBtnGagalDiterima.visibility = View.GONE

                // Disable button sebagai backup
                binding.btnPesananGagal.isEnabled = false
                binding.btnPesananDiterima.isEnabled = false
            }
            currentStatus.equals("Gagal", ignoreCase = true) -> {
                binding.tvStatusSelesai.text = "Pesanan ini Gagal"
                binding.tvStatusSelesai.visibility = View.VISIBLE
                binding.llBtnGagalDiterima.visibility = View.GONE

                // Disable button sebagai backup
                binding.btnPesananGagal.isEnabled = false
                binding.btnPesananDiterima.isEnabled = false
            }
            else -> {
                // Sembunyikan text status, tampilkan button
                binding.tvStatusSelesai.visibility = View.GONE
                binding.llBtnGagalDiterima.visibility = View.VISIBLE

                // Enable button
                binding.btnPesananGagal.isEnabled = true
                binding.btnPesananDiterima.isEnabled = true
            }
        }

        Log.d("GiveStatusActivity", "tvStatusSelesai visibility: ${binding.tvStatusSelesai.visibility}, llBtnGagalDiterima visibility: ${binding.llBtnGagalDiterima.visibility}")
    }

    private fun failedOrder() {
        val sharedPrefToken = getSharedPreferences("TokenAdminPref", Context.MODE_PRIVATE)
        val token = sharedPrefToken.getString("token", null)

        if (token != null && idOrder != 0) {
            // Disable button saat proses berjalan
            binding.btnPesananGagal.isEnabled = false
            binding.btnPesananDiterima.isEnabled = false

            giveStatusViewModel.createOrderStatus("Bearer $token", idOrder!!, "Gagal")

            Handler(Looper.getMainLooper()).postDelayed({
                val intent = Intent(this@GiveStatusActivity, MainActivity::class.java)
                intent.putExtra(MainActivity.EXTRA_TARGET_FRAGMENT, MainActivity.FRAGMENT_PESANAN_MASUK)
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
                finish()
            }, 1500)
        } else {
            showToast("Token atau ID pesanan tidak ditemukan")
            finish()
        }
    }

    private fun successOrder() {
        val sharedPrefToken = getSharedPreferences("TokenAdminPref", Context.MODE_PRIVATE)
        val token = sharedPrefToken.getString("token", null)

        if (token != null && idOrder != 0) {
            // Disable button saat proses berjalan
            binding.btnPesananGagal.isEnabled = false
            binding.btnPesananDiterima.isEnabled = false

            giveStatusViewModel.createOrderStatus("Bearer $token", idOrder!!, "Diterima")

            Handler(Looper.getMainLooper()).postDelayed({
                val intent = Intent(this@GiveStatusActivity, MainActivity::class.java)
                intent.putExtra(MainActivity.EXTRA_TARGET_FRAGMENT, MainActivity.FRAGMENT_PESANAN_MASUK)
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
                finish()
            }, 1500)
        } else {
            showToast("Token atau ID pesanan tidak ditemukan")
            finish()
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    companion object {
        const val EXTRAIDORDER = "extra_id_order"
    }
}