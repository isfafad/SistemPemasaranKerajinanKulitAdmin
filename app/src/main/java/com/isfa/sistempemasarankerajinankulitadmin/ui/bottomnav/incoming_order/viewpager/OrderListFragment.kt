package com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.orderstatus.viewpager

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.isfa.sistempemasarankerajinankulitadmin.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulitadmin.data.response.ResultsItemIncomingAllOrder
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiConfig
import com.isfa.sistempemasarankerajinankulitadmin.databinding.FragmentOrderListBinding
import com.isfa.sistempemasarankerajinankulitadmin.ui.ViewModelFactory
import com.isfa.sistempemasarankerajinankulitadmin.ui.bottomnav.incoming_order.IncomingOrderViewModel
import com.isfa.sistempemasarankerajinankulitadmin.ui.chat.ChatActivity
import com.isfa.sistempemasarankerajinankulitadmin.ui.givestatus.GiveStatusActivity
import com.isfa.sistempemasarankerajinankulitadmin.ui.proofupload.ProofUploadActivity
import com.isfa.sistempemasarankerajinankulitadmin.ui.receipt_shipping.ReceiptShippingActivity
import com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.orderstatus.ListIncomingOrderAdapter


class OrderListFragment : Fragment() {

    private var _binding: FragmentOrderListBinding? = null
    private val binding get() = _binding!!
    private lateinit var incomingOrderViewModel: IncomingOrderViewModel
    private lateinit var statusCategory: String // "menunggu_pembayaran", "pengemasan", "pengiriman", "selesai"

    companion object {
        private const val ARG_STATUS_CATEGORY = "status_category"

        fun newInstance(statusCategory: String) = OrderListFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_STATUS_CATEGORY, statusCategory)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        statusCategory = arguments?.getString(ARG_STATUS_CATEGORY) ?: ""
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOrderListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val apiService = ApiConfig.getApiService()
        val repository = DataRepository.getInstance(apiService)
        val factory = ViewModelFactory(repository)
        incomingOrderViewModel = ViewModelProvider(this, factory).get(IncomingOrderViewModel::class.java)

        setupRecyclerView()
        getAllOrderStatus()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        val layoutManager = LinearLayoutManager(requireContext())
        binding.rvOrderList.layoutManager = layoutManager
        binding.rvOrderList.adapter = ListIncomingOrderAdapter(
            onResiClick = { item ->
                navigateToResi(item)
            },
            onChatClick = { item ->
                navigateToChat(item)
            },
            onBuktiTransferClick = { item ->
                navigateToBuktiTransfer(item)
            },
            onBeriStatusClick = { item ->
                navigateToBeriStatus(item)
            }
        )
    }

    private fun navigateToResi(item: ResultsItemIncomingAllOrder) {
        val intent = Intent(requireActivity(), ReceiptShippingActivity::class.java)
        intent.putExtra(ReceiptShippingActivity.EXTRAIDORDER, item.id)
        startActivity(intent)
    }

    private fun navigateToChat(item: ResultsItemIncomingAllOrder) {
        val intent = Intent(requireActivity(), ChatActivity::class.java)
        intent.putExtra(ChatActivity.EXTRAIDORDER, item.id)
        startActivity(intent)
    }

    private fun navigateToBuktiTransfer(item: ResultsItemIncomingAllOrder) {
        val intent = Intent(requireActivity(), ProofUploadActivity::class.java)
        intent.putExtra(ProofUploadActivity.EXTRAIDORDER, item.id)
        startActivity(intent)
    }

    private fun navigateToBeriStatus(item: ResultsItemIncomingAllOrder) {
        val intent = Intent(requireActivity(), GiveStatusActivity::class.java)
        intent.putExtra(GiveStatusActivity.EXTRAIDORDER, item.id)
        startActivity(intent)
    }

    private fun getAllOrderStatus() {
        val sharedPrefToken = requireActivity().getSharedPreferences("TokenAdminPref", Context.MODE_PRIVATE)
        val token = sharedPrefToken.getString("token", null)
        if (token != null) {
            incomingOrderViewModel.getAllOrder("Bearer $token")
        } else {
            Toast.makeText(requireActivity(), "Token tidak ditemukan", Toast.LENGTH_SHORT).show()
        }
    }

    private fun observeViewModel() {
        incomingOrderViewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            showLoading(isLoading)
        }

        incomingOrderViewModel.data.observe(viewLifecycleOwner) { resultsItem ->
            if (resultsItem != null) {
                // Filter berdasarkan kategori status
                val filteredList = filterByStatusCategory(resultsItem)
                showRecyclerList(filteredList)
            } else {
                showRecyclerList(emptyList())
            }
        }

        incomingOrderViewModel.message.observe(viewLifecycleOwner) { message ->
            Toast.makeText(requireActivity(), message, Toast.LENGTH_SHORT).show()
        }

        incomingOrderViewModel.error.observe(viewLifecycleOwner) { errorMsg ->
            Log.e("OrderListFragment", "Error: $errorMsg")
        }
    }

    private fun filterByStatusCategory(allOrders: List<ResultsItemIncomingAllOrder?>): List<ResultsItemIncomingAllOrder?> {
        return when (statusCategory) {
            "menunggu_pembayaran" -> {
                allOrders.filter { order ->
                    val status = order?.status?.lowercase() ?: ""
                    val metodePembayaran = order?.metodePembayaran?.lowercase() ?: ""

                    when (metodePembayaran) {
                        "cod" -> status.contains("menunggu pertemuan janji") ||
                                status.contains("menunggu") && !status.contains("pembayaran")
                        "kirim paket"-> status.contains("menunggu pembayaran") ||
                                status == "menunggu pembayaran"
                        else -> false
                    }
                }
            }

            "verifikasi" -> {
                // Tab 2: Verifikasi
                // Untuk Paket: Menunggu Verifikasi Admin
                allOrders.filter { order ->
                    val status = order?.status?.lowercase() ?: ""
                    val metodePembayaran = order?.metodePembayaran?.lowercase() ?: ""

                    if (metodePembayaran == "kirim paket") {
                        status.contains("menunggu verifikasi")
                    } else {
                        false
                    }
                }
            }

            "pengemasan" -> {
                // Tab 3: Pengemasan
                // Untuk Paket: Sedang Dikemas, Pembayaran Gagal
                allOrders.filter { order ->
                    val status = order?.status?.lowercase() ?: ""
                    val metodePembayaran = order?.metodePembayaran?.lowercase() ?: ""

                    if (metodePembayaran == "kirim paket") {
                        status.contains("menunggu verifikasi") ||
                                status.contains("sedang dikemas") ||
                                status.contains("pengemasan") ||
                                status.contains("pembayaran gagal")
                    } else {
                        false
                    }
                }
            }

            "pengiriman" -> {
                // Tab 4: Pengiriman
                // Hanya untuk Paket
                allOrders.filter { order ->
                    val status = order?.status?.lowercase() ?: ""
                    val metodePembayaran = order?.metodePembayaran?.lowercase() ?: ""

                    if (metodePembayaran == "kirim paket") {
                        status.contains("pengiriman") ||
                                status.contains("dikirim")
                    } else {
                        false
                    }
                }
            }

            "selesai" -> {
                // Tab 5: Selesai
                // Untuk COD & Paket: Gagal Dan Diterima
                allOrders.filter { order ->
                    val status = order?.status?.lowercase() ?: ""
                    status.contains("selesai") ||
                            status.contains("diterima") ||
                            status.contains("gagal") && !status.contains("pembayaran")
                }
            }

            else -> allOrders
        }
    }

    private fun showRecyclerList(results: List<ResultsItemIncomingAllOrder?>) {
        (binding.rvOrderList.adapter as? ListIncomingOrderAdapter)?.submitList(results)

        if (results.isEmpty()) {
            binding.emptyStateLayout.visibility = View.VISIBLE
            binding.rvOrderList.visibility = View.GONE
        } else {
            binding.emptyStateLayout.visibility = View.GONE
            binding.rvOrderList.visibility = View.VISIBLE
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