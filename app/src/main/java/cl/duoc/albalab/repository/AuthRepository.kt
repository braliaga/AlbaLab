package cl.duoc.albalab.repository

import cl.duoc.albalab.data.local.RegistroDao
import cl.duoc.albalab.data.model.Usuario
import cl.duoc.albalab.data.remote.ApiAlbaLab
import cl.duoc.albalab.data.remote.Sesion
import cl.duoc.albalab.data.remote.dto.CambioClaveDto
import cl.duoc.albalab.data.remote.dto.LoginDto
import cl.duoc.albalab.data.remote.dto.PerfilDto
import cl.duoc.albalab.data.remote.dto.RecuperarDto
import cl.duoc.albalab.data.remote.dto.RegistroUsuarioDto
import cl.duoc.albalab.data.remote.dto.RestablecerDto
import cl.duoc.albalab.data.remote.exigirExito
import cl.duoc.albalab.data.remote.llamarApi

// Cuenta del usuario contra ms-auth (vía gateway). El token y el usuario quedan en Sesion.
// Recibe el DAO para vaciar la caché de solicitudes al entrar y al salir: así un colaborador
// nunca ve en el mismo dispositivo lo que descargó antes el gestor.
class AuthRepository(private val api: ApiAlbaLab, private val dao: RegistroDao) {

    suspend fun login(email: String, password: String): Result<Usuario> = llamarApi {
        val r = api.login(LoginDto(email.trim(), password))
        // El login no devuelve id ni teléfono: quedan en 0/null hasta que PerfilViewModel cargue el perfil.
        val usuario = Usuario.desde(r.rol, 0, r.email, r.nombre, null)
        dao.borrarTodos()
        Sesion.iniciar(r.token, usuario)
        usuario
    }

    suspend fun registrar(email: String, nombre: String, password: String): Result<Usuario> = llamarApi {
        api.registrar(RegistroUsuarioDto(email.trim(), nombre.trim(), password)).aModelo()
    }

    // Responde 202 siempre, exista o no el correo (no revela cuentas).
    suspend fun recuperar(email: String): Result<Unit> = llamarApi {
        api.recuperar(RecuperarDto(email.trim())).exigirExito()
    }

    suspend fun restablecer(email: String, codigo: String, nuevaPassword: String): Result<Unit> = llamarApi {
        api.restablecer(RestablecerDto(email.trim(), codigo.trim(), nuevaPassword)).exigirExito()
    }

    suspend fun perfil(): Result<Usuario> = llamarApi {
        api.perfil().aModelo().also { Sesion.actualizar(it) }
    }

    suspend fun actualizarPerfil(nombre: String, telefono: String): Result<Usuario> = llamarApi {
        api.actualizarPerfil(PerfilDto(nombre.trim(), telefono.ifBlank { null })).aModelo().also { Sesion.actualizar(it) }
    }

    suspend fun cambiarClave(actual: String, nueva: String): Result<Unit> = llamarApi {
        api.cambiarClave(CambioClaveDto(actual, nueva)).exigirExito()
    }

    suspend fun cerrarSesion() {
        Sesion.cerrar()
        dao.borrarTodos()
    }
}
