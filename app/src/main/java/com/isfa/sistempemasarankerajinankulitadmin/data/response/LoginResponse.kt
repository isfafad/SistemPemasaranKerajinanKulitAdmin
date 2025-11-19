package com.isfa.sistempemasarankerajinankulitadmin.data.response

import com.google.gson.annotations.SerializedName

data class LoginResponse(

	@field:SerializedName("meta")
	val meta: MetaLogin? = null,

	@field:SerializedName("results")
	val results: ResultsLogin? = null
)

data class MetaLogin(

	@field:SerializedName("success")
	val success: Boolean? = null,

	@field:SerializedName("message")
	val message: String? = null
)

data class ResultsLogin(

	@field:SerializedName("email")
	val email: String? = null,

	@field:SerializedName("token")
	val token: String? = null,

	@field:SerializedName("id")
	val id: Int? = null
)
