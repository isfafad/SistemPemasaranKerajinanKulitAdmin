package com.isfa.sistempemasarankerajinankulitadmin.data.response

import com.google.gson.annotations.SerializedName

data class ConfirmPaymentResponse(

	@field:SerializedName("meta")
	val meta: MetaConfirmPayment? = null,

	@field:SerializedName("results")
	val results: ResultsConfirmPayment? = null
)

data class ResultsConfirmPayment(

	@field:SerializedName("order_id")
	val orderId: Int? = null,

	@field:SerializedName("status")
	val status: String? = null
)

data class MetaConfirmPayment(

	@field:SerializedName("success")
	val success: Boolean? = null,

	@field:SerializedName("message")
	val message: String? = null
)
