package com.niteshdigital.cookgenius.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.niteshdigital.cookgenius.repositorys.DensityRepository

class DensityViewModelFactory(private val repository: DensityRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DensityViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DensityViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
