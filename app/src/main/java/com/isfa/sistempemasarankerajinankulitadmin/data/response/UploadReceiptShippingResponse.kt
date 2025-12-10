package com.isfa.sistempemasarankerajinankulitadmin.data.response

import com.google.gson.annotations.SerializedName

data class UploadReceiptShippingResponse(

	@field:SerializedName("meta")
	val meta: MetaUploadReceiptShipping? = null,

	@field:SerializedName("results")
	val results: ResultsUploadReceiptShipping? = null
)

data class ResultsUploadReceiptShipping(

	@field:SerializedName("FotoResi")
	val fotoResi: String? = null,

	@field:SerializedName("NoResi")
	val noResi: String? = null,

	@field:SerializedName("order_id")
	val orderId: Int? = null,

	@field:SerializedName("status")
	val status: String? = null
)

data class MetaUploadReceiptShipping(

	@field:SerializedName("success")
	val success: Boolean? = null,

	@field:SerializedName("message")
	val message: String? = null
)
