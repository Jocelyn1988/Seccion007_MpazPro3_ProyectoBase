package com.mpazpro3.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mpazpro3.app.data.MockData
import com.mpazpro3.app.data.repository.Rf05IntentosRepository
import com.mpazpro3.app.model.Actividad
import com.mpazpro3.app.model.Asignacion
import com.mpazpro3.app.model.Asignatura
import com.mpazpro3.app.model.Contenido
import com.mpazpro3.app.model.EstadoAprobacion
import com.mpazpro3.app.model.EstadoAvance
import com.mpazpro3.app.model.Estudiante
import com.mpazpro3.app.model.InformeDocente
import com.mpazpro3.app.model.Perfil
import com.mpazpro3.app.model.RecursoDidactico
import com.mpazpro3.app.model.RespuestaEstudiante
import com.mpazpro3.app.model.SeguimientoAvance
import com.mpazpro3.app.model.Usuario
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MpazProViewModel(
    private val rf05Repository: Rf05IntentosRepository
) : ViewModel() {

    private val _usuarioActivo = MutableStateFlow<Usuario?>(null)
    val usuarioActivo: StateFlow<Usuario?> = _usuarioActivo.asStateFlow()

    private val _errorLogin = MutableStateFlow<String?>(null)
    val errorLogin: StateFlow<String?> = _errorLogin.asStateFlow()

    fun login(usuario: String, clave: String): Boolean {
        _errorLogin.value =
            "Login sin implementar — ver TODO(equipo) en MpazProViewModel.login()."
        return false
    }

    fun entrarModoDesarrollo(perfil: Perfil) {
        val usuario = MockData.usuarios.first { it.perfil == perfil }
        _usuarioActivo.value = usuario
        _errorLogin.value = null
        sincronizarMaximosDesdeRoom(usuario.curso)
    }

    fun logout() {
        _usuarioActivo.value = null
        _errorLogin.value = null
        _contenidoSeleccionadoId.value = null
        _estudianteSeleccionadoId.value = null
    }

    private val _contenidos = MutableStateFlow(MockData.contenidos)
    val contenidos: StateFlow<List<Contenido>> = _contenidos.asStateFlow()

    private val _recursos = MutableStateFlow(MockData.recursos)

    private val _actividades = MutableStateFlow(MockData.actividades)

    private val _asignaciones = MutableStateFlow(MockData.asignaciones)
    val asignaciones: StateFlow<List<Asignacion>> = _asignaciones.asStateFlow()

    private val _estadoAsignacion =
        MutableStateFlow<EstadoAsignacion>(EstadoAsignacion.Inicial)

    val estadoAsignacion: StateFlow<EstadoAsignacion> =
        _estadoAsignacion.asStateFlow()

    private val _estadoEvaluacion =
        MutableStateFlow<EstadoAsignacion>(EstadoAsignacion.Inicial)

    val estadoEvaluacion: StateFlow<EstadoAsignacion> =
        _estadoEvaluacion.asStateFlow()

    private val _estudiantes = MutableStateFlow(MockData.estudiantes)
    val estudiantes: StateFlow<List<Estudiante>> = _estudiantes.asStateFlow()

    private val _seguimientos = MutableStateFlow(MockData.seguimientos)

    val seguimientos: StateFlow<List<SeguimientoAvance>> =
        _seguimientos.asStateFlow()

    private val _intentosUtilizados =
        MutableStateFlow<Map<Pair<String, String>, Int>>(emptyMap())

    val intentosUtilizados: StateFlow<Map<Pair<String, String>, Int>> =
        _intentosUtilizados.asStateFlow()

    private val _informes =
        MutableStateFlow<List<InformeDocente>>(emptyList())

    val informes: StateFlow<List<InformeDocente>> =
        _informes.asStateFlow()

    private val _contenidoSeleccionadoId =
        MutableStateFlow<String?>(null)

    val contenidoSeleccionadoId: StateFlow<String?> =
        _contenidoSeleccionadoId.asStateFlow()

    private val _estudianteSeleccionadoId =
        MutableStateFlow<String?>(null)

    val estudianteSeleccionadoId: StateFlow<String?> =
        _estudianteSeleccionadoId.asStateFlow()

    fun limpiarEstadoAsignacion() {
        _estadoAsignacion.value = EstadoAsignacion.Inicial
    }

    fun limpiarEstadoEvaluacion() {
        if (_estadoEvaluacion.value != EstadoAsignacion.Guardando) {
            _estadoEvaluacion.value = EstadoAsignacion.Inicial
        }
    }

    fun seleccionarContenido(id: String?) {
        _contenidoSeleccionadoId.value = id

        sincronizarMaximosDesdeRoom()

        val usuario = _usuarioActivo.value

        if (usuario != null && !id.isNullOrBlank()) {
            sincronizarIntentosUtilizados(usuario.id, id)
        }
    }

    fun seleccionarEstudiante(id: String?) {
        _estudianteSeleccionadoId.value = id
        sincronizarMaximosDesdeRoom()
    }

    private fun sincronizarMaximosDesdeRoom(
        cursoForzado: String? = null
    ) {
        val curso = cursoForzado
            ?: _usuarioActivo.value?.curso
            ?: _estudiantes.value.find {
                it.id == _estudianteSeleccionadoId.value
            }?.curso

        if (curso.isNullOrBlank()) return

        viewModelScope.launch {
            val entidades = rf05Repository
                .observarPorCurso(curso)
                .first()

            if (entidades.isEmpty()) return@launch

            val actual = _asignaciones.value.toMutableList()

            for (entidad in entidades) {
                val idx = actual.indexOfFirst {
                    it.curso == entidad.curso &&
                            it.contenidoId == entidad.contenidoId
                }

                if (idx != -1) {
                    actual[idx] = actual[idx].copy(
                        maxIntentosEvaluacion = entidad.maxIntentos
                    )
                } else {
                    actual.add(
                        Asignacion(
                            id = "RF05_${entidad.curso}_${entidad.contenidoId}",
                            curso = entidad.curso,
                            contenidoId = entidad.contenidoId,
                            maxIntentosEvaluacion = entidad.maxIntentos
                        )
                    )
                }
            }

            _asignaciones.value = actual
        }
    }

    fun contenidoPorId(id: String?): Contenido? =
        _contenidos.value.find { it.id == id }

    fun estudiantePorId(id: String?): Estudiante? =
        _estudiantes.value.find { it.id == id }

    fun recursosDe(contenidoId: String?): List<RecursoDidactico> =
        _recursos.value.filter { it.contenidoId == contenidoId }

    fun actividadPorId(id: String): Actividad? =
        _actividades.value.find { it.id == id }

    fun contenidosFiltrados(
        asignatura: Asignatura?,
        estado: EstadoAprobacion?
    ): List<Contenido> = _contenidos.value

    fun aprobarContenido(
        contenidoId: String,
        observacion: String
    ) {
    }

    fun rechazarContenido(
        contenidoId: String,
        observacion: String
    ) {
    }

    fun contenidosDisponiblesParaAsignar(): List<Contenido> =
        _contenidos.value

    fun asignarYGuardar(
        curso: String,
        contenidoIds: List<String>,
        maxIntentos: Int
    ) {
        viewModelScope.launch {

            _estadoAsignacion.value = EstadoAsignacion.Guardando

            val cursoLimpio = curso.trim()

            val idsLimpios = contenidoIds
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinct()

            if (cursoLimpio.isEmpty()) {
                _estadoAsignacion.value = EstadoAsignacion.Error(
                    "Debes ingresar o seleccionar un curso."
                )
                return@launch
            }

            if (idsLimpios.isEmpty()) {
                _estadoAsignacion.value = EstadoAsignacion.Error(
                    "Debes seleccionar al menos un contenido válido."
                )
                return@launch
            }

            if (maxIntentos !in 1..10) {
                _estadoAsignacion.value = EstadoAsignacion.Error(
                    "El máximo de intentos debe estar entre 1 y 10."
                )
                return@launch
            }

            for (id in idsLimpios) {

                val contenido = contenidoPorId(id)

                if (contenido == null) {
                    _estadoAsignacion.value = EstadoAsignacion.Error(
                        "El contenido $id no existe."
                    )
                    return@launch
                }

                if (contenido.estado != EstadoAprobacion.APROBADO) {
                    _estadoAsignacion.value = EstadoAsignacion.Error(
                        "El contenido ${contenido.objetivoAprendizaje.ifBlank { id }} no está aprobado."
                    )
                    return@launch
                }
            }

            try {
                rf05Repository.guardar(
                    curso = cursoLimpio,
                    contenidoIds = idsLimpios,
                    maxIntentos = maxIntentos
                )

                val listaActual = _asignaciones.value.toMutableList()

                for (contenidoId in idsLimpios) {

                    val idx = listaActual.indexOfFirst {
                        it.curso == cursoLimpio &&
                                it.contenidoId == contenidoId
                    }

                    if (idx != -1) {
                        listaActual[idx] = listaActual[idx].copy(
                            maxIntentosEvaluacion = maxIntentos
                        )
                    } else {
                        listaActual.add(
                            Asignacion(
                                id = "AS_${System.currentTimeMillis()}_$contenidoId",
                                curso = cursoLimpio,
                                contenidoId = contenidoId,
                                maxIntentosEvaluacion = maxIntentos
                            )
                        )
                    }
                }

                _asignaciones.value = listaActual

                _estadoAsignacion.value = EstadoAsignacion.Exito(
                    "Asignación guardada correctamente (${idsLimpios.size})."
                )

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _estadoAsignacion.value = EstadoAsignacion.Error(
                    e.message ?: "No se pudo guardar la asignación en Room."
                )
            }
        }
    }

    fun asignarAlCurso(
        curso: String,
        contenidoIds: List<String>,
        maxIntentos: Int
    ) {
        asignarYGuardar(curso, contenidoIds, maxIntentos)
    }

    suspend fun obtenerMaximoPersistido(
        curso: String,
        contenidoId: String
    ): Int? {

        val registroRoom = rf05Repository.obtenerMaximoAsignado(
            curso,
            contenidoId
        )

        if (registroRoom != null) {
            return registroRoom
        }

        return _asignaciones.value.find {
            it.curso == curso &&
                    it.contenidoId == contenidoId
        }?.maxIntentosEvaluacion
    }

    fun asignacionesDelCurso(curso: String): List<Asignacion> =
        _asignaciones.value

    fun progresoGeneral(estudianteId: String): Float = 0f

    fun descargarResultados(curso: String) {
    }

    fun informeDe(estudianteId: String?): InformeDocente? =
        _informes.value.find { it.estudianteId == estudianteId }

    fun generarInforme(estudianteId: String) {
    }

    fun validarInforme(informeId: String) {
    }

    fun contenidosDelEstudiante(usuario: Usuario?): List<Contenido> =
        _contenidos.value

    fun progreso(
        estudianteId: String,
        contenidoId: String
    ): Float = 0f

    fun confirmarMaterialRevisado(
        estudianteId: String,
        contenidoId: String
    ) {
    }

    fun desafiosDe(contenidoId: String?): List<Actividad> =
        _actividades.value

    fun responderDesafio(
        estudianteId: String,
        actividad: Actividad,
        alternativa: Int
    ): Boolean? = null

    fun evaluacionFinalDe(contenidoId: String?): List<Actividad> {

        if (contenidoId.isNullOrBlank()) {
            return emptyList()
        }

        return _actividades.value
            .filter {
                it.contenidoId == contenidoId &&
                        it.esEvaluacionFinal
            }
            .sortedBy { it.orden }
    }

    private fun obtenerCursoEstudiante(
        estudianteId: String
    ): String? {

        val desdeLista = _estudiantes.value.find {
            it.id == estudianteId
        }?.curso

        if (!desdeLista.isNullOrBlank()) {
            return desdeLista.trim()
        }

        val usuario = _usuarioActivo.value

        if (
            usuario != null &&
            usuario.id == estudianteId &&
            !usuario.curso.isNullOrBlank()
        ) {
            return usuario.curso.trim()
        }

        return null
    }

    fun sincronizarIntentosUtilizados(
        estudianteId: String,
        contenidoId: String
    ) {

        if (estudianteId.isBlank() || contenidoId.isBlank()) {
            return
        }

        viewModelScope.launch {

            try {
                val utilizados =
                    rf05Repository.obtenerIntentosUtilizados(
                        estudianteId,
                        contenidoId
                    )

                val clave = estudianteId to contenidoId

                _intentosUtilizados.value =
                    _intentosUtilizados.value + (clave to utilizados)

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val clave = estudianteId to contenidoId

                _intentosUtilizados.value =
                    _intentosUtilizados.value - clave
            }
        }
    }

    suspend fun calcularIntentosRestantesSuspend(
        estudianteId: String,
        contenidoId: String
    ): Int? {

        if (estudianteId.isBlank() || contenidoId.isBlank()) {
            return null
        }

        val curso = obtenerCursoEstudiante(estudianteId)
            ?: return null

        val maxIntentos = obtenerMaximoPersistido(
            curso,
            contenidoId
        ) ?: return null

        val usados = rf05Repository.obtenerIntentosUtilizados(
            estudianteId,
            contenidoId
        )

        val clave = estudianteId to contenidoId

        _intentosUtilizados.value =
            _intentosUtilizados.value + (clave to usados)

        return (maxIntentos - usados).coerceAtLeast(0)
    }

    fun intentosRestantes(
        estudianteId: String,
        contenidoId: String
    ): Int? {

        if (estudianteId.isBlank() || contenidoId.isBlank()) {
            return null
        }

        val curso = obtenerCursoEstudiante(estudianteId)
            ?: return null

        val asignacion = _asignaciones.value.find {
            it.contenidoId.equals(
                contenidoId,
                ignoreCase = true
            ) &&
                    it.curso.equals(
                        curso,
                        ignoreCase = true
                    )
        } ?: return null

        val maxIntentos = asignacion.maxIntentosEvaluacion

        val clave = estudianteId to contenidoId

        val usados = _intentosUtilizados.value[clave]
            ?: return null

        return (maxIntentos - usados).coerceAtLeast(0)
    }

    fun enviarEvaluacion(
        estudianteId: String,
        contenidoId: String,
        respuestas: Map<String, Int>
    ) {

        if (_estadoEvaluacion.value == EstadoAsignacion.Guardando) {
            return
        }

        if (
            estudianteId.isBlank() ||
            contenidoId.isBlank() ||
            respuestas.isEmpty()
        ) {
            _estadoEvaluacion.value = EstadoAsignacion.Error(
                "Faltan datos o respuestas para enviar."
            )
            return
        }

        _estadoEvaluacion.value = EstadoAsignacion.Guardando

        viewModelScope.launch {

            try {

                val curso = obtenerCursoEstudiante(estudianteId)

                if (curso.isNullOrBlank()) {
                    _estadoEvaluacion.value = EstadoAsignacion.Error(
                        "No se pudo identificar el curso del estudiante."
                    )
                    return@launch
                }

                val maxIntentos = obtenerMaximoPersistido(
                    curso,
                    contenidoId
                )

                if (maxIntentos == null || maxIntentos < 1) {
                    _estadoEvaluacion.value = EstadoAsignacion.Error(
                        "Este contenido no tiene intentos asignados."
                    )
                    return@launch
                }

                val maximoEnRoom =
                    rf05Repository.obtenerMaximoAsignado(
                        curso,
                        contenidoId
                    )

                if (maximoEnRoom == null) {
                    rf05Repository.guardar(
                        curso = curso,
                        contenidoIds = listOf(contenidoId),
                        maxIntentos = maxIntentos
                    )
                }

                val registrado = rf05Repository.registrarIntento(
                    curso = curso,
                    estudianteId = estudianteId,
                    contenidoId = contenidoId
                )

                val numeroIntento =
                    rf05Repository.obtenerIntentosUtilizados(
                        estudianteId,
                        contenidoId
                    )

                val clave = estudianteId to contenidoId

                _intentosUtilizados.value =
                    _intentosUtilizados.value +
                            (clave to numeroIntento)

                if (!registrado) {
                    _estadoEvaluacion.value = EstadoAsignacion.Error(
                        "No tienes intentos disponibles para esta evaluación."
                    )
                    return@launch
                }

                val listaActual =
                    _seguimientos.value.toMutableList()

                val indice = listaActual.indexOfFirst {
                    it.estudianteId == estudianteId &&
                            it.contenidoId == contenidoId
                }

                val seguimientoActual =
                    if (indice != -1) {
                        listaActual[indice]
                    } else {
                        null
                    }

                val nuevasRespuestas = respuestas.map {
                        (actividadId, alternativaElegida) ->

                    val actividad = actividadPorId(actividadId)

                    val correcta = actividad?.let {
                        alternativaElegida in it.alternativas.indices &&
                                it.alternativas[alternativaElegida].esCorrecta
                    } ?: false

                    RespuestaEstudiante(
                        actividadId = actividadId,
                        alternativaElegida = alternativaElegida,
                        esCorrecta = correcta,
                        numeroIntento = numeroIntento
                    )
                }

                val seguimientoActualizado =
                    if (seguimientoActual != null) {

                        seguimientoActual.copy(
                            respuestas =
                                seguimientoActual.respuestas +
                                        nuevasRespuestas,
                            intentosEvaluacionUsados = numeroIntento,
                            estado = EstadoAvance.FINALIZADO
                        )

                    } else {

                        SeguimientoAvance(
                            estudianteId = estudianteId,
                            contenidoId = contenidoId,
                            respuestas = nuevasRespuestas,
                            intentosEvaluacionUsados = numeroIntento,
                            estado = EstadoAvance.FINALIZADO
                        )
                    }

                if (indice != -1) {
                    listaActual[indice] = seguimientoActualizado
                } else {
                    listaActual.add(seguimientoActualizado)
                }

                _seguimientos.value = listaActual

                val maximoActual =
                    rf05Repository.obtenerMaximoAsignado(
                        curso,
                        contenidoId
                    ) ?: maxIntentos

                val restantesAhora =
                    (maximoActual - numeroIntento).coerceAtLeast(0)

                _estadoEvaluacion.value = EstadoAsignacion.Exito(
                    "Evaluación enviada (intento $numeroIntento de $maximoActual). Te quedan $restantesAhora."
                )

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {

                _estadoEvaluacion.value = EstadoAsignacion.Error(
                    e.message ?: "No se pudo registrar el intento de evaluación."
                )
            }
        }
    }

    fun respuestasDe(
        estudianteId: String,
        contenidoId: String
    ): List<RespuestaEstudiante> =
        _seguimientos.value
            .find {
                it.estudianteId == estudianteId &&
                        it.contenidoId == contenidoId
            }
            ?.respuestas
            .orEmpty()
}