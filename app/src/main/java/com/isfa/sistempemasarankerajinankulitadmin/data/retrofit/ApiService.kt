package com.isfa.sistempemasarankerajinankulitadmin.data.retrofit

import com.isfa.sistempemasarankerajinankulitadmin.data.response.AddProductResponse
import com.isfa.sistempemasarankerajinankulitadmin.data.response.ChangePasswordResponse
import com.isfa.sistempemasarankerajinankulitadmin.data.response.GetAllProductResponse
import com.isfa.sistempemasarankerajinankulitadmin.data.response.GetCategoryProductResponse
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

    @GET("admin/category/product")
    suspend fun getCategoryProduct(
        @Header("Authorization") token: String,
    ) : GetCategoryProductResponse

    @Multipart
    @POST("admin/addproduct")
    suspend fun addProduct(
        @Header("Authorization") token: String,
        @Part("nama") nama: String,
        @Part("deskripsi") deskripsi: String,
        @Part("stok") stok: Int,
        @Part("berat_gram") berat_gram: Int,
        @Part gambar: MultipartBody.Part,
        @Part("harga") harga: Int,
        @Part("kategori_id") kategori_id: Int,
    ) : AddProductResponse


}