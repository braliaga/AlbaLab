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

enum class PasoRecuperacion { CORREO, CODIGO, LISTO }

data class RecuperarState(
    val paso: PasoRecuperacion = PasoRecuperacion.CORREO,
    val email: String = "",
    val codigo: String = "",
    val password: String = "",
    val confirmacion: String = "",
    val errorEmail: String? = null,
    val errorCodigo: String? = null,
    val errorPassword: String? = null,
    val errorConfirmacion: String? = null,
    val cargando: Boolean = false,
    val error: String? = null
)

// Paso 1: pide el código por correo. Paso 2: código + clave nueva. LISTO: la UI vuelve al login.
class RecuperarViewModel(private val auth: AuthRepository) : ViewModel() {
    private val _estado = MutableStateFlow(RecuperarState())
    val estado: StateFlow<RecuperarState> = _estado.asStateFlow()

    fun onEmail(v: String) = _estado.update { it.copy(email = v, errorEmail = Validaciones.correo(v.trim()), error = null) }

    fun onCodigo(v: String) = _estado.update { it.copy(codigo = v, errorCodigo = Validaciones.codigo(v.trim()), error = null) }

    fun onPassword(v: String) = _estado.update { it.copy(password = v, errorPassword = Validaciones.claveNueva(v), error = null) }

    fun onConfirmacion(v: String) = _estado.update {
        it.copy(confirmacion = v, errorConfirmacion = Validaciones.confirmacion(it.password, v), error = null)
    }

    fun enviarCodigo() {
        val errorEmail = Validaciones.correo(_estado.value.email.trim())
        if (errorEmail != null) {
            _estado.update { it.copy(errorEmail = errorEmail) }
            return
        }
        _estado.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            auth.recuperar(_estado.value.email)
                .onSuccess { _estado.update { it.copy(cargando = false, paso = PasoRecuperacion.CODIGO) } }
                .onFailure { e -> _estado.update { it.copy(cargando = false, error = e.mensaje()) } }
        }
    }

    fun restablecer() {
        val s = _estado.value
        val errorCodigo = Validaciones.codigo(s.codigo.trim())
        val errorPassword = Validaciones.claveNueva(s.password)
        val errorConfirmacion = Validaciones.confirmacion(s.password, s.confirmacion)
        if (listOf(errorCodigo, errorPassword, errorConfirmacion).any { it != null }) {
            _estado.update {
                it.copy(errorCodigo = errorCodigo, errorPassword = errorPassword, errorConfirmacion = errorConfirmacion)
            }
            return
        }
        _estado.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            auth.restablecer(s.email, s.codigo, s.password)
                .onSuccess { _estado.update { it.copy(cargando = false, paso = PasoRecuperacion.LISTO, password = "", confirmacion = "") } }
                .onFailure { e -> _estado.update { it.copy(cargando = false, error = e.mensaje()) } }
        }
    }

    // Para corregir el correo o pedir un código nuevo.
    fun volverAlCorreo() = _estado.update { it.copy(paso = PasoRecuperacion.CORREO, codigo = "", error = null) }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { RecuperarViewModel(autenticacion()) }
        }
    }
}
