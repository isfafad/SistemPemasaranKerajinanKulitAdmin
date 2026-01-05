package com.isfa.sistempemasarankerajinankulitadmin.ui.bottomnav.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.isfa.sistempemasarankerajinankulitadmin.R
import com.isfa.sistempemasarankerajinankulitadmin.data.category.Category

class ListCategoryAdapter(
    private val listCategory: ArrayList<Category>,
    private val onCategoryClick: (Int) -> Unit
)  : RecyclerView.Adapter<ListCategoryAdapter.ListViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ListViewHolder {
        val view: View = LayoutInflater.from(parent.context).inflate(R.layout.item_produk_kami_company_profile, parent, false)
        return ListViewHolder(view)
    }

    override fun getItemCount(): Int = listCategory.size
    override fun onBindViewHolder(holder: ListViewHolder, position: Int) {
        val (name, photo, id) = listCategory[position]
        holder.imgPhoto.setImageResource(photo)
        holder.tvCategoryName.text = name
        holder.tvCategoryId.text = id.toString()
        holder.itemView.setOnClickListener {
            onCategoryClick(id)
        }

    }

    class ListViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgPhoto: ImageView = itemView.findViewById(R.id.ib_category)
        val tvCategoryName: TextView = itemView.findViewById(R.id.tv_item_category_name)
        val tvCategoryId: TextView = itemView.findViewById(R.id.tv_item_category_id)
    }
}