package com.metehanyusan.bibliyofili.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.metehanyusan.bibliyofili.repository.KitapRepository

class KitapViewModelFactory(private val repository: KitapRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(KitapViewModel::class.java)) {
            return KitapViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
