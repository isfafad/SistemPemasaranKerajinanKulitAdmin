package com.isfa.sistempemasarankerajinankulitadmin.ui.receipt_order

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.isfa.sistempemasarankerajinankulitadmin.R
import com.isfa.sistempemasarankerajinankulitadmin.data.response.ItemPesananSelesaiItemOneReceiptOrder
import com.isfa.sistempemasarankerajinankulitadmin.databinding.ItemStrukPesananBinding
import java.text.NumberFormat
import java.util.Locale

class ListDetailReceiptProduct : ListAdapter<ItemPesananSelesaiItemOneReceiptOrder, ListDetailReceiptProduct.MyViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding =
            ItemStrukPesananBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val user = getItem(position)
        holder.bind(user)
    }

    class MyViewHolder(private val binding: ItemStrukPesananBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ItemPesananSelesaiItemOneReceiptOrder) {
            binding.tvStrukProdukPesanan.text = item.name

            val harga = item.hargaSatuan ?: 0
            val quantity = item.jumlah ?: 0

            val formattedPrice = binding.root.context.getString(
                R.string.struk_harga_produk_pesanan,
                formatRupiah(harga)
            )
            binding.tvStrukHargaProduk.text = formattedPrice
            binding.tvStrukJumlah.text = quantity.toString()

            val hasil = harga * quantity

            val formattedPriceTotal = binding.root.context.getString(
                R.string.struk_string_format_harga_produk,
                formatRupiah(hasil)
            )
            binding.tvStrukTotalHargaProduk.text = formattedPriceTotal

        }
    }

    companion object {
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<ItemPesananSelesaiItemOneReceiptOrder>() {
            override fun areItemsTheSame(oldItem: ItemPesananSelesaiItemOneReceiptOrder, newItem: ItemPesananSelesaiItemOneReceiptOrder): Boolean {
                return oldItem == newItem
            }

            override fun areContentsTheSame(oldItem: ItemPesananSelesaiItemOneReceiptOrder, newItem: ItemPesananSelesaiItemOneReceiptOrder): Boolean {
                return oldItem == newItem
            }
        }
    }
}
private fun formatRupiah(harga: Int): String {
    val formatter = NumberFormat.getInstance(Locale("id", "ID"))
    return formatter.format(harga)
}