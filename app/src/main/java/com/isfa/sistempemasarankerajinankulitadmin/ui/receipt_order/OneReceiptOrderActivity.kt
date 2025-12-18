package com.isfa.sistempemasarankerajinankulitadmin.ui.receipt_order

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.isfa.sistempemasarankerajinankulitadmin.R
import com.isfa.sistempemasarankerajinankulitadmin.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulitadmin.data.response.ItemPesananSelesaiItemOneReceiptOrder
import com.isfa.sistempemasarankerajinankulitadmin.data.response.ResultsGetOneReceiptOrder
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiConfig
import com.isfa.sistempemasarankerajinankulitadmin.databinding.ActivityOneReceiptOrderBinding
import com.isfa.sistempemasarankerajinankulitadmin.ui.ViewModelFactory
import java.text.NumberFormat
import java.util.Locale

class OneReceiptOrderActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOneReceiptOrderBinding
    private lateinit var oneReceiptOrderViewModel: OneReceiptOrderViewModel
    private var idHistory: Int? = null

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

    private fun showRecyclerList(results: List<ItemPesananSelesaiItemOneReceiptOrder?>) {
        binding.rvStruk.layoutManager = LinearLayoutManager(binding.root.context)

        val adapter = ListDetailReceiptProduct()
        adapter.submitList(results)
        binding.rvStruk.adapter = adapter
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
    }
}