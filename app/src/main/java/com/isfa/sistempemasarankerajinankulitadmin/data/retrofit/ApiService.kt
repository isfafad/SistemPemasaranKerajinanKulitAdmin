package com.isfa.sistempemasarankerajinankulitadmin.data.retrofit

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
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Streaming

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

    @GET("admin/getallproduct/filter/{id_category}")
    suspend fun getFilterCategoryProduct(
        @Header("Authorization") token: String,
        @Path("id_category") id_category: Int
    ): GetCategoryFilterProductResponse

    @GET("admin/category/product")
    suspend fun getCategoryProduct(
        @Header("Authorization") token: String,
    ) : GetCategoryProductResponse

    @Multipart
    @POST("admin/addproduct")
    suspend fun addProduct(
        @Header("Authorization") token: String,
        @Part("nama") nama: RequestBody,
        @Part("deskripsi") deskripsi: RequestBody,
        @Part("stok") stok: RequestBody,
        @Part("berat_gram") beratGram: RequestBody,
        @Part gambar: MultipartBody.Part,
        @Part("harga") harga: RequestBody,
        @Part("kategori_id") kategoriId: RequestBody
    ) : AddProductResponse

    @GET("admin/getupdateproduct/{id_product}")
    suspend fun getUpdateProduct(
        @Header("Authorization") token: String,
        @Path("id_product") id_product: Int,
    ) : GetUpdateProductResponse

    @Multipart
    @PUT("admin/updateproduct/{id_product}")
    suspend fun updateProduct(
        @Header("Authorization") token: String,
        @Path("id_product") idProduct: Int,
        @Part("nama") nama: RequestBody,
        @Part("deskripsi") deskripsi: RequestBody,
        @Part("stok") stok: RequestBody,
        @Part("berat_gram") beratGram: RequestBody,
        @Part gambar: MultipartBody.Part?,
        @Part("harga") harga: RequestBody,
        @Part("kategori_id") kategoriId: RequestBody
    ) : UpdateProductResponse

    @DELETE("admin/deleteproduct/{id_product}")
    suspend fun deleteProduct(
        @Header("Authorization") token: String,
        @Path("id_product") id_product: Int,
    ) : DeleteProductResponse

    @GET("admin/chat/history/{id_order}")
    suspend fun getChatMessages(
        @Header("Authorization") token: String,
        @Path("id_order") orderId: Int
    ): GetChatResponse

    @FormUrlEncoded
    @POST("admin/send/message/{id_order}")
    suspend fun sendChatMessage(
        @Header("Authorization") token: String,
        @Path("id_order") orderId: Int,
        @Field("message") message : String,
    ): SendChatResponse

    @GET("admin/getincoming/order")
    suspend fun getIncomingOrders(
        @Header("Authorization") token: String
    ): GetIncomingAllOrderResponse

    @GET("admin/getincoming/order/getproof/{id_order}")
    suspend fun getProofOfPayment(
        @Header("Authorization") token: String,
        @Path("id_order") orderId: Int,
    ): GetProofOfPaymentResponse

    @FormUrlEncoded
    @POST("admin/getincoming/order/confirmpayment/{id_order}")
    suspend fun confirmPayment(
        @Header("Authorization") token: String,
        @Path("id_order") orderId: Int,
        @Field("status") status: String
    ): ConfirmPaymentResponse

    @GET("admin/getincoming/order/getreceiptshipping/{id_order}")
    suspend fun getReceiptShipping(
        @Header("Authorization") token: String,
        @Path("id_order") orderId: Int
    ): GetReceiptShippingResponse

    @Multipart
    @POST("admin/getincoming/order/uploadreceiptshipping/{id_order}")
    suspend fun uploadReceiptShipping(
        @Header("Authorization") token: String,
        @Path("id_order") idOrder: Int,
        @Part("no_resi") noResi: RequestBody,
        @Part foto_resi: MultipartBody.Part
    ): UploadReceiptShippingResponse

    @GET("admin/getincoming/order/getgivestatus/{id_order}")
    suspend fun getOrderStatus(
        @Header("Authorization") token: String,
        @Path("id_order") orderId: Int
    ): GetOrderStatusResponse

    @FormUrlEncoded
    @POST("admin/getincoming/order/createstatus/{id_order}")
    suspend fun createOrderStatus(
        @Header("Authorization") token: String,
        @Path("id_order") orderId: Int,
        @Field("status") status: String
    ): CreateOrderStatusResponse

    @GET("admin/gethistory/order")
    suspend fun getOrderHistory(
        @Header("Authorization") token: String
    ): GetHistoryOrderResponse

    @GET("admin/gethistory/order/getreceipt/{id_history}")
    suspend fun getOneReceiptOrder(
        @Header("Authorization") token: String,
        @Path("id_history") idHistory: Int
    ): GetOneReceiptOrderResponse

    @GET("admin/livechat/history/{room_id}")
    suspend fun getLivechatHistory(
        @Header("Authorization") token: String,
        @Path("room_id") roomId: Int
    ): LivechatResponse

    @FormUrlEncoded
    @POST("admin/send/messagelivechat/{room_id}")
    suspend fun sendLivechatMessage(
        @Header("Authorization") token: String,
        @Path("room_id") roomId: Int,
        @Field("message") message : String,
    ): SendLivechatResponse

    @GET("admin/gethistory/order/pdf")
    @Streaming
    suspend fun downloadOrderHistoryPdf(
        @Header("Authorization") token: String
    ): Response<ResponseBody>

}