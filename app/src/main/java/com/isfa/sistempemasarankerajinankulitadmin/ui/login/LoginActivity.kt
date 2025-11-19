package com.isfa.sistempemasarankerajinankulitadmin.ui.login

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.isfa.sistempemasarankerajinankulitadmin.MainActivity
import com.isfa.sistempemasarankerajinankulitadmin.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulitadmin.data.response.ResultsLogin
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiConfig
import com.isfa.sistempemasarankerajinankulitadmin.databinding.ActivityLoginBinding
import com.isfa.sistempemasarankerajinankulitadmin.ui.ViewModelFactory

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private lateinit var loginViewModel: LoginViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        enableEdgeToEdge()
        supportActionBar?.hide()
        val apiService = ApiConfig.getApiService()
        val repository = DataRepository.getInstance(apiService)
        val factory = ViewModelFactory(repository)
        loginViewModel = ViewModelProvider(this, factory).get(LoginViewModel::class.java)

        binding.btnLogin.setOnClickListener {
            val email = binding.etUsername.text.toString()
            val password = binding.etPassword.text.toString()
            loginViewModel.userLogin(email, password)
        }

        observeViewModel()
    }

    private fun observeViewModel() {
        loginViewModel.loading.observe(this) { isLoading ->
            showLoading(isLoading)
        }

        loginViewModel.data.observe(this) { results ->
            if (results != null) {
                sharedPrefToken(results)
                val intent = Intent(this@LoginActivity, MainActivity::class.java)
                startActivity(intent)
                finish()
            }
        }

        loginViewModel.message.observe(this) { message ->
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        }

        loginViewModel.error.observe(this) { errorMsg ->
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

    private fun sharedPrefToken(response: ResultsLogin?){

        val sharedPreferences = getSharedPreferences("TokenAdminPref", Context.MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        editor.putString("token", response?.token)
        editor.apply()

        val sharedPrefUser = getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        sharedPrefUser.edit().putInt("user_id", response?.id ?: 0).apply()
        editor.apply()

        val isTokenSaved = sharedPreferences.contains("token")

        if (isTokenSaved) {
            Log.d("SharedPreferences", "Token sudah tersimpan.")
            Log.d("SharedPreferences", "Token: ${sharedPreferences.getString("token", "No Token")}")
        } else {
            Log.d("SharedPreferences", "Token belum tersimpan.")
        }
    }
}