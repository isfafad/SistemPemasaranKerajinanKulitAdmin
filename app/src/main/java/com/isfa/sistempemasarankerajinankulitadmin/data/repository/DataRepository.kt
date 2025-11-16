package com.isfa.sistempemasarankerajinankulitadmin.data.repository

import com.isfa.sistempemasarankerajinankulitadmin.data.response.AddProductResponse
import com.isfa.sistempemasarankerajinankulitadmin.data.response.ChangePasswordResponse
import com.isfa.sistempemasarankerajinankulitadmin.data.response.GetAllProductResponse
import com.isfa.sistempemasarankerajinankulitadmin.data.response.GetCategoryProductResponse
import com.isfa.sistempemasarankerajinankulitadmin.data.response.LoginResponse
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiService
import okhttp3.MultipartBody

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

    suspend fun getCategoryProduct(token: String) : GetCategoryProductResponse {
        return apiService.getCategoryProduct(token)
    }

    suspend fun addProduct(token: String , nama: String, deskripsi: String, stok: Int, beratGram : Int, gambar : MultipartBody.Part, harga : Int, kategoriId : Int): AddProductResponse {
        return apiService.addProduct(token, nama, deskripsi, stok, beratGram, gambar, harga, kategoriId)
    }
}
