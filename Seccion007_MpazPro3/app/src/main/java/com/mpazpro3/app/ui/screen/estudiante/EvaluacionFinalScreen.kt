package com.mpazpro3.app.ui.screen.estudiante

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.mpazpro3.app.navigation.Rutas
import com.mpazpro3.app.ui.components.BarraSuperior
import com.mpazpro3.app.viewmodel.EstadoAsignacion
import com.mpazpro3.app.viewmodel.MpazProViewModel
import kotlinx.coroutines.CancellationException

@Composable
<<<<<<< Updated upstream
fun EvaluacionFinalScreen(
    navController: NavHostController,
    viewModel: MpazProViewModel
) {

    val contenidoId by viewModel.contenidoSeleccionadoId.collectAsState()
    val usuario by viewModel.usuarioActivo.collectAsState()

    val estudianteId = usuario?.id.orEmpty()

    val preguntas = remember(contenidoId) {
        viewModel.evaluacionFinalDe(contenidoId)
    }

    val asignaciones by viewModel.asignaciones.collectAsState()
    val intentosRegistrados by viewModel.intentosUtilizados.collectAsState()
    val estadoEvaluacion by viewModel.estadoEvaluacion.collectAsState()

    var maxIntentos by remember(estudianteId, contenidoId) {
        mutableStateOf<Int?>(null)
    }

    var cargandoIntentos by remember(estudianteId, contenidoId) {
        mutableStateOf(true)
    }

    var errorIntentos by remember(estudianteId, contenidoId) {
        mutableStateOf(false)
    }

    var respuestas by remember(estudianteId, contenidoId) {
        mutableStateOf(mapOf<String, Int>())
    }

    var envioSolicitado by remember(estudianteId, contenidoId) {
        mutableStateOf(false)
    }

    val clave = estudianteId to contenidoId.orEmpty()

    val intentosUtilizados = intentosRegistrados[clave]

    val intentos = maxIntentos?.let { maximo ->
        intentosUtilizados?.let { utilizados ->
            (maximo - utilizados).coerceAtLeast(0)
        }
    }

    val guardando =
        estadoEvaluacion == EstadoAsignacion.Guardando

    LaunchedEffect(estudianteId, contenidoId) {
        viewModel.limpiarEstadoEvaluacion()
    }

    LaunchedEffect(usuario, contenidoId, asignaciones) {

        cargandoIntentos = true
        errorIntentos = false
        maxIntentos = null

        val id = contenidoId
        val curso = usuario?.curso

        try {

            if (
                estudianteId.isNotBlank() &&
                !id.isNullOrBlank() &&
                !curso.isNullOrBlank()
            ) {

                maxIntentos = viewModel.obtenerMaximoPersistido(
                    curso = curso.trim(),
                    contenidoId = id
                )

                if (maxIntentos != null) {

                    viewModel.calcularIntentosRestantesSuspend(
                        estudianteId = estudianteId,
                        contenidoId = id
                    )
                }
            }

        } catch (e: CancellationException) {
            throw e

        } catch (_: Exception) {
            errorIntentos = true

        } finally {
            cargandoIntentos = false
        }
    }

    LaunchedEffect(estadoEvaluacion, envioSolicitado) {

        if (envioSolicitado) {

            when (estadoEvaluacion) {

                is EstadoAsignacion.Exito -> {

                    envioSolicitado = false

                    viewModel.limpiarEstadoEvaluacion()

                    navController.navigate(
                        Rutas.ESTUDIANTE_REVISION
                    )
                }

                is EstadoAsignacion.Error -> {
                    envioSolicitado = false
                }

                else -> Unit
            }
        }
    }

    Scaffold(
        topBar = {
            BarraSuperior(
                "Evaluación final",
                navController
            )
        }
    ) { padding ->
=======
fun EvaluacionFinalScreen(navController: NavHostController, viewModel: MpazProViewModel) {
    val contenidoSeleccionado by viewModel.contenidoSeleccionadoId.collectAsState()
    val usuario by viewModel.usuarioActivo.collectAsState()
    val asignaciones by viewModel.asignaciones.collectAsState()
    val seguimientos by viewModel.seguimientos.collectAsState()

    val estudianteId = usuario?.id.takeUnless { it.isNullOrBlank() } ?: "EST-001"
    val cursoEstudiante = usuario?.curso.takeUnless { it.isNullOrBlank() } ?: "3° básico A"

    val contenidoId = contenidoSeleccionado.takeUnless { it.isNullOrBlank() }
        ?: asignaciones.firstOrNull { it.curso == cursoEstudiante }?.contenidoId
        ?: asignaciones.firstOrNull()?.contenidoId
        ?: "C2"

    LaunchedEffect(contenidoSeleccionado, contenidoId) {
        if (contenidoSeleccionado != contenidoId) {
            viewModel.seleccionarContenido(contenidoId)
        }
    }

    val preguntas = remember(contenidoId) { viewModel.evaluacionFinalDe(contenidoId) }
    val intentos = remember(estudianteId, contenidoId, asignaciones, seguimientos) {
        viewModel.intentosRestantes(estudianteId, contenidoId)
    }

    var respuestas by remember(contenidoId) { mutableStateOf(mapOf<String, Int>()) }
>>>>>>> Stashed changes

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
<<<<<<< Updated upstream

            when {

                cargandoIntentos -> {

                    Text(
                        "Consultando intentos disponibles..."
                    )
                }

                errorIntentos -> {

                    Text(
                        text = "No se pudieron consultar los intentos.",
                        color = MaterialTheme.colorScheme.error
                    )
                }

                intentos == null -> {

                    Text(
                        text = "No tienes intentos disponibles para esta evaluación.",
                        color = MaterialTheme.colorScheme.error
                    )
                }

                intentos == 0 -> {

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Intentos agotados",
                            tint = Color(0xFFC62828)
                        )

                        Text(
                            text = "Has agotado los intentos de la evaluación final.",
                            color = Color(0xFFC62828),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }

                intentos == 1 -> {

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Último intento",
                            tint = Color(0xFFEF6C00)
                        )

                        Text(
                            text = "Te queda tu último intento.",
                            color = Color(0xFFEF6C00),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }

                else -> {

                    Text(
                        text = "Intentos restantes: $intentos",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF2E7D32)
                    )
                }
            }

            preguntas.forEachIndexed { numero, pregunta ->

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        Text(
                            "${numero + 1}. ${pregunta.enunciado}",
                            style = MaterialTheme.typography.titleMedium
                        )

                        pregunta.alternativas.forEachIndexed {
                                posicion, alternativa ->

                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {

=======
            Text(
                text = if (intentos == null) {
                    "Intentos restantes: sin asignar"
                } else {
                    "Intentos restantes: $intentos"
                },
                style = MaterialTheme.typography.titleMedium
            )

            preguntas.forEachIndexed { numero, pregunta ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "${numero + 1}. ${pregunta.enunciado}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        pregunta.alternativas.forEachIndexed { posicion, alternativa ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
>>>>>>> Stashed changes
                                RadioButton(
                                    selected = respuestas[pregunta.id] == posicion,
                                    enabled = !guardando && !envioSolicitado,
                                    onClick = {

                                        respuestas = respuestas +
                                                (pregunta.id to posicion)
                                    }
                                )

                                Text(
                                    alternativa.texto,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                    }
                }
            }

            val estadoActual = estadoEvaluacion

            if (estadoActual is EstadoAsignacion.Error) {

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Error de evaluación",
                        tint = MaterialTheme.colorScheme.error
                    )

                    Text(
                        text = estadoActual.mensaje,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            if (guardando) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    CircularProgressIndicator()

                    Text(
                        text = "Registrando intento...",
                        modifier = Modifier.padding(start = 12.dp)
                    )
                }
            }

            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
<<<<<<< Updated upstream
                enabled = respuestas.size == preguntas.size &&
                        preguntas.isNotEmpty() &&
                        !cargandoIntentos &&
                        !errorIntentos &&
                        !guardando &&
                        !envioSolicitado &&
                        (intentos ?: 0) > 0,
                onClick = {

                    envioSolicitado = true

                    viewModel.enviarEvaluacion(
                        estudianteId,
                        contenidoId.orEmpty(),
                        respuestas
                    )
                }
            ) {

                Text(
                    text = when {
                        guardando -> "Enviando evaluación..."
                        cargandoIntentos -> "Consultando intentos..."
                        errorIntentos -> "Intentos no disponibles"
                        intentos == null -> "Intentos no disponibles"
                        intentos == 0 -> "Intentos agotados"
                        else -> "Enviar evaluación"
                    },
                    style = MaterialTheme.typography.titleMedium
                )
=======
                enabled = respuestas.size == preguntas.size && preguntas.isNotEmpty() && (intentos ?: 0) > 0,
                onClick = {
                    viewModel.enviarEvaluacion(estudianteId, contenidoId, respuestas)
                    navController.navigate(Rutas.ESTUDIANTE_REVISION)
                }
            ) {
                Text("Enviar evaluación", style = MaterialTheme.typography.titleMedium)
>>>>>>> Stashed changes
            }
        }
    }
}