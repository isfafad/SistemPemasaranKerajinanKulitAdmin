package com.isfa.sistempemasarankerajinankulitadmin.ui.bottomnav.order_history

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
import com.isfa.sistempemasarankerajinankulitadmin.data.response.ResultsItemGetHistoryOrder
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiConfig
import com.isfa.sistempemasarankerajinankulitadmin.databinding.FragmentOrderHistoryBinding
import com.isfa.sistempemasarankerajinankulitadmin.ui.ViewModelFactory
import com.isfa.sistempemasarankerajinankulitadmin.ui.chat.ChatActivity
import com.isfa.sistempemasarankerajinankulitadmin.ui.receipt_order.OneReceiptOrderActivity2
import com.isfa.sistempemasarankerajinankulitadmin.ui.receipt_shipping.ReceiptShippingActivity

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
        getOrderHistory()
        observeViewModel()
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
            Toast.makeText(requireActivity(), message, Toast.LENGTH_SHORT).show()
        }

        orderHistoryViewModel.error.observe(viewLifecycleOwner) { errorMsg ->
            Log.e("OrderListFragment", "Error: $errorMsg")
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