package com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.orderstatus

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.util.Locale
import androidx.recyclerview.widget.LinearLayoutManager
import com.isfa.sistempemasarankerajinankulitadmin.R
import com.isfa.sistempemasarankerajinankulitadmin.data.response.ResultsItemIncomingAllOrder
import com.isfa.sistempemasarankerajinankulitadmin.databinding.ItemPesananMasukBinding

class ListIncomingOrderAdapter(
    private val onResiClick: (ResultsItemIncomingAllOrder) -> Unit,
    private val onChatClick: (ResultsItemIncomingAllOrder) -> Unit,
    private val onBuktiTransferClick: (ResultsItemIncomingAllOrder) -> Unit,
    private val onBeriStatusClick: (ResultsItemIncomingAllOrder) -> Unit
) : ListAdapter<ResultsItemIncomingAllOrder, ListIncomingOrderAdapter.MyViewHolder>(DIFF_CALLBACK){

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding = ItemPesananMasukBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val user = getItem(position)
        holder.bind(user)

        holder.btnResi.setOnClickListener{
            onResiClick(user)
        }

        holder.btnChat.setOnClickListener {
            onChatClick(user)
        }

        holder.btnBuktiTransfer.setOnClickListener {
            onBuktiTransferClick(user)
        }

        holder.btnBeriStatus.setOnClickListener {
            onBeriStatusClick(user)
        }
    }

    class MyViewHolder(private val binding: ItemPesananMasukBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ResultsItemIncomingAllOrder) {

            binding.ivPesananMasukId.text = binding.root.context.getString(R.string.id_order_default, item.id.toString())
            binding.ivContentPesananMasukTanggal.text = item.date
            binding.ivContentPesananMasukNamaUser.text = item.name
            binding.ivContentPesananMasukNoTelpUser.text = item.noHp
            binding.ivContentPesananMasukMetodePemb.text = item.metodePembayaran
            val formattedOngkirPrice = binding.root.context.getString(
                R.string.status_pesanan_string_format_total_harga,
                item.totalOngkir?.let { formatRupiah(it) }
            )
            binding.ivContentOngkosKirim.text = if (item.totalOngkir == 0) "-" else formattedOngkirPrice

            binding.statusPesanan.text = item.status

            if (item.metodePembayaran == "cod"){
                binding.tvPesananMasukAlamat.text = binding.root.context.getString(R.string.status_pesanan_isi_alamat)
            } else {
                binding.tvPesananMasukAlamat.text = "Alamat Netnot"
            }

            val formattedPrice = binding.root.context.getString(
                R.string.status_pesanan_string_format_total_harga,
                item.totalBayar?.let { formatRupiah(it) }
            )
            binding.tvPesananMasukTotalHarga.text = formattedPrice

            binding.btnChat

            val idOrder = item.id

            binding.tvTindakanYangDilakukan.text = actionTaken(item.status)

            val detailItems = item.itemPesanan ?: emptyList()
            val innerAdapter = ListDetailPesananAdapter(detailItems)
            binding.rvDetailPesanan.apply {
                layoutManager = LinearLayoutManager(binding.root.context, LinearLayoutManager.VERTICAL, false)
                adapter = innerAdapter
                setHasFixedSize(true)
            }
        }

        val btnResi = binding.btnResi
        val btnChat = binding.btnChat
        val btnBuktiTransfer = binding.btnBuktiTransfer
        val btnBeriStatus = binding.btnBeriStatus
    }

    companion object {
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<ResultsItemIncomingAllOrder>(){
            override fun areItemsTheSame(oldItem: ResultsItemIncomingAllOrder, newItem: ResultsItemIncomingAllOrder): Boolean {
                return oldItem == newItem
            }

            override fun areContentsTheSame(oldItem: ResultsItemIncomingAllOrder, newItem: ResultsItemIncomingAllOrder): Boolean {
                return oldItem == newItem
            }
        }
    }
}

private fun formatRupiah(harga: Int): String {
    val formatter = NumberFormat.getInstance(Locale("id", "ID"))
    return formatter.format(harga)
}

private fun actionTaken(status : String?) : String {
    return when (status) {
        "Menunggu Pertemuan Janji" -> "Silakan chat User terlebih dahulu untuk menyusun janji pertemuan"
        "Menunggu Pembayaran" -> "Silakan tunggu user untuk mengupload bukti pembayaran via transfer"
        "Menunggu Verifikasi Admin" -> "Mohon verifikasi pembayaran yang tela dilakukan user"
        "Sedang Dikemas" -> "Silakan kemas pesanan untuk diantarkan ke jasa kirim yang telah dipilih user. Jika sudah, silakan upload resi pengiriman dari jasa kirim"
        "Pembayaran Gagal" -> "Pembayaran User ini Gagal"
        "Pengiriman" -> "Pastikan resi pengiriman sudah di upload dengan baik, serta cek resi secara berkala apakah sudah terkirim dengan baik ke user. Ketika sudah terkirim, silakan beri status pesanan yang telah diterima"
        "Gagal" -> "Pesanan User ini Gagal"
        "Diterima" -> "Pesanan User ini Diterima"
        else -> throw IllegalArgumentException("Status Tidak Diketahui")
    }
}
