package com.isfa.sistempemasarankerajinankulitadmin.data.response

import com.google.gson.annotations.SerializedName

data class DeleteProductResponse(

	@field:SerializedName("meta")
	val meta: MetaDeleteProduct? = null
)

data class MetaDeleteProduct(

	@field:SerializedName("success")
	val success: Boolean? = null,

	@field:SerializedName("message")
	val message: String? = null
)
