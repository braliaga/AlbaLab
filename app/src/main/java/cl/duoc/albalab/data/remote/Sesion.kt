package cl.duoc.albalab.data.remote

import cl.duoc.albalab.data.model.Usuario

// Token JWT y usuario autenticado. Viven en memoria: al cerrar la app hay que volver a ingresar (más seguro para un equipo compartido).
object Sesion {
    @Volatile
    var token: String? = null
        private set
    @Volatile
    var usuario: Usuario? = null
        private set

    val nombre: String? get() = usuario?.nombre
    val activa: Boolean get() = token != null

    fun iniciar(token: String, usuario: Usuario) {
        this.token = token
        this.usuario = usuario
    }

    // Tras editar el perfil: mismo token, datos nuevos.
    fun actualizar(usuario: Usuario) {
        this.usuario = usuario
    }

    fun cerrar() {
        token = null
        usuario = null
    }
}

// Rutas públicas: no llevan token porque uno vencido haría que el resource server responda 401 incluso aquí.
private val rutasPublicas = setOf("auth/login", "auth/register", "auth/recuperar", "auth/restablecer")

// Decide si el interceptor adjunta el JWT. POST solicitudes sí lo lleva (liga la solicitud al colaborador).
fun requiereToken(ruta: String): Boolean = ruta.trim('/') !in rutasPublicas
