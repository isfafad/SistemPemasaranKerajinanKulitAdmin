package com.isfa.sistempemasarankerajinankulitadmin.ui.receipt_order

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.isfa.sistempemasarankerajinankulitadmin.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulitadmin.data.response.ItemPesananSelesaiItemOneReceiptOrder
import com.isfa.sistempemasarankerajinankulitadmin.data.response.ResultsGetOneReceiptOrder
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException

class OneReceiptOrderViewModel (private val repository: DataRepository): ViewModel() {

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _dataOneReceiptOrder = MutableLiveData<ResultsGetOneReceiptOrder?>()
    val dataOneReceiptOrder: LiveData<ResultsGetOneReceiptOrder?> = _dataOneReceiptOrder

    private val _dataItemProduk = MutableLiveData<List<ItemPesananSelesaiItemOneReceiptOrder?>>()
    val dataItemProduk: LiveData<List<ItemPesananSelesaiItemOneReceiptOrder?>> = _dataItemProduk

    private val _message = MutableLiveData<String>()
    val message: LiveData<String> = _message

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun getOneReceiptOrder(token: String, idOrder: Int) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val response = repository.getOneReceiptOrder(token, idOrder)

                _dataOneReceiptOrder.value = response.results
                _dataItemProduk.value = response.results?.itemPesananSelesai!!
//                _message.value = response.meta?.message!!
                Log.d(TAG, "CekResponseGetOneReceiptOrderSukses: $response")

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
                Log.e(TAG, "CekResponseGetOneReceiptOrderError: ${e.message.toString()}")

            } finally {
                _loading.value = false
            }
        }
    }

    companion object {
        private const val TAG = "OrderHistoryViewModel"
    }
}