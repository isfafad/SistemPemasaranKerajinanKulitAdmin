package com.isfa.sistempemasarankerajinankulitadmin.ui.editproduct

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.isfa.sistempemasarankerajinankulitadmin.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulitadmin.data.response.ResultsGetUpdateProduct
import com.isfa.sistempemasarankerajinankulitadmin.data.response.ResultsItemGetCategory
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import okhttp3.RequestBody
import org.json.JSONObject
import retrofit2.HttpException

class EditProductViewModel (private val repository: DataRepository): ViewModel() {

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _dataGetUpdate = MutableLiveData<ResultsGetUpdateProduct?>()
    val dataGetUpdate: LiveData<ResultsGetUpdateProduct?> = _dataGetUpdate

    private val _dataCategory = MutableLiveData<List<ResultsItemGetCategory?>>()
    val dataCategory: LiveData<List<ResultsItemGetCategory?>> = _dataCategory

    private val _messageUpdateProduct = MutableLiveData<String>()
    val messageUpdateProduct: LiveData<String> = _messageUpdateProduct

    private val _messageDeleteProduct = MutableLiveData<String>()
    val messageDeleteProduct: LiveData<String> = _messageDeleteProduct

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
//                _message.value = response.meta?.message!!
                Log.d(TAG, "CekResponseSukses: $response")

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
                _message.value = e.message.toString()
                Log.e(TAG, "CekResponseError: ${e.message.toString()}")

            } finally {
                _loading.value = false
            }
        }
    }

    fun getUpdateProduct(token : String, idProduct : Int) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val response = repository.getUpdateProduct(token, idProduct)

                _dataGetUpdate.value = response.results
//                _message.value = response.meta?.message!!
                Log.d(TAG, "CekResponseSukses: $response")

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
                _message.value = e.message.toString()
                Log.e(TAG, "CekResponseError: ${e.message.toString()}")

            } finally {
                _loading.value = false
            }
        }
    }

    fun updateProduct(
        token: String,
        idProduct: Int,
        nama: RequestBody,
        deskripsi: RequestBody,
        stok: RequestBody,
        beratGram: RequestBody,
        gambar: MultipartBody.Part?,
        harga: RequestBody,
        kategoriId: RequestBody
    ){
        viewModelScope.launch {
            _loading.value = true
            try {
                val response = repository.updateProduct(token, idProduct, nama, deskripsi, stok, beratGram, gambar, harga, kategoriId)

                _messageUpdateProduct.value = response.meta?.message!!
                Log.d(TAG, "CekResponseSukses: $response")

            } catch (e: Exception) {
                _error.value = e.message.toString()
                _messageUpdateProduct.value = e.message.toString()
                Log.e(TAG, "CekResponseError: ${e.message.toString()}")

            } finally {
                _loading.value = false
            }
        }
    }

    fun deleteProduct(token : String, idProduct : Int) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val response = repository.deleteProduct(token, idProduct)

                _messageDeleteProduct.value = response.meta?.message!!
                Log.d(TAG, "CekResponseSukses: $response")

            } catch (e: Exception) {
                _error.value = e.message.toString()
                _messageDeleteProduct.value = e.message.toString()
                Log.e(TAG, "CekResponseError: ${e.message.toString()}")

            } finally {
                _loading.value = false
            }
        }
    }

    companion object {
        private const val TAG = "EditProductViewModel"
    }
}