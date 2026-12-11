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
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.albalab.data.model.RegistroInteres
import cl.duoc.albalab.ui.componentes.ContenedorPantalla
import cl.duoc.albalab.ui.componentes.MensajeError
import cl.duoc.albalab.viewmodel.MisSolicitudesViewModel

// Solo lectura: el colaborador ve en qué estado va cada solicitud que envió.
@Composable
fun PantallaMisSolicitudes(
    onQuieroColaborar: () -> Unit,
    onSesionExpirada: () -> Unit,
    modifier: Modifier = Modifier,
    vm: MisSolicitudesViewModel = viewModel(factory = MisSolicitudesViewModel.Factory)
) {
    val s by vm.estado.collectAsState()

    LaunchedEffect(s.sesionExpirada) { if (s.sesionExpirada) onSesionExpirada() }

    ContenedorPantalla(modifier = modifier, permitirScroll = false, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Solicitudes enviadas: ${s.solicitudes.size}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = vm::recargar, enabled = !s.cargando) {
                Icon(Icons.Filled.Refresh, contentDescription = "Recargar solicitudes")
            }
        }
        AnimatedVisibility(visible = s.cargando) { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
        MensajeError(s.error)

        if (s.solicitudes.isEmpty() && !s.cargando && s.error == null) {
            EstadoVacio(
                icono = Icons.Filled.Inbox,
                titulo = "Aún no has enviado solicitudes",
                texto = "Cuando quieras ayudar, cuéntanos cómo desde el formulario."
            ) {
                Button(onClick = onQuieroColaborar) { Text("Quiero colaborar") }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(s.solicitudes, key = { it.id }) { TarjetaSolicitud(it) }
            }
        }
    }
}

@Composable
private fun TarjetaSolicitud(solicitud: RegistroInteres) {
    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    solicitud.tipoAyuda.etiqueta,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.tertiary
                )
                EtiquetaEstado(solicitud.estado)
            }
            Text(solicitud.nombre, style = MaterialTheme.typography.titleMedium)
            Text("Contacto: ${solicitud.fechaContacto}", style = MaterialTheme.typography.bodyMedium)
        }
    }
}
