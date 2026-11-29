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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * ViewModel único, compartido por todas las pantallas (se crea una sola vez en AppNavigation).
 */
class MpazProViewModel(
    private val rf05Repository: Rf05IntentosRepository
) : ViewModel() {

    // =====================================================================
    // Autenticación
    // =====================================================================

    private val _usuarioActivo = MutableStateFlow<Usuario?>(null)
    val usuarioActivo: StateFlow<Usuario?> = _usuarioActivo.asStateFlow()

    private val _errorLogin = MutableStateFlow<String?>(null)
    val errorLogin: StateFlow<String?> = _errorLogin.asStateFlow()

    fun login(usuario: String, clave: String): Boolean {
        _errorLogin.value = "Login sin implementar — ver TODO(equipo) en MpazProViewModel.login()."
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

    // =====================================================================
    // Datos compartidos y selección
    // =====================================================================

    private val _contenidos = MutableStateFlow(MockData.contenidos)
    val contenidos: StateFlow<List<Contenido>> = _contenidos.asStateFlow()

    private val _recursos = MutableStateFlow(MockData.recursos)
    private val _actividades = MutableStateFlow(MockData.actividades)

    private val _asignaciones = MutableStateFlow(MockData.asignaciones)
    val asignaciones: StateFlow<List<Asignacion>> = _asignaciones.asStateFlow()

    private val _estadoAsignacion = MutableStateFlow<EstadoAsignacion>(EstadoAsignacion.Inicial)
    val estadoAsignacion: StateFlow<EstadoAsignacion> = _estadoAsignacion.asStateFlow()

    private val _estadoEvaluacion = MutableStateFlow<EstadoAsignacion>(EstadoAsignacion.Inicial)
    val estadoEvaluacion: StateFlow<EstadoAsignacion> = _estadoEvaluacion.asStateFlow()

    private val _estudiantes = MutableStateFlow(MockData.estudiantes)
    val estudiantes: StateFlow<List<Estudiante>> = _estudiantes.asStateFlow()

    private val _seguimientos = MutableStateFlow(MockData.seguimientos)
    val seguimientos: StateFlow<List<SeguimientoAvance>> = _seguimientos.asStateFlow()

    private val _informes = MutableStateFlow<List<InformeDocente>>(emptyList())
    val informes: StateFlow<List<InformeDocente>> = _informes.asStateFlow()

    private val _contenidoSeleccionadoId = MutableStateFlow<String?>(null)
    val contenidoSeleccionadoId: StateFlow<String?> = _contenidoSeleccionadoId.asStateFlow()

    private val _estudianteSeleccionadoId = MutableStateFlow<String?>(null)
    val estudianteSeleccionadoId: StateFlow<String?> = _estudianteSeleccionadoId.asStateFlow()

    fun limpiarEstadoAsignacion() {
        _estadoAsignacion.value = EstadoAsignacion.Inicial
    }

    fun limpiarEstadoEvaluacion() {
        _estadoEvaluacion.value = EstadoAsignacion.Inicial
    }

    fun seleccionarContenido(id: String?) {
        _contenidoSeleccionadoId.value = id
        sincronizarMaximosDesdeRoom()
    }

    fun seleccionarEstudiante(id: String?) {
        _estudianteSeleccionadoId.value = id
        sincronizarMaximosDesdeRoom()
    }

    private fun sincronizarMaximosDesdeRoom(cursoForzado: String? = null) {
        val curso = cursoForzado
            ?: _usuarioActivo.value?.curso
            ?: _estudiantes.value.find { it.id == _estudianteSeleccionadoId.value }?.curso
        if (curso.isNullOrBlank()) return

        viewModelScope.launch {
            val entidades = rf05Repository.observarPorCurso(curso).first()
            if (entidades.isEmpty()) return@launch

            val actual = _asignaciones.value.toMutableList()
            for (entidad in entidades) {
                val idx = actual.indexOfFirst {
                    it.curso == entidad.curso && it.contenidoId == entidad.contenidoId
                }
                if (idx != -1) {
                    actual[idx] = actual[idx].copy(maxIntentosEvaluacion = entidad.maxIntentos)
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

    fun contenidoPorId(id: String?): Contenido? = _contenidos.value.find { it.id == id }

    fun estudiantePorId(id: String?): Estudiante? = _estudiantes.value.find { it.id == id }

    fun recursosDe(contenidoId: String?): List<RecursoDidactico> =
        _recursos.value.filter { it.contenidoId == contenidoId }

    fun actividadPorId(id: String): Actividad? = _actividades.value.find { it.id == id }

    // =====================================================================
    // Módulo "Autorización de contenidos (UTP)"
    // =====================================================================

    fun contenidosFiltrados(asignatura: Asignatura?, estado: EstadoAprobacion?): List<Contenido> =
        _contenidos.value

    fun aprobarContenido(contenidoId: String, observacion: String) {
        // Sin implementar todavía.
    }

    fun rechazarContenido(contenidoId: String, observacion: String) {
        // Sin implementar todavía.
    }

    // =====================================================================
    // Módulo "Planificación docente"
    // =====================================================================

    fun contenidosDisponiblesParaAsignar(): List<Contenido> = _contenidos.value

    fun asignarYGuardar(
        curso: String,
        contenidoIds: List<String>,
        maxIntentos: Int
    ) {
        viewModelScope.launch {
            _estadoAsignacion.value = EstadoAsignacion.Guardando

            val cursoLimpio = curso.trim()
            val idsLimpios = contenidoIds.map { it.trim() }.filter { it.isNotEmpty() }.distinct()

            if (cursoLimpio.isEmpty()) {
                _estadoAsignacion.value = EstadoAsignacion.Error("Debes ingresar o seleccionar un curso.")
                return@launch
            }
            if (idsLimpios.isEmpty()) {
                _estadoAsignacion.value = EstadoAsignacion.Error("Debes seleccionar al menos un contenido válido.")
                return@launch
            }
            if (maxIntentos !in 1..10) {
                _estadoAsignacion.value = EstadoAsignacion.Error("El máximo de intentos debe estar entre 1 y 10.")
                return@launch
            }

            for (id in idsLimpios) {
                val contenido = contenidoPorId(id)
                if (contenido == null) {
                    _estadoAsignacion.value = EstadoAsignacion.Error("El contenido $id no existe.")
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
                        it.curso == cursoLimpio && it.contenidoId == contenidoId
                    }
                    if (idx != -1) {
                        listaActual[idx] = listaActual[idx].copy(maxIntentosEvaluacion = maxIntentos)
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
            } catch (e: Exception) {
                _estadoAsignacion.value = EstadoAsignacion.Error(
                    e.message ?: "No se pudo guardar la asignación en Room."
                )
            }
        }
    }

    fun asignarAlCurso(curso: String, contenidoIds: List<String>, maxIntentos: Int) {
        asignarYGuardar(curso, contenidoIds, maxIntentos)
    }

    suspend fun obtenerMaximoPersistido(curso: String, contenidoId: String): Int? {
        val registroRoom = rf05Repository.observarUno(curso, contenidoId).first()
        if (registroRoom != null) {
            return registroRoom.maxIntentos
        }
        return _asignaciones.value.find { it.curso == curso && it.contenidoId == contenidoId }
            ?.maxIntentosEvaluacion
    }

    fun asignacionesDelCurso(curso: String): List<Asignacion> = _asignaciones.value

    fun progresoGeneral(estudianteId: String): Float = 0f

    fun descargarResultados(curso: String) {
        // Sin implementar todavía.
    }

    // =====================================================================
    // Módulo "Informe pedagógico"
    // =====================================================================

    fun informeDe(estudianteId: String?): InformeDocente? =
        _informes.value.find { it.estudianteId == estudianteId }

    fun generarInforme(estudianteId: String) {
        // Sin implementar todavía.
    }

    fun validarInforme(informeId: String) {
        // Sin implementar todavía.
    }

    // =====================================================================
    // Módulo "Experiencia del estudiante"
    // =====================================================================

    fun contenidosDelEstudiante(usuario: Usuario?): List<Contenido> = _contenidos.value

    fun progreso(estudianteId: String, contenidoId: String): Float = 0f

    fun confirmarMaterialRevisado(estudianteId: String, contenidoId: String) {
        // Sin implementar todavía.
    }

    fun desafiosDe(contenidoId: String?): List<Actividad> = _actividades.value

    fun responderDesafio(estudianteId: String, actividad: Actividad, alternativa: Int): Boolean? = null

    fun evaluacionFinalDe(contenidoId: String?): List<Actividad> {
        if (contenidoId.isNullOrBlank()) return emptyList()
        return _actividades.value
            .filter { it.contenidoId == contenidoId && it.esEvaluacionFinal }
            .sortedBy { it.orden }
    }

    private fun obtenerCursoEstudiante(estudianteId: String): String? {
        val desdeLista = _estudiantes.value.find { it.id == estudianteId }?.curso
        if (!desdeLista.isNullOrBlank()) return desdeLista.trim()

        val usuario = _usuarioActivo.value
        if (usuario != null && usuario.id == estudianteId && !usuario.curso.isNullOrBlank()) {
            return usuario.curso.trim()
        }
        return null
    }

    suspend fun calcularIntentosRestantesSuspend(
        estudianteId: String,
        contenidoId: String
    ): Int? {
        if (estudianteId.isBlank() || contenidoId.isBlank()) return null

        val curso = obtenerCursoEstudiante(estudianteId)
        val maxIntentos = if (!curso.isNullOrBlank()) {
            rf05Repository.observarUno(curso, contenidoId).first()?.maxIntentos
                ?: _asignaciones.value.find {
                    it.curso.equals(curso, ignoreCase = true) &&
                            it.contenidoId.equals(contenidoId, ignoreCase = true)
                }?.maxIntentosEvaluacion
        } else {
            _asignaciones.value.find {
                it.contenidoId.equals(contenidoId, ignoreCase = true)
            }?.maxIntentosEvaluacion
        } ?: return null

        val usados = _seguimientos.value.find {
            it.estudianteId == estudianteId && it.contenidoId == contenidoId
        }?.intentosEvaluacionUsados ?: 0

        return (maxIntentos - usados).coerceAtLeast(0)
    }

    fun intentosRestantes(estudianteId: String, contenidoId: String): Int? {
        if (estudianteId.isBlank() || contenidoId.isBlank()) return null

        val curso = obtenerCursoEstudiante(estudianteId)
        if (!curso.isNullOrBlank()) {
            sincronizarMaximosDesdeRoom(curso)
        }

        val asignacion = _asignaciones.value.find {
            it.contenidoId.equals(contenidoId, ignoreCase = true) &&
                    (curso.isNullOrBlank() || it.curso.equals(curso, ignoreCase = true))
        } ?: _asignaciones.value.find {
            it.contenidoId.equals(contenidoId, ignoreCase = true)
        }

        val maxIntentos = asignacion?.maxIntentosEvaluacion ?: return null

        val seguimiento = _seguimientos.value.find {
            it.estudianteId == estudianteId && it.contenidoId == contenidoId
        }
        val usados = seguimiento?.intentosEvaluacionUsados ?: 0

        return (maxIntentos - usados).coerceAtLeast(0)
    }

    fun enviarEvaluacion(estudianteId: String, contenidoId: String, respuestas: Map<String, Int>) {
        if (estudianteId.isBlank() || contenidoId.isBlank() || respuestas.isEmpty()) {
            _estadoEvaluacion.value = EstadoAsignacion.Error("Faltan datos o respuestas para enviar.")
            return
        }

        viewModelScope.launch {
            _estadoEvaluacion.value = EstadoAsignacion.Guardando

            val curso = obtenerCursoEstudiante(estudianteId)
            val maxIntentos = if (!curso.isNullOrBlank()) {
                rf05Repository.observarUno(curso, contenidoId).first()?.maxIntentos
                    ?: _asignaciones.value.find {
                        it.curso.equals(curso, ignoreCase = true) &&
                                it.contenidoId.equals(contenidoId, ignoreCase = true)
                    }?.maxIntentosEvaluacion
            } else {
                _asignaciones.value.find {
                    it.contenidoId.equals(contenidoId, ignoreCase = true)
                }?.maxIntentosEvaluacion
            }

            if (maxIntentos == null) {
                _estadoEvaluacion.value = EstadoAsignacion.Error("Este contenido no tiene intentos asignados.")
                return@launch
            }

            val listaActual = _seguimientos.value.toMutableList()
            val indice = listaActual.indexOfFirst {
                it.estudianteId == estudianteId && it.contenidoId == contenidoId
            }
            val seguimientoActual = if (indice != -1) listaActual[indice] else null
            val usados = seguimientoActual?.intentosEvaluacionUsados ?: 0
            val restantesPrevios = (maxIntentos - usados).coerceAtLeast(0)

            if (restantesPrevios <= 0) {
                _estadoEvaluacion.value = EstadoAsignacion.Error(
                    "Ya no te quedan intentos disponibles ($usados/$maxIntentos)."
                )
                return@launch
            }

            val numeroIntento = usados + 1

            val nuevasRespuestas = respuestas.map { (actividadId, alternativaElegida) ->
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

            val seguimientoActualizado = if (seguimientoActual != null) {
                seguimientoActual.copy(
                    respuestas = seguimientoActual.respuestas + nuevasRespuestas,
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

            val restantesAhora = (maxIntentos - numeroIntento).coerceAtLeast(0)
            _estadoEvaluacion.value = EstadoAsignacion.Exito(
                "Evaluación enviada (intento $numeroIntento de $maxIntentos). Te quedan $restantesAhora."
            )
        }
    }

    fun respuestasDe(estudianteId: String, contenidoId: String): List<RespuestaEstudiante> =
        _seguimientos.value
            .find { it.estudianteId == estudianteId && it.contenidoId == contenidoId }
            ?.respuestas
            .orEmpty()
}