package com.isfa.sistempemasarankerajinankulitadmin.ui.bottomnav.order_history

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.isfa.sistempemasarankerajinankulitadmin.data.response.ResultsItemGetHistoryOrder
import com.isfa.sistempemasarankerajinankulitadmin.databinding.ItemRiwayatBinding
import com.isfa.sistempemasarankerajinankulitadmin.ui.editproduct.EditProductActivity

class ListOrderHistoryAdapter(
    private val onCetakStrukClick: (ResultsItemGetHistoryOrder) -> Unit,
    private val onChatClick: (ResultsItemGetHistoryOrder) -> Unit,
) : ListAdapter<ResultsItemGetHistoryOrder, ListOrderHistoryAdapter.MyViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding =
            ItemRiwayatBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val user = getItem(position)
        holder.bind(user)

        holder.btnCetakStruk.setOnClickListener{
            onCetakStrukClick(user)
        }

        holder.btnChat.setOnClickListener {
            onChatClick(user)
        }
    }

    class MyViewHolder(private val binding: ItemRiwayatBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ResultsItemGetHistoryOrder) {
            binding.ivContentRiwayatTanggal.text = item.date
            binding.ivContentRiwayatNamaUser.text = item.name
            binding.ivContentRiwayatNoTelpUser.text = item.noHp
            binding.ivContentRiwayatMetodePemb.text = item.metodePembayaran

//            val formattedPrice = binding.root.context.getString(
//                R.string.kelola_produk_item_harga,
//                item.harga?.let { formatRupiah(it) }
//            )
//            binding.ivKelolaProdukHarga.text = formattedPrice

            val idProduct = item.id

            val detailItems = item.itemPesananSelesai ?: emptyList()
            val innerAdapter = ListDetailHistoryOrderAdapter(detailItems)
            binding.rvDetailPesanan.apply {
                layoutManager = LinearLayoutManager(binding.root.context, LinearLayoutManager.VERTICAL, false)
                adapter = innerAdapter
                setHasFixedSize(true)
            }

            itemView.setOnClickListener {
                val intent = Intent(itemView.context, EditProductActivity::class.java)
                intent.putExtra(EditProductActivity.EXTRAIDPRODUCT, idProduct)
                itemView.context.startActivity(intent)
            }
        }

        val btnChat = binding.btnRiwayatChat
        val btnCetakStruk = binding.btnRiwayatCetakStruk
    }

    companion object {
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<ResultsItemGetHistoryOrder>() {
            override fun areItemsTheSame(oldItem: ResultsItemGetHistoryOrder, newItem: ResultsItemGetHistoryOrder): Boolean {
                return oldItem == newItem
            }

            override fun areContentsTheSame(oldItem: ResultsItemGetHistoryOrder, newItem: ResultsItemGetHistoryOrder): Boolean {
                return oldItem == newItem
            }
        }
    }
}
