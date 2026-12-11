package cl.duoc.albalab

import cl.duoc.albalab.viewmodel.Validaciones
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidacionesCuentaTest {
    @Test
    fun claveNueva() {
        assertNull(Validaciones.claveNueva("Alba2026!"))
        assertNotNull(Validaciones.claveNueva("abc123"))
        assertNotNull(Validaciones.claveNueva("soloLetras"))
        assertNotNull(Validaciones.claveNueva("12345678"))
    }

    @Test
    fun confirmacion() {
        assertNull(Validaciones.confirmacion("abc12345", "abc12345"))
        assertNotNull(Validaciones.confirmacion("abc12345", "abc1234"))
    }

    @Test
    fun codigo() {
        assertNull(Validaciones.codigo("123456"))
        assertNotNull(Validaciones.codigo("12345"))
        assertNotNull(Validaciones.codigo("12345a"))
    }

    @Test
    fun precio() {
        assertNull(Validaciones.precio("0"))
        assertNull(Validaciones.precio("18500"))
        assertNotNull(Validaciones.precio("-1"))
        assertNotNull(Validaciones.precio("12,5"))
        assertNotNull(Validaciones.precio(""))
    }

    @Test
    fun telefonoOpcionalYDescripcion() {
        assertNull(Validaciones.telefonoOpcional(""))
        assertNull(Validaciones.telefonoOpcional("912345678"))
        assertNotNull(Validaciones.telefonoOpcional("123"))
        assertNull(Validaciones.descripcion("Kit solidario"))
        assertNotNull(Validaciones.descripcion("  "))
    }
}
