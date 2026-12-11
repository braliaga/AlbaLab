package cl.duoc.albalab.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import cl.duoc.albalab.viewmodel.LoginViewModel

// Ingreso de cualquier rol: la pantalla Cuenta decide después qué secciones mostrar.
@Composable
fun PantallaLogin(
    onIngreso: () -> Unit,
    onCrearCuenta: () -> Unit,
    onRecuperar: () -> Unit,
    modifier: Modifier = Modifier,
    vm: LoginViewModel = viewModel(factory = LoginViewModel.Factory)
) {
    val s by vm.estado.collectAsState()
    val foco = LocalFocusManager.current

    LaunchedEffect(s.ingresoOk) {
        if (s.ingresoOk) onIngreso()
    }

    ContenedorPantalla(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            Icons.Filled.AccountCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(40.dp)
        )
        Text("Ingresa a tu cuenta", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Revisa tus solicitudes o gestiona la plataforma según tu rol.",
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
        CampoValidado(
            valor = s.password,
            onCambio = vm::onPassword,
            etiqueta = "Contraseña",
            error = s.errorPassword,
            modifier = Modifier.fillMaxWidth(),
            teclado = KeyboardOptions(keyboardType = KeyboardType.Password),
            ocultar = true
        )

        MensajeError(s.error)

        BotonCargando(
            texto = "Ingresar",
            cargando = s.cargando,
            onClick = {
                foco.clearFocus()
                vm.ingresar()
            }
        )
        TextButton(onClick = onCrearCuenta) { Text("Crear cuenta") }
        TextButton(onClick = onRecuperar) { Text("¿Olvidaste tu contraseña?") }
    }
}
