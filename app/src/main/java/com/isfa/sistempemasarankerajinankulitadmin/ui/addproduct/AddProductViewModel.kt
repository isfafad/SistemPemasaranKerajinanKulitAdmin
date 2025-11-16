package com.isfa.sistempemasarankerajinankulitadmin.ui.addproduct

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.isfa.sistempemasarankerajinankulitadmin.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulitadmin.data.response.ResultsItemGetCategory
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import okhttp3.RequestBody

class AddProductViewModel (private val repository: DataRepository): ViewModel() {

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _dataCategory = MutableLiveData<List<ResultsItemGetCategory?>>()
    val dataCategory: LiveData<List<ResultsItemGetCategory?>> = _dataCategory

    private val _messageAddProduct = MutableLiveData<String>()
    val messageAddProduct: LiveData<String> = _messageAddProduct

    private val _message = MutableLiveData<String>()
    val message: LiveData<String> = _message

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun getCategory(token : String) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val response = repository.getCategoryProduct(token)

                _dataCategory.value = response.results?: emptyList()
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

    fun addProduct(
        token: String,
        nama: RequestBody,
        deskripsi: RequestBody,
        stok: RequestBody,
        beratGram: RequestBody,
        gambar: MultipartBody.Part,
        harga: RequestBody,
        kategoriId: RequestBody
    ){
        viewModelScope.launch {
            _loading.value = true
            try {
                val response = repository.addProduct(token, nama, deskripsi, stok, beratGram, gambar, harga, kategoriId)

                _messageAddProduct.value = response.meta?.message!!
                Log.d(TAG, "CekResponseSukses: $response")

            } catch (e: Exception) {
                _error.value = e.message.toString()
                _messageAddProduct.value = e.message.toString()
                Log.e(TAG, "CekResponseError: ${e.message.toString()}")

            } finally {
                _loading.value = false
            }
        }
    }

    companion object {
        private const val TAG = "OrderStatusViewModel"
    }
}