package cl.duoc.albalab.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import cl.duoc.albalab.viewmodel.RegistroUsuarioViewModel

// Crear cuenta nueva (siempre queda como colaborador). El registro no inicia sesión: se vuelve al login.
@Composable
fun PantallaRegistroUsuario(
    onVolverALogin: () -> Unit,
    modifier: Modifier = Modifier,
    vm: RegistroUsuarioViewModel = viewModel(factory = RegistroUsuarioViewModel.Factory)
) {
    val s by vm.estado.collectAsState()
    val foco = LocalFocusManager.current

    ContenedorPantalla(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Crea tu cuenta", style = MaterialTheme.typography.headlineSmall)

        CampoValidado(
            valor = s.nombre,
            onCambio = vm::onNombre,
            etiqueta = "Nombre",
            error = s.errorNombre,
            modifier = Modifier.fillMaxWidth()
        )
        CampoValidado(
            valor = s.email,
            onCambio = vm::onEmail,
            etiqueta = "Correo",
            error = s.errorEmail,
            modifier = Modifier.fillMaxWidth(),
            teclado = KeyboardOptions(keyboardType = KeyboardType.Email)
        )
        CampoValidado(
            valor = s.password,
            onCambio = vm::onPassword,
            etiqueta = "Contraseña",
            error = s.errorPassword,
            modifier = Modifier.fillMaxWidth(),
            teclado = KeyboardOptions(keyboardType = KeyboardType.Password),
            ocultar = true
        )
        CampoValidado(
            valor = s.confirmacion,
            onCambio = vm::onConfirmacion,
            etiqueta = "Repite la contraseña",
            error = s.errorConfirmacion,
            modifier = Modifier.fillMaxWidth(),
            teclado = KeyboardOptions(keyboardType = KeyboardType.Password),
            ocultar = true
        )

        MensajeError(s.error)

        BotonCargando(
            texto = "Crear cuenta",
            cargando = s.cargando,
            onClick = {
                foco.clearFocus()
                vm.registrar()
            }
        )

        AnimatedVisibility(visible = s.registroOk) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        "¡Cuenta creada! Ya puedes ingresar.",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Button(onClick = onVolverALogin) { Text("Ir a ingresar") }
            }
        }
    }
}
