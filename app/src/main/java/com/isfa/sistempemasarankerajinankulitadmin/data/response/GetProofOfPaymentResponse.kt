package com.isfa.sistempemasarankerajinankulitadmin.data.response

import com.google.gson.annotations.SerializedName

data class GetProofOfPaymentResponse(

	@field:SerializedName("meta")
	val meta: MetaProofOfPayment? = null,

	@field:SerializedName("results")
	val results: ResultsProofOfPayment? = null
)

data class MetaProofOfPayment(

	@field:SerializedName("success")
	val success: Boolean? = null,

	@field:SerializedName("message")
	val message: String? = null
)

data class ResultsProofOfPayment(

	@field:SerializedName("bukti_transfer")
	val buktiTransfer: String? = null,

	@field:SerializedName("tanggal")
	val tanggal: String? = null,

	@field:SerializedName("fullname")
	val fullname: String? = null,

	@field:SerializedName("total_bayar")
	val totalBayar: Int? = null
)
