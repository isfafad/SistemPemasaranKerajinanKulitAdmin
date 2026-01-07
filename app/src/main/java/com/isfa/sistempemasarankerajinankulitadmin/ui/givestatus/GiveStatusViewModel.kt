package com.isfa.sistempemasarankerajinankulitadmin.ui.givestatus

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.isfa.sistempemasarankerajinankulitadmin.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulitadmin.data.response.ResultsGetOrderStatus
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException

class GiveStatusViewModel (private val repository: DataRepository) : ViewModel(){

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _data = MutableLiveData<ResultsGetOrderStatus?>()
    val data: LiveData<ResultsGetOrderStatus?> = _data

    private val _message = MutableLiveData<String>()
    val message: LiveData<String> = _message

    private val _messageStatus = MutableLiveData<String>()
    val messageStatus : LiveData<String> = _messageStatus

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun getOrderStatus(token: String, idOrder : Int) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val response = repository.getOrderStatus(token, idOrder)

                _data.value = response.results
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

    fun createOrderStatus(token: String, idOrder: Int, status : String) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val response = repository.createOrderStatus(token, idOrder, status)

                _messageStatus.value = response.meta?.message!! + " : " + response.results?.status!!
            } catch (e: Exception) {
                _error.value = e.message.toString()

            } finally {
                _loading.value = false
            }
        }
    }

    companion object {
        private const val TAG = "GiveStatusViewModel"
    }
}