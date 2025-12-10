package com.isfa.sistempemasarankerajinankulitadmin.data.response

import com.google.gson.annotations.SerializedName

data class GetReceiptShippingResponse(

	@field:SerializedName("meta")
	val meta: MetaReceiptShipping? = null,

	@field:SerializedName("results")
	val results: ResultsReceiptShipping? = null
)

data class MetaReceiptShipping(

	@field:SerializedName("success")
	val success: Boolean? = null,

	@field:SerializedName("message")
	val message: String? = null
)

data class ResultsReceiptShipping(

	@field:SerializedName("no_resi")
	val noResi: String? = null,

	@field:SerializedName("id_pesanan")
	val idPesanan: Int? = null,

	@field:SerializedName("foto_resi")
	val fotoResi: String? = null,

	@field:SerializedName("tanggal")
	val tanggal: String? = null,

	@field:SerializedName("fullname")
	val fullname: String? = null
)
