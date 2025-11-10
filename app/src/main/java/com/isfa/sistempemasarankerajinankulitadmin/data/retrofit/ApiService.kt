package com.isfa.sistempemasarankerajinankulitadmin.data.retrofit

import com.isfa.sistempemasarankerajinankulitadmin.data.response.ChangePasswordResponse
import com.isfa.sistempemasarankerajinankulitadmin.data.response.GetAllProductResponse
import com.isfa.sistempemasarankerajinankulitadmin.data.response.LoginResponse
import okhttp3.MultipartBody
import retrofit2.Call
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface ApiService {
    @FormUrlEncoded
    @POST("admin/login")
    suspend fun login(
        @Field("email") email: String,
        @Field("password") password: String
    ): LoginResponse

    @FormUrlEncoded
    @POST("admin/getprofile/changepassword")
    suspend fun changePassword(
        @Header("Authorization") token: String,
        @Field("old_password") email: String,
        @Field("new_password") password: String,
        @Field("confirm_password") confirmPassword: String
    ): ChangePasswordResponse

    @GET("admin/getallproduct")
    suspend fun getAllProdut(
        @Header("Authorization") token: String,
    ) : GetAllProductResponse

}