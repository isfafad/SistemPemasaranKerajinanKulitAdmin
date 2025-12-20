package com.isfa.sistempemasarankerajinankulitadmin.ui.receipt_order.mapper

data class PrintReceipt(
    val companyName: String,
    val companyAddress: String,
    val date: String,
    val time: String,
    val items: List<PrintItem>,
    val ongkir: Int,
    val subtotal: Int,
    val total: Int,
    val metodePembayaran: String
)

data class PrintItem(
    val name: String,
    val qty: Int,
    val price: Int,
    val total: Int
)
