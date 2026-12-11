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

import cl.duoc.albalab.data.model.RegistroInteres
import cl.duoc.albalab.repository.RegistroRepository

data class MisSolicitudesState(
    val solicitudes: List<RegistroInteres> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null,
    val sesionExpirada: Boolean = false
)

// Solicitudes del colaborador (solo lectura). Viene directo del servidor: no pasa por la caché del gestor.
class MisSolicitudesViewModel(private val repo: RegistroRepository) : ViewModel() {
    private val _estado = MutableStateFlow(MisSolicitudesState())
    val estado: StateFlow<MisSolicitudesState> = _estado.asStateFlow()

    init {
        recargar()
    }

    fun recargar() {
        _estado.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            repo.misSolicitudes()
                .onSuccess { l -> _estado.update { it.copy(cargando = false, solicitudes = l) } }
                .onFailure { e -> _estado.update { it.copy(cargando = false, error = e.mensaje(), sesionExpirada = e.esSesionExpirada) } }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { MisSolicitudesViewModel(repositorio()) }
        }
    }
}
