package com.isfa.sistempemasarankerajinankulitadmin.ui.receipt_shipping

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.isfa.sistempemasarankerajinankulitadmin.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulitadmin.data.response.ResultsReceiptShipping
import com.isfa.sistempemasarankerajinankulitadmin.data.response.ResultsUploadReceiptShipping
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import okhttp3.RequestBody
import org.json.JSONObject
import retrofit2.HttpException

class ReceiptShippingViewModel (private val repository: DataRepository) : ViewModel(){

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _data = MutableLiveData<ResultsReceiptShipping?>()
    val data: LiveData<ResultsReceiptShipping?> = _data

    private val _message = MutableLiveData<String>()
    val message: LiveData<String> = _message

    private val _dataReceiptShippingUpload = MutableLiveData<ResultsUploadReceiptShipping?>()
    val dataReceiptShippingUpload: LiveData<ResultsUploadReceiptShipping?> = _dataReceiptShippingUpload

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun getReceiptShipping(token: String, idOrder : Int) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val response = repository.getReceiptShipping(token, idOrder)

                _data.value = response.results
//                _message.value = response.meta?.message!!
                Log.d(TAG, "CekResponse Sukses: $response")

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

    fun uploadProofOfPayment(token: String, idOrder: Int, noResi: RequestBody, image: MultipartBody.Part) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val response = repository.uploadReceiptShipping(token, idOrder, noResi, image)

                _dataReceiptShippingUpload.value = response.results
                _message.value = response.meta?.message ?: "Upload berhasil"

                Log.d(TAG, "Upload Success: ${response.results?.fotoResi}")

            } catch (e: Exception) {
                _error.value = e.message.toString()
                _message.value = "Upload gagal: ${e.message}"
                Log.e(TAG, "Upload Error: ${e.message}")

            } finally {
                _loading.value = false
            }
        }
    }

    companion object {
        private const val TAG = "ReceiptShippingUploadViewModel"
    }
}