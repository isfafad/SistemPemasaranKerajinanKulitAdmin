package com.isfa.sistempemasarankerajinankulitadmin.ui.proofupload

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.isfa.sistempemasarankerajinankulitadmin.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulitadmin.data.response.MetaConfirmPayment
import com.isfa.sistempemasarankerajinankulitadmin.data.response.ResultsProofOfPayment
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import org.json.JSONObject
import retrofit2.HttpException

class ProofUploadViewModel (private val repository: DataRepository) : ViewModel(){

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _data = MutableLiveData<ResultsProofOfPayment?>()
    val data: LiveData<ResultsProofOfPayment?> = _data

    private val _message = MutableLiveData<String>()
    val message: LiveData<String> = _message

    private val _messageProofUpload = MutableLiveData<String>()
    val messageProofUpload: LiveData<String> = _messageProofUpload

    private val _messageStatus = MutableLiveData<String>()
    val messageStatus : LiveData<String> = _messageStatus

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun getProofOfPayment(token: String, idOrder : Int) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val response = repository.getProofOfPayment(token, idOrder)

                _data.value = response.results
                _message.value = response.meta?.message!!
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

    fun confirmPayment(token: String, idOrder: Int, status : String) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val response = repository.confirmPayment(token, idOrder, status)

                _messageProofUpload.value = response.meta?.message!!
                _messageStatus.value = response.results?.status!!
            } catch (e: Exception) {
                _error.value = e.message.toString()

            } finally {
                _loading.value = false
            }
        }
    }

    companion object {
        private const val TAG = "ProofUploadViewModel"
    }
}