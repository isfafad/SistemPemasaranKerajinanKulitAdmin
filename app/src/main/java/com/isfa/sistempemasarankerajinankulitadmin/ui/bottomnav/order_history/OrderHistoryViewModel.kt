package com.isfa.sistempemasarankerajinankulitadmin.ui.bottomnav.order_history

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.isfa.sistempemasarankerajinankulitadmin.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulitadmin.data.response.ResultsItemGetHistoryOrder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.ResponseBody
import org.json.JSONObject
import retrofit2.HttpException
import java.io.File
import java.io.FileOutputStream

class OrderHistoryViewModel (private val repository: DataRepository): ViewModel() {

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _data = MutableLiveData<List<ResultsItemGetHistoryOrder?>>()
    val data: LiveData<List<ResultsItemGetHistoryOrder?>> = _data

    private val _message = MutableLiveData<String>()
    val message: LiveData<String> = _message

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    // New LiveData to expose downloaded PDF bytes or saved file path
    private val _pdfBytes = MutableLiveData<ByteArray?>()
    val pdfBytes: LiveData<ByteArray?> = _pdfBytes

    private val _pdfSavedPath = MutableLiveData<String?>()
    val pdfSavedPath: LiveData<String?> = _pdfSavedPath

    fun getOrderHistory(token : String) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val response = repository.getOrderHistory(token)

                _data.value = response.results?: emptyList()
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

    fun downloadOrderHistoryPdf(token: String, saveToFile: File? = null) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val response = repository.downloadOrderHistoryPdf(token)
                if (response.isSuccessful) {
                    val body: ResponseBody? = response.body()
                    if (body != null) {
                        if (saveToFile != null) {
                            // Stream to file on IO dispatcher to avoid loading whole file into memory
                            withContext(Dispatchers.IO) {
                                body.byteStream().use { input ->
                                    FileOutputStream(saveToFile).use { output ->
                                        input.copyTo(output)
                                    }
                                }
                            }
                            _pdfSavedPath.value = saveToFile.absolutePath
                            _pdfBytes.value = null
                        } else {
                            // No file requested: read bytes into memory
                            val bytes = withContext(Dispatchers.IO) { body.bytes() }
                            _pdfBytes.value = bytes
                            _pdfSavedPath.value = null
                        }
                        _message.value = "OK"
                    } else {
                        _error.value = "Empty response body"
                        _message.value = "Empty response body"
                    }
                } else {
                    val errMsg = "Download failed: ${response.code()} ${response.message()}"
                    _error.value = errMsg
                    _message.value = errMsg
                }

            } catch (e: Exception) {
                _error.value = e.message.toString()
                _message.value = e.message.toString()
                Log.e(TAG, "DownloadError: ${e.message}")
            } finally {
                _loading.value = false
            }
        }
    }

    companion object {
        private const val TAG = "OrderHistoryViewModel"
    }
}