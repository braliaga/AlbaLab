package cl.duoc.albalab.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.albalab.ui.componentes.BotonCargando
import cl.duoc.albalab.ui.componentes.CampoValidado
import cl.duoc.albalab.ui.componentes.ContenedorPantalla
import cl.duoc.albalab.ui.componentes.MensajeError
import cl.duoc.albalab.viewmodel.PasoRecuperacion
import cl.duoc.albalab.viewmodel.RecuperarViewModel

// Recuperar contraseña en pasos (correo -> código y clave nueva -> listo). El paso lo decide el ViewModel.
@Composable
fun PantallaRecuperar(
    onTerminar: () -> Unit,
    modifier: Modifier = Modifier,
    vm: RecuperarViewModel = viewModel(factory = RecuperarViewModel.Factory)
) {
    val s by vm.estado.collectAsState()
    val foco = LocalFocusManager.current

    ContenedorPantalla(modifier = modifier) {
        AnimatedContent(
            targetState = s.paso,
            transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
            label = "pasoRecuperar"
        ) { paso ->
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when (paso) {
                    PasoRecuperacion.CORREO -> {
                        Text("Recupera tu contraseña", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            "Escribe tu correo y te enviaremos un código de 6 dígitos.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        CampoValidado(
                            valor = s.email,
                            onCambio = vm::onEmail,
                            etiqueta = "Correo",
                            error = s.errorEmail,
                            modifier = Modifier.fillMaxWidth(),
                            teclado = KeyboardOptions(keyboardType = KeyboardType.Email)
                        )
                        MensajeError(s.error)
                        BotonCargando("Enviar código", s.cargando, onClick = {
                            foco.clearFocus()
                            vm.enviarCodigo()
                        })
                    }
                    PasoRecuperacion.CODIGO -> {
                        Text("Revisa tu correo", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            "Si ${s.email} tiene una cuenta, te enviamos un código de 6 dígitos. Revisa tu correo e ingrésalo con tu clave nueva.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        CampoValidado(
                            valor = s.codigo,
                            onCambio = vm::onCodigo,
                            etiqueta = "Código de 6 dígitos",
                            error = s.errorCodigo,
                            modifier = Modifier.fillMaxWidth(),
                            teclado = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                        CampoValidado(
                            valor = s.password,
                            onCambio = vm::onPassword,
                            etiqueta = "Contraseña nueva",
                            error = s.errorPassword,
                            modifier = Modifier.fillMaxWidth(),
                            teclado = KeyboardOptions(keyboardType = KeyboardType.Password),
                            ocultar = true
                        )
                        CampoValidado(
                            valor = s.confirmacion,
                            onCambio = vm::onConfirmacion,
                            etiqueta = "Repite la contraseña nueva",
                            error = s.errorConfirmacion,
                            modifier = Modifier.fillMaxWidth(),
                            teclado = KeyboardOptions(keyboardType = KeyboardType.Password),
                            ocultar = true
                        )
                        MensajeError(s.error)
                        BotonCargando("Cambiar contraseña", s.cargando, onClick = {
                            foco.clearFocus()
                            vm.restablecer()
                        })
                        TextButton(onClick = vm::volverAlCorreo) { Text("Cambiar correo o pedir otro código") }
                    }
                    PasoRecuperacion.LISTO -> {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                "¡Contraseña actualizada!",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Button(onClick = onTerminar) { Text("Volver a ingresar") }
                    }
                }
            }
        }
    }
}
