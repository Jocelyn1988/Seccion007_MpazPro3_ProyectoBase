package com.mpazpro3.app.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.mpazpro3.app.data.local.Rf05Database
import com.mpazpro3.app.data.repository.Rf05IntentosRepository

class MpazProViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MpazProViewModel::class.java)) {
            val baseDatos = Rf05Database.obtener(context)
            val repositorio = Rf05IntentosRepository(baseDatos.intentosDao())
            return MpazProViewModel(repositorio) as T
        }
        throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    }
}