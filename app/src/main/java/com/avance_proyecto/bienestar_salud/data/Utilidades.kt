package com.avance_proyecto.bienestar_salud.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale


// FECHAS

// Las fechas se guardan como texto yyyy-MM-dd (ordenan bien en SQLite) y se muestran en español.
object Fechas {
    private val ES: Locale = Locale.forLanguageTag("es-MX")
    private const val PATRON = "yyyy-MM-dd"
    private val DIAS_CORTOS = arrayOf("Dom", "Lun", "Mar", "Mié", "Jue", "Vie", "Sáb")

    private fun formato(patron: String) = SimpleDateFormat(patron, ES)

    fun hoy(): String = formatear(Calendar.getInstance())

    fun formatear(cal: Calendar): String = SimpleDateFormat(PATRON, Locale.US).format(cal.time)

    fun parsear(fecha: String): Calendar {
        val cal = Calendar.getInstance()
        SimpleDateFormat(PATRON, Locale.US).parse(fecha)?.let { cal.time = it }
        return cal
    }

    fun sumarDias(fecha: String, dias: Int): String {
        val cal = parsear(fecha)
        cal.add(Calendar.DAY_OF_YEAR, dias)
        return formatear(cal)
    }

    fun ultimosSieteDias(hoy: String): List<String> = (-6..0).map { sumarDias(hoy, it) }

    // "SÁBADO, 31 DE OCTUBRE"
    fun encabezado(fecha: String): String =
        formato("EEEE, d 'de' MMMM").format(parsear(fecha).time).uppercase(ES)

    // "Hoy, 31 de octubre" o "Jueves, 29 de octubre"
    fun detalle(fecha: String, hoy: String): String {
        val cal = parsear(fecha).time
        return if (fecha == hoy) {
            "Hoy, " + formato("d 'de' MMMM").format(cal)
        } else {
            formato("EEEE, d 'de' MMMM").format(cal).replaceFirstChar { it.uppercase(ES) }
        }
    }

    fun diaCorto(fecha: String): String = DIAS_CORTOS[parsear(fecha).get(Calendar.DAY_OF_WEEK) - 1]

    // "31/10/2026"
    fun dmY(fecha: String): String = formato("dd/MM/yyyy").format(parsear(fecha).time)

    // "Hoy", "Mañana" o "31 oct"
    fun etiqueta(fecha: String, hoy: String): String {
        return when (fecha) {
            hoy -> "Hoy"
            sumarDias(hoy, 1) -> "Mañana"
            else -> formato("d MMM").format(parsear(fecha).time)
        }
    }

    fun hora(hora: Int, minuto: Int): String = String.format(Locale.US, "%02d:%02d", hora, minuto)

    // Comprueba si una tarea pendiente ya superó su fecha u hora programada.
    fun esAtrasada(fecha: String, hora: String?, hoy: String): Boolean {
        if (fecha < hoy) return true
        if (fecha == hoy && hora != null) {
            val cal = Calendar.getInstance()
            val actualHora = cal.get(Calendar.HOUR_OF_DAY)
            val actualMin = cal.get(Calendar.MINUTE)
            val partes = hora.split(":")
            val h = partes.getOrNull(0)?.toIntOrNull() ?: 23
            val m = partes.getOrNull(1)?.toIntOrNull() ?: 59
            if (h < actualHora || (h == actualHora && m < actualMin)) {
                return true
            }
        }
        return false
    }

    fun saludo(): String {
        val h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when {
            h < 12 -> "Buenos días"
            h < 19 -> "Buenas tardes"
            else -> "Buenas noches"
        }
    }
}


// VALIDACIÓN DEL REGISTRO (única fuente de reglas)
// La pantalla muestra estos requisitos en tiempo real y el ViewModel
// los vuelve a comprobar antes de guardar la cuenta.

object ValidadorRegistro {
    const val LONGITUD_MINIMA_USUARIO = 3
    const val LONGITUD_MINIMA_PASSWORD = 6

    // Letras (con acentos), números, espacio, punto, guion y guion bajo.
    private val PATRON_USUARIO = Regex("^[\\p{L}\\p{N}._\\- ]+$")

    data class Requisito(val texto: String, val cumplido: Boolean)

    fun requisitosPassword(password: String): List<Requisito> = listOf(
        Requisito("Mínimo $LONGITUD_MINIMA_PASSWORD caracteres", password.length >= LONGITUD_MINIMA_PASSWORD),
        Requisito("Al menos una letra mayúscula", password.any { it.isUpperCase() }),
        Requisito("Al menos un número", password.any { it.isDigit() }),
        // El espacio no cuenta como símbolo.
        Requisito("Al menos un símbolo (ej: !@#\$)", password.any { !it.isLetterOrDigit() && !it.isWhitespace() })
    )

    fun passwordValida(password: String): Boolean = requisitosPassword(password).all { it.cumplido }

    // Devuelve el mensaje de error del nombre de usuario, o null si está bien.
    fun validarNombreUsuario(nombre: String): String? {
        val limpio = nombre.trim()
        if (limpio.length < LONGITUD_MINIMA_USUARIO) {
            return "El nombre de usuario debe tener al menos $LONGITUD_MINIMA_USUARIO caracteres"
        }
        if (!PATRON_USUARIO.matches(limpio)) {
            return "Usa solo letras, números, espacios, punto, guion o guion bajo"
        }
        return null
    }

    // Validación completa antes de crear la cuenta (null = todo bien).
    fun validarRegistro(nombre: String, password: String): String? {
        val errorNombre = validarNombreUsuario(nombre)
        if (errorNombre != null) return errorNombre
        val faltantes = requisitosPassword(password).filter { !it.cumplido }.map { it.texto }
        return if (faltantes.isEmpty()) null else "La contraseña debe cumplir: " + faltantes.joinToString(", ")
    }
}
