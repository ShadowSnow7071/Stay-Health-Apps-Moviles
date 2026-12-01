package com.avance_proyecto.bienestar_salud

import com.avance_proyecto.bienestar_salud.data.ValidadorRegistro
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Pruebas de las reglas del registro (usuario y contraseña).
class ValidadorRegistroTest {

    @Test
    fun usuario_conEspacioEsValido() {
        assertNull(ValidadorRegistro.validarNombreUsuario("Carlos Ruiz"))
    }

    @Test
    fun usuario_muyCortoOConCaracteresRarosEsInvalido() {
        assertNotNull(ValidadorRegistro.validarNombreUsuario("al"))
        assertNotNull(ValidadorRegistro.validarNombreUsuario("user@domain"))
    }

    @Test
    fun password_sinSimboloEsInvalida() {
        assertFalse(ValidadorRegistro.passwordValida("Clave1234"))
    }

    @Test
    fun password_completaEsValida() {
        assertTrue(ValidadorRegistro.passwordValida("ClaveSegura123#"))
    }

    @Test
    fun password_elEspacioNoCuentaComoSimbolo() {
        assertFalse(ValidadorRegistro.passwordValida("Abcdef1 "))
    }

    @Test
    fun password_cadaRequisitoSeEvaluaPorSeparado() {
        fun cumplidos(p: String) = ValidadorRegistro.requisitosPassword(p).map { it.cumplido }
        // [largo, mayúscula, número, símbolo]
        assertEquals(listOf(true, false, true, true), cumplidos("clave123!"))
        assertEquals(listOf(true, true, false, true), cumplidos("Clavegen!"))
        assertEquals(listOf(false, true, true, true), cumplidos("A1!"))
    }

    @Test
    fun registro_enumeraLoQueFalta() {
        assertNull(ValidadorRegistro.validarRegistro("Carlos Ruiz", "ClaveSegura123#"))
        assertEquals(
            "La contraseña debe cumplir: Al menos una letra mayúscula, Al menos un número, Al menos un símbolo (ej: !@#$)",
            ValidadorRegistro.validarRegistro("Carlos Ruiz", "abcdef"),
        )
    }
}
