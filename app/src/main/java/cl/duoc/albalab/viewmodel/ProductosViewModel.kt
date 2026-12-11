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

import cl.duoc.albalab.data.model.ProductoCatalogo
import cl.duoc.albalab.data.remote.RedAlbaLab
import cl.duoc.albalab.repository.ContenidoRepository

data class ProductosState(
    val productos: List<ProductoCatalogo> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null,
    // Suma 1 por cada eliminación exitosa: la UI lo observa para refrescar Catálogo e Inicio.
    val eliminados: Int = 0,
    val sesionExpirada: Boolean = false
)

// Lista del catálogo para el editor de contenidos, con eliminación.
class ProductosViewModel(private val repo: ContenidoRepository) : ViewModel() {
    private val _estado = MutableStateFlow(ProductosState())
    val estado: StateFlow<ProductosState> = _estado.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        _estado.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            repo.productos()
                .onSuccess { l -> _estado.update { it.copy(cargando = false, productos = l) } }
                .onFailure { e -> _estado.update { it.copy(cargando = false, error = e.mensaje(), sesionExpirada = e.esSesionExpirada) } }
        }
    }

    fun eliminar(id: Int) {
        _estado.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            repo.eliminarProducto(id)
                .onSuccess { _estado.update { s -> s.copy(cargando = false, productos = s.productos.filterNot { it.id == id }, eliminados = s.eliminados + 1) } }
                .onFailure { e -> _estado.update { it.copy(cargando = false, error = e.mensaje(), sesionExpirada = e.esSesionExpirada) } }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { ProductosViewModel(ContenidoRepository(RedAlbaLab.api)) }
        }
    }
}
