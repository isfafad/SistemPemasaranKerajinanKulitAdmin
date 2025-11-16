package com.isfa.sistempemasarankerajinankulitadmin.data.response

import com.google.gson.annotations.SerializedName

data class GetCategoryProductResponse(

	@field:SerializedName("meta")
	val meta: MetaGetCategory? = null,

	@field:SerializedName("results")
	val results: List<ResultsItemGetCategory?>? = null
)

data class MetaGetCategory(

	@field:SerializedName("success")
	val success: Boolean? = null,

	@field:SerializedName("message")
	val message: String? = null
)

data class ResultsItemGetCategory(

	@field:SerializedName("Nama")
	val nama: String? = null,

	@field:SerializedName("ID")
	val iD: Int? = null
)
