package sv.edu.utec.etps1.registroincidencias

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import sv.edu.utec.etps1.registroincidencias.viewmodel.RegistroIncidenciasViewModel
import sv.edu.utec.etps1.registroincidencias.viewmodel.ResultadoValidacionMonto

class ExampleUnitTest {
    @Test
    fun validarMontoEstricto_rechazaDoblePuntoYFormatosInvalidos() {
        val doblePunto = RegistroIncidenciasViewModel.validarMontoEstricto("100..1")
        assertTrue(doblePunto is ResultadoValidacionMonto.Error)

        val multiPunto = RegistroIncidenciasViewModel.validarMontoEstricto("12.3.4")
        assertTrue(multiPunto is ResultadoValidacionMonto.Error)

        val texto = RegistroIncidenciasViewModel.validarMontoEstricto("abc")
        assertTrue(texto is ResultadoValidacionMonto.Error)

        val cero = RegistroIncidenciasViewModel.validarMontoEstricto("0")
        assertTrue(cero is ResultadoValidacionMonto.Error)

        val negativo = RegistroIncidenciasViewModel.validarMontoEstricto("-50")
        assertTrue(negativo is ResultadoValidacionMonto.Error)

        val tresDecimales = RegistroIncidenciasViewModel.validarMontoEstricto("10.123")
        assertTrue(tresDecimales is ResultadoValidacionMonto.Error)
    }

    @Test
    fun validarMontoEstricto_aceptaMontosValidos() {
        val entero = RegistroIncidenciasViewModel.validarMontoEstricto("100")
        assertTrue(entero is ResultadoValidacionMonto.Valido)
        assertEquals(100.0, (entero as ResultadoValidacionMonto.Valido).valor, 0.001)

        val decimal = RegistroIncidenciasViewModel.validarMontoEstricto("100.50")
        assertTrue(decimal is ResultadoValidacionMonto.Valido)
        assertEquals(100.50, (decimal as ResultadoValidacionMonto.Valido).valor, 0.001)

        val comaDecimal = RegistroIncidenciasViewModel.validarMontoEstricto("45,25")
        assertTrue(comaDecimal is ResultadoValidacionMonto.Valido)
        assertEquals(45.25, (comaDecimal as ResultadoValidacionMonto.Valido).valor, 0.001)
    }

    @Test
    fun presupuestoNoSeDesactivaAnteEntradaInvalida() {
        val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined)
        val vm = RegistroIncidenciasViewModel(customScope = scope)
        assertNull(vm.guardarPresupuestoDesdeTexto("500.00"))
        assertEquals(500.0, vm.presupuestoMensual.value, 0.001)

        val error = vm.guardarPresupuestoDesdeTexto("100..1")
        assertNotNull(error)
        assertEquals(500.0, vm.presupuestoMensual.value, 0.001)
    }

    @Test
    fun limitesDeCaracteresEnConceptoYNota() {
        val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined)
        val vm = RegistroIncidenciasViewModel(customScope = scope)
        vm.actualizarConcepto("a".repeat(80))
        assertEquals(RegistroIncidenciasViewModel.MAX_CONCEPTO_CHARS, vm.concepto.length)
        assertNotNull(vm.errorConcepto)

        vm.actualizarNota("b".repeat(200))
        assertEquals(RegistroIncidenciasViewModel.MAX_NOTA_CHARS, vm.nota.length)
        assertNotNull(vm.errorNota)
    }

    @Test
    fun personalizacionDeCategoriasMetodosYGastosRapidos() {
        val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined)
        val vm = RegistroIncidenciasViewModel(customScope = scope)
        assertNull(vm.agregarCategoria("Salud"))
        assertTrue(vm.categoriasDisponibles.value.contains("Salud"))
        assertNotNull(vm.agregarCategoria("salud")) // Duplicado rechazado

        assertNull(vm.agregarMetodoPago("Chivo Wallet"))
        assertTrue(vm.metodosPagoDisponibles.value.contains("Chivo Wallet"))

        val (errC, errM) = vm.actualizarGastoRapido(1, "Gasolina", "20.00", "Transporte", "Tarjeta")
        assertNull(errC)
        assertNull(errM)
        val actualizado = vm.gastosRapidos.value.first { it.id == 1 }
        assertEquals("Gasolina", actualizado.concepto)
        assertEquals(20.0, actualizado.monto, 0.001)
    }

    @Test
    fun perfilUsuarioValidacionGuardadoYBorradoTotal() {
        val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined)
        val vm = RegistroIncidenciasViewModel(customScope = scope)

        // Nombre vacío debe devolver error inline en "nombre"
        val erroresVacio = vm.guardarPerfilUsuario("", "", "", "", 0)
        assertNotNull(erroresVacio["nombre"])

        // Solo con el nombre basta para identificar el perfil
        val erroresSoloNombre = vm.guardarPerfilUsuario(
            nombreRaw = "Enrique Ibarra",
            aliasRaw = "@enrique",
            ocupacionRaw = "Ingeniería",
            objetivoRaw = "Ahorrar 20% mensual",
            avatarColorIndex = 2
        )
        assertTrue(erroresSoloNombre.isEmpty())
        assertTrue(vm.perfilUsuario.value.estaConfigurado)
        assertEquals("Enrique", vm.perfilUsuario.value.primerNombre)
        assertEquals("EI", vm.perfilUsuario.value.iniciales)

        // También personalizamos presupuesto y categoría antes de borrar usuario y datos
        assertNull(vm.guardarPresupuestoDesdeTexto("400"))
        assertNull(vm.agregarCategoria("Viajes"))

        var callbackEjecutado = false
        vm.borrarUsuarioYDatos { callbackEjecutado = true }
        assertTrue(callbackEjecutado)
        assertEquals("", vm.perfilUsuario.value.nombre)
        assertEquals(0.0, vm.presupuestoMensual.value, 0.001)
        assertTrue(!vm.categoriasDisponibles.value.contains("Viajes"))
    }
}
