package com.isfa.sistempemasarankerajinankulitadmin.data.retrofit

import com.isfa.sistempemasarankerajinankulitadmin.data.response.LoginResponse
import okhttp3.MultipartBody
import retrofit2.Call
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface ApiService {
    @FormUrlEncoded
    @POST("admin/login")
    fun AdminLogin(
        @Field("email") email: String,
        @Field("password") password: String
    ): Call<LoginResponse>


}