package com.isfa.sistempemasarankerajinankulitadmin.data.response

import com.google.gson.annotations.SerializedName

data class AddProductResponse(

	@field:SerializedName("meta")
	val meta: MetaAddProduct? = null
)

data class MetaAddProduct(

	@field:SerializedName("success")
	val success: Boolean? = null,

	@field:SerializedName("message")
	val message: String? = null
)
