package cl.duoc.albalab.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

import cl.duoc.albalab.data.remote.RedAlbaLab
import cl.duoc.albalab.repository.ContenidoRepository

data class EdicionProductoState(
    // null = producto nuevo.
    val id: Int? = null,
    val nombre: String = "",
    val descripcion: String = "",
    val precio: String = "",
    val imagenUrl: String = "",
    val errorNombre: String? = null,
    val errorDescripcion: String? = null,
    val errorPrecio: String? = null,
    val cargando: Boolean = false,
    val error: String? = null,
    val guardadoOk: Boolean = false,
    val sesionExpirada: Boolean = false
)

// Crear o editar un producto del catálogo. Para editar, la UI llama cargar(id) al abrir la pantalla.
class EdicionProductoViewModel(private val repo: ContenidoRepository) : ViewModel() {
    private val _estado = MutableStateFlow(EdicionProductoState())
    val estado: StateFlow<EdicionProductoState> = _estado.asStateFlow()

    fun cargar(id: Int) {
        // Tras rotar, la UI vuelve a llamar cargar: no se pisa lo que el usuario ya estaba editando.
        if (_estado.value.id == id) return
        _estado.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            repo.productos()
                .onSuccess { lista ->
                    val p = lista.firstOrNull { it.id == id }
                    _estado.update {
                        if (p == null) it.copy(cargando = false, error = "El producto ya no existe.")
                        else it.copy(
                            cargando = false, id = p.id, nombre = p.nombre, descripcion = p.descripcion,
                            precio = p.precioClp.toString(), imagenUrl = p.imagenUrl
                        )
                    }
                }
                .onFailure { e -> _estado.update { it.copy(cargando = false, error = e.mensaje(), sesionExpirada = e.esSesionExpirada) } }
        }
    }

    fun onNombre(v: String) = _estado.update { it.copy(nombre = v, errorNombre = Validaciones.nombre(v), error = null) }

    fun onDescripcion(v: String) = _estado.update { it.copy(descripcion = v, errorDescripcion = Validaciones.descripcion(v), error = null) }

    fun onPrecio(v: String) = _estado.update { it.copy(precio = v, errorPrecio = Validaciones.precio(v), error = null) }

    fun onImagenUrl(v: String) = _estado.update { it.copy(imagenUrl = v, error = null) }

    fun guardar() {
        val s = _estado.value
        val errorNombre = Validaciones.nombre(s.nombre)
        val errorDescripcion = Validaciones.descripcion(s.descripcion)
        val errorPrecio = Validaciones.precio(s.precio)
        if (listOf(errorNombre, errorDescripcion, errorPrecio).any { it != null }) {
            _estado.update { it.copy(errorNombre = errorNombre, errorDescripcion = errorDescripcion, errorPrecio = errorPrecio) }
            return
        }
        _estado.update { it.copy(cargando = true, error = null) }
        val precio = s.precio.toInt()
        viewModelScope.launch {
            val resultado = if (s.id == null) repo.crearProducto(s.nombre, s.descripcion, precio, s.imagenUrl)
            else repo.actualizarProducto(s.id, s.nombre, s.descripcion, precio, s.imagenUrl)
            resultado
                .onSuccess { _estado.update { it.copy(cargando = false, guardadoOk = true) } }
                .onFailure { e -> _estado.update { it.copy(cargando = false, error = e.mensaje(), sesionExpirada = e.esSesionExpirada) } }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { EdicionProductoViewModel(ContenidoRepository(RedAlbaLab.api)) }
        }
    }
}
