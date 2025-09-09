package com.example.sistempemasarankerajinankulitdosen.ui.manage_product

import androidx.fragment.app.viewModels
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.sistempemasarankerajinankulitdosen.R

class ManageProductFragment : Fragment() {

    companion object {
        fun newInstance() = ManageProductFragment()
    }

    private val viewModel: ManageProductViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // TODO: Use the ViewModel
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_manage_product, container, false)
    }
}