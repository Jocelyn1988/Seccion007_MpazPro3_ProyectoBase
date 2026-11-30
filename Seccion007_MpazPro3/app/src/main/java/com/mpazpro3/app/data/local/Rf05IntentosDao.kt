package com.mpazpro3.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class Rf05IntentosDao {

    @Query("SELECT * FROM rf05_intentos WHERE curso = :curso")
    abstract fun observarPorCurso(
        curso: String
    ): Flow<List<Rf05IntentosEntity>>

    @Query("""
        SELECT * FROM rf05_intentos
        WHERE curso = :curso
        AND contenidoId = :contenidoId
        LIMIT 1
    """)
    abstract fun observarUno(
        curso: String,
        contenidoId: String
    ): Flow<Rf05IntentosEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun guardarUno(
        valor: Rf05IntentosEntity
    )

    @Transaction
    open suspend fun guardarVarios(
        valores: List<Rf05IntentosEntity>
    ) {
        valores.forEach { guardarUno(it) }
    }

    @Query("""
        SELECT intentosUtilizados
        FROM rf05_intentos_utilizados
        WHERE estudianteId = :estudianteId
        AND contenidoId = :contenidoId
        LIMIT 1
    """)
    abstract suspend fun obtenerIntentosUtilizados(
        estudianteId: String,
        contenidoId: String
    ): Int?

    @Query("""
        SELECT maxIntentos
        FROM rf05_intentos
        WHERE curso = :curso
        AND contenidoId = :contenidoId
        LIMIT 1
    """)
    abstract suspend fun obtenerMaximoAsignado(
        curso: String,
        contenidoId: String
    ): Int?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun guardarIntentosUtilizados(
        valor: Rf05IntentosUtilizadosEntity
    )

    @Transaction
    open suspend fun registrarIntento(
        curso: String,
        estudianteId: String,
        contenidoId: String
    ): Boolean {

        val maxIntentos = obtenerMaximoAsignado(
            curso,
            contenidoId
        ) ?: return false

        val utilizados = obtenerIntentosUtilizados(
            estudianteId,
            contenidoId
        ) ?: 0

        if (utilizados >= maxIntentos) {
            return false
        }

        guardarIntentosUtilizados(
            Rf05IntentosUtilizadosEntity(
                estudianteId = estudianteId,
                contenidoId = contenidoId,
                intentosUtilizados = utilizados + 1
            )
        )

        return true
    }
}