package com.isfa.sistempemasarankerajinankulitadmin.ui.livechat

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiConfig
import com.isfa.sistempemasarankerajinankulitadmin.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulitadmin.databinding.ActivityLivechatBinding
import com.isfa.sistempemasarankerajinankulitadmin.ui.ViewModelFactory
import com.pusher.client.Pusher
import com.pusher.client.PusherOptions

class LivechatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLivechatBinding
    private lateinit var livechatAdapter: LivechatAdapter
    private lateinit var livechatViewModel: LivechatViewModel
    private lateinit var pusher: Pusher

    private var roomId: Int = 0
    private var currentUserId: Int = 0
    private var token: String? = null

    companion object {
        private const val TAG = "LivechatActivity"
        const val EXTRA_ROOM_ID = "extra_room_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLivechatBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.hide()

        // Setup back button
        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        // Ambil token dari SharedPreferences
        val sharedPrefToken = getSharedPreferences("TokenAdminPref", Context.MODE_PRIVATE)
        token = sharedPrefToken.getString("token", null)

        // Ambil user ID dari SharedPreferences
        val sharedPrefUser = getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        currentUserId = sharedPrefUser.getInt("user_id", 0)

        // Ambil room ID dan nama dari intent
        roomId = intent.getIntExtra(EXTRA_ROOM_ID, 0)

        Log.d(TAG, "======================")
        Log.d(TAG, "Current User ID: $currentUserId")
        Log.d(TAG, "Room ID: $roomId")
        Log.d(TAG, "======================")

        if (token == null) {
            showToast("Token tidak ditemukan")
            finish()
            return
        }

        if (roomId == 0) {
            showToast("Room ID tidak valid")
            finish()
            return
        }

        setupViewModel()
        setupRecyclerView()
        setupObservers()
        setupPusher()
        setupSendButton()

        // Load pesan awal
        livechatViewModel.loadLivechatMessages("Bearer $token", roomId)
    }

    private fun setupViewModel() {
        val apiService = ApiConfig.getApiService()
        val repository = DataRepository.getInstance(apiService)
        val factory = ViewModelFactory(repository)
        livechatViewModel = ViewModelProvider(this, factory)[LivechatViewModel::class.java]
    }

    private fun setupRecyclerView() {
        livechatAdapter = LivechatAdapter(currentUserId)
        binding.rvChat.apply {
            layoutManager = LinearLayoutManager(this@LivechatActivity)
            adapter = livechatAdapter
        }
    }

    private fun setupObservers() {
        // Observe chat messages
        livechatViewModel.chatMessages.observe(this) { messages ->
            // Filter out null items
            val validMessages = messages.filterNotNull()
            livechatAdapter.setMessages(validMessages)

            // Scroll ke pesan terakhir
            if (validMessages.isNotEmpty()) {
                binding.rvChat.scrollToPosition(validMessages.size - 1)
            }
        }

        // Observe loading state
        livechatViewModel.loading.observe(this) { isLoading ->
            binding.btnSendMessage.isEnabled = !isLoading
        }

        // Observe error
        livechatViewModel.error.observe(this) { errorMessage ->
            errorMessage?.let {
                showToast(it)
                livechatViewModel.clearError()
            }
        }

        // Observe send message success
        livechatViewModel.sendMessageSuccess.observe(this) { status ->
            status?.let {
                if (it == "message sent to room" || it.contains("success", ignoreCase = true)) {
                    binding.etMessageLivechat.text?.clear()
                    hideKeyboard()

                    // Reload livechat messages setelah berhasil kirim
                    if (token != null) {
                        livechatViewModel.loadLivechatMessages("Bearer $token", roomId)
                    }

                    Log.d(TAG, "Message sent successfully, reloading livechat...")
                } else {
                    showToast("Gagal mengirim pesan: $it")
                }
                livechatViewModel.resetSendMessageSuccess()
            }
        }
    }

    private fun setupPusher() {
        val options = PusherOptions()
        options.setCluster("ap1")

        pusher = Pusher("5c6634e7321440ff7208", options)

        // Subscribe ke channel room chat
        val channelName = "chat-room-$roomId"
        val channel = pusher.subscribe(channelName)

        // Listen event new_message
        channel.bind("new_message") { event ->
            runOnUiThread {
                try {
                    val gson = Gson()
                    val pusherData = gson.fromJson(event.data, LivechatViewModel.PusherLivechatData::class.java)

                    // Validasi apakah pesan untuk room ini
                    if (pusherData.roomId == roomId) {
                        // Reload livechat messages untuk dapat data lengkap
                        if (token != null) {
                            livechatViewModel.loadLivechatMessages("Bearer $token", roomId)
                        }

                        Log.d(TAG, "Pesan baru dari Pusher: ${pusherData.message}")
                        Log.d(TAG, "User ID: ${pusherData.userId}, Room ID: ${pusherData.roomId}")
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing pusher message: ${e.message}")
                }
            }
        }

        pusher.connect()

        Log.d(TAG, "Pusher connected to channel: $channelName")
    }

    private fun setupSendButton() {
        binding.btnSendMessage.setOnClickListener {
            val message = binding.etMessageLivechat.text.toString().trim()

            if (message.isNotEmpty()) {
                if (token != null) {
                    livechatViewModel.sendMessage("Bearer $token", roomId, message)
                } else {
                    showToast("Token tidak ditemukan")
                }
            } else {
                showToast("Pesan tidak boleh kosong")
            }
        }
    }

    private fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.etMessageLivechat.windowToken, 0)
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            if (::pusher.isInitialized) {
                pusher.disconnect()
                Log.d(TAG, "Pusher disconnected")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error disconnecting Pusher: ${e.message}")
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}