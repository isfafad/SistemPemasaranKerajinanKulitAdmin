package com.isfa.sistempemasarankerajinankulitadmin.ui.chat

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.isfa.sistempemasarankerajinankulitadmin.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulitadmin.data.response.MessagesItemGetChat
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiConfig
import com.isfa.sistempemasarankerajinankulitadmin.databinding.ActivityChatBinding
import com.isfa.sistempemasarankerajinankulitadmin.ui.ViewModelFactory
import com.pusher.client.Pusher
import com.pusher.client.PusherOptions

class ChatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChatBinding
    private lateinit var chatAdapter: ChatAdapter
    private lateinit var chatViewModel: ChatViewModel
    private lateinit var pusher: Pusher

    private var orderId: Int = 0
    private var currentUserId: Int = 0
    private var token: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setup toolbar
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        // Ambil token dari SharedPreferences
        val sharedPrefToken = getSharedPreferences("TokenAdminPref", Context.MODE_PRIVATE)
        token = sharedPrefToken.getString("token", null)

        // Ambil user ID dari SharedPreferences
        val sharedPrefUser = getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        currentUserId = sharedPrefUser.getInt("user_id", 0)

        // Ambil order ID dari intent
        orderId = intent.getIntExtra("ORDER_ID", 0)

        if (token == null) {
            showToast("Token tidak ditemukan")
            finish()
            return
        }

        if (orderId == 0) {
            showToast("Order ID tidak valid")
            finish()
            return
        }

        setupViewModel()
        setupRecyclerView()
        setupObservers()
        setupPusher()
        setupSendButton()

        // Load pesan awal
        chatViewModel.loadChatMessages("Bearer $token", orderId)
    }

    private fun setupViewModel() {
        val apiService = ApiConfig.getApiService()
        val repository = DataRepository.getInstance(apiService)
        val factory = ViewModelFactory(repository)
        chatViewModel = ViewModelProvider(this, factory).get(ChatViewModel::class.java)
    }

    private fun setupRecyclerView() {
        chatAdapter = ChatAdapter(currentUserId)
        binding.rvChatLog.apply {
            layoutManager = LinearLayoutManager(this@ChatActivity)
            adapter = chatAdapter
        }
    }

    private fun setupObservers() {
        chatViewModel.chatMessages.observe(this) { messages ->
            chatAdapter.setMessages(messages)

            // Scroll ke pesan terakhir
            if (!messages.isNullOrEmpty()) {
                binding.rvChatLog.scrollToPosition(messages.size - 1)
            }
        }

        chatViewModel.loading.observe(this) { isLoading ->
            binding.btnSend.isEnabled = !isLoading
        }

        chatViewModel.error.observe(this) { errorMessage ->
            errorMessage?.let {
                showToast(it)
                chatViewModel.clearError()
            }
        }

        chatViewModel.sendMessageSuccess.observe(this) { status ->
            status?.let {
                if (it == "success" || it.contains("berhasil", ignoreCase = true)) {
                    binding.etMessage.text?.clear()
                    // Pesan akan muncul otomatis dari Pusher
                } else {
                    showToast("Gagal mengirim pesan: $it")
                }
                chatViewModel.resetSendMessageSuccess()
            }
        }
    }

    private fun setupPusher() {
        val options = PusherOptions()
        options.setCluster("ap1") // Sesuaikan dengan cluster kamu

        pusher = Pusher("YOUR_PUSHER_KEY", options) // Ganti dengan Pusher Key kamu

        // Subscribe ke channel untuk order ini
        val channel = pusher.subscribe("chat-order-$orderId")

        // Listen untuk event pesan baru
        channel.bind("new-message") { event ->
            runOnUiThread {
                try {
                    val gson = Gson()
                    val message = gson.fromJson(event.data, MessagesItemGetChat::class.java)

                    // Tambahkan pesan ke ViewModel
                    chatViewModel.addNewMessage(message)

                    // Scroll ke bawah
                    binding.rvChatLog.scrollToPosition(chatAdapter.itemCount - 1)

                    Log.d(TAG, "Pesan baru dari Pusher: ${message.content}")
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing pusher message: ${e.message}")
                }
            }
        }

        // Connect tanpa parameter (lebih simple)
        pusher.connect()
    }

    private fun setupSendButton() {
        binding.btnSend.setOnClickListener {
            val message = binding.etMessage.text.toString().trim()

            if (message.isNotEmpty()) {
                if (token != null) {
                    chatViewModel.sendMessage("Bearer $token", orderId, message)
                } else {
                    showToast("Token tidak ditemukan")
                }
            } else {
                showToast("Pesan tidak boleh kosong")
            }
        }

        // Optional: Kirim pesan dengan tombol Enter
        binding.etMessage.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                binding.btnSend.performClick()
                true
            } else {
                false
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        pusher.disconnect()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    companion object {
        private const val TAG = "ChatActivity"
    }
}