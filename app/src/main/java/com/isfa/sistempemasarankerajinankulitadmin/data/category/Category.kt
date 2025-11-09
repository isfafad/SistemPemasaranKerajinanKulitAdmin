package com.isfa.sistempemasarankerajinankulituser.data.category

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Category (
    val catagory_name: String,
    val photo: Int,
) : Parcelable