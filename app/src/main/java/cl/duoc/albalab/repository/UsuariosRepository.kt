package cl.duoc.albalab.repository

import cl.duoc.albalab.data.model.Rol
import cl.duoc.albalab.data.model.Usuario
import cl.duoc.albalab.data.remote.ApiAlbaLab
import cl.duoc.albalab.data.remote.dto.CambioRolDto
import cl.duoc.albalab.data.remote.llamarApi

// Gestión de usuarios y roles: solo el administrador (el backend responde 403 a los demás).
class UsuariosRepository(private val api: ApiAlbaLab) {
    suspend fun listar(): Result<List<Usuario>> = llamarApi { api.usuarios().map { it.aModelo() } }

    suspend fun cambiarRol(id: Long, rol: Rol): Result<Usuario> = llamarApi {
        api.cambiarRol(id, CambioRolDto(rol.name)).aModelo()
    }
}
