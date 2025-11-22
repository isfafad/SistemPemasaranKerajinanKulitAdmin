package com.isfa.sistempemasarankerajinankulitadmin.data.response

import com.google.gson.annotations.SerializedName

data class GetChatResponse(

	@field:SerializedName("messages")
	val messages: List<MessagesItemGetChat?>? = null,

	@field:SerializedName("order_id")
	val orderId: Int? = null
)

data class SendChatResponse(

	@field:SerializedName("status")
	val status: String? = null,

)


data class Sender(

	@field:SerializedName("full_name")
	val fullName: String? = null,

	@field:SerializedName("id")
	val id: Int? = null,

	@field:SerializedName("email")
	val email: String? = null,

	@field:SerializedName("username")
	val username: String? = null
)

data class MessagesItemGetChat(

	@field:SerializedName("receiver")
	val receiver: Receiver? = null,

	@field:SerializedName("sender")
	val sender: Sender? = null,

	@field:SerializedName("created_at")
	val createdAt: String? = null,

	@field:SerializedName("id")
	val id: Int? = null,

	@field:SerializedName("content")
	val content: String? = null
)

data class Receiver(

	@field:SerializedName("full_name")
	val fullName: String? = null,

	@field:SerializedName("id")
	val id: Int? = null,

	@field:SerializedName("email")
	val email: String? = null,

	@field:SerializedName("username")
	val username: String? = null
)

data class PusherChatData(
	@field:SerializedName("message")
	val message: String? = null,

	@field:SerializedName("from")
	val from: Int? = null,

	@field:SerializedName("order_id")
	val orderId: Int? = null,

	@field:SerializedName("sent_at")
	val sentAt: String? = null
)