package com.isfa.sistempemasarankerajinankulitadmin.ui.bottomnav.order_history

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.isfa.sistempemasarankerajinankulitadmin.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulitadmin.data.response.ResultsItemGetHistoryOrder
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiConfig
import com.isfa.sistempemasarankerajinankulitadmin.databinding.FragmentOrderHistoryBinding
import com.isfa.sistempemasarankerajinankulitadmin.ui.ViewModelFactory
import com.isfa.sistempemasarankerajinankulitadmin.ui.chat.ChatActivity
import com.isfa.sistempemasarankerajinankulitadmin.ui.receipt_order.OneReceiptOrderActivity2
import java.io.File

class OrderHistoryFragment : Fragment() {

    private var _binding: FragmentOrderHistoryBinding? = null
    private val binding get() = _binding!!
    private lateinit var orderHistoryViewModel: OrderHistoryViewModel
    private lateinit var statusCategory: String // "menunggu_pembayaran", "pengemasan", "pengiriman", "selesai"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOrderHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val apiService = ApiConfig.getApiService()
        val repository = DataRepository.getInstance(apiService)
        val factory = ViewModelFactory(repository)
        orderHistoryViewModel = ViewModelProvider(this, factory).get(OrderHistoryViewModel::class.java)

        setupRecyclerView()
        observeViewModel()
        getOrderHistory()

        binding.btnHistoryCetakLaporan.setOnClickListener{
            val sharedPrefToken = requireActivity().getSharedPreferences("TokenAdminPref", Context.MODE_PRIVATE)
            val token = sharedPrefToken.getString("token", null)
            if (token == null) {
                Toast.makeText(requireContext(), "Token tidak ditemukan", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val outFile = File(requireContext().cacheDir, "order_history.pdf")

            Toast.makeText(requireContext(), "Mengunduh laporan...", Toast.LENGTH_SHORT).show()
            binding.btnHistoryCetakLaporan.isEnabled = false
            orderHistoryViewModel.downloadOrderHistoryPdf("Bearer $token", outFile)
        }
    }

    private fun setupRecyclerView() {
        val layoutManager = LinearLayoutManager(requireContext())
        binding.rvKelolaProduk.layoutManager = layoutManager
        binding.rvKelolaProduk.adapter = ListOrderHistoryAdapter(
            onCetakStrukClick = { item ->
                navigateToCetakStruk(item)
            },
            onChatClick = { item ->
                navigateToChat(item)
            },
        )
    }

    private fun navigateToCetakStruk(item: ResultsItemGetHistoryOrder) {
        val intent = Intent(requireActivity(), OneReceiptOrderActivity2::class.java)
        intent.putExtra(OneReceiptOrderActivity2.EXTRAIDHISTORY, item.id)
        startActivity(intent)
    }

    private fun navigateToChat(item: ResultsItemGetHistoryOrder) {
        val intent = Intent(requireActivity(), ChatActivity::class.java)
        intent.putExtra(ChatActivity.EXTRAIDORDER, item.idPesanan)
        startActivity(intent)
    }

    private fun getOrderHistory() {
        val sharedPrefToken = requireActivity().getSharedPreferences("TokenAdminPref", Context.MODE_PRIVATE)
        val token = sharedPrefToken.getString("token", null)
        if (token != null) {
            orderHistoryViewModel.getOrderHistory("Bearer $token")
        } else {
            Toast.makeText(requireActivity(), "Token tidak ditemukan", Toast.LENGTH_SHORT).show()
        }
    }

    private fun observeViewModel() {
        orderHistoryViewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            showLoading(isLoading)
        }

        orderHistoryViewModel.data.observe(viewLifecycleOwner) { resultsItem ->
            if (resultsItem != null) {
                showRecyclerList(resultsItem)
            } else {
                showRecyclerList(emptyList())
            }
        }

        orderHistoryViewModel.message.observe(viewLifecycleOwner) { message ->
            // Only show message if it's NOT from PDF download success
            if (message != null && message != "OK" && !message.contains("Download failed")) {
                Toast.makeText(requireActivity(), message, Toast.LENGTH_SHORT).show()
            }
        }

        orderHistoryViewModel.error.observe(viewLifecycleOwner) { errorMsg ->
            if (errorMsg != null && errorMsg.isNotEmpty()) {
                Log.e("OrderHistoryFragment", "Error: $errorMsg")
                // Show error toast for download failures
                if (errorMsg.contains("Download failed")) {
                    Toast.makeText(requireContext(), "Gagal mengunduh: $errorMsg", Toast.LENGTH_LONG).show()
                }
                binding.btnHistoryCetakLaporan.isEnabled = true
            }
        }

        // observe PDF saved path and directly open share intent
        orderHistoryViewModel.pdfSavedPath.observe(viewLifecycleOwner) { path ->
            binding.btnHistoryCetakLaporan.isEnabled = true
            if (!path.isNullOrEmpty()) {
                val file = File(path)
                if (file.exists()) {
                    // Directly share without any dialog or notification
                    sharePdfFile(file)
                }
            }
        }
    }

    private fun sharePdfFile(file: File) {
        try {
            val uri: Uri = FileProvider.getUriForFile(requireContext(), "${requireContext().packageName}.provider", file)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Laporan Penjualan Prima Semesta Alam")
                putExtra(Intent.EXTRA_TEXT, "Berikut adalah laporan penjualan Prima Semesta Alam")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(shareIntent, "Bagikan Laporan via"))
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Gagal membagikan file: ${e.message}", Toast.LENGTH_SHORT).show()
            Log.e("OrderHistoryFragment", "sharePdfFile error", e)
        }
    }

    private fun openPdfFile(file: File) {
        try {
            val uri: Uri = FileProvider.getUriForFile(requireContext(), "${requireContext().packageName}.provider", file)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(requireContext(), "Tidak ada aplikasi untuk membuka PDF", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Gagal membuka PDF: ${e.message}", Toast.LENGTH_SHORT).show()
            Log.e("OrderHistoryFragment", "openPdfFile error", e)
        }
    }

    private fun showRecyclerList(results: List<ResultsItemGetHistoryOrder?>) {
        (binding.rvKelolaProduk.adapter as? ListOrderHistoryAdapter)?.submitList(results)

        if (results.isEmpty()) {
            binding.emptyStateLayout.visibility = View.VISIBLE
            binding.rvKelolaProduk.visibility = View.GONE
        } else {
            binding.emptyStateLayout.visibility = View.GONE
            binding.rvKelolaProduk.visibility = View.VISIBLE
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}