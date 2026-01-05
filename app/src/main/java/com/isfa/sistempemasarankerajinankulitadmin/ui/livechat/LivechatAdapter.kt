package com.isfa.sistempemasarankerajinankulitadmin.ui.livechat

import com.isfa.sistempemasarankerajinankulitadmin.data.response.MessagesItemLivechat

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.isfa.sistempemasarankerajinankulitadmin.R
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class LivechatAdapter(
    private val currentUserId: Int
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<LivechatItem>()

    companion object {
        private const val VIEW_TYPE_OUTGOING = 1  // Pesan yang dikirim user
        private const val VIEW_TYPE_INCOMING = 2  // Pesan yang diterima user
        private const val VIEW_TYPE_DATE_HEADER = 3  // Header tanggal
    }

    fun setMessages(messages: List<MessagesItemLivechat>) {
        items.clear()

        // Group messages by date
        val groupedMessages = messages.groupBy { message ->
            extractDate(message.createdAt ?: "")
        }

        // Create items with date headers
        groupedMessages.forEach { (date, messagesForDate) ->
            // Add date header
            items.add(LivechatItem.DateHeader(date))

            // Add messages for that date
            messagesForDate.forEach { message ->
                items.add(LivechatItem.Message(message))
            }
        }

        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = items.size

    override fun getItemViewType(position: Int): Int {
        return when (val item = items[position]) {
            is LivechatItem.DateHeader -> VIEW_TYPE_DATE_HEADER
            is LivechatItem.Message -> {
                if (item.message.sender?.id == currentUserId) {
                    VIEW_TYPE_OUTGOING
                } else {
                    VIEW_TYPE_INCOMING
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            VIEW_TYPE_DATE_HEADER -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_livechat_date_header, parent, false)
                DateHeaderViewHolder(view)
            }
            VIEW_TYPE_OUTGOING -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_chat_outgoing, parent, false)
                OutgoingMessageViewHolder(view)
            }
            else -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_chat_incoming, parent, false)
                IncomingMessageViewHolder(view)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {
            is LivechatItem.DateHeader -> (holder as DateHeaderViewHolder).bind(item.date)
            is LivechatItem.Message -> {
                when (holder) {
                    is OutgoingMessageViewHolder -> holder.bind(item.message)
                    is IncomingMessageViewHolder -> holder.bind(item.message)
                }
            }
        }
    }

    // ViewHolder untuk date header
    inner class DateHeaderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvDateHeader: TextView = itemView.findViewById(R.id.tv_date_header)

        fun bind(date: String) {
            tvDateHeader.text = formatDateHeader(date)
        }
    }

    // ViewHolder untuk pesan outgoing (yang dikirim user)
    inner class OutgoingMessageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvSenderName: TextView = itemView.findViewById(R.id.tv_sender_name)
        private val tvMessageBody: TextView = itemView.findViewById(R.id.tv_message_body)

        fun bind(message: MessagesItemLivechat) {
            tvSenderName.text = message.sender?.fullName ?: "Anda"
            tvMessageBody.text = message.content ?: ""
        }
    }

    // ViewHolder untuk pesan incoming (yang diterima user)
    inner class IncomingMessageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvSenderName: TextView = itemView.findViewById(R.id.tv_sender_name)
        private val tvMessageBody: TextView = itemView.findViewById(R.id.tv_message_body)

        fun bind(message: MessagesItemLivechat) {
            tvSenderName.text = message.sender?.fullName ?: "Unknown"
            tvMessageBody.text = message.content ?: ""
        }
    }

    // Helper function untuk extract date dari timestamp
    private fun extractDate(timestamp: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSSSSXXX", Locale.getDefault())
            val date = inputFormat.parse(timestamp)
            val outputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            date?.let { outputFormat.format(it) } ?: timestamp
        } catch (e: Exception) {
            timestamp
        }
    }

    // Helper function untuk format date header (contoh: "Kamis, 20 November 2025")
    private fun formatDateHeader(dateString: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date = inputFormat.parse(dateString)

            val calendar = Calendar.getInstance()
            val today = Calendar.getInstance()
            val yesterday = Calendar.getInstance()
            yesterday.add(Calendar.DAY_OF_YEAR, -1)

            date?.let {
                calendar.time = it

                when {
                    isSameDay(calendar, today) -> "Hari Ini"
                    isSameDay(calendar, yesterday) -> "Kemarin"
                    else -> {
                        // Format: "Kamis, 20 November 2025"
                        val outputFormat = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("id", "ID"))
                        outputFormat.format(it)
                    }
                }
            } ?: dateString
        } catch (e: Exception) {
            dateString
        }
    }

    // Helper function untuk cek apakah dua calendar sama hari
    private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }
}