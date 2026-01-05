package com.isfa.sistempemasarankerajinankulitadmin.ui.livechat

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.isfa.sistempemasarankerajinankulitadmin.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulitadmin.data.response.MessagesItemLivechat
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException

class LivechatViewModel(private val repository: DataRepository) : ViewModel() {

    private val _chatMessages = MutableLiveData<List<MessagesItemLivechat?>>()
    val chatMessages: LiveData<List<MessagesItemLivechat?>> = _chatMessages

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _sendMessageSuccess = MutableLiveData<String?>()
    val sendMessageSuccess: LiveData<String?> = _sendMessageSuccess

    companion object {
        private const val TAG = "LivechatViewModel"
    }

    fun loadLivechatMessages(token: String, roomId: Int) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                val response = repository.getLivechat(token, roomId)

                Log.d(TAG, "=== Livechat Messages Response ===")
                Log.d(TAG, "Room ID: ${response.roomId}")
                response.messages?.forEach { msg ->
                    Log.d(TAG, "Message ID: ${msg?.id}")
                    Log.d(TAG, "Content: ${msg?.content}")
                    Log.d(TAG, "Sender ID: ${msg?.sender?.id}, Name: ${msg?.sender?.fullName}")
                    Log.d(TAG, "Created At: ${msg?.createdAt}")
                    Log.d(TAG, "---")
                }
                Log.d(TAG, "==============================")

                _chatMessages.value = response.messages ?: emptyList()
                Log.d(TAG, "CekResponseSukses: $response")
            } catch (e: HttpException) {
                val errorBody = e.response()?.errorBody()?.string()
                val errorMessage = try {
                    JSONObject(errorBody ?: "").getJSONObject("meta").getString("message")
                } catch (ex: Exception) {
                    "Terjadi kesalahan"
                }
                _error.value = errorMessage
                Log.e(TAG, "CekResponseError: $errorMessage")
            } catch (e: Exception) {
                _error.value = e.message.toString()
                Log.e(TAG, "CekResponseError: ${e.message.toString()}")
            } finally {
                _loading.value = false
            }
        }
    }

    fun sendMessage(token: String, roomId: Int, message: String) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                val response = repository.sendLivechatMessage(token, roomId, message)
                _sendMessageSuccess.value = response.status
                Log.d(TAG, "CekResponse Sukses: $response")
            } catch (e: Exception) {
                _error.value = e.message.toString()
                Log.e(TAG, "CekResponseError: ${e.message.toString()}")
            } finally {
                _loading.value = false
            }
        }
    }

    fun clearError() {
        _error.value = null
    }

    fun resetSendMessageSuccess() {
        _sendMessageSuccess.value = null
    }

    // Data class untuk parsing Pusher event
    data class PusherLivechatData(
        val message: String,
        val user_id: Int,
        val room_id: Int,
        val sent_at: String
    ) {
        // Properti tambahan untuk memudahkan akses (sesuai naming convention Kotlin)
        val userId: Int get() = user_id
        val roomId: Int get() = room_id
        val sentAt: String get() = sent_at
    }
}