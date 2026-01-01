package com.isfa.sistempemasarankerajinankulitadmin.data.response

import com.google.gson.annotations.SerializedName

data class CreateOrderStatusResponse(

	@field:SerializedName("meta")
	val meta: Meta? = null,

	@field:SerializedName("results")
	val results: Results? = null
)

data class Meta(

	@field:SerializedName("success")
	val success: Boolean? = null,

	@field:SerializedName("message")
	val message: String? = null
)

data class Results(

	@field:SerializedName("riwayat_id")
	val riwayatId: Int? = null,

	@field:SerializedName("status")
	val status: String? = null
)
