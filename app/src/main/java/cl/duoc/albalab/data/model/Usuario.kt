package cl.duoc.albalab.data.model

enum class Rol(val etiqueta: String) {
    COLABORADOR("Colaborador"),
    GESTOR_VINCULACION("Gestor de vinculación"),
    EDITOR_CONTENIDOS("Editor de contenidos"),
    ADMIN("Administrador")
}

enum class Permiso { VER_MIS_SOLICITUDES, GESTIONAR_SOLICITUDES, EDITAR_CATALOGO, ADMINISTRAR_USUARIOS }

// Secciones del panel "Cuenta": la UI dibuja las que el usuario tiene, sin preguntar por el rol.
enum class Seccion { PERFIL, MIS_SOLICITUDES, REGISTROS, CATALOGO, USUARIOS }

// El servidor mandó un rol que esta versión de la app no conoce (p. ej. un rol nuevo en un backend más reciente).
class RolDesconocidoException(val rol: String) : Exception("Rol desconocido: $rol")

// Cada rol es una subclase que define sus permisos y secciones: la UI usa usuario.secciones y usuario.puede(),
// nunca un when(rol) (polimorfismo). El backend sigue siendo quien autoriza de verdad; esto solo ordena la interfaz.
sealed class Usuario(val id: Long, val email: String, val nombre: String, val telefono: String?) {
    abstract val rol: Rol
    abstract val permisos: Set<Permiso>
    abstract val secciones: Set<Seccion>

    // Los roles que gestionan datos de terceros piden biometría antes de entrar.
    open val requiereBiometria: Boolean = false

    open fun puede(permiso: Permiso): Boolean = permiso in permisos

    class Colaborador(id: Long, email: String, nombre: String, telefono: String?) : Usuario(id, email, nombre, telefono) {
        override val rol = Rol.COLABORADOR
        override val permisos = setOf(Permiso.VER_MIS_SOLICITUDES)
        override val secciones = setOf(Seccion.PERFIL, Seccion.MIS_SOLICITUDES)
    }

    class GestorVinculacion(id: Long, email: String, nombre: String, telefono: String?) : Usuario(id, email, nombre, telefono) {
        override val rol = Rol.GESTOR_VINCULACION
        override val permisos = setOf(Permiso.GESTIONAR_SOLICITUDES)
        override val secciones = setOf(Seccion.PERFIL, Seccion.REGISTROS)
        override val requiereBiometria = true
    }

    class EditorContenidos(id: Long, email: String, nombre: String, telefono: String?) : Usuario(id, email, nombre, telefono) {
        override val rol = Rol.EDITOR_CONTENIDOS
        override val permisos = setOf(Permiso.EDITAR_CATALOGO)
        override val secciones = setOf(Seccion.PERFIL, Seccion.CATALOGO)
    }

    // Superconjunto de todos los demás roles.
    class Administrador(id: Long, email: String, nombre: String, telefono: String?) : Usuario(id, email, nombre, telefono) {
        override val rol = Rol.ADMIN
        override val permisos = Permiso.entries.toSet()
        override val secciones = Seccion.entries.toSet()
        override val requiereBiometria = true
        override fun puede(permiso: Permiso) = true
    }

    companion object {
        fun desde(rol: String, id: Long, email: String, nombre: String, telefono: String?): Usuario =
            when (rol) {
                Rol.COLABORADOR.name -> Colaborador(id, email, nombre, telefono)
                Rol.GESTOR_VINCULACION.name -> GestorVinculacion(id, email, nombre, telefono)
                Rol.EDITOR_CONTENIDOS.name -> EditorContenidos(id, email, nombre, telefono)
                Rol.ADMIN.name -> Administrador(id, email, nombre, telefono)
                else -> throw RolDesconocidoException(rol)
            }
    }
}
