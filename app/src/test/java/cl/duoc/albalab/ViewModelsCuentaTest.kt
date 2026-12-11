package cl.duoc.albalab

import cl.duoc.albalab.data.model.Rol
import cl.duoc.albalab.data.remote.ApiAlbaLab
import cl.duoc.albalab.data.remote.Sesion
import cl.duoc.albalab.data.remote.dto.ProductoDto
import cl.duoc.albalab.data.remote.dto.TokenDto
import cl.duoc.albalab.repository.AuthRepository
import cl.duoc.albalab.repository.ContenidoRepository
import cl.duoc.albalab.repository.RegistroRepository
import cl.duoc.albalab.repository.UsuariosRepository
import cl.duoc.albalab.viewmodel.EdicionProductoViewModel
import cl.duoc.albalab.viewmodel.LoginViewModel
import cl.duoc.albalab.viewmodel.MisSolicitudesViewModel
import cl.duoc.albalab.viewmodel.PasoRecuperacion
import cl.duoc.albalab.viewmodel.PerfilViewModel
import cl.duoc.albalab.viewmodel.ProductosViewModel
import cl.duoc.albalab.viewmodel.RecuperarViewModel
import cl.duoc.albalab.viewmodel.RegistroUsuarioViewModel
import cl.duoc.albalab.viewmodel.UsuariosViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelsCuentaTest {
    private val api: ApiAlbaLab = mockk()
    private val dao = FakeRegistroDao()
    private val auth = AuthRepository(api, dao)
    private val sinCuerpo: Response<Unit> = Response.success(Unit)

    @Before
    fun preparar() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun limpiar() {
        Dispatchers.resetMain()
        Sesion.cerrar()
    }

    @Test
    fun loginExponeElUsuarioParaEnrutar() {
        coEvery { api.login(any()) } returns TokenDto("jwt", "g@albalab.cl", "Gestor", "GESTOR_VINCULACION", 3600)
        val vm = LoginViewModel(auth)

        vm.onEmail("g@albalab.cl")
        vm.onPassword("Alba2026!")
        vm.ingresar()

        assertEquals(Rol.GESTOR_VINCULACION, vm.estado.value.usuario?.rol)
        assertTrue(vm.estado.value.usuario!!.requiereBiometria)
    }

    // ---------- Registro de usuario ----------
    @Test
    fun registroInvalidoMarcaTodosLosCamposYNoLlamaAlServidor() {
        val vm = RegistroUsuarioViewModel(auth)
        vm.onNombre("Ana Pérez")
        vm.onEmail("ana@mail.cl")
        vm.onPassword("Clave2026")
        vm.onConfirmacion("Otra2026")

        vm.registrar()
        assertNotNull(vm.estado.value.errorConfirmacion)

        val vacio = RegistroUsuarioViewModel(auth)
        vacio.registrar()
        val s = vacio.estado.value
        assertNotNull(s.errorNombre); assertNotNull(s.errorEmail); assertNotNull(s.errorPassword)
        coVerify(exactly = 0) { api.registrar(any()) }
    }

    @Test
    fun registroCorrectoYConError() {
        coEvery { api.registrar(any()) } returns Fixtures.usuarioDto()
        val vm = RegistroUsuarioViewModel(auth)
        vm.onNombre("Ana Pérez"); vm.onEmail("ana@mail.cl"); vm.onPassword("Clave2026"); vm.onConfirmacion("Clave2026")

        vm.registrar()

        assertTrue(vm.estado.value.registroOk)
        assertEquals("", vm.estado.value.password)

        coEvery { api.registrar(any()) } throws IOException()
        vm.onPassword("Clave2026"); vm.onConfirmacion("Clave2026")
        vm.registrar()
        assertNotNull(vm.estado.value.error)
        assertFalse(vm.estado.value.cargando)
    }

    // ---------- Recuperar contraseña ----------
    @Test
    fun recuperarPasaPorLosTresPasos() {
        coEvery { api.recuperar(any()) } returns sinCuerpo
        coEvery { api.restablecer(any()) } returns sinCuerpo
        val vm = RecuperarViewModel(auth)

        vm.enviarCodigo()
        assertNotNull(vm.estado.value.errorEmail)
        assertEquals(PasoRecuperacion.CORREO, vm.estado.value.paso)

        vm.onEmail("ana@mail.cl")
        vm.enviarCodigo()
        assertEquals(PasoRecuperacion.CODIGO, vm.estado.value.paso)

        vm.restablecer()
        assertNotNull(vm.estado.value.errorCodigo)
        assertNotNull(vm.estado.value.errorPassword)

        vm.onCodigo("123456"); vm.onPassword("Nueva2026"); vm.onConfirmacion("Nueva2026")
        vm.restablecer()
        assertEquals(PasoRecuperacion.LISTO, vm.estado.value.paso)
    }

    @Test
    fun recuperarConCodigoVencidoMuestraErrorYPermiteVolver() {
        coEvery { api.recuperar(any()) } returns sinCuerpo
        coEvery { api.restablecer(any()) } throws Fixtures.httpError(400, """{"message":"Código inválido o vencido"}""")
        val vm = RecuperarViewModel(auth)
        vm.onEmail("ana@mail.cl"); vm.enviarCodigo()
        vm.onCodigo("123456"); vm.onPassword("Nueva2026"); vm.onConfirmacion("Nueva2026")

        vm.restablecer()
        assertEquals("Código inválido o vencido", vm.estado.value.error)
        assertEquals(PasoRecuperacion.CODIGO, vm.estado.value.paso)

        vm.volverAlCorreo()
        assertEquals(PasoRecuperacion.CORREO, vm.estado.value.paso)
        assertNull(vm.estado.value.error)
    }

    @Test
    fun recuperarSinConexionMuestraError() {
        coEvery { api.recuperar(any()) } throws IOException()
        val vm = RecuperarViewModel(auth)
        vm.onEmail("ana@mail.cl")

        vm.enviarCodigo()

        assertNotNull(vm.estado.value.error)
        assertEquals(PasoRecuperacion.CORREO, vm.estado.value.paso)
    }

    // ---------- Perfil ----------
    private fun perfilVm(): PerfilViewModel {
        Sesion.iniciar("t", Fixtures.gestor())
        coEvery { api.perfil() } returns Fixtures.usuarioDto("GESTOR_VINCULACION", telefono = "911111111")
        return PerfilViewModel(auth)
    }

    @Test
    fun perfilCargaYGuardaConTelefonoOpcional() {
        val vm = perfilVm()
        assertEquals("911111111", vm.estado.value.telefono)

        vm.onTelefono("12")
        vm.guardar()
        assertNotNull(vm.estado.value.errorTelefono)

        coEvery { api.actualizarPerfil(any()) } returns Fixtures.usuarioDto("GESTOR_VINCULACION")
        vm.onTelefono("")
        vm.onNombre("Ana Pérez")
        vm.guardar()
        assertTrue(vm.estado.value.perfilGuardado)
        assertNull(vm.estado.value.errorTelefono)
    }

    @Test
    fun perfilNombreInvalidoNoGuarda() {
        val vm = perfilVm()
        vm.onNombre("")
        vm.guardar()

        assertNotNull(vm.estado.value.errorNombre)
        coVerify(exactly = 0) { api.actualizarPerfil(any()) }
    }

    @Test
    fun perfilCambiarClaveValidaYLlama() {
        val vm = perfilVm()
        vm.cambiarClave()
        val s = vm.estado.value
        assertNotNull(s.errorClaveActual); assertNotNull(s.errorClaveNueva)

        coEvery { api.cambiarClave(any()) } returns sinCuerpo
        vm.onClaveActual("Alba2026!"); vm.onClaveNueva("Nueva2026"); vm.onConfirmacion("Nueva2026")
        vm.cambiarClave()
        assertTrue(vm.estado.value.claveCambiada)
        assertEquals("", vm.estado.value.claveNueva)
    }

    @Test
    fun perfilClaveActualIncorrectaMuestraError() {
        val vm = perfilVm()
        coEvery { api.cambiarClave(any()) } throws Fixtures.httpError(400, """{"message":"La contraseña actual no coincide"}""")
        vm.onClaveActual("mala"); vm.onClaveNueva("Nueva2026"); vm.onConfirmacion("Nueva2026")

        vm.cambiarClave()

        assertEquals("La contraseña actual no coincide", vm.estado.value.error)
        assertFalse(vm.estado.value.claveCambiada)
    }

    @Test
    fun perfilConTokenVencidoMarcaSesionExpirada() {
        Sesion.iniciar("t", Fixtures.gestor())
        coEvery { api.perfil() } throws Fixtures.httpError(401)

        val vm = PerfilViewModel(auth)

        assertTrue(vm.estado.value.sesionExpirada)
        assertFalse(Sesion.activa)
    }

    @Test
    fun perfilCerrarSesionLimpiaSesionYCache() {
        val vm = perfilVm()
        dao.lista.value = listOf(Fixtures.registro())

        vm.cerrarSesion()

        assertTrue(vm.estado.value.sesionCerrada)
        assertFalse(Sesion.activa)
        assertTrue(dao.lista.value.isEmpty())
    }

    @Test
    fun perfilSinSesionMuestraElErrorDelServidor() {
        coEvery { api.perfil() } throws IOException()

        val vm = PerfilViewModel(auth)

        assertNull(vm.estado.value.usuario)
        assertNotNull(vm.estado.value.error)
    }

    // ---------- Usuarios (admin) ----------
    @Test
    fun usuariosListaYCambiaRol() {
        coEvery { api.usuarios() } returns listOf(Fixtures.usuarioDto(), Fixtures.usuarioDto("ADMIN", id = 6))
        coEvery { api.cambiarRol(5, any()) } returns Fixtures.usuarioDto("EDITOR_CONTENIDOS")
        val vm = UsuariosViewModel(UsuariosRepository(api))
        assertEquals(2, vm.estado.value.usuarios.size)

        vm.cambiarRol(vm.estado.value.usuarios[0], Rol.EDITOR_CONTENIDOS)

        assertEquals(Rol.EDITOR_CONTENIDOS, vm.estado.value.usuarios[0].rol)
        assertEquals(Rol.ADMIN, vm.estado.value.usuarios[1].rol)
    }

    @Test
    fun usuariosErrorPorPropioRolYSesionExpirada() {
        coEvery { api.usuarios() } returns listOf(Fixtures.usuarioDto("ADMIN", id = 6))
        coEvery { api.cambiarRol(any(), any()) } throws Fixtures.httpError(400, """{"message":"No puedes cambiar tu propio rol"}""")
        val vm = UsuariosViewModel(UsuariosRepository(api))

        vm.cambiarRol(vm.estado.value.usuarios[0], Rol.COLABORADOR)
        assertEquals("No puedes cambiar tu propio rol", vm.estado.value.error)

        Sesion.iniciar("t", Fixtures.gestor())
        coEvery { api.usuarios() } throws Fixtures.httpError(401)
        vm.cargar()
        assertTrue(vm.estado.value.sesionExpirada)
        assertFalse(Sesion.activa)
    }

    // ---------- Productos ----------
    @Test
    fun productosListaYElimina() {
        coEvery { api.productos() } returns listOf(ProductoDto(1, "A", "d", 10, null), ProductoDto(2, "B", "d", 20, null))
        coEvery { api.eliminarProducto(1) } returns sinCuerpo
        val vm = ProductosViewModel(ContenidoRepository(api))

        vm.eliminar(1)

        assertEquals(listOf(2), vm.estado.value.productos.map { it.id })
        assertEquals(1, vm.estado.value.eliminados)
    }

    @Test
    fun productosEliminarConErrorYSesionExpirada() {
        coEvery { api.productos() } returns listOf(ProductoDto(1, "A", "d", 10, null))
        coEvery { api.eliminarProducto(1) } throws Fixtures.httpError(401)
        val vm = ProductosViewModel(ContenidoRepository(api))

        vm.eliminar(1)

        assertTrue(vm.estado.value.sesionExpirada)
        assertEquals(1, vm.estado.value.productos.size)

        coEvery { api.productos() } throws IOException()
        vm.cargar()
        assertNotNull(vm.estado.value.error)
    }

    @Test
    fun edicionProductoValidaYCrea() {
        coEvery { api.crearProducto(any()) } returns ProductoDto(9, "Kit", "Desc", 1000, null)
        val vm = EdicionProductoViewModel(ContenidoRepository(api))

        vm.guardar()
        val s = vm.estado.value
        assertNotNull(s.errorNombre); assertNotNull(s.errorDescripcion); assertNotNull(s.errorPrecio)

        vm.onNombre("Kit"); vm.onDescripcion("Desc"); vm.onPrecio("1000"); vm.onImagenUrl("")
        vm.guardar()

        assertTrue(vm.estado.value.guardadoOk)
        coVerify { api.crearProducto(match { it.imagenUrl == null && it.precioClp == 1000 }) }
    }

    @Test
    fun edicionProductoNoRecargaSiYaEstaCargado() {
        coEvery { api.productos() } returns listOf(ProductoDto(1, "A", "d", 10, null))
        val vm = EdicionProductoViewModel(ContenidoRepository(api))

        vm.cargar(1)
        vm.onNombre("Editado")
        vm.cargar(1)

        assertEquals("Editado", vm.estado.value.nombre)
        coVerify(exactly = 1) { api.productos() }
    }

    @Test
    fun edicionProductoCargaYActualiza() {
        coEvery { api.productos() } returns listOf(ProductoDto(3, "Kit", "Desc", 1000, "u"))
        coEvery { api.actualizarProducto(3, any()) } returns ProductoDto(3, "Kit 2", "Desc", 1000, "u")
        val vm = EdicionProductoViewModel(ContenidoRepository(api))

        vm.cargar(3)
        assertEquals("1000", vm.estado.value.precio)
        vm.onNombre("Kit 2")
        vm.guardar()

        assertTrue(vm.estado.value.guardadoOk)
        coVerify { api.actualizarProducto(3, match { it.nombre == "Kit 2" }) }
    }

    @Test
    fun edicionProductoInexistenteOConErrorMuestraMensaje() {
        coEvery { api.productos() } returns emptyList()
        val vm = EdicionProductoViewModel(ContenidoRepository(api))
        vm.cargar(3)
        assertNotNull(vm.estado.value.error)

        coEvery { api.productos() } throws Fixtures.httpError(401)
        vm.cargar(3)
        assertTrue(vm.estado.value.sesionExpirada)

        coEvery { api.crearProducto(any()) } throws IOException()
        vm.onNombre("Kit"); vm.onDescripcion("Desc"); vm.onPrecio("1")
        vm.guardar()
        assertFalse(vm.estado.value.guardadoOk)
    }

    // ---------- Mis solicitudes (colaborador) ----------
    @Test
    fun misSolicitudesCargaYRecarga() {
        coEvery { api.misSolicitudes() } returns listOf(Fixtures.dto(Fixtures.registro(id = 4)))
        val vm = MisSolicitudesViewModel(RegistroRepository(dao, api))
        assertEquals(4, vm.estado.value.solicitudes.single().id)

        coEvery { api.misSolicitudes() } throws Fixtures.httpError(401)
        vm.recargar()

        assertTrue(vm.estado.value.sesionExpirada)
        assertNotNull(vm.estado.value.error)
    }
}
