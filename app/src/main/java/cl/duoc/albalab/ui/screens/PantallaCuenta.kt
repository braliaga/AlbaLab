package cl.duoc.albalab.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import cl.duoc.albalab.data.model.Seccion
import cl.duoc.albalab.data.model.Usuario
import cl.duoc.albalab.ui.componentes.ContenedorPantalla
import cl.duoc.albalab.ui.componentes.aparecer

private data class OpcionCuenta(val icono: ImageVector, val titulo: String, val detalle: String)

// Solo traduce la sección a texto e ícono; qué secciones ve cada usuario lo decide usuario.secciones.
private fun opcionDe(seccion: Seccion) = when (seccion) {
    Seccion.PERFIL -> OpcionCuenta(Icons.Filled.Person, "Mi perfil", "Tus datos y tu contraseña")
    Seccion.MIS_SOLICITUDES -> OpcionCuenta(Icons.Filled.Inbox, "Mis solicitudes", "Estado de lo que has enviado")
    Seccion.REGISTROS -> OpcionCuenta(Icons.AutoMirrored.Filled.ListAlt, "Registros", "Gestiona las solicitudes recibidas")
    Seccion.CATALOGO -> OpcionCuenta(Icons.Filled.Storefront, "Catálogo", "Agrega, edita o elimina productos")
    Seccion.USUARIOS -> OpcionCuenta(Icons.Filled.AdminPanelSettings, "Usuarios", "Cambia el rol de cada cuenta")
}

@Composable
fun PantallaCuenta(
    usuario: Usuario,
    onAbrir: (Seccion) -> Unit,
    modifier: Modifier = Modifier
) {
    ContenedorPantalla(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(modifier = Modifier.aparecer(0)) {
            Text(usuario.nombre, style = MaterialTheme.typography.headlineSmall)
            Text(
                usuario.rol.etiqueta,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        usuario.secciones.sortedBy { it.ordinal }.forEachIndexed { i, seccion ->
            val opcion = opcionDe(seccion)
            Card(onClick = { onAbrir(seccion) }, modifier = Modifier.fillMaxWidth().aparecer(i + 1)) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(opcion.icono, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(opcion.titulo, style = MaterialTheme.typography.titleMedium)
                        Text(
                            opcion.detalle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    // Las secciones que piden biometría muestran un candado.
                    if (seccion == Seccion.REGISTROS && usuario.requiereBiometria) {
                        Icon(Icons.Filled.Lock, contentDescription = "Pide verificación biométrica")
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                }
            }
        }
    }
}
