package com.isfa.sistempemasarankerajinankulitadmin.ui.bottomnav.profile

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.isfa.sistempemasarankerajinankulitadmin.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiConfig
import com.isfa.sistempemasarankerajinankulitadmin.databinding.FragmentChangePasswordBinding
import com.isfa.sistempemasarankerajinankulitadmin.ui.ViewModelFactory
import com.isfa.sistempemasarankerajinankulitadmin.ui.login.LoginActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


class ChangePasswordFragment : DialogFragment() {
    private var _binding: FragmentChangePasswordBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: ProfileViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentChangePasswordBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onStart() {
        super.onStart()

        dialog?.window?.let {
            val width = (resources.displayMetrics.widthPixels * 0.90).toInt()
            val height = WindowManager.LayoutParams.WRAP_CONTENT
            it.setLayout(width, height)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val apiService = ApiConfig.getApiService()
        val repository = DataRepository.getInstance(apiService)
        val factory = ViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory).get(ProfileViewModel::class.java)

        binding.btnChangePass.setOnClickListener {
            changePassword()
            lifecycleScope.launch {
                delay(1500)
                val sharedPrefToken = requireActivity().getSharedPreferences("TokenUserPref", Context.MODE_PRIVATE)
                with(sharedPrefToken.edit()) {
                    remove("token")
                    apply()
                }
                Toast.makeText(requireActivity(), "Silakan Login Ulang", Toast.LENGTH_SHORT).show()
                val intent = Intent(requireActivity(), LoginActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
            }
        }

        observeViewModel()
    }

    private fun changePassword(){
        val sharedPrefToken = requireActivity().getSharedPreferences("TokenUserPref", Context.MODE_PRIVATE)
        val token = sharedPrefToken.getString("token", null)
        if (token != null){
            val oldPassword = binding.etOldPass.text.toString()
            val newPassword = binding.etNewPass.text.toString()
            val confirmPassword = binding.etConfirmPass.text.toString()
            viewModel.changePassword(token, oldPassword, newPassword, confirmPassword)
        } else {
            Toast.makeText(requireActivity(), "Token tidak ditemukan", Toast.LENGTH_SHORT).show()
        }
    }

    private fun observeViewModel() {
        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            showLoading(isLoading)
        }

        viewModel.message.observe(viewLifecycleOwner) { message ->
            Toast.makeText(requireActivity(), message, Toast.LENGTH_SHORT).show()
        }

        viewModel.error.observe(viewLifecycleOwner) { errorMsg ->
            Log.e("LoginFragment", "Error: $errorMsg")
        }
    }

    private fun showLoading(isLoading: Boolean) {
        if (isLoading) {
            binding.progressBar.visibility = View.VISIBLE
        } else {
            binding.progressBar.visibility = View.GONE
        }
    }

}

