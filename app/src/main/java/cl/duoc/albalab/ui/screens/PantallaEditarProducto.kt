package cl.duoc.albalab.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.albalab.ui.componentes.BotonCargando
import cl.duoc.albalab.ui.componentes.CampoValidado
import cl.duoc.albalab.ui.componentes.ContenedorPantalla
import cl.duoc.albalab.ui.componentes.MensajeError
import cl.duoc.albalab.viewmodel.EdicionProductoViewModel

// id = null crea un producto nuevo; con id, carga el existente para editarlo.
@Composable
fun PantallaEditarProducto(
    id: Int?,
    onGuardado: () -> Unit,
    onSesionExpirada: () -> Unit,
    modifier: Modifier = Modifier,
    vm: EdicionProductoViewModel = viewModel(factory = EdicionProductoViewModel.Factory)
) {
    val s by vm.estado.collectAsState()
    val foco = LocalFocusManager.current

    LaunchedEffect(id) { if (id != null) vm.cargar(id) }
    LaunchedEffect(s.guardadoOk) { if (s.guardadoOk) onGuardado() }
    LaunchedEffect(s.sesionExpirada) { if (s.sesionExpirada) onSesionExpirada() }

    ContenedorPantalla(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AnimatedVisibility(visible = s.cargando) { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }

        CampoValidado(
            valor = s.nombre,
            onCambio = vm::onNombre,
            etiqueta = "Nombre",
            error = s.errorNombre,
            modifier = Modifier.fillMaxWidth()
        )
        CampoValidado(
            valor = s.descripcion,
            onCambio = vm::onDescripcion,
            etiqueta = "Descripción",
            error = s.errorDescripcion,
            modifier = Modifier.fillMaxWidth()
        )
        CampoValidado(
            valor = s.precio,
            onCambio = vm::onPrecio,
            etiqueta = "Precio en pesos",
            error = s.errorPrecio,
            modifier = Modifier.fillMaxWidth(),
            teclado = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        CampoValidado(
            valor = s.imagenUrl,
            onCambio = vm::onImagenUrl,
            etiqueta = "URL de la imagen (opcional)",
            error = null,
            modifier = Modifier.fillMaxWidth(),
            teclado = KeyboardOptions(keyboardType = KeyboardType.Uri)
        )

        MensajeError(s.error)

        BotonCargando("Guardar producto", s.cargando, onClick = {
            foco.clearFocus()
            vm.guardar()
        })
    }
}
