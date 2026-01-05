package com.isfa.sistempemasarankerajinankulitadmin.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.isfa.sistempemasarankerajinankulitadmin.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulitadmin.ui.addproduct.AddProductViewModel
import com.isfa.sistempemasarankerajinankulitadmin.ui.bottomnav.incoming_order.IncomingOrderViewModel
import com.isfa.sistempemasarankerajinankulitadmin.ui.bottomnav.manage_product.ManageProductViewModel
import com.isfa.sistempemasarankerajinankulitadmin.ui.bottomnav.order_history.OrderHistoryViewModel
import com.isfa.sistempemasarankerajinankulitadmin.ui.bottomnav.profile.ProfileViewModel
import com.isfa.sistempemasarankerajinankulitadmin.ui.chat.ChatViewModel
import com.isfa.sistempemasarankerajinankulitadmin.ui.editproduct.EditProductViewModel
import com.isfa.sistempemasarankerajinankulitadmin.ui.givestatus.GiveStatusViewModel
import com.isfa.sistempemasarankerajinankulitadmin.ui.livechat.LivechatViewModel
import com.isfa.sistempemasarankerajinankulitadmin.ui.login.LoginViewModel
import com.isfa.sistempemasarankerajinankulitadmin.ui.proofupload.ProofUploadViewModel
import com.isfa.sistempemasarankerajinankulitadmin.ui.receipt_order.OneReceiptOrderViewModel
import com.isfa.sistempemasarankerajinankulitadmin.ui.receipt_shipping.ReceiptShippingViewModel

class ViewModelFactory(private val repository: DataRepository) :
    ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        when {
            modelClass.isAssignableFrom(LoginViewModel::class.java) -> {
                LoginViewModel(repository) as T
            }
            modelClass.isAssignableFrom(ProfileViewModel::class.java) -> {
                ProfileViewModel(repository) as T
            }
            modelClass.isAssignableFrom(ManageProductViewModel::class.java) -> {
                ManageProductViewModel(repository) as T
            }
            modelClass.isAssignableFrom(AddProductViewModel::class.java) -> {
                AddProductViewModel(repository) as T
            }
            modelClass.isAssignableFrom(EditProductViewModel::class.java) -> {
                EditProductViewModel(repository) as T
            }
            modelClass.isAssignableFrom(ChatViewModel::class.java) -> {
                ChatViewModel(repository) as T
            }
            modelClass.isAssignableFrom(IncomingOrderViewModel::class.java) -> {
                IncomingOrderViewModel(repository) as T
            }
            modelClass.isAssignableFrom(ProofUploadViewModel::class.java) -> {
                ProofUploadViewModel(repository) as T
            }
            modelClass.isAssignableFrom(ReceiptShippingViewModel::class.java) -> {
                ReceiptShippingViewModel(repository) as T
            }
            modelClass.isAssignableFrom(OrderHistoryViewModel::class.java) -> {
                OrderHistoryViewModel(repository) as T
            }
            modelClass.isAssignableFrom(GiveStatusViewModel::class.java) -> {
                GiveStatusViewModel(repository) as T
            }
            modelClass.isAssignableFrom(OneReceiptOrderViewModel::class.java) -> {
                OneReceiptOrderViewModel(repository) as T
            }
            modelClass.isAssignableFrom(LivechatViewModel::class.java) -> {
                LivechatViewModel(repository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: " + modelClass.name)
        }
}