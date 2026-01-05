package com.isfa.sistempemasarankerajinankulitadmin.ui.bottomnav.manage_product

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.isfa.sistempemasarankerajinankulitadmin.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulitadmin.data.response.ResultsItemGetAllProduct
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException

class ManageProductViewModel (private val repository: DataRepository): ViewModel() {

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _data = MutableLiveData<List<ResultsItemGetAllProduct?>>()
    val data: LiveData<List<ResultsItemGetAllProduct?>> = _data

    private val _message = MutableLiveData<String>()
    val message: LiveData<String> = _message

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun getAllProduct(token : String) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val response = repository.getAllProduct(token)

                _data.value = response.results?: emptyList()
                _message.value = response.meta?.message!!
                Log.d(TAG, "CekResponseSukses: $response")

            } catch (e: Exception) {
                _error.value = e.message.toString()
                _message.value = e.message.toString()
                Log.e(TAG, "CekResponseError: ${e.message.toString()}")

            } finally {
                _loading.value = false
            }
        }
    }

    fun loadProducts(token: String, categoryId: Int? = null) {
        viewModelScope.launch {
            _loading.value = true
            try {
                if (categoryId != null && categoryId > 0) {
                    // Load dengan filter category
                    val response = repository.getCategoryFilterProduct(token, categoryId)
                    _data.value = response.results ?: emptyList()
//                    _message.value = response.meta?.message ?: "Data berhasil dimuat"
                    Log.d(TAG, "Load Category Filter Success: ${response.results?.size} items")

                } else {
                    // Load semua produk
                    val response = repository.getAllProduct(token)
                    _data.value = response.results ?: emptyList()
//                    _message.value = response.meta?.message ?: "Data berhasil dimuat"
                    Log.d(TAG, "Load All Products Success: ${response.results?.size} items")
                }

            } catch (e: HttpException) {
                val errorBody = e.response()?.errorBody()?.string()
                val errorMessage = try {
                    JSONObject(errorBody ?: "").getJSONObject("meta").getString("message")
                } catch (ex: Exception) {
                    "Terjadi kesalahan"
                }
                _error.value = errorMessage
                _message.value = errorMessage
                Log.e(TAG, "CekResponseError: $errorMessage")
            } catch (e: Exception) {
                _error.value = e.message.toString()
                _message.value = "Gagal memuat produk: ${e.message}"
                Log.e(TAG, "Load Products Error: ${e.message}")
            } finally {
                _loading.value = false
            }
        }
    }
    companion object {
        private const val TAG = "ManageProductViewModel"
    }
}