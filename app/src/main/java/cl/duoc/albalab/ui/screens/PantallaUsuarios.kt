package cl.duoc.albalab.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.albalab.data.model.Rol
import cl.duoc.albalab.data.model.Usuario
import cl.duoc.albalab.data.remote.Sesion
import cl.duoc.albalab.ui.componentes.ContenedorPantalla
import cl.duoc.albalab.ui.componentes.FilaRadio
import cl.duoc.albalab.ui.componentes.MensajeError
import cl.duoc.albalab.viewmodel.UsuariosViewModel

@Composable
fun PantallaUsuarios(
    onSesionExpirada: () -> Unit,
    modifier: Modifier = Modifier,
    vm: UsuariosViewModel = viewModel(factory = UsuariosViewModel.Factory)
) {
    val s by vm.estado.collectAsState()
    var editando by remember { mutableStateOf<Usuario?>(null) }
    // El id de la sesión puede ser 0 tras el login, por eso se compara por correo.
    val miCorreo = Sesion.usuario?.email

    LaunchedEffect(s.sesionExpirada) { if (s.sesionExpirada) onSesionExpirada() }

    ContenedorPantalla(modifier = modifier, permitirScroll = false, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Usuarios: ${s.usuarios.size}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = vm::cargar, enabled = !s.cargando) {
                Icon(Icons.Filled.Refresh, contentDescription = "Recargar usuarios")
            }
        }
        AnimatedVisibility(visible = s.cargando) { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
        MensajeError(s.error)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(s.usuarios, key = { it.email }) { u ->
                val esYo = u.email.equals(miCorreo, ignoreCase = true)
                Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                    Row(modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(u.nombre, style = MaterialTheme.typography.titleMedium)
                            Text(u.email, style = MaterialTheme.typography.bodyMedium)
                            Text(u.rol.etiqueta, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.tertiary)
                        }
                        // El servidor no deja cambiar el propio rol; se deshabilita para no ofrecer algo que falla.
                        IconButton(onClick = { editando = u }, enabled = !esYo && !s.cargando) {
                            Icon(Icons.Filled.ManageAccounts, contentDescription = "Cambiar rol de ${u.nombre}")
                        }
                    }
                }
            }
        }
    }

    editando?.let { u ->
        var elegido by remember(u) { mutableStateOf(u.rol) }
        AlertDialog(
            onDismissRequest = { editando = null },
            title = { Text("Cambiar rol de ${u.nombre}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Rol.entries.forEach { rol -> FilaRadio(rol.etiqueta, elegido == rol) { elegido = rol } }
                    Text(
                        "${u.nombre} pasará a ser ${elegido.etiqueta}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = elegido != u.rol,
                    onClick = {
                        vm.cambiarRol(u, elegido)
                        editando = null
                    }
                ) { Text("Cambiar rol") }
            },
            dismissButton = { TextButton(onClick = { editando = null }) { Text("Cancelar") } }
        )
    }
}
