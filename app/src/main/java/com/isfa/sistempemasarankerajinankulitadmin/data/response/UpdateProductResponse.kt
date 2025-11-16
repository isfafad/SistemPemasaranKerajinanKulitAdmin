package com.isfa.sistempemasarankerajinankulitadmin.data.response

import com.google.gson.annotations.SerializedName

data class UpdateProductResponse(

	@field:SerializedName("meta")
	val meta: MetaUpdateProduct? = null
)

data class MetaUpdateProduct(

	@field:SerializedName("success")
	val success: Boolean? = null,

	@field:SerializedName("message")
	val message: String? = null
)
