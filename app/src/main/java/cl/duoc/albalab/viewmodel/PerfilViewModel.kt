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

import cl.duoc.albalab.data.model.Usuario
import cl.duoc.albalab.data.remote.Sesion
import cl.duoc.albalab.repository.AuthRepository

data class PerfilState(
    val usuario: Usuario? = null,
    val nombre: String = "",
    val telefono: String = "",
    val errorNombre: String? = null,
    val errorTelefono: String? = null,
    val claveActual: String = "",
    val claveNueva: String = "",
    val confirmacion: String = "",
    val errorClaveActual: String? = null,
    val errorClaveNueva: String? = null,
    val errorConfirmacion: String? = null,
    val cargando: Boolean = false,
    val error: String? = null,
    val perfilGuardado: Boolean = false,
    val claveCambiada: Boolean = false,
    val sesionExpirada: Boolean = false,
    // true tras cerrarSesion(): la UI vuelve al inicio.
    val sesionCerrada: Boolean = false
)

// Perfil del usuario autenticado: ver/editar nombre y teléfono (opcional), cambiar clave y cerrar sesión.
class PerfilViewModel(private val auth: AuthRepository) : ViewModel() {
    private val _estado = MutableStateFlow(PerfilState())
    val estado: StateFlow<PerfilState> = _estado.asStateFlow()

    init {
        // Muestra al instante lo que ya sabe la sesión y luego trae el perfil completo (con teléfono).
        Sesion.usuario?.let { u -> _estado.update { it.copy(usuario = u, nombre = u.nombre, telefono = u.telefono.orEmpty()) } }
        cargar()
    }

    fun cargar() {
        _estado.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            auth.perfil()
                .onSuccess { u -> _estado.update { it.copy(cargando = false, usuario = u, nombre = u.nombre, telefono = u.telefono.orEmpty()) } }
                .onFailure { e -> _estado.update { it.copy(cargando = false, error = e.mensaje(), sesionExpirada = e.esSesionExpirada) } }
        }
    }

    fun onNombre(v: String) = _estado.update { it.copy(nombre = v, errorNombre = Validaciones.nombre(v), perfilGuardado = false) }

    fun onTelefono(v: String) = _estado.update {
        it.copy(telefono = v, errorTelefono = Validaciones.telefonoOpcional(v), perfilGuardado = false)
    }

    fun guardar() {
        val s = _estado.value
        val errorNombre = Validaciones.nombre(s.nombre)
        val errorTelefono = Validaciones.telefonoOpcional(s.telefono)
        if (errorNombre != null || errorTelefono != null) {
            _estado.update { it.copy(errorNombre = errorNombre, errorTelefono = errorTelefono) }
            return
        }
        _estado.update { it.copy(cargando = true, error = null, perfilGuardado = false) }
        viewModelScope.launch {
            auth.actualizarPerfil(s.nombre, s.telefono)
                .onSuccess { u -> _estado.update { it.copy(cargando = false, usuario = u, perfilGuardado = true) } }
                .onFailure { e -> _estado.update { it.copy(cargando = false, error = e.mensaje(), sesionExpirada = e.esSesionExpirada) } }
        }
    }

    fun onClaveActual(v: String) = _estado.update { it.copy(claveActual = v, errorClaveActual = Validaciones.clave(v), claveCambiada = false) }

    fun onClaveNueva(v: String) = _estado.update { it.copy(claveNueva = v, errorClaveNueva = Validaciones.claveNueva(v), claveCambiada = false) }

    fun onConfirmacion(v: String) = _estado.update {
        it.copy(confirmacion = v, errorConfirmacion = Validaciones.confirmacion(it.claveNueva, v), claveCambiada = false)
    }

    fun cambiarClave() {
        val s = _estado.value
        val errorActual = Validaciones.clave(s.claveActual)
        val errorNueva = Validaciones.claveNueva(s.claveNueva)
        val errorConfirmacion = Validaciones.confirmacion(s.claveNueva, s.confirmacion)
        if (listOf(errorActual, errorNueva, errorConfirmacion).any { it != null }) {
            _estado.update {
                it.copy(errorClaveActual = errorActual, errorClaveNueva = errorNueva, errorConfirmacion = errorConfirmacion)
            }
            return
        }
        _estado.update { it.copy(cargando = true, error = null, claveCambiada = false) }
        viewModelScope.launch {
            auth.cambiarClave(s.claveActual, s.claveNueva)
                .onSuccess { _estado.update { it.copy(cargando = false, claveCambiada = true, claveActual = "", claveNueva = "", confirmacion = "") } }
                .onFailure { e -> _estado.update { it.copy(cargando = false, error = e.mensaje(), sesionExpirada = e.esSesionExpirada) } }
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch {
            auth.cerrarSesion()
            _estado.update { it.copy(sesionCerrada = true) }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { PerfilViewModel(autenticacion()) }
        }
    }
}
