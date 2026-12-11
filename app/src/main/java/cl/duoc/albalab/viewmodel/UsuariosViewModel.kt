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

import cl.duoc.albalab.data.model.Rol
import cl.duoc.albalab.data.model.Usuario
import cl.duoc.albalab.data.remote.RedAlbaLab
import cl.duoc.albalab.repository.UsuariosRepository

data class UsuariosState(
    val usuarios: List<Usuario> = emptyList(),
    val cargando: Boolean = false,
    // Incluye el 400 del servidor cuando el admin intenta cambiar su propio rol.
    val error: String? = null,
    val sesionExpirada: Boolean = false
)

// Administración de usuarios y roles (solo ADMIN).
class UsuariosViewModel(private val repo: UsuariosRepository) : ViewModel() {
    private val _estado = MutableStateFlow(UsuariosState())
    val estado: StateFlow<UsuariosState> = _estado.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        _estado.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            repo.listar()
                .onSuccess { l -> _estado.update { it.copy(cargando = false, usuarios = l) } }
                .onFailure { e -> _estado.update { it.copy(cargando = false, error = e.mensaje(), sesionExpirada = e.esSesionExpirada) } }
        }
    }

    fun cambiarRol(usuario: Usuario, rol: Rol) {
        _estado.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            repo.cambiarRol(usuario.id, rol)
                .onSuccess { nuevo ->
                    _estado.update { s -> s.copy(cargando = false, usuarios = s.usuarios.map { if (it.id == nuevo.id) nuevo else it }) }
                }
                .onFailure { e -> _estado.update { it.copy(cargando = false, error = e.mensaje(), sesionExpirada = e.esSesionExpirada) } }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { UsuariosViewModel(UsuariosRepository(RedAlbaLab.api)) }
        }
    }
}
