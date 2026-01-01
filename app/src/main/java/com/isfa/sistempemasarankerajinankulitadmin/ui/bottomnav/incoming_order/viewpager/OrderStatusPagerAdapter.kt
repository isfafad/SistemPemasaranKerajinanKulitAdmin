package com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.orderstatus.viewpager

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter

class OrderStatusPagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {

    override fun getItemCount(): Int = 4

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> OrderListFragment.newInstance("menunggu_pembayaran")
            1 -> OrderListFragment.newInstance("verifikasi")
            2 -> OrderListFragment.newInstance("pengemasan")
            3 -> OrderListFragment.newInstance("pengiriman")
            4 -> OrderListFragment.newInstance("selesai")
            else -> throw IllegalArgumentException("Invalid position")
        }
    }
}