package com.isfa.sistempemasarankerajinankulitadmin.ui.bottomnav.manage_product

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.isfa.sistempemasarankerajinankulitadmin.R
import com.isfa.sistempemasarankerajinankulitadmin.data.response.ResultsItemGetAllProduct
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiConfig.Companion.BASE_URL
import com.isfa.sistempemasarankerajinankulitadmin.databinding.ItemKelolaProdukBinding
import com.isfa.sistempemasarankerajinankulitadmin.ui.editproduct.EditProductActivity
import java.text.NumberFormat
import java.util.Locale

class ListProductAdapter : ListAdapter<ResultsItemGetAllProduct, ListProductAdapter.MyViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding =
            ItemKelolaProdukBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val user = getItem(position)
        holder.bind(user)
    }

    class MyViewHolder(private val binding: ItemKelolaProdukBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ResultsItemGetAllProduct) {
            binding.ivKelolaProdukGambar.load(BASE_URL + "images/" + item.gambar) {
                placeholder(R.drawable.default_foto)
                error(R.drawable.error_image)
            }
            binding.ivKelolaProdukNama.text = item.nama

            val formattedPrice = binding.root.context.getString(
                R.string.kelola_produk_item_harga,
                item.harga?.let { formatRupiah(it) }
            )
            binding.ivKelolaProdukHarga.text = formattedPrice

            val idProduct = item.id

            itemView.setOnClickListener {
                val intent = Intent(itemView.context, EditProductActivity::class.java)
                intent.putExtra(EditProductActivity.EXTRAIDPRODUCT, idProduct)
                itemView.context.startActivity(intent)
            }
        }
    }

    companion object {
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<ResultsItemGetAllProduct>() {
            override fun areItemsTheSame(oldItem: ResultsItemGetAllProduct, newItem: ResultsItemGetAllProduct): Boolean {
                return oldItem == newItem
            }

            override fun areContentsTheSame(oldItem: ResultsItemGetAllProduct, newItem: ResultsItemGetAllProduct): Boolean {
                return oldItem == newItem
            }
        }
    }
}
private fun formatRupiah(harga: Int): String {
    val formatter = NumberFormat.getInstance(Locale("id", "ID"))
    return formatter.format(harga)
}