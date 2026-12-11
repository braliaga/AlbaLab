package cl.duoc.albalab

import cl.duoc.albalab.data.model.Rol
import cl.duoc.albalab.data.model.Usuario
import cl.duoc.albalab.data.remote.ApiAlbaLab
import cl.duoc.albalab.data.remote.ErrorApi
import cl.duoc.albalab.data.remote.Sesion
import cl.duoc.albalab.data.remote.dto.CambioClaveDto
import cl.duoc.albalab.data.remote.dto.CambioRolDto
import cl.duoc.albalab.data.remote.dto.PerfilDto
import cl.duoc.albalab.data.remote.dto.ProductoDto
import cl.duoc.albalab.data.remote.dto.ProductoRequestDto
import cl.duoc.albalab.data.remote.dto.RecuperarDto
import cl.duoc.albalab.data.remote.dto.RegistroUsuarioDto
import cl.duoc.albalab.data.remote.dto.RestablecerDto
import cl.duoc.albalab.data.remote.dto.TokenDto
import cl.duoc.albalab.repository.AuthRepository
import cl.duoc.albalab.repository.ContenidoRepository
import cl.duoc.albalab.repository.RegistroRepository
import cl.duoc.albalab.repository.UsuariosRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class RepositoriosCuentaTest {
    private val api: ApiAlbaLab = mockk()
    private val dao = FakeRegistroDao()
    private val auth = AuthRepository(api, dao)
    private val sinCuerpo: Response<Unit> = Response.success(Unit)

    @Before
    fun preparar() {
        dao.lista.value = listOf(Fixtures.registro(id = 1))
    }

    @After
    fun limpiar() = Sesion.cerrar()

    @Test
    fun loginIniciaSesionConUsuarioPolimorficoYLimpiaLaCache() = runTest {
        coEvery { api.login(any()) } returns TokenDto("jwt", "colab@albalab.cl", "Colab", "COLABORADOR", 3600)

        val u = auth.login(" colab@albalab.cl ", "Alba2026!").getOrThrow()

        assertTrue(u is Usuario.Colaborador)
        assertEquals("jwt", Sesion.token)
        assertEquals(u, Sesion.usuario)
        assertEquals("Colab", Sesion.nombre)
        assertTrue(dao.lista.value.isEmpty())
    }

    @Test
    fun loginFallidoNoToscaLaCacheNiLaSesion() = runTest {
        coEvery { api.login(any()) } throws Fixtures.httpError(400)

        assertTrue(auth.login("a@mail.cl", "x").isFailure)

        assertEquals(1, dao.lista.value.size)
        assertFalse(Sesion.activa)
    }

    @Test
    fun loginConRolDesconocidoFallaConMensajeYSinSesion() = runTest {
        coEvery { api.login(any()) } returns TokenDto("jwt", "a@mail.cl", "Ana", "ALIEN", 3600)

        val e = auth.login("a@mail.cl", "x").exceptionOrNull()

        assertTrue(e is ErrorApi.Servidor)
        assertFalse(Sesion.activa)
    }

    @Test
    fun cerrarSesionLimpiaSesionYCache() = runTest {
        Sesion.iniciar("t", Fixtures.gestor())

        auth.cerrarSesion()

        assertNull(Sesion.usuario)
        assertTrue(dao.lista.value.isEmpty())
    }

    @Test
    fun registrarDevuelveElUsuarioCreado() = runTest {
        coEvery { api.registrar(RegistroUsuarioDto("ana@mail.cl", "Ana Pérez", "Clave2026")) } returns Fixtures.usuarioDto()

        val u = auth.registrar(" ana@mail.cl", "Ana Pérez ", "Clave2026").getOrThrow()

        assertEquals(Rol.COLABORADOR, u.rol)
    }

    @Test
    fun registrarConCorreoRepetidoMuestraElMensajeDelServidor() = runTest {
        coEvery { api.registrar(any()) } throws Fixtures.httpError(409, """{"message":"El correo ya está registrado"}""")

        assertEquals("El correo ya está registrado", auth.registrar("a@mail.cl", "Ana", "Clave2026").exceptionOrNull()?.message)
    }

    @Test
    fun recuperarYRestablecer() = runTest {
        coEvery { api.recuperar(RecuperarDto("a@mail.cl")) } returns sinCuerpo
        coEvery { api.restablecer(RestablecerDto("a@mail.cl", "123456", "Nueva2026")) } returns sinCuerpo

        assertTrue(auth.recuperar("a@mail.cl").isSuccess)
        assertTrue(auth.restablecer("a@mail.cl", "123456", "Nueva2026").isSuccess)
    }

    @Test
    fun restablecerConCodigoInvalidoFalla() = runTest {
        coEvery { api.restablecer(any()) } returns Response.error(400, "".toResponseBody())

        assertTrue(auth.restablecer("a@mail.cl", "000000", "Nueva2026").exceptionOrNull() is ErrorApi.Servidor)
    }

    @Test
    fun perfilYActualizarPerfilRefrescanLaSesion() = runTest {
        Sesion.iniciar("t", Fixtures.gestor())
        coEvery { api.perfil() } returns Fixtures.usuarioDto("GESTOR_VINCULACION", telefono = "911111111")
        coEvery { api.actualizarPerfil(PerfilDto("Ana Pérez", null)) } returns Fixtures.usuarioDto("GESTOR_VINCULACION")

        assertEquals("911111111", auth.perfil().getOrThrow().telefono)
        assertEquals("911111111", Sesion.usuario?.telefono)
        assertNull(auth.actualizarPerfil(" Ana Pérez ", "").getOrThrow().telefono)
        assertEquals("Ana Pérez", Sesion.nombre)
    }

    @Test
    fun cambiarClaveConActualIncorrectaMuestraElMensaje() = runTest {
        coEvery { api.cambiarClave(CambioClaveDto("mala", "Nueva2026")) } throws
            Fixtures.httpError(400, """{"message":"La contraseña actual no coincide"}""")

        assertEquals("La contraseña actual no coincide", auth.cambiarClave("mala", "Nueva2026").exceptionOrNull()?.message)
    }

    @Test
    fun tokenVencidoEnCualquierLlamadaCierraLaSesion() = runTest {
        Sesion.iniciar("t", Fixtures.gestor())
        coEvery { api.perfil() } throws Fixtures.httpError(401)

        assertTrue(auth.perfil().exceptionOrNull() is ErrorApi.NoAutorizado)
        assertFalse(Sesion.activa)
    }

    @Test
    fun usuariosListaYCambiaRol() = runTest {
        val repo = UsuariosRepository(api)
        coEvery { api.usuarios() } returns listOf(Fixtures.usuarioDto(), Fixtures.usuarioDto("ADMIN", id = 6))
        coEvery { api.cambiarRol(5, CambioRolDto("EDITOR_CONTENIDOS")) } returns Fixtures.usuarioDto("EDITOR_CONTENIDOS")

        assertEquals(2, repo.listar().getOrThrow().size)
        assertEquals(Rol.EDITOR_CONTENIDOS, repo.cambiarRol(5, Rol.EDITOR_CONTENIDOS).getOrThrow().rol)
    }

    @Test
    fun usuariosPropioRolDevuelve400ConMensaje() = runTest {
        coEvery { api.cambiarRol(any(), any()) } throws Fixtures.httpError(400, """{"message":"No puedes cambiar tu propio rol"}""")

        assertEquals("No puedes cambiar tu propio rol", UsuariosRepository(api).cambiarRol(1, Rol.ADMIN).exceptionOrNull()?.message)
    }

    @Test
    fun productosCrearActualizarYEliminar() = runTest {
        val repo = ContenidoRepository(api)
        val pedido = ProductoRequestDto("Kit", "Desc", 1000, null)
        coEvery { api.crearProducto(pedido) } returns ProductoDto(7, "Kit", "Desc", 1000, null)
        coEvery { api.actualizarProducto(7, pedido) } returns ProductoDto(7, "Kit", "Desc", 1000, null)
        coEvery { api.eliminarProducto(7) } returns sinCuerpo
        coEvery { api.productos() } returns listOf(ProductoDto(7, "Kit", "Desc", 1000, "u"))

        assertEquals(7, repo.crearProducto(" Kit", "Desc", 1000, "  ").getOrThrow().id)
        assertEquals(7, repo.actualizarProducto(7, "Kit", "Desc", 1000, "").getOrThrow().id)
        assertTrue(repo.eliminarProducto(7).isSuccess)
        assertEquals("u", repo.productos().getOrThrow().single().imagenUrl)
    }

    @Test
    fun eliminarProductoSinPermisoFalla() = runTest {
        coEvery { api.eliminarProducto(1) } returns Response.error(403, "".toResponseBody())

        assertTrue(ContenidoRepository(api).eliminarProducto(1).isFailure)
    }

    @Test
    fun misSolicitudesNoEscribeEnLaCache() = runTest {
        dao.lista.value = emptyList()
        coEvery { api.misSolicitudes() } returns listOf(Fixtures.dto(Fixtures.registro(id = 9)))

        val lista = RegistroRepository(dao, api).misSolicitudes().getOrThrow()

        assertEquals(9, lista.single().id)
        assertTrue(dao.lista.value.isEmpty())
        coVerify(exactly = 0) { api.listarSolicitudes() }
    }
}
