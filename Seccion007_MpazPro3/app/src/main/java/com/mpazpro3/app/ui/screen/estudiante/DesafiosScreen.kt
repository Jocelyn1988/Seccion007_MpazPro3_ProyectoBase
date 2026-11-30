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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.mpazpro3.app.viewmodel.MpazProViewModel
import kotlinx.coroutines.CancellationException

@Composable
fun DesafiosScreen(
    navController: NavHostController,
    viewModel: MpazProViewModel
) {

    val contenidoId by viewModel.contenidoSeleccionadoId.collectAsState()
    val usuario by viewModel.usuarioActivo.collectAsState()

    val desafios = remember(contenidoId) {
        viewModel.desafiosDe(contenidoId)
    }

    var indice by remember { mutableIntStateOf(0) }
    var resultado by remember { mutableStateOf<Boolean?>(null) }
    var respondido by remember { mutableStateOf(false) }

    val asignaciones by viewModel.asignaciones.collectAsState()
    val intentosRegistrados by viewModel.intentosUtilizados.collectAsState()

    var maxIntentos by remember(usuario?.id, contenidoId) {
        mutableStateOf<Int?>(null)
    }

    var cargandoIntentos by remember(usuario?.id, contenidoId) {
        mutableStateOf(true)
    }

    var errorIntentos by remember(usuario?.id, contenidoId) {
        mutableStateOf(false)
    }

    val clave = usuario?.id.orEmpty() to contenidoId.orEmpty()

    val intentosUtilizados = intentosRegistrados[clave]

    val intentosRestantes = maxIntentos?.let { maximo ->
        intentosUtilizados?.let { utilizados ->
            (maximo - utilizados).coerceAtLeast(0)
        }
    }

    LaunchedEffect(usuario, contenidoId, asignaciones) {

        cargandoIntentos = true
        errorIntentos = false
        maxIntentos = null

        val estudianteId = usuario?.id
        val curso = usuario?.curso
        val id = contenidoId

        try {

            if (
                !estudianteId.isNullOrBlank() &&
                !curso.isNullOrBlank() &&
                !id.isNullOrBlank()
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

    Scaffold(
        topBar = {
            BarraSuperior("Desafíos", navController)
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            if (desafios.isEmpty()) {

                Text(
                    "No hay desafíos para este contenido.",
                    style = MaterialTheme.typography.bodyLarge
                )

                return@Column
            }

            val actual = desafios[
                indice.coerceIn(0, desafios.lastIndex)
            ]

            Text(
                "Desafío ${indice + 1} de ${desafios.size} · ${actual.dificultad.etiqueta}",
                style = MaterialTheme.typography.labelLarge
            )

            Text(
                actual.enunciado,
                style = MaterialTheme.typography.headlineSmall
            )

            actual.alternativas.forEachIndexed { posicion, alternativa ->

                OutlinedButton(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    onClick = {

                        resultado = viewModel.responderDesafio(
                            usuario?.id.orEmpty(),
                            actual,
                            posicion
                        )

                        respondido = true
                    }
                ) {

                    Text(
                        alternativa.texto,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            if (respondido) {

                val texto = when (resultado) {
                    true -> "¡Correcto!"
                    false -> "Inténtalo de nuevo."
                    null -> "(Retroalimentación pendiente: implementar responderDesafio())"
                }

                Text(
                    texto,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {

                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    enabled = indice > 0,
                    onClick = {
                        indice--
                        respondido = false
                        resultado = null
                    }
                ) {

                    Text("Anterior")
                }

                Button(
                    modifier = Modifier.weight(1f),
                    enabled = indice < desafios.lastIndex,
                    onClick = {
                        indice++
                        respondido = false
                        resultado = null
                    }
                ) {

                    Text("Siguiente")
                }
            }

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

                maxIntentos == null -> {

                    Text(
                        text = "No tienes intentos asignados para esta evaluación.",
                        color = MaterialTheme.colorScheme.error
                    )
                }

                intentosUtilizados == null ||
                        intentosRestantes == null -> {

                    Text(
                        text = "No se pudieron recuperar los intentos utilizados.",
                        color = MaterialTheme.colorScheme.error
                    )
                }

                intentosRestantes == 0 -> {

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
                            color = Color(0xFFC62828)
                        )
                    }
                }

                intentosRestantes == 1 -> {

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
                            color = Color(0xFFEF6C00)
                        )
                    }
                }

                else -> {

                    Text(
                        text = "Intentos restantes: $intentosRestantes",
                        color = Color(0xFF2E7D32)
                    )
                }
            }

            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = !cargandoIntentos &&
                        !errorIntentos &&
                        (intentosRestantes ?: 0) > 0,
                onClick = {

                    navController.navigate(
                        Rutas.ESTUDIANTE_EVALUACION
                    )
                }
            ) {

                Text(
                    text = when {
                        cargandoIntentos -> "Consultando intentos..."
                        errorIntentos -> "Intentos no disponibles"
                        intentosRestantes == null -> "Intentos no disponibles"
                        intentosRestantes == 0 -> "Intentos agotados"
                        else -> "Ir a la evaluación final"
                    },
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}