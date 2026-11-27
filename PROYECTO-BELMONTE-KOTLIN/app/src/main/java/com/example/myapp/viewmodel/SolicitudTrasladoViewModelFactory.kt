package com.example.myapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.myapp.data.remote.RetrofitClient
import com.example.myapp.data.repository.SolicitudTrasladoRepository

class SolicitudTrasladoViewModelFactory : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(
                SolicitudTrasladoViewModel::class.java
            )
        ) {
            val repository = SolicitudTrasladoRepository(RetrofitClient.api)

            @Suppress("UNCHECKED_CAST")
            return SolicitudTrasladoViewModel(repository) as T
        }

        throw IllegalArgumentException(
            "ViewModel desconocido: ${modelClass.name}"
        )
    }
}
