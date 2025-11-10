package com.isfa.sistempemasarankerajinankulitadmin.data.response

import com.google.gson.annotations.SerializedName

data class GetAllProductResponse(

	@field:SerializedName("meta")
	val meta: MetaGetAllProduct? = null,

	@field:SerializedName("results")
	val results: List<ResultsItemGetAllProduct?>? = null
)

data class MetaGetAllProduct(

	@field:SerializedName("success")
	val success: Boolean? = null,

	@field:SerializedName("message")
	val message: String? = null
)

data class ResultsItemGetAllProduct(

	@field:SerializedName("nama")
	val nama: String? = null,

	@field:SerializedName("harga")
	val harga: Int? = null,

	@field:SerializedName("id")
	val id: Int? = null,

	@field:SerializedName("gambar")
	val gambar: String? = null
)
