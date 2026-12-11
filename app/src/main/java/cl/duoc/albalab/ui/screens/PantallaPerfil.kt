package cl.duoc.albalab.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import cl.duoc.albalab.viewmodel.PerfilViewModel

@Composable
fun PantallaPerfil(
    onSesionExpirada: () -> Unit,
    onSesionCerrada: () -> Unit,
    modifier: Modifier = Modifier,
    vm: PerfilViewModel = viewModel(factory = PerfilViewModel.Factory)
) {
    val s by vm.estado.collectAsState()
    val foco = LocalFocusManager.current

    LaunchedEffect(s.sesionExpirada) { if (s.sesionExpirada) onSesionExpirada() }
    LaunchedEffect(s.sesionCerrada) { if (s.sesionCerrada) onSesionCerrada() }

    ContenedorPantalla(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AnimatedVisibility(visible = s.cargando) { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }

        Text("Tus datos", style = MaterialTheme.typography.titleLarge)
        // Correo y rol los define el servidor: solo se muestran.
        s.usuario?.let { u ->
            Column {
                Text("Correo", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(u.email, style = MaterialTheme.typography.bodyLarge)
            }
            Column {
                Text("Rol", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(u.rol.etiqueta, style = MaterialTheme.typography.bodyLarge)
            }
        }
        CampoValidado(
            valor = s.nombre,
            onCambio = vm::onNombre,
            etiqueta = "Nombre",
            error = s.errorNombre,
            modifier = Modifier.fillMaxWidth()
        )
        CampoValidado(
            valor = s.telefono,
            onCambio = vm::onTelefono,
            etiqueta = "Teléfono (opcional)",
            error = s.errorTelefono,
            modifier = Modifier.fillMaxWidth(),
            teclado = KeyboardOptions(keyboardType = KeyboardType.Phone)
        )
        BotonCargando("Guardar cambios", s.cargando, onClick = {
            foco.clearFocus()
            vm.guardar()
        })
        Aviso(visible = s.perfilGuardado, texto = "Datos guardados.")

        HorizontalDivider()

        Text("Cambiar contraseña", style = MaterialTheme.typography.titleLarge)
        CampoValidado(
            valor = s.claveActual,
            onCambio = vm::onClaveActual,
            etiqueta = "Contraseña actual",
            error = s.errorClaveActual,
            modifier = Modifier.fillMaxWidth(),
            teclado = KeyboardOptions(keyboardType = KeyboardType.Password),
            ocultar = true
        )
        CampoValidado(
            valor = s.claveNueva,
            onCambio = vm::onClaveNueva,
            etiqueta = "Contraseña nueva",
            error = s.errorClaveNueva,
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
        BotonCargando("Cambiar contraseña", s.cargando, onClick = {
            foco.clearFocus()
            vm.cambiarClave()
        })
        Aviso(visible = s.claveCambiada, texto = "Contraseña actualizada.")

        MensajeError(s.error)

        HorizontalDivider()

        OutlinedButton(onClick = vm::cerrarSesion, modifier = Modifier.fillMaxWidth()) { Text("Cerrar sesión") }
    }
}

@Composable
private fun Aviso(visible: Boolean, texto: String) {
    AnimatedVisibility(visible = visible) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(texto, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
