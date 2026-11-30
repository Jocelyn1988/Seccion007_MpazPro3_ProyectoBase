package com.mpazpro3.app.ui.screen.estudiante

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.mpazpro3.app.viewmodel.MpazProViewModel
import kotlinx.coroutines.CancellationException

@Composable
fun MaterialScreen(
    navController: NavHostController,
    viewModel: MpazProViewModel
) {

    val contenidoId by viewModel.contenidoSeleccionadoId.collectAsState()
    val usuario by viewModel.usuarioActivo.collectAsState()
    val contenido = viewModel.contenidoPorId(contenidoId)
    val recursos = viewModel.recursosDe(contenidoId)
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

        val id = contenidoId
        val curso = usuario?.curso
        val estudianteId = usuario?.id

        try {

            if (
                !id.isNullOrBlank() &&
                !curso.isNullOrBlank() &&
                !estudianteId.isNullOrBlank()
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
            BarraSuperior(
                contenido?.asignatura?.etiqueta ?: "Material",
                navController
            )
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

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFE3F2FD),
                    contentColor = Color(0xFF1565C0)
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Información de intentos"
                        )

                        Text(
                            text = "Intentos de evaluación final",
                            style = MaterialTheme.typography.titleMedium
                        )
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
                                color = Color(0xFFC62828)
                            )
                        }

                        maxIntentos == null -> {

                            Text(
                                "Este contenido no tiene intentos asignados."
                            )
                        }

                        intentosUtilizados == null ||
                                intentosRestantes == null -> {

                            Text(
                                text = "No se pudieron recuperar los intentos utilizados.",
                                color = Color(0xFFC62828)
                            )
                        }

                        else -> {

                            Text(
                                text = "Máximo asignado: $maxIntentos"
                            )

                            Text(
                                text = "Intentos utilizados: $intentosUtilizados"
                            )

                            val colorIntentos = when (intentosRestantes) {
                                0 -> Color(0xFFC62828)
                                1 -> Color(0xFFEF6C00)
                                else -> Color(0xFF2E7D32)
                            }

                            Text(
                                text = "Intentos restantes: $intentosRestantes",
                                style = MaterialTheme.typography.titleLarge,
                                color = colorIntentos
                            )

                            if (intentosRestantes == 0) {

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {

                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = "Intentos agotados",
                                        tint = colorIntentos
                                    )

                                    Text(
                                        text = "Has agotado los intentos asignados por tu docente.",
                                        color = colorIntentos
                                    )
                                }

                            } else if (intentosRestantes == 1) {

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {

                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = "Último intento",
                                        tint = colorIntentos
                                    )

                                    Text(
                                        text = "Te queda tu último intento.",
                                        color = colorIntentos
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (recursos.isEmpty()) {

                Text(
                    "Todavía no hay material para este contenido.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            recursos.forEach { recurso ->

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {

                        Text(
                            recurso.titulo,
                            style = MaterialTheme.typography.headlineSmall
                        )

                        Text(
                            recurso.explicacion,
                            style = MaterialTheme.typography.bodyLarge
                        )

                        if (recurso.descripcionImagen != null) {

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .background(
                                        MaterialTheme.colorScheme.secondaryContainer,
                                        RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {

                                Text(
                                    recurso.descripcionImagen,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }

                        if (recurso.audioDisponible) {

                            OutlinedButton(
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {}
                            ) {

                                Text("Escuchar audio de apoyo")
                            }
                        }

                        Text(
                            "Ejemplo",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            recurso.ejemplo,
                            style = MaterialTheme.typography.bodyLarge
                        )

                        Text(
                            "Instrucciones",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            recurso.instrucciones,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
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

                    val id = contenidoId

                    if (id != null) {

                        viewModel.confirmarMaterialRevisado(
                            usuario?.id.orEmpty(),
                            id
                        )
                    }

                    navController.navigate(
                        Rutas.ESTUDIANTE_DESAFIOS
                    )
                }
            ) {

                Text(
                    text = when {
                        cargandoIntentos -> "Consultando intentos..."
                        errorIntentos -> "Intentos no disponibles"
                        intentosRestantes == null -> "Intentos no disponibles"
                        intentosRestantes == 0 -> "Intentos agotados"
                        else -> "¡Listo! Ir a los desafíos"
                    },
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}