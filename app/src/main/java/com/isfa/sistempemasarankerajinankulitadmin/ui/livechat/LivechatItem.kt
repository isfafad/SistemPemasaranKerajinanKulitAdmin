package com.isfa.sistempemasarankerajinankulitadmin.ui.livechat

import com.isfa.sistempemasarankerajinankulitadmin.data.response.MessagesItemLivechat

sealed class LivechatItem {
    data class Message(val message: MessagesItemLivechat) : LivechatItem()
    data class DateHeader(val date: String) : LivechatItem()
}