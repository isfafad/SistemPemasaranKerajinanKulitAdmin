package com.isfa.sistempemasarankerajinankulitadmin.data.response

import com.google.gson.annotations.SerializedName

data class GetCategoryFilterProductResponse(

    @field:SerializedName("meta")
    val meta: MetaGetAllProduct? = null,

    @field:SerializedName("results")
    val results: List<ResultsItemGetAllProduct?>? = null
)