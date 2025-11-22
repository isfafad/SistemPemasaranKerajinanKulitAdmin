package com.isfa.sistempemasarankerajinankulitadmin.ui.chat

import com.isfa.sistempemasarankerajinankulitadmin.data.response.MessagesItemGetChat

sealed class ChatItem {
    data class Message(val message: MessagesItemGetChat) : ChatItem()
    data class DateHeader(val date: String) : ChatItem()
}