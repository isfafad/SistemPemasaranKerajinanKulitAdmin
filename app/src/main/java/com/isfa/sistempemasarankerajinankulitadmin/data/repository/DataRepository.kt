package com.isfa.sistempemasarankerajinankulitadmin.data.repository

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
}
//    suspend fun getAllProduct(token : String) : CatalogResponse {
//        return apiService.getAllProduct(token)
//    }
//
//    suspend fun getAllOrder(token: String) : GetAllOrderResponse {
//        return apiService.getAllOrder(token)
//    }
