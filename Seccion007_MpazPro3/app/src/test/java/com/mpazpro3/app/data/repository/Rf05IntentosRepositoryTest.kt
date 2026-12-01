package com.mpazpro3.app.data.repository

import com.mpazpro3.app.data.local.Rf05IntentosDao
import com.mpazpro3.app.data.local.Rf05IntentosEntity
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class Rf05IntentosRepositoryTest {

    private lateinit var dao: Rf05IntentosDao
    private lateinit var repository: Rf05IntentosRepository

    @Before
    fun configurar() {
        dao = mockk()
        repository = Rf05IntentosRepository(dao)
    }

    @Test
    fun observarPorCursoDevuelveAsignaciones() = runTest {
        val asignaciones = listOf(
            Rf05IntentosEntity("C1", "AS1", 3),
            Rf05IntentosEntity("C1", "AS2", 5)
        )

        every {
            dao.observarPorCurso("C1")
        } returns flowOf(asignaciones)

        val resultado = repository.observarPorCurso("C1").first()

        assertEquals(asignaciones, resultado)

        verify(exactly = 1) {
            dao.observarPorCurso("C1")
        }
    }

    @Test
    fun observarUnoDevuelveAsignacion() = runTest {
        val asignacion = Rf05IntentosEntity("C1", "AS1", 3)

        every {
            dao.observarUno("C1", "AS1")
        } returns flowOf(asignacion)

        val resultado = repository.observarUno("C1", "AS1").first()

        assertEquals(asignacion, resultado)

        verify(exactly = 1) {
            dao.observarUno("C1", "AS1")
        }
    }

    @Test
    fun guardarMaximoDeIntentos() = runTest {
        val esperado = listOf(
            Rf05IntentosEntity("C1", "AS1", 4),
            Rf05IntentosEntity("C1", "AS2", 4)
        )

        coEvery {
            dao.guardarVarios(any())
        } returns Unit

        repository.guardar(
            curso = "C1",
            contenidoIds = listOf("AS1", "AS2"),
            maxIntentos = 4
        )

        coVerify(exactly = 1) {
            dao.guardarVarios(esperado)
        }
    }

    @Test
    fun guardarEliminaContenidosDuplicados() = runTest {
        val esperado = listOf(
            Rf05IntentosEntity("C1", "AS1", 3),
            Rf05IntentosEntity("C1", "AS2", 3)
        )

        coEvery {
            dao.guardarVarios(any())
        } returns Unit

        repository.guardar(
            curso = "C1",
            contenidoIds = listOf("AS1", "AS1", "AS2"),
            maxIntentos = 3
        )

        coVerify(exactly = 1) {
            dao.guardarVarios(esperado)
        }
    }

    @Test
    fun obtenerIntentosUtilizadosDevuelveCantidad() = runTest {
        coEvery {
            dao.obtenerIntentosUtilizados("E1", "AS1")
        } returns 2

        val resultado = repository.obtenerIntentosUtilizados(
            "E1",
            "AS1"
        )

        assertEquals(2, resultado)
    }

    @Test
    fun obtenerIntentosUtilizadosSinRegistroDevuelveCero() = runTest {
        coEvery {
            dao.obtenerIntentosUtilizados("E1", "AS1")
        } returns null

        val resultado = repository.obtenerIntentosUtilizados(
            "E1",
            "AS1"
        )

        assertEquals(0, resultado)
    }

    @Test
    fun obtenerMaximoAsignadoDevuelveCantidad() = runTest {
        coEvery {
            dao.obtenerMaximoAsignado("C1", "AS1")
        } returns 5

        val resultado = repository.obtenerMaximoAsignado(
            "C1",
            "AS1"
        )

        assertEquals(5, resultado)
    }

    @Test
    fun obtenerMaximoAsignadoSinRegistroDevuelveNull() = runTest {
        coEvery {
            dao.obtenerMaximoAsignado("C1", "AS1")
        } returns null

        val resultado = repository.obtenerMaximoAsignado(
            "C1",
            "AS1"
        )

        assertNull(resultado)
    }

    @Test
    fun registrarIntentoDisponibleDevuelveTrue() = runTest {
        coEvery {
            dao.registrarIntento("C1", "E1", "AS1")
        } returns true

        val resultado = repository.registrarIntento(
            "C1",
            "E1",
            "AS1"
        )

        assertTrue(resultado)

        coVerify(exactly = 1) {
            dao.registrarIntento("C1", "E1", "AS1")
        }
    }

    @Test
    fun registrarIntentoRechazadoDevuelveFalse() = runTest {
        coEvery {
            dao.registrarIntento("C1", "E1", "AS1")
        } returns false

        val resultado = repository.registrarIntento(
            "C1",
            "E1",
            "AS1"
        )

        assertFalse(resultado)

        coVerify(exactly = 1) {
            dao.registrarIntento("C1", "E1", "AS1")
        }
    }
}
