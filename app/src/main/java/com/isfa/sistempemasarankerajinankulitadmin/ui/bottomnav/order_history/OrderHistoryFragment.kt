package com.isfa.sistempemasarankerajinankulitadmin.ui.bottomnav.order_history

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.isfa.sistempemasarankerajinankulitadmin.R

class OrderHistoryFragment : Fragment() {

//    private var _binding: FragmentDashboardBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    // Riwayat
//    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_order_history, container, false)
    }

    override fun onDestroyView() {
        super.onDestroyView()
//        _binding = null
    }
}