package cl.duoc.albalab.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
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
import cl.duoc.albalab.data.model.ProductoCatalogo
import cl.duoc.albalab.ui.componentes.ContenedorPantalla
import cl.duoc.albalab.ui.componentes.MensajeError
import cl.duoc.albalab.utils.aPesosChilenos
import cl.duoc.albalab.viewmodel.ProductosViewModel

@Composable
fun PantallaGestionCatalogo(
    onAgregar: () -> Unit,
    onEditar: (Int) -> Unit,
    onCatalogoCambio: () -> Unit,
    onSesionExpirada: () -> Unit,
    modifier: Modifier = Modifier,
    vm: ProductosViewModel = viewModel(factory = ProductosViewModel.Factory)
) {
    val s by vm.estado.collectAsState()
    var porEliminar by remember { mutableStateOf<ProductoCatalogo?>(null) }

    LaunchedEffect(s.sesionExpirada) { if (s.sesionExpirada) onSesionExpirada() }
    // Tras eliminar, Catálogo e Inicio vuelven a pedir el contenido al servidor.
    LaunchedEffect(s.eliminados) { if (s.eliminados > 0) onCatalogoCambio() }

    Box(modifier) {
        ContenedorPantalla(permitirScroll = false, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AnimatedVisibility(visible = s.cargando) { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
            MensajeError(s.error)

            if (s.productos.isEmpty() && !s.cargando && s.error == null) {
                EstadoVacio(
                    icono = Icons.Filled.Storefront,
                    titulo = "El catálogo está vacío",
                    texto = "Agrega el primer producto con el botón de abajo."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    // Espacio extra al final para que el botón flotante no tape la última tarjeta.
                    contentPadding = PaddingValues(bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(s.productos, key = { it.id }) { p ->
                        Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                            Row(
                                modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(p.nombre, style = MaterialTheme.typography.titleMedium)
                                    Text(p.precioClp.aPesosChilenos(), style = MaterialTheme.typography.bodyMedium)
                                }
                                IconButton(onClick = { onEditar(p.id) }) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Editar ${p.nombre}")
                                }
                                IconButton(onClick = { porEliminar = p }) {
                                    Icon(
                                        Icons.Filled.Delete,
                                        contentDescription = "Eliminar ${p.nombre}",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        ExtendedFloatingActionButton(
            onClick = onAgregar,
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text("Agregar producto") },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        )
    }

    porEliminar?.let { p ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("¿Eliminar ${p.nombre}?") },
            text = { Text("El producto dejará de verse en el catálogo. Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.eliminar(p.id)
                    porEliminar = null
                }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { porEliminar = null }) { Text("Cancelar") } }
        )
    }
}
