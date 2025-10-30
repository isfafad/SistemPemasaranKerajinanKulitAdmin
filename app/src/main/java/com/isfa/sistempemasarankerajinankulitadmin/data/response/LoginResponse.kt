package com.isfa.sistempemasarankerajinankulitadmin.data.response

import com.google.gson.annotations.SerializedName

data class LoginResponse(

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

	@field:SerializedName("email")
	val email: String? = null,

	@field:SerializedName("token")
	val token: String? = null
)
