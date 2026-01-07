package com.isfa.sistempemasarankerajinankulitadmin.data.repository

import com.isfa.sistempemasarankerajinankulitadmin.data.response.AddProductResponse
import com.isfa.sistempemasarankerajinankulitadmin.data.response.ChangePasswordResponse
import com.isfa.sistempemasarankerajinankulitadmin.data.response.ConfirmPaymentResponse
import com.isfa.sistempemasarankerajinankulitadmin.data.response.CreateOrderStatusResponse
import com.isfa.sistempemasarankerajinankulitadmin.data.response.DeleteProductResponse
import com.isfa.sistempemasarankerajinankulitadmin.data.response.GetAllProductResponse
import com.isfa.sistempemasarankerajinankulitadmin.data.response.GetCategoryFilterProductResponse
import com.isfa.sistempemasarankerajinankulitadmin.data.response.GetCategoryProductResponse
import com.isfa.sistempemasarankerajinankulitadmin.data.response.GetChatResponse
import com.isfa.sistempemasarankerajinankulitadmin.data.response.GetHistoryOrderResponse
import com.isfa.sistempemasarankerajinankulitadmin.data.response.GetIncomingAllOrderResponse
import com.isfa.sistempemasarankerajinankulitadmin.data.response.GetOneReceiptOrderResponse
import com.isfa.sistempemasarankerajinankulitadmin.data.response.GetOrderStatusResponse
import com.isfa.sistempemasarankerajinankulitadmin.data.response.GetProofOfPaymentResponse
import com.isfa.sistempemasarankerajinankulitadmin.data.response.GetReceiptShippingResponse
import com.isfa.sistempemasarankerajinankulitadmin.data.response.GetUpdateProductResponse
import com.isfa.sistempemasarankerajinankulitadmin.data.response.LivechatResponse
import com.isfa.sistempemasarankerajinankulitadmin.data.response.LoginResponse
import com.isfa.sistempemasarankerajinankulitadmin.data.response.SendChatResponse
import com.isfa.sistempemasarankerajinankulitadmin.data.response.SendLivechatResponse
import com.isfa.sistempemasarankerajinankulitadmin.data.response.UpdateProductResponse
import com.isfa.sistempemasarankerajinankulitadmin.data.response.UploadReceiptShippingResponse
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiService
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response

class DataRepository private constructor(private val apiService: ApiService) {
    companion object {
        @Volatile
        private var INSTANCE: DataRepository? = null
        fun getInstance(
            apiService: ApiService,
        ): DataRepository = INSTANCE ?: synchronized(this) {
            DataRepository(apiService).also { INSTANCE = it }
        }
    }

    suspend fun login(email : String, password : String ) : LoginResponse {
        return apiService.login(email, password)
    }

    suspend fun changePassword(token: String, oldPassword: String, newPassword: String, confirmPassword: String) : ChangePasswordResponse {
        return apiService.changePassword(token, oldPassword, newPassword, confirmPassword)
    }

    suspend fun getAllProduct(token : String) : GetAllProductResponse {
        return apiService.getAllProdut(token)
    }

    suspend fun getCategoryFilterProduct(token: String, idCategory : Int) : GetCategoryFilterProductResponse {
        return apiService.getFilterCategoryProduct(token, idCategory)
    }

    suspend fun getCategoryProduct(token: String) : GetCategoryProductResponse {
        return apiService.getCategoryProduct(token)
    }

    suspend fun addProduct(token: String, nama: RequestBody, deskripsi: RequestBody, stok: RequestBody, beratGram: RequestBody, gambar: MultipartBody.Part, harga: RequestBody, kategoriId: RequestBody): AddProductResponse {
        return apiService.addProduct(token, nama, deskripsi, stok, beratGram, gambar, harga, kategoriId)
    }

    suspend fun getUpdateProduct(token: String, idProduct: Int) : GetUpdateProductResponse {
        return apiService.getUpdateProduct(token, idProduct)
    }

    suspend fun updateProduct(token: String, idProduct: Int, nama: RequestBody, deskripsi: RequestBody, stok: RequestBody, beratGram: RequestBody, gambar: MultipartBody.Part?, harga: RequestBody, kategoriId: RequestBody): UpdateProductResponse {
        return apiService.updateProduct(token, idProduct, nama, deskripsi, stok, beratGram, gambar, harga, kategoriId)
    }

    suspend fun deleteProduct(token: String, idProduct: Int) : DeleteProductResponse {
        return apiService.deleteProduct(token, idProduct)
    }

    suspend fun getChat(token: String, orderId: Int) : GetChatResponse {
        return apiService.getChatMessages(token, orderId)
    }

    suspend fun sendChatMessage(token: String, orderId: Int, message: String) : SendChatResponse {
        return apiService.sendChatMessage(token, orderId, message)
    }

    suspend fun getAllOrders(token: String) : GetIncomingAllOrderResponse {
        return apiService.getIncomingOrders(token)
    }

    suspend fun getProofOfPayment(token: String, orderId: Int) : GetProofOfPaymentResponse {
        return apiService.getProofOfPayment(token, orderId)
    }

    suspend fun confirmPayment(token: String, orderId: Int, status: String) : ConfirmPaymentResponse {
        return apiService.confirmPayment(token, orderId, status)
    }

    suspend fun getReceiptShipping(token: String, orderId: Int) : GetReceiptShippingResponse {
        return apiService.getReceiptShipping(token, orderId)
    }

    suspend fun uploadReceiptShipping(token: String, orderId: Int, noResi : RequestBody, foto_resi: MultipartBody.Part) : UploadReceiptShippingResponse {
        return apiService.uploadReceiptShipping(token, orderId, noResi, foto_resi)
    }

    suspend fun getOrderStatus(token: String, orderId: Int) : GetOrderStatusResponse {
        return apiService.getOrderStatus(token, orderId)
    }

    suspend fun createOrderStatus(token: String, orderId: Int, status: String) : CreateOrderStatusResponse {
        return apiService.createOrderStatus(token, orderId, status)
    }

    suspend fun getOrderHistory(token: String) : GetHistoryOrderResponse {
        return apiService.getOrderHistory(token)
    }

    suspend fun getOneReceiptOrder(token: String, historyId: Int) : GetOneReceiptOrderResponse {
        return apiService.getOneReceiptOrder(token, historyId)
    }

    suspend fun getLivechat(token: String, roomId: Int): LivechatResponse {
        return apiService.getLivechatHistory(token, roomId)
    }

    suspend fun sendLivechatMessage(token: String, roomId: Int, message: String): SendLivechatResponse {
        return apiService.sendLivechatMessage(token, roomId, message)
    }

    suspend fun downloadOrderHistoryPdf(token: String): Response<ResponseBody> {
        return apiService.downloadOrderHistoryPdf(token)
    }
}
