package com.isfa.sistempemasarankerajinankulitadmin.ui.bottomnav.incoming_order

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.isfa.sistempemasarankerajinankulitadmin.databinding.FragmentIncomingOrderBinding

class IncomingOrderFragment : Fragment() {

    private var _binding: FragmentIncomingOrderBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    // Pesanan Masuk
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val notificationsViewModel =
            ViewModelProvider(this).get(IncomingOrderViewModel::class.java)

        _binding = FragmentIncomingOrderBinding.inflate(inflater, container, false)
        val root: View = binding.root

        return root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}