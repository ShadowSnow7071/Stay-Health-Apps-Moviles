package com.avance_proyecto.bienestar_salud.data

import android.os.Build
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

// La contraseña nunca se guarda en texto plano: se guarda un hash PBKDF2 con sal aleatoria.
// Formato guardado: algoritmo:iteraciones:sal:hash
object Seguridad {
    private const val ITERACIONES = 120_000
    private const val LONGITUD_BITS = 256

    fun hashear(password: String): String {
        val sal = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val algoritmo = algoritmoDisponible()
        val hash = derivar(password, sal, ITERACIONES, algoritmo)
        return listOf(algoritmo, ITERACIONES.toString(), codificar(sal), codificar(hash))
            .joinToString(":")
    }

    fun verificar(password: String, almacenado: String): Boolean {
        val partes = almacenado.split(":")
        if (partes.size != 4) return false
        val iteraciones = partes[1].toIntOrNull() ?: return false
        return try {
            val sal = Base64.decode(partes[2], Base64.NO_WRAP)
            val esperado = Base64.decode(partes[3], Base64.NO_WRAP)
            val calculado = derivar(password, sal, iteraciones, partes[0])
            MessageDigest.isEqual(esperado, calculado)
        } catch (e: Exception) {
            false
        }
    }

    private fun algoritmoDisponible(): String =
        if (Build.VERSION.SDK_INT >= 26) "PBKDF2WithHmacSHA256" else "PBKDF2WithHmacSHA1"

    private fun derivar(password: String, sal: ByteArray, iteraciones: Int, algoritmo: String): ByteArray {
        val especificacion = PBEKeySpec(password.toCharArray(), sal, iteraciones, LONGITUD_BITS)
        return SecretKeyFactory.getInstance(algoritmo).generateSecret(especificacion).encoded
    }

    private fun codificar(bytes: ByteArray): String = Base64.encodeToString(bytes, Base64.NO_WRAP)
}
