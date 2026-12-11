package cl.duoc.albalab

import cl.duoc.albalab.data.model.Permiso
import cl.duoc.albalab.data.model.Rol
import cl.duoc.albalab.data.model.RolDesconocidoException
import cl.duoc.albalab.data.model.Seccion
import cl.duoc.albalab.data.model.Usuario
import cl.duoc.albalab.data.remote.requiereToken
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UsuarioTest {
    private fun de(rol: Rol) = Usuario.desde(rol.name, 1, "a@mail.cl", "Ana", null)

    @Test
    fun cadaRolCreaSuSubclaseConSusSecciones() {
        assertTrue(de(Rol.COLABORADOR) is Usuario.Colaborador)
        assertEquals(setOf(Seccion.PERFIL, Seccion.MIS_SOLICITUDES), de(Rol.COLABORADOR).secciones)
        assertEquals(setOf(Seccion.PERFIL, Seccion.REGISTROS), de(Rol.GESTOR_VINCULACION).secciones)
        assertEquals(setOf(Seccion.PERFIL, Seccion.CATALOGO), de(Rol.EDITOR_CONTENIDOS).secciones)
        assertEquals(Rol.ADMIN, de(Rol.ADMIN).rol)
    }

    @Test
    fun cadaRolSoloPuedeLoSuyo() {
        assertTrue(de(Rol.COLABORADOR).puede(Permiso.VER_MIS_SOLICITUDES))
        assertFalse(de(Rol.COLABORADOR).puede(Permiso.GESTIONAR_SOLICITUDES))
        assertTrue(de(Rol.GESTOR_VINCULACION).puede(Permiso.GESTIONAR_SOLICITUDES))
        assertFalse(de(Rol.GESTOR_VINCULACION).puede(Permiso.EDITAR_CATALOGO))
        assertTrue(de(Rol.EDITOR_CONTENIDOS).puede(Permiso.EDITAR_CATALOGO))
        assertFalse(de(Rol.EDITOR_CONTENIDOS).puede(Permiso.ADMINISTRAR_USUARIOS))
    }

    @Test
    fun administradorEsSuperconjuntoDeTodos() {
        val admin = de(Rol.ADMIN)
        Permiso.entries.forEach { assertTrue(admin.puede(it)) }
        Rol.entries.forEach { rol ->
            assertTrue(admin.secciones.containsAll(de(rol).secciones))
            assertTrue(admin.permisos.containsAll(de(rol).permisos))
        }
    }

    @Test
    fun biometriaSoloParaGestorYAdmin() {
        assertTrue(de(Rol.GESTOR_VINCULACION).requiereBiometria)
        assertTrue(de(Rol.ADMIN).requiereBiometria)
        assertFalse(de(Rol.COLABORADOR).requiereBiometria)
        assertFalse(de(Rol.EDITOR_CONTENIDOS).requiereBiometria)
    }

    @Test
    fun rolDesconocidoLanzaExcepcionPropia() {
        val e = runCatching { Usuario.desde("SUPERHEROE", 1, "a@mail.cl", "Ana", null) }.exceptionOrNull()
        assertTrue(e is RolDesconocidoException)
        assertEquals("SUPERHEROE", (e as RolDesconocidoException).rol)
    }

    @Test
    fun soloLasRutasPublicasDeAuthVanSinToken() {
        listOf("/auth/login", "/auth/register", "/auth/recuperar", "/auth/restablecer", "auth/login")
            .forEach { assertFalse(it, requiereToken(it)) }
        listOf("/auth/perfil", "/auth/perfil/password", "/auth/usuarios", "/solicitudes", "/solicitudes/mias", "/productos/3")
            .forEach { assertTrue(it, requiereToken(it)) }
    }
}
