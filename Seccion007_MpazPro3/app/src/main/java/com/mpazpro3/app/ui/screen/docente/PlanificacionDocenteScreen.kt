package com.mpazpro3.app.ui.screen.docente

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.mpazpro3.app.ui.components.BarraSuperior
import com.mpazpro3.app.viewmodel.EstadoAsignacion
import com.mpazpro3.app.viewmodel.MpazProViewModel
<<<<<<< Updated upstream
import com.mpazpro3.app.viewmodel.EstadoAsignacion
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.ui.platform.LocalContext
import com.mpazpro3.app.util.NativeFeedbackHelper
import androidx.compose.runtime.DisposableEffect

/**
 * Módulo de planificación docente (RF-05).
+ *
+ * Permite visualizar los objetivos de aprendizaje,
+ * asignar los aprobados por UTP y definir el máximo
+ * de intentos de la evaluación final.
+ *
+ * Incluye validaciones visuales, animaciones y mensajes
+ * de confirmación o error informados por el ViewModel.
 */
@Composable
fun PlanificacionDocenteScreen(
    navController: NavHostController,
    viewModel: MpazProViewModel
) {

    // Contexto para utilizar recursos nativos de Android.
    val context = LocalContext.current

    // Estados proporcionados por el ViewModel.
    val estadoAsignacion by viewModel.estadoAsignacion.collectAsState()
    val usuario by viewModel.usuarioActivo.collectAsState()
    val todos by viewModel.contenidos.collectAsState()
=======

@Composable
fun PlanificacionDocenteScreen(navController: NavHostController, viewModel: MpazProViewModel) {
    val usuario by viewModel.usuarioActivo.collectAsState()
    val todos by viewModel.contenidos.collectAsState()
    val estadoAsignacion by viewModel.estadoAsignacion.collectAsState()
    val disponibles = remember(todos) { viewModel.contenidosDisponiblesParaAsignar() }
>>>>>>> Stashed changes

    val disponibles = remember(todos) {
        viewModel.contenidosDisponiblesParaAsignar()
    }

    // Estados locales de la pantalla.
    var seleccionados by remember { mutableStateOf(setOf<String>()) }
    var maxIntentos by remember { mutableIntStateOf(0) }
<<<<<<< Updated upstream
=======

    LaunchedEffect(estadoAsignacion) {
        if (estadoAsignacion is EstadoAsignacion.Exito) {
            seleccionados = emptySet()
        }
    }
>>>>>>> Stashed changes

    // Validar que todos los objetivos seleccionados
    // estén aprobados por UTP.
    val todosAprobados = seleccionados.isNotEmpty() &&
            seleccionados.all { id ->
                disponibles.any { contenido ->
                    contenido.id == id &&
                            contenido.estado.etiqueta == "Aprobado por UTP"
                }
            }

    // Gestionar el resultado de la asignación y el feedback nativo.
    // Limpiar el resultado al abandonar la pantalla.
    DisposableEffect(Unit) {
        onDispose {
            if (viewModel.estadoAsignacion.value != EstadoAsignacion.Guardando) {
                viewModel.limpiarEstadoAsignacion()
            }
        }
    }

    // Gestionar el resultado de la asignación y el feedback nativo.
    LaunchedEffect(estadoAsignacion) {
        when (estadoAsignacion) {

            is EstadoAsignacion.Exito -> {
                seleccionados = emptySet()
                NativeFeedbackHelper.vibrar(context, 180L)
                NativeFeedbackHelper.reproducirSonidoConfirmacion(context)
            }

            is EstadoAsignacion.Error -> {
                NativeFeedbackHelper.vibrar(context, 400L)
                NativeFeedbackHelper.reproducirSonidoAlerta(context)
            }

            else -> Unit
        }
    }

    Scaffold(
        topBar = {
            BarraSuperior("Planificación docente", navController)
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            // ==========================================
            // 1. SELECCIÓN DE OBJETIVOS
            // ==========================================

            Text(
                "1. Selecciona los objetivos a trabajar",
                style = MaterialTheme.typography.titleSmall
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                items(disponibles) { contenido ->

                    // Color según el estado de aprobación UTP.
                    val colorEstado = when (contenido.estado.etiqueta) {
                        "Aprobado por UTP" -> Color(0xFF2E7D32)
                        "Pendiente de revisión" -> Color(0xFF1565C0)
                        "Rechazado por UTP" -> Color(0xFFC62828)
                        else -> MaterialTheme.colorScheme.onSurface
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = colorEstado.copy(alpha = 0.12f),
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    ) {

                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Checkbox(
                                checked = contenido.id in seleccionados,
                                enabled = estadoAsignacion != EstadoAsignacion.Guardando,
                                onCheckedChange = { marcado ->
<<<<<<< Updated upstream

                                    viewModel.limpiarEstadoAsignacion()

=======
>>>>>>> Stashed changes
                                    seleccionados = if (marcado) {
                                        seleccionados + contenido.id
                                    } else {
                                        seleccionados - contenido.id
                                    }
                                }
                            )

                            Column {

                                Text(
                                    contenido.asignatura.etiqueta,
                                    style = MaterialTheme.typography.labelMedium
                                )

                                Text(
                                    contenido.objetivoAprendizaje,
                                    style = MaterialTheme.typography.bodyMedium
                                )

                                Text(
                                    text = contenido.estado.etiqueta,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colorEstado
                                )
                            }
                        }
                    }
                }

<<<<<<< Updated upstream
                // Advertencia para objetivos no aprobados.
                item {
=======
            Text("2. Máximo de intentos de la evaluación final", style = MaterialTheme.typography.titleSmall)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(
                    onClick = { if (maxIntentos > 0) maxIntentos-- },
                    enabled = maxIntentos > 0
                ) { Text("−") }
                Text("$maxIntentos", style = MaterialTheme.typography.headlineSmall)
                OutlinedButton(
                    onClick = { if (maxIntentos < 10) maxIntentos++ },
                    enabled = maxIntentos < 10
                ) { Text("+") }
            }
>>>>>>> Stashed changes

                    AnimatedVisibility(
                        visible = seleccionados.isNotEmpty() && !todosAprobados,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {

<<<<<<< Updated upstream
                        MensajeFeedback(
                            mensaje = "Solo puedes asignar objetivos aprobados por UTP.",
                            icono = Icons.Default.Warning,
                            descripcion = "Advertencia",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            // ==========================================
            // 2. MÁXIMO DE INTENTOS
            // ==========================================

            Text(
                "2. Máximo de intentos de la evaluación final",
                style = MaterialTheme.typography.titleSmall
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // Disminuir el máximo de intentos.
                OutlinedButton(
                    onClick = {
                        if (maxIntentos > 0) {
                            maxIntentos--
                            viewModel.limpiarEstadoAsignacion()
                        }
                    },
                    enabled = maxIntentos > 0 &&
                            estadoAsignacion != EstadoAsignacion.Guardando
                ) {
                    Text("−")
                }

                Text(
                    "$maxIntentos",
                    style = MaterialTheme.typography.headlineSmall
                )

                // Aumentar el máximo de intentos.
                OutlinedButton(
                    onClick = {
                        if (maxIntentos < 10) {
                            maxIntentos++
                            viewModel.limpiarEstadoAsignacion()
                        }
                    },
                    enabled = maxIntentos < 10 &&
                            estadoAsignacion != EstadoAsignacion.Guardando
                ) {
                    Text("+")
                }
            }

            // Advertencia cuando no se han definido intentos.
            AnimatedVisibility(
                visible = maxIntentos == 0,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {

                MensajeFeedback(
                    mensaje = "Debes definir al menos 1 intento para guardar.",
                    icono = Icons.Default.Warning,
                    descripcion = "Advertencia",
                    color = MaterialTheme.colorScheme.error
                )
            }

            // ==========================================
            // RESULTADO DE LA ASIGNACIÓN
            // ==========================================

            AnimatedVisibility(
                visible = estadoAsignacion is EstadoAsignacion.Exito ||
                        estadoAsignacion is EstadoAsignacion.Error,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {

                when (val resultado = estadoAsignacion) {

                    is EstadoAsignacion.Exito -> {

                        MensajeFeedback(
                            mensaje = resultado.mensaje,
                            icono = Icons.Default.CheckCircle,
                            descripcion = "Asignación exitosa",
                            color = Color(0xFF2E7D32)
                        )
                    }

                    is EstadoAsignacion.Error -> {

                        MensajeFeedback(
                            mensaje = resultado.mensaje,
                            icono = Icons.Default.Warning,
                            descripcion = "Error de asignación",
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    else -> Unit
                }
            }

            // ==========================================
            // 3. ASIGNAR A MI CURSO
            // ==========================================

            Button(
                modifier = Modifier.fillMaxWidth(),

                enabled = todosAprobados &&
                        !usuario?.curso.isNullOrBlank() &&
                        maxIntentos in 1..10 &&
                        estadoAsignacion != EstadoAsignacion.Guardando,

                onClick = {

                    viewModel.asignarAlCurso(
                        curso = usuario?.curso.orEmpty(),
                        contenidoIds = seleccionados.toList(),
                        maxIntentos = maxIntentos
                    )
                }
            ) {

                Text(
                    if (estadoAsignacion == EstadoAsignacion.Guardando) {
                        "Guardando asignación..."
                    } else {
                        "3. Asignar a mi curso"
                    }
                )
            }
        }
    }
}

/**
 * Componente reutilizable para mostrar mensajes
 * de validación, confirmación y error.
 */
@Composable
private fun MensajeFeedback(
    mensaje: String,
    icono: ImageVector,
    descripcion: String,
    color: Color
) {

    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {

        Icon(
            imageVector = icono,
            contentDescription = descripcion,
            tint = color,
            modifier = Modifier.size(16.dp)
        )

        Spacer(modifier = Modifier.width(6.dp))

        Text(
            text = mensaje,
            color = color,
            style = MaterialTheme.typography.bodySmall
        )
    }
=======
            if (usuario?.curso.isNullOrBlank()) {
                Text(
                    text = "El usuario activo no tiene un curso asignado.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            AnimatedVisibility(
                visible = estadoAsignacion is EstadoAsignacion.Guardando ||
                        estadoAsignacion is EstadoAsignacion.Exito ||
                        estadoAsignacion is EstadoAsignacion.Error,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                when (val estado = estadoAsignacion) {
                    is EstadoAsignacion.Guardando -> {
                        Text(
                            text = "Guardando asignación en base de datos...",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    is EstadoAsignacion.Exito -> {
                        Text(
                            text = estado.mensaje,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    is EstadoAsignacion.Error -> {
                        Text(
                            text = estado.mensaje,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    EstadoAsignacion.Inicial -> Unit
                }
            }

            Button(
                modifier = Modifier.fillMaxWidth(),
                enabled = seleccionados.isNotEmpty() &&
                        !usuario?.curso.isNullOrBlank() &&
                        maxIntentos in 1..10 &&
                        estadoAsignacion !is EstadoAsignacion.Guardando,
                onClick = {
                    viewModel.asignarYGuardar(
                        curso = usuario?.curso.orEmpty(),
                        contenidoIds = seleccionados.toList(),
                        maxIntentos = maxIntentos
                    )
                }
            ) {
                Text(
                    if (estadoAsignacion is EstadoAsignacion.Guardando) {
                        "Guardando..."
                    } else {
                        "Asignar a mi curso"
                    }
                )
            }
        }
    }
>>>>>>> Stashed changes
}