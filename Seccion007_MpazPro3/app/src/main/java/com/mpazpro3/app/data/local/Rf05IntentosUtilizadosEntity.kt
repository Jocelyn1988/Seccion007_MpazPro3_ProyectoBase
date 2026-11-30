package com.mpazpro3.app.data.local

import androidx.room.Entity

@Entity(
    tableName = "rf05_intentos_utilizados",
    primaryKeys = ["estudianteId", "contenidoId"]
)
data class Rf05IntentosUtilizadosEntity(
    val estudianteId: String,
    val contenidoId: String,
    val intentosUtilizados: Int = 0
)