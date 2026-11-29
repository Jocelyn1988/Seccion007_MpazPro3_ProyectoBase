package com.mpazpro3.app.viewmodel

sealed class EstadoAsignacion {
    data object Inicial : EstadoAsignacion()
    data object Guardando : EstadoAsignacion()
    data class Exito(val mensaje: String) : EstadoAsignacion()
    data class Error(val mensaje: String) : EstadoAsignacion()
}