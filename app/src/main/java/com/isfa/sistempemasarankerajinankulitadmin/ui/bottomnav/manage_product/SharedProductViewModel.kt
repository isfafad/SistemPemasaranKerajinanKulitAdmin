package com.isfa.sistempemasarankerajinankulitadmin.ui.bottomnav.manage_product

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel


class SharedProductViewModel : ViewModel() {
    private val _selectedCategoryId = MutableLiveData<Int?>()
    val selectedCategoryId: LiveData<Int?> = _selectedCategoryId

    fun setCategoryId(categoryId: Int?) {
        _selectedCategoryId.value = categoryId
    }

    fun clearCategoryId() {
        _selectedCategoryId.value = null
    }
}