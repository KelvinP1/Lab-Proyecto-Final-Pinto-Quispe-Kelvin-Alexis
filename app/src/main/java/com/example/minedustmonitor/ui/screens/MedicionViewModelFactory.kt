package com.example.minedustmonitor.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.minedustmonitor.data.repository.MedicionRepository

class MedicionViewModelFactory(
    private val repository: MedicionRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MedicionViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MedicionViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}