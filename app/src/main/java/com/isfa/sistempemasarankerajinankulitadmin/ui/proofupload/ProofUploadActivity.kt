package com.isfa.sistempemasarankerajinankulitadmin.ui.proofupload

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
import coil.load
import com.isfa.sistempemasarankerajinankulitadmin.MainActivity
import com.isfa.sistempemasarankerajinankulitadmin.R
import com.isfa.sistempemasarankerajinankulitadmin.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulitadmin.data.response.ResultsProofOfPayment
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiConfig
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiConfig.Companion.BASE_URL
import com.isfa.sistempemasarankerajinankulitadmin.databinding.ActivityProofUploadBinding
import com.isfa.sistempemasarankerajinankulitadmin.ui.ViewModelFactory
import java.text.NumberFormat
import java.util.Locale

class ProofUploadActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProofUploadBinding
    private lateinit var proofUploadViewModel: ProofUploadViewModel
    private var idOrder: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProofUploadBinding.inflate(layoutInflater)
        setContentView(binding.root)
        enableEdgeToEdge()
        supportActionBar?.hide()

        setupViewModel()
        getProofUpload()
        observeViewModel()
        setupListeners()
    }

    private fun setupViewModel() {
        val apiService = ApiConfig.getApiService()
        val repository = DataRepository.getInstance(apiService)
        val factory = ViewModelFactory(repository)
        proofUploadViewModel = ViewModelProvider(this, factory).get(ProofUploadViewModel::class.java)
    }

    private fun setupListeners() {
        binding.btnProofFake.setOnClickListener{
            fakeProof()
        }
        binding.btnProofReal.setOnClickListener{
            realProof()
        }
    }

    private fun observeViewModel() {
        proofUploadViewModel.loading.observe(this) { isLoading ->
            showLoading(isLoading)
        }

        proofUploadViewModel.data.observe(this) { results ->
            if (results != null) {
                setData(results)
            }
        }

        proofUploadViewModel.message.observe(this) { message ->
            showToast(message)
        }

        proofUploadViewModel.error.observe(this) { errorMsg ->
            Log.e("ProofUploadActivity", "Error: $errorMsg")
        }

        proofUploadViewModel.messageProofUpload.observe(this){
            showToast(it)
        }

        proofUploadViewModel.messageStatus.observe(this){
            showToast(it)
        }
    }

    private fun getProofUpload() {
        idOrder = intent.getIntExtra(EXTRAIDORDER, 0)

        val sharedPrefToken = getSharedPreferences("TokenAdminPref", Context.MODE_PRIVATE)
        val token = sharedPrefToken.getString("token", null)

        if (token != null && idOrder != 0) {
            proofUploadViewModel.getProofOfPayment("Bearer $token", idOrder!!)
        } else {
            showToast("Token atau ID pesanan tidak ditemukan")
            finish()
        }
    }

    private fun setData(data: ResultsProofOfPayment?) {
        idOrder = intent.getIntExtra(EXTRAIDORDER, 0)
        binding.ivContentBuktiIdPesanan.text = getString(R.string.id_order_default, idOrder.toString())
        binding.ivContentBuktiTanggal.text = data?.tanggal
        binding.ivContentBuktiNamaUser.text = data?.fullname

        val formattedPrice = getString(
            R.string.bukti_string_format_total_harga,
            data?.totalBayar?.let { formatRupiah(it) }
        )
        binding.ivContentBuktiTotalHarga.text = formattedPrice

        if (!data?.buktiTransfer.isNullOrEmpty()) {
            // Tampilkan gambar bukti transfer dari server
            displayUploadedImage(data?.buktiTransfer)
        } else {
            // Belum ada bukti transfer - tampilkan placeholder
            binding.ivProofOfPayment.setImageResource(R.drawable.placeholder)
            showToast("Belum ada bukti transfer yang diupload")
        }
    }

    private fun displayUploadedImage(imageUrl: String?) {
        if (imageUrl.isNullOrEmpty()) {
            showToast("URL gambar tidak ditemukan")
            binding.ivProofOfPayment.setImageResource(R.drawable.placeholder)
            return
        }

        binding.ivProofOfPayment.load(BASE_URL + "images/" + imageUrl) {
            placeholder(R.drawable.default_foto)
            error(R.drawable.error_image)
            crossfade(true)
        }

        Log.d("ProofUploadActivity", "Image URL: $imageUrl")
    }

    private fun fakeProof() {
        val sharedPrefToken = getSharedPreferences("TokenAdminPref", Context.MODE_PRIVATE)
        val token = sharedPrefToken.getString("token", null)

        if (token != null && idOrder != 0) {
            proofUploadViewModel.confirmPayment("Bearer $token", idOrder!!, "Palsu")
        } else {
            showToast("Token atau ID pesanan tidak ditemukan")
            finish()
        }

        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this@ProofUploadActivity, MainActivity::class.java)
            intent.putExtra(MainActivity.EXTRA_TARGET_FRAGMENT, MainActivity.FRAGMENT_PESANAN_MASUK)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            finish()
        }, 1500)
    }

    private fun realProof() {
        val sharedPrefToken = getSharedPreferences("TokenAdminPref", Context.MODE_PRIVATE)
        val token = sharedPrefToken.getString("token", null)

        if (token != null && idOrder != 0) {
            proofUploadViewModel.confirmPayment("Bearer $token", idOrder!!, "Valid")
        } else {
            showToast("Token atau ID pesanan tidak ditemukan")
            finish()
        }

        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this@ProofUploadActivity, MainActivity::class.java)
            intent.putExtra(MainActivity.EXTRA_TARGET_FRAGMENT, MainActivity.FRAGMENT_PESANAN_MASUK)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            finish()
        }, 1500)
    }

    private fun formatRupiah(harga: Int): String {
        val formatter = NumberFormat.getInstance(Locale("id", "ID"))
        return formatter.format(harga)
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