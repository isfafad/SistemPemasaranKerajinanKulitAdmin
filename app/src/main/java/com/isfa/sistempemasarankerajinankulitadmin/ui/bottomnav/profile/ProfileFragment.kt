package com.isfa.sistempemasarankerajinankulitadmin.ui.bottomnav.profile

import android.content.Context
import android.content.Intent
import androidx.fragment.app.viewModels
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.isfa.sistempemasarankerajinankulitadmin.databinding.FragmentProfileBinding
import com.isfa.sistempemasarankerajinankulitadmin.ui.bottomnav.home.HomeViewModel
import com.isfa.sistempemasarankerajinankulitadmin.ui.login.LoginActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        val root: View = binding.root
        return root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rlPassword.setOnClickListener{
            val dialog = ChangePasswordFragment()
            dialog.show(parentFragmentManager, ChangePasswordFragment::class.java.simpleName)
        }

        binding.btnLogout.setOnClickListener{
            val sharedPrefToken = requireActivity().getSharedPreferences("TokenAdminPref", Context.MODE_PRIVATE)
            with(sharedPrefToken.edit()) {
                remove("token")
                apply()
            }
            lifecycleScope.launch {
                Toast.makeText(requireActivity(), "Logout Berhasil", Toast.LENGTH_SHORT).show()
                delay(1500)
                val intent = Intent(requireActivity(), LoginActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
            }
        }
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}