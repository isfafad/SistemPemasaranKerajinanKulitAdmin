package com.isfa.sistempemasarankerajinankulitadmin.ui.bottomnav.order_history

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.isfa.sistempemasarankerajinankulitadmin.R
import com.isfa.sistempemasarankerajinankulitadmin.data.response.ItemPesananItemIncomingAllOrder
import com.isfa.sistempemasarankerajinankulitadmin.data.response.ItemPesananSelesaiItem
import java.text.NumberFormat
import java.util.Locale

class ListDetailHistoryOrderAdapter(private val items: List<ItemPesananSelesaiItem?>) :
    RecyclerView.Adapter<ListDetailHistoryOrderAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNamaProduk: TextView = view.findViewById(R.id.iv_content_nama_produk_detail)
        val tvHargaProduk: TextView = view.findViewById(R.id.iv_content_harga)
        val tvJumlahProduk: TextView = view.findViewById(R.id.iv_content_jumlah)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_detail_pesanan, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.tvNamaProduk.text = item?.name
        holder.tvJumlahProduk.text = item?.jumlah.toString()
        holder.tvHargaProduk.text = item?.hargaSatuan.toString()

        val formattedPrice = holder.itemView.context.getString(
            R.string.pesanan_string_format_harga,
            item?.hargaSatuan?.let { formatRupiah(it) }
        )
        holder.tvHargaProduk.text = formattedPrice
    }

    override fun getItemCount() = items.size
}

private fun formatRupiah(harga: Int): String {
    val formatter = NumberFormat.getInstance(Locale("id", "ID"))
    return formatter.format(harga)
}
