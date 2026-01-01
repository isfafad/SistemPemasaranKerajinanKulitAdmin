package com.isfa.sistempemasarankerajinankulitadmin.data.response

import com.google.gson.annotations.SerializedName

data class GetOrderStatusResponse(

	@field:SerializedName("meta")
	val meta: MetaGetOrderStatus? = null,

	@field:SerializedName("results")
	val results: ResultsGetOrderStatus? = null
)

data class MetaGetOrderStatus(

	@field:SerializedName("success")
	val success: Boolean? = null,

	@field:SerializedName("message")
	val message: String? = null
)

data class ResultsGetOrderStatus(

	@field:SerializedName("id")
	val id: Int? = null,

	@field:SerializedName("tanggal")
	val tanggal: String? = null,

	@field:SerializedName("fullname")
	val fullname: String? = null,

	@field:SerializedName("status")
	val status: String? = null
)
