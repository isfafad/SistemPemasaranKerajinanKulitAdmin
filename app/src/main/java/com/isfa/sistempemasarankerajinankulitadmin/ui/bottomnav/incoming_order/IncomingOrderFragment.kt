package com.isfa.sistempemasarankerajinankulitadmin.ui.bottomnav.incoming_order

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.android.material.tabs.TabLayoutMediator
import com.isfa.sistempemasarankerajinankulitadmin.databinding.FragmentIncomingOrderBinding
import com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.orderstatus.viewpager.OrderStatusPagerAdapter

class IncomingOrderFragment : Fragment() {

    private var _binding: FragmentIncomingOrderBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentIncomingOrderBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupViewPager()
    }

    private fun setupViewPager() {
        val adapter = OrderStatusPagerAdapter(this)
        binding.viewPager.adapter = adapter

        // Hubungkan TabLayout dengan ViewPager2
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = when (position) {
                0 -> "Menunggu Pembayaran/\nMenunggu Pertemuan Janji"
                1 -> "Verifikasi"
                2 -> "Pengemasan"
                3 -> "Pengiriman"
                4 -> "Selesai"
                else -> ""
            }
        }.attach()

        disableTabAllCaps()
    }

    private fun disableTabAllCaps() {
        val tabLayout = binding.tabLayout
        val viewGroup = tabLayout.getChildAt(0) as? ViewGroup
        viewGroup?.let {
            for (i in 0 until it.childCount) {
                val tab = it.getChildAt(i)
                val textView = tab.findViewById<TextView>(com.google.android.material.R.id.text)
                textView?.isAllCaps = false
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}