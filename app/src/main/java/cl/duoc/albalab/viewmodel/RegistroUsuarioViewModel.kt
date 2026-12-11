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

import cl.duoc.albalab.repository.AuthRepository

data class RegistroUsuarioState(
    val nombre: String = "",
    val email: String = "",
    val password: String = "",
    val confirmacion: String = "",
    val errorNombre: String? = null,
    val errorEmail: String? = null,
    val errorPassword: String? = null,
    val errorConfirmacion: String? = null,
    val cargando: Boolean = false,
    val error: String? = null,
    val registroOk: Boolean = false
)

// Crea una cuenta nueva (el servidor siempre la deja como COLABORADOR). Las reglas viven en Validaciones.
class RegistroUsuarioViewModel(private val auth: AuthRepository) : ViewModel() {
    private val _estado = MutableStateFlow(RegistroUsuarioState())
    val estado: StateFlow<RegistroUsuarioState> = _estado.asStateFlow()

    fun onNombre(v: String) = _estado.update { it.copy(nombre = v, errorNombre = Validaciones.nombre(v), error = null) }

    fun onEmail(v: String) = _estado.update { it.copy(email = v, errorEmail = Validaciones.correo(v.trim()), error = null) }

    fun onPassword(v: String) = _estado.update { it.copy(password = v, errorPassword = Validaciones.claveNueva(v), error = null) }

    fun onConfirmacion(v: String) = _estado.update {
        it.copy(confirmacion = v, errorConfirmacion = Validaciones.confirmacion(it.password, v), error = null)
    }

    fun registrar() {
        val s = _estado.value
        val errorNombre = Validaciones.nombre(s.nombre)
        val errorEmail = Validaciones.correo(s.email.trim())
        val errorPassword = Validaciones.claveNueva(s.password)
        val errorConfirmacion = Validaciones.confirmacion(s.password, s.confirmacion)
        if (listOf(errorNombre, errorEmail, errorPassword, errorConfirmacion).any { it != null }) {
            _estado.update {
                it.copy(
                    errorNombre = errorNombre, errorEmail = errorEmail,
                    errorPassword = errorPassword, errorConfirmacion = errorConfirmacion
                )
            }
            return
        }
        _estado.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            auth.registrar(s.email, s.nombre, s.password)
                .onSuccess { _estado.update { it.copy(cargando = false, registroOk = true, password = "", confirmacion = "") } }
                .onFailure { e -> _estado.update { it.copy(cargando = false, error = e.mensaje()) } }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { RegistroUsuarioViewModel(autenticacion()) }
        }
    }
}
