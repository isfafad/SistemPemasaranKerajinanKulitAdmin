package com.isfa.sistempemasarankerajinankulitadmin.data.response

import com.google.gson.annotations.SerializedName

data class GetUpdateProductResponse(

	@field:SerializedName("meta")
	val meta: MetaGetUpdateProduct? = null,

	@field:SerializedName("results")
	val results: ResultsGetUpdateProduct? = null
)

data class ResultsGetUpdateProduct(

	@field:SerializedName("kategori_id")
	val kategoriId: Int? = null,

	@field:SerializedName("nama")
	val nama: String? = null,

	@field:SerializedName("harga")
	val harga: Int? = null,

	@field:SerializedName("berat_gram")
	val beratGram: Int? = null,

	@field:SerializedName("deskripsi")
	val deskripsi: String? = null,

	@field:SerializedName("stok")
	val stok: Int? = null,

	@field:SerializedName("gambar")
	val gambar: String? = null
)

data class MetaGetUpdateProduct(

	@field:SerializedName("success")
	val success: Boolean? = null,

	@field:SerializedName("message")
	val message: String? = null
)
