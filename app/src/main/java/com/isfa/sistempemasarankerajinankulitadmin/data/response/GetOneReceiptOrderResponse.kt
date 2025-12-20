package com.isfa.sistempemasarankerajinankulitadmin.data.response

import com.google.gson.annotations.SerializedName

data class GetOneReceiptOrderResponse(

	@field:SerializedName("meta")
	val meta: MetaGetOneReceiptOrder? = null,

	@field:SerializedName("results")
	val results: ResultsGetOneReceiptOrder? = null
)

data class MetaGetOneReceiptOrder(

	@field:SerializedName("success")
	val success: Boolean? = null,

	@field:SerializedName("message")
	val message: String? = null
)

data class ItemPesananSelesaiItemOneReceiptOrder(

	@field:SerializedName("jumlah")
	val jumlah: Int? = null,

	@field:SerializedName("harga_satuan")
	val hargaSatuan: Int? = null,

	@field:SerializedName("name")
	val name: String? = null,

	@field:SerializedName("total")
	val total: Int? = null
)

data class ResultsGetOneReceiptOrder(

	@field:SerializedName("date")
	val date: String? = null,

	@field:SerializedName("no_hp")
	val noHp: String? = null,

	@field:SerializedName("item_pesanan_selesai")
	val itemPesananSelesai: List<ItemPesananSelesaiItemOneReceiptOrder?>? = null,

	@field:SerializedName("created_at")
	val createdAt: String? = null,

	@field:SerializedName("total_bayar")
	val totalBayar: Int? = null,

	@field:SerializedName("alamat")
	val alamat: String? = null,

	@field:SerializedName("metode_pembayaran")
	val metodePembayaran: String? = null,

	@field:SerializedName("total_barang")
	val totalBarang: Int? = null,

	@field:SerializedName("total_ongkir")
	val totalOngkir: Int? = null,

	@field:SerializedName("id_pesanan")
	val idPesanan: Int? = null,

	@field:SerializedName("name")
	val name: String? = null,

	@field:SerializedName("id")
	val id: Int? = null,

	@field:SerializedName("status")
	val status: String? = null
)
