package com.isfa.sistempemasarankerajinankulitadmin.data.response

import com.google.gson.annotations.SerializedName

data class LivechatResponse(

	@field:SerializedName("room_id")
	val roomId: Int? = null,

	@field:SerializedName("messages")
	val messages: List<MessagesItemLivechat?>? = null
)

data class MessagesItemLivechat(

	@field:SerializedName("sender")
	val sender: SenderLivechat? = null,

	@field:SerializedName("created_at")
	val createdAt: String? = null,

	@field:SerializedName("id")
	val id: Int? = null,

	@field:SerializedName("content")
	val content: String? = null
)

data class SenderLivechat(

	@field:SerializedName("full_name")
	val fullName: String? = null,

	@field:SerializedName("id")
	val id: Int? = null,

	@field:SerializedName("email")
	val email: String? = null,

	@field:SerializedName("username")
	val username: String? = null
)

data class SendLivechatResponse(
	@SerializedName("status")
	val status: String,

	@SerializedName("room_id")
	val roomId: Int
)

