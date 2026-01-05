package com.isfa.sistempemasarankerajinankulitadmin.ui.bottomnav.manage_product

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.isfa.sistempemasarankerajinankulitadmin.R
import com.isfa.sistempemasarankerajinankulitadmin.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulitadmin.data.response.ResultsItemGetAllProduct
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiConfig
import com.isfa.sistempemasarankerajinankulitadmin.databinding.FragmentManageProductBinding
import com.isfa.sistempemasarankerajinankulitadmin.ui.ViewModelFactory
import com.isfa.sistempemasarankerajinankulitadmin.ui.addproduct.AddProductActivity

class ManageProductFragment : Fragment() {

    private var _binding: FragmentManageProductBinding? = null
    private val binding get() = _binding!!
    private lateinit var manageProductViewModel: ManageProductViewModel
    private val sharedViewModel: SharedProductViewModel by activityViewModels()
    private lateinit var recyclerView: RecyclerView
    private var categoryId: Int? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentManageProductBinding.inflate(inflater, container, false)
        val root: View = binding.root

        return root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val apiService = ApiConfig.getApiService()
        val repository = DataRepository.getInstance(apiService)
        val factory = ViewModelFactory(repository)
        manageProductViewModel = ViewModelProvider(this, factory).get(ManageProductViewModel::class.java)

        recyclerView = binding.rvKelolaProduk
        recyclerView.layoutManager = LinearLayoutManager(requireActivity())

        getAllProduct()
        observeViewModel()
        setupToolbarMenu()

        binding.btnKelolaProdukTambah.setOnClickListener{
            val intent = Intent(requireActivity(), AddProductActivity::class.java)
            startActivity(intent)
        }
    }


    private fun getAllProduct(){
        val sharedPrefToken = requireActivity().getSharedPreferences("TokenAdminPref", Context.MODE_PRIVATE)
        val token = sharedPrefToken.getString("token", null)
        if (token != null){
            manageProductViewModel.getAllProduct("Bearer $token")
        } else {
            Toast.makeText(requireActivity(), "Token tidak ditemukan", Toast.LENGTH_SHORT).show()
        }
    }

    private fun observeViewModel() {
        // Get Cart
        manageProductViewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            showLoading(isLoading)
        }

        manageProductViewModel.data.observe(viewLifecycleOwner) { resultsItem ->
            if (resultsItem != null) {
                showRecyclerList(resultsItem)
            }
        }

        manageProductViewModel.message.observe(viewLifecycleOwner) { message ->
            Toast.makeText(requireActivity(), message, Toast.LENGTH_SHORT).show()
        }

        manageProductViewModel.error.observe(viewLifecycleOwner) { errorMsg ->
            Log.e("ManageProdutFragment", "Error: $errorMsg")
        }

    }

    private fun observeSharedViewModel() {
        sharedViewModel.selectedCategoryId.observe(viewLifecycleOwner) { categoryId ->
            this.categoryId = categoryId
            Log.d("ManageProductFragment", "Category ID dari SharedViewModel: $categoryId")

            // Load products setiap kali category ID berubah
            loadProducts()
        }
    }

    private fun setupToolbarMenu() {
        // Mengakses toolbar dari binding
        binding.toolbarCart.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.filter_bahan -> {
                    categoryId = 1
                    loadProducts()
                    true
                }
                R.id.filter_case -> {
                    categoryId = 2
                    loadProducts()
                    true
                }
                R.id.filter_dompet -> {
                    categoryId = 3
                    loadProducts()
                    true
                }
                R.id.filter_sabuk -> {
                    categoryId = 5
                    loadProducts()
                    true
                }
                R.id.filter_sandal -> {
                    categoryId = 6
                    loadProducts()
                    true
                }
                R.id.filter_sepatu -> {
                    categoryId = 7
                    loadProducts()
                    true
                }
                R.id.filter_strap_jam_tangan -> {
                    categoryId = 8
                    loadProducts()
                    true
                }
                R.id.filter_tas -> {
                    categoryId = 9
                    loadProducts()
                    true
                }
                R.id.filter_topi_kulit -> {
                    categoryId = 10
                    loadProducts()
                    true
                }

                R.id.filter_all -> {
                    categoryId = null
                    loadProducts()
                    true
                }
                else -> false
            }
        }
    }

    private fun loadProducts() {
        val sharedPrefToken = requireActivity()
            .getSharedPreferences("TokenAdminPref", Context.MODE_PRIVATE)
        val token = sharedPrefToken.getString("token", null)

        if (token != null) {
            manageProductViewModel.loadProducts("Bearer $token", categoryId)
        } else {
            Toast.makeText(requireActivity(), "Token tidak ditemukan", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showRecyclerList(results: List<ResultsItemGetAllProduct?>) {
        val adapter = ListProductAdapter()
        adapter.submitList(results)
        binding.rvKelolaProduk.adapter = adapter
    }

    private fun showLoading(isLoading: Boolean) {
        if (isLoading) {
            binding.progressBar.visibility = View.VISIBLE
        } else {
            binding.progressBar.visibility = View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}