package com.isfa.sistempemasarankerajinankulitadmin.ui.chat

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.isfa.sistempemasarankerajinankulitadmin.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulitadmin.data.response.MessagesItemGetChat
import kotlinx.coroutines.launch

class ChatViewModel(private val repository: DataRepository) : ViewModel() {

    private val _chatMessages = MutableLiveData<List<MessagesItemGetChat?>>()
    val chatMessages: LiveData<List<MessagesItemGetChat?>> = _chatMessages

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _sendMessageSuccess = MutableLiveData<String?>()
    val sendMessageSuccess: LiveData<String?> = _sendMessageSuccess

    fun loadChatMessages(token: String, orderId: Int) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                val response = repository.getChat(token, orderId)
                _chatMessages.value = response.messages ?: emptyList()
                Log.d(TAG, "CekResponseSukses: $response")
            } catch (e: Exception) {
                _error.value = e.message.toString()
                Log.e(TAG, "CekResponseError: ${e.message.toString()}")
            } finally {
                _loading.value = false
            }
        }
    }

    fun sendMessage(token: String, orderId: Int, message: String) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                val response = repository.sendChatMessage(token, orderId, message)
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

    fun addNewMessage(message: MessagesItemGetChat) {
        val currentMessages = _chatMessages.value?.toMutableList() ?: mutableListOf()
        currentMessages.add(message)
        _chatMessages.value = currentMessages
    }

    fun clearError() {
        _error.value = null
    }

    fun resetSendMessageSuccess() {
        _sendMessageSuccess.value = null
    }

    companion object {
        private const val TAG = "ChatViewModel"
    }
}