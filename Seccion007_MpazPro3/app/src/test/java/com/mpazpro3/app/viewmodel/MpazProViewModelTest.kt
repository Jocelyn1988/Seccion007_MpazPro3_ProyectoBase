package com.mpazpro3.app.viewmodel

import com.mpazpro3.app.data.MockData
import com.mpazpro3.app.data.local.Rf05IntentosEntity
import com.mpazpro3.app.data.repository.Rf05IntentosRepository
import com.mpazpro3.app.model.EstadoAprobacion
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MpazProViewModelTest {

    private lateinit var repository: Rf05IntentosRepository
    private lateinit var viewModel: MpazProViewModel

    private val dispatcher = StandardTestDispatcher()

    private val contenidoAprobado = MockData.contenidos.first {
        it.estado == EstadoAprobacion.APROBADO
    }

    private val estudiante = MockData.estudiantes.first()

    private val curso = estudiante.curso.trim()
    private val estudianteId = estudiante.id
    private val contenidoId = contenidoAprobado.id

    @Before
    fun configurar() {
        Dispatchers.setMain(dispatcher)
        repository = mockk()
        viewModel = MpazProViewModel(repository)
    }

    @After
    fun finalizar() {
        Dispatchers.resetMain()
    }

    @Test
    fun rechazarAsignacionConCeroIntentos() = runTest {
        viewModel.asignarAlCurso(curso, listOf(contenidoId), 0)

        advanceUntilIdle()

        assertTrue(
            viewModel.estadoAsignacion.value is EstadoAsignacion.Error
        )

        coVerify(exactly = 0) {
            repository.guardar(any(), any(), any())
        }
    }

    @Test
    fun rechazarAsignacionConOnceIntentos() = runTest {
        viewModel.asignarAlCurso(curso, listOf(contenidoId), 11)

        advanceUntilIdle()

        assertTrue(
            viewModel.estadoAsignacion.value is EstadoAsignacion.Error
        )

        coVerify(exactly = 0) {
            repository.guardar(any(), any(), any())
        }
    }

    @Test
    fun rechazarContenidoNoAprobado() = runTest {
        val contenido = MockData.contenidos.first {
            it.estado != EstadoAprobacion.APROBADO
        }

        viewModel.asignarAlCurso(curso, listOf(contenido.id), 3)

        advanceUntilIdle()

        assertTrue(
            viewModel.estadoAsignacion.value is EstadoAsignacion.Error
        )

        coVerify(exactly = 0) {
            repository.guardar(any(), any(), any())
        }
    }

    @Test
    fun rechazarContenidoInexistente() = runTest {
        viewModel.asignarAlCurso(
            curso,
            listOf("CONTENIDO_INEXISTENTE"),
            3
        )

        advanceUntilIdle()

        assertTrue(
            viewModel.estadoAsignacion.value is EstadoAsignacion.Error
        )

        coVerify(exactly = 0) {
            repository.guardar(any(), any(), any())
        }
    }

    @Test
    fun rechazarAsignacionSinCurso() = runTest {
        viewModel.asignarAlCurso("", listOf(contenidoId), 3)

        advanceUntilIdle()

        assertTrue(
            viewModel.estadoAsignacion.value is EstadoAsignacion.Error
        )

        coVerify(exactly = 0) {
            repository.guardar(any(), any(), any())
        }
    }

    @Test
    fun rechazarAsignacionSinContenidos() = runTest {
        viewModel.asignarAlCurso(curso, emptyList(), 3)

        advanceUntilIdle()

        assertTrue(
            viewModel.estadoAsignacion.value is EstadoAsignacion.Error
        )

        coVerify(exactly = 0) {
            repository.guardar(any(), any(), any())
        }
    }

    @Test
    fun asignarMaximoCorrectamente() = runTest {
        coEvery {
            repository.guardar(curso, listOf(contenidoId), 5)
        } just Runs

        viewModel.asignarAlCurso(curso, listOf(contenidoId), 5)

        advanceUntilIdle()

        assertTrue(
            viewModel.estadoAsignacion.value is EstadoAsignacion.Exito
        )

        val asignacion = viewModel.asignaciones.value.first {
            it.curso == curso && it.contenidoId == contenidoId
        }

        assertEquals(5, asignacion.maxIntentosEvaluacion)

        coVerify(exactly = 1) {
            repository.guardar(curso, listOf(contenidoId), 5)
        }
    }

    @Test
    fun informarErrorAlGuardarAsignacion() = runTest {
        coEvery {
            repository.guardar(any(), any(), any())
        } throws IllegalStateException("Error de almacenamiento")

        viewModel.asignarAlCurso(curso, listOf(contenidoId), 3)

        advanceUntilIdle()

        assertTrue(
            viewModel.estadoAsignacion.value is EstadoAsignacion.Error
        )
    }

    @Test
    fun obtenerMaximoPersistidoCorrectamente() = runTest {
        coEvery {
            repository.obtenerMaximoAsignado(curso, contenidoId)
        } returns 5

        val resultado = viewModel.obtenerMaximoPersistido(
            curso,
            contenidoId
        )

        assertEquals(5, resultado)
    }

    @Test
    fun calcularIntentosRestantesCorrectamente() = runTest {
        coEvery {
            repository.obtenerMaximoAsignado(curso, contenidoId)
        } returns 5

        coEvery {
            repository.obtenerIntentosUtilizados(estudianteId, contenidoId)
        } returns 2

        val resultado = viewModel.calcularIntentosRestantesSuspend(
            estudianteId,
            contenidoId
        )

        assertEquals(3, resultado)

        assertEquals(
            2,
            viewModel.intentosUtilizados.value[estudianteId to contenidoId]
        )
    }

    @Test
    fun evitarIntentosRestantesNegativos() = runTest {
        coEvery {
            repository.obtenerMaximoAsignado(curso, contenidoId)
        } returns 2

        coEvery {
            repository.obtenerIntentosUtilizados(estudianteId, contenidoId)
        } returns 4

        val resultado = viewModel.calcularIntentosRestantesSuspend(
            estudianteId,
            contenidoId
        )

        assertEquals(0, resultado)
    }

    @Test
    fun enviarEvaluacionCorrectamente() = runTest {
        val pregunta = MockData.actividades.first {
            it.esEvaluacionFinal
        }

        val idEvaluacion = pregunta.contenidoId

        coEvery {
            repository.obtenerMaximoAsignado(curso, idEvaluacion)
        } returns 3

        coEvery {
            repository.registrarIntento(curso, estudianteId, idEvaluacion)
        } returns true

        coEvery {
            repository.obtenerIntentosUtilizados(estudianteId, idEvaluacion)
        } returns 1

        viewModel.enviarEvaluacion(
            estudianteId,
            idEvaluacion,
            mapOf(pregunta.id to 0)
        )

        advanceUntilIdle()

        assertTrue(
            viewModel.estadoEvaluacion.value is EstadoAsignacion.Exito
        )

        assertEquals(
            1,
            viewModel.intentosUtilizados.value[estudianteId to idEvaluacion]
        )

        coVerify(exactly = 1) {
            repository.registrarIntento(curso, estudianteId, idEvaluacion)
        }
    }

    @Test
    fun rechazarEvaluacionSinIntentosDisponibles() = runTest {
        coEvery {
            repository.obtenerMaximoAsignado(curso, contenidoId)
        } returns 2

        coEvery {
            repository.registrarIntento(curso, estudianteId, contenidoId)
        } returns false

        coEvery {
            repository.obtenerIntentosUtilizados(estudianteId, contenidoId)
        } returns 2

        val respuestasAnteriores = viewModel.respuestasDe(
            estudianteId,
            contenidoId
        )

        viewModel.enviarEvaluacion(
            estudianteId,
            contenidoId,
            mapOf("P1" to 0)
        )

        advanceUntilIdle()

        assertTrue(
            viewModel.estadoEvaluacion.value is EstadoAsignacion.Error
        )

        assertEquals(
            2,
            viewModel.intentosUtilizados.value[estudianteId to contenidoId]
        )

        assertEquals(
            respuestasAnteriores,
            viewModel.respuestasDe(estudianteId, contenidoId)
        )
    }

    @Test
    fun rechazarEvaluacionSinRespuestas() = runTest {
        viewModel.enviarEvaluacion(
            estudianteId,
            contenidoId,
            emptyMap()
        )

        advanceUntilIdle()

        assertTrue(
            viewModel.estadoEvaluacion.value is EstadoAsignacion.Error
        )

        coVerify(exactly = 0) {
            repository.registrarIntento(any(), any(), any())
        }
    }

    @Test
    fun actualizarIntentosAlAumentarMaximo() = runTest {
        coEvery {
            repository.obtenerMaximoAsignado(curso, contenidoId)
        } returnsMany listOf(2, 5)

        coEvery {
            repository.obtenerIntentosUtilizados(estudianteId, contenidoId)
        } returns 2

        val antes = viewModel.calcularIntentosRestantesSuspend(
            estudianteId,
            contenidoId
        )

        val despues = viewModel.calcularIntentosRestantesSuspend(
            estudianteId,
            contenidoId
        )

        assertEquals(0, antes)
        assertEquals(3, despues)
    }

    @Test
    fun informarErrorAlRegistrarEvaluacion() = runTest {
        coEvery {
            repository.obtenerMaximoAsignado(curso, contenidoId)
        } returns 3

        coEvery {
            repository.registrarIntento(curso, estudianteId, contenidoId)
        } throws IllegalStateException("Error de almacenamiento")

        viewModel.enviarEvaluacion(
            estudianteId,
            contenidoId,
            mapOf("P1" to 0)
        )

        advanceUntilIdle()

        assertTrue(
            viewModel.estadoEvaluacion.value is EstadoAsignacion.Error
        )
    }

    @Test
    fun aceptarMinimoDeUnIntento() = runTest {
        coEvery {
            repository.guardar(curso, listOf(contenidoId), 1)
        } just Runs

        viewModel.asignarAlCurso(curso, listOf(contenidoId), 1)

        advanceUntilIdle()

        assertTrue(
            viewModel.estadoAsignacion.value is EstadoAsignacion.Exito
        )

        coVerify(exactly = 1) {
            repository.guardar(curso, listOf(contenidoId), 1)
        }
    }

    @Test
    fun aceptarMaximoDeDiezIntentos() = runTest {
        coEvery {
            repository.guardar(curso, listOf(contenidoId), 10)
        } just Runs

        viewModel.asignarAlCurso(curso, listOf(contenidoId), 10)

        advanceUntilIdle()

        assertTrue(
            viewModel.estadoAsignacion.value is EstadoAsignacion.Exito
        )

        coVerify(exactly = 1) {
            repository.guardar(curso, listOf(contenidoId), 10)
        }
    }

    @Test
    fun sincronizarIntentosUtilizadosCorrectamente() = runTest {
        coEvery {
            repository.obtenerIntentosUtilizados(estudianteId, contenidoId)
        } returns 3

        viewModel.sincronizarIntentosUtilizados(estudianteId, contenidoId)

        advanceUntilIdle()

        assertEquals(
            3,
            viewModel.intentosUtilizados.value[estudianteId to contenidoId]
        )
    }

    @Test
    fun consultarIntentosRestantesCorrectamente() = runTest {
        coEvery {
            repository.guardar(curso, listOf(contenidoId), 5)
        } just Runs

        coEvery {
            repository.obtenerIntentosUtilizados(estudianteId, contenidoId)
        } returns 2

        viewModel.asignarAlCurso(curso, listOf(contenidoId), 5)

        advanceUntilIdle()

        viewModel.sincronizarIntentosUtilizados(estudianteId, contenidoId)

        advanceUntilIdle()

        assertEquals(
            3,
            viewModel.intentosRestantes(estudianteId, contenidoId)
        )
    }

    @Test
    fun consultarIntentosAgotados() = runTest {
        coEvery {
            repository.guardar(curso, listOf(contenidoId), 2)
        } just Runs

        coEvery {
            repository.obtenerIntentosUtilizados(estudianteId, contenidoId)
        } returns 2

        viewModel.asignarAlCurso(curso, listOf(contenidoId), 2)

        advanceUntilIdle()

        viewModel.sincronizarIntentosUtilizados(estudianteId, contenidoId)

        advanceUntilIdle()

        assertEquals(
            0,
            viewModel.intentosRestantes(estudianteId, contenidoId)
        )
    }

    @Test
    fun sincronizarMaximoDesdeRoom() = runTest {
        every {
            repository.observarPorCurso(curso)
        } returns flowOf(
            listOf(Rf05IntentosEntity(curso, contenidoId, 8))
        )

        viewModel.seleccionarEstudiante(estudianteId)

        advanceUntilIdle()

        val asignacion = viewModel.asignaciones.value.first {
            it.curso == curso && it.contenidoId == contenidoId
        }

        assertEquals(8, asignacion.maxIntentosEvaluacion)

        verify(exactly = 1) {
            repository.observarPorCurso(curso)
        }
    }

    @Test
    fun conservarAsignacionesCuandoRoomEstaVacio() = runTest {
        val asignacionesAnteriores = viewModel.asignaciones.value.toList()

        every {
            repository.observarPorCurso(curso)
        } returns flowOf(emptyList())

        viewModel.seleccionarEstudiante(estudianteId)

        advanceUntilIdle()

        assertEquals(
            asignacionesAnteriores,
            viewModel.asignaciones.value
        )

        verify(exactly = 1) {
            repository.observarPorCurso(curso)
        }
    }

    @Test
    fun recuperarMaximoDesdeAsignacionExistente() = runTest {
        val asignacion = viewModel.asignaciones.value.first()

        coEvery {
            repository.obtenerMaximoAsignado(
                asignacion.curso,
                asignacion.contenidoId
            )
        } returns null

        val resultado = viewModel.obtenerMaximoPersistido(
            asignacion.curso,
            asignacion.contenidoId
        )

        assertEquals(asignacion.maxIntentosEvaluacion, resultado)
    }

    @Test
    fun devolverNuloCuandoNoExisteAsignacion() = runTest {
        coEvery {
            repository.obtenerMaximoAsignado(
                curso,
                "CONTENIDO_INEXISTENTE"
            )
        } returns null

        val resultado = viewModel.obtenerMaximoPersistido(
            curso,
            "CONTENIDO_INEXISTENTE"
        )

        assertNull(resultado)
    }

    @Test
    fun consultarIntentosConEstudianteInvalido() = runTest {
        assertNull(
            viewModel.intentosRestantes("", contenidoId)
        )

        assertNull(
            viewModel.calcularIntentosRestantesSuspend("", contenidoId)
        )
    }

    @Test
    fun consultarIntentosConContenidoInvalido() = runTest {
        assertNull(
            viewModel.intentosRestantes(estudianteId, "")
        )

        assertNull(
            viewModel.calcularIntentosRestantesSuspend(estudianteId, "")
        )
    }

    @Test
    fun consultarIntentosDeEstudianteInexistente() = runTest {
        assertNull(
            viewModel.intentosRestantes(
                "ESTUDIANTE_INEXISTENTE",
                contenidoId
            )
        )

        assertNull(
            viewModel.calcularIntentosRestantesSuspend(
                "ESTUDIANTE_INEXISTENTE",
                contenidoId
            )
        )
    }

    @Test
    fun manejarErrorAlSincronizarIntentosUtilizados() = runTest {
        coEvery {
            repository.obtenerIntentosUtilizados(estudianteId, contenidoId)
        } returns 2

        viewModel.sincronizarIntentosUtilizados(estudianteId, contenidoId)

        advanceUntilIdle()

        assertEquals(
            2,
            viewModel.intentosUtilizados.value[estudianteId to contenidoId]
        )

        coEvery {
            repository.obtenerIntentosUtilizados(estudianteId, contenidoId)
        } throws IllegalStateException("Error de almacenamiento")

        viewModel.sincronizarIntentosUtilizados(estudianteId, contenidoId)

        advanceUntilIdle()

        assertNull(
            viewModel.intentosUtilizados.value[estudianteId to contenidoId]
        )
    }

    @Test
    fun limpiarEstadoDeAsignacion() = runTest {
        viewModel.asignarAlCurso(curso, listOf(contenidoId), 0)

        advanceUntilIdle()

        assertTrue(
            viewModel.estadoAsignacion.value is EstadoAsignacion.Error
        )

        viewModel.limpiarEstadoAsignacion()

        assertTrue(
            viewModel.estadoAsignacion.value is EstadoAsignacion.Inicial
        )
    }

    @Test
    fun limpiarEstadoDeEvaluacion() = runTest {
        viewModel.enviarEvaluacion(
            estudianteId,
            contenidoId,
            emptyMap()
        )

        advanceUntilIdle()

        assertTrue(
            viewModel.estadoEvaluacion.value is EstadoAsignacion.Error
        )

        viewModel.limpiarEstadoEvaluacion()

        assertTrue(
            viewModel.estadoEvaluacion.value is EstadoAsignacion.Inicial
        )
    }
}