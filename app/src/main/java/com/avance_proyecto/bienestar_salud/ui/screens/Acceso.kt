package com.avance_proyecto.bienestar_salud.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockReset
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.avance_proyecto.bienestar_salud.AppViewModel
import com.avance_proyecto.bienestar_salud.data.ValidadorRegistro
import com.avance_proyecto.bienestar_salud.ui.components.BotonPrincipal
import com.avance_proyecto.bienestar_salud.ui.components.BotonSecundario
import com.avance_proyecto.bienestar_salud.ui.components.CampoTexto
import com.avance_proyecto.bienestar_salud.ui.components.EncabezadoAtras
import com.avance_proyecto.bienestar_salud.ui.components.IconoMarca
import com.avance_proyecto.bienestar_salud.ui.components.MensajeError
import com.avance_proyecto.bienestar_salud.ui.components.esPantallaAncha
import com.avance_proyecto.bienestar_salud.ui.theme.AzulPrimario
import com.avance_proyecto.bienestar_salud.ui.theme.AzulTexto
import com.avance_proyecto.bienestar_salud.ui.theme.FondoApp
import com.avance_proyecto.bienestar_salud.ui.theme.FondoBienvenida
import com.avance_proyecto.bienestar_salud.ui.theme.TextoSecundario
import com.avance_proyecto.bienestar_salud.ui.theme.VerdeExito

// BIENVENIDA
@Composable
fun PantallaBienvenida(onIniciarSesion: () -> Unit, onCrearCuenta: () -> Unit) {
    if (esPantallaAncha()) {
        // Horizontal / tablet: marca a la izquierda, botones a la derecha.
        Row(Modifier.fillMaxSize().background(FondoApp)) {
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(FondoBienvenida)
            ) {
                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    ContenidoMarca()
                }
            }
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 48.dp, vertical = 32.dp),
                verticalArrangement = Arrangement.Center
            ) {
                BotonPrincipal("Iniciar sesión", onIniciarSesion)
                Spacer(Modifier.height(12.dp))
                BotonSecundario("Crear cuenta", onCrearCuenta)
            }
        }
    } else {
        Box(Modifier.fillMaxSize().background(FondoApp)) {
            // Fondo azul claro con corte diagonal, como en el diseño.
            Canvas(Modifier.fillMaxSize()) {
                val forma = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(size.width, 0f)
                    lineTo(size.width, size.height * 0.42f)
                    lineTo(0f, size.height * 0.55f)
                    close()
                }
                drawPath(forma, FondoBienvenida)
            }
            Box(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    Modifier
                        .widthIn(max = 480.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(Modifier.height(12.dp))
                    ContenidoMarca()
                    Spacer(Modifier.height(28.dp))
                    BotonPrincipal("Iniciar sesión", onIniciarSesion)
                    Spacer(Modifier.height(12.dp))
                    BotonSecundario("Crear cuenta", onCrearCuenta)
                }
            }
        }
    }
}

@Composable
private fun ContenidoMarca() {
    IconoMarca(88.dp)
    Spacer(Modifier.height(20.dp))
    Text(
        "TU BIENESTAR, CADA DÍA",
        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp),
        color = TextoSecundario,
        textAlign = TextAlign.Center
    )
    Spacer(Modifier.height(8.dp))
    Text(
        text = buildAnnotatedString {
            append("Stay\n")
            withStyle(SpanStyle(color = AzulPrimario)) { append("Healthy") }
        },
        style = MaterialTheme.typography.headlineLarge.copy(fontSize = 44.sp, lineHeight = 48.sp),
        color = AzulTexto,
        textAlign = TextAlign.Center
    )
    Spacer(Modifier.height(20.dp))
    Text(
        "Tu rutina diaria,\nmás consciente",
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
        color = AzulTexto,
        textAlign = TextAlign.Center
    )
    Spacer(Modifier.height(12.dp))
    Text(
        "Registra cómo te sientes, organiza tus tareas según tu energía y celebra tu progreso.",
        style = MaterialTheme.typography.bodyLarge,
        color = TextoSecundario,
        textAlign = TextAlign.Center
    )
}

// Piezas compartidas por Iniciar sesión y Crear cuenta ----------

// Estructura común: encabezado con "Atrás" y contenedor deslizable a pantalla completa.
@Composable
private fun PlantillaAcceso(
    titulo: String,
    onAtras: () -> Unit,
    contenido: @Composable ColumnScope.() -> Unit,
    pie: @Composable ColumnScope.() -> Unit
) {
    Column(Modifier.fillMaxSize().background(FondoApp)) {
        EncabezadoAtras(titulo, onAtras)

        Box(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                contenido()
                Spacer(Modifier.height(24.dp))
                pie()
            }
        }
    }
}

// Botón principal + enlace a la otra pantalla ("¿No tienes cuenta? Crear cuenta").
@Composable
private fun PieAcceso(
    textoBoton: String,
    habilitado: Boolean,
    onEnviar: () -> Unit,
    pregunta: String,
    accion: String,
    onAccion: () -> Unit
) {
    BotonPrincipal(textoBoton, onClick = onEnviar, enabled = habilitado)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(pregunta, style = MaterialTheme.typography.bodyMedium, color = TextoSecundario)
        TextButton(onClick = onAccion) {
            Text(accion, fontWeight = FontWeight.Bold, color = AzulPrimario)
        }
    }
}

// INICIAR SESIÓN
@Composable
fun PantallaLogin(
    vm: AppViewModel,
    onAtras: () -> Unit,
    onCrearCuenta: () -> Unit,
    onExito: (String) -> Unit
) {
    var usuario by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var mantener by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var enProceso by remember { mutableStateOf(false) }

    val puedeEnviar = usuario.isNotBlank() && password.isNotEmpty() && !enProceso

    fun enviar() {
        if (!puedeEnviar) return
        enProceso = true
        error = null
        vm.iniciarSesion(usuario, password, mantener) { resultado ->
            enProceso = false
            if (resultado.error != null) error = resultado.error
            else resultado.destino?.let(onExito)
        }
    }

    PlantillaAcceso(
        titulo = "Iniciar sesión",
        onAtras = onAtras,
        contenido = {
            IconoMarca(56.dp)
            Spacer(Modifier.height(12.dp))
            Text("Qué gusto verte", style = MaterialTheme.typography.titleLarge, color = AzulTexto)
            Spacer(Modifier.height(4.dp))
            Text(
                "Continúa cuidando de ti, un día a la vez.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextoSecundario,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))

            CampoTexto(
                etiqueta = "Nombre de usuario",
                valor = usuario,
                onCambio = { usuario = it; error = null },
                icono = Icons.Outlined.Person,
                isError = error != null
            )
            Spacer(Modifier.height(16.dp))
            CampoTexto(
                etiqueta = "Contraseña",
                valor = password,
                onCambio = { password = it; error = null },
                icono = Icons.Outlined.Lock,
                esPassword = true,
                imeAction = ImeAction.Done,
                isError = error != null
            )
            Spacer(Modifier.height(8.dp))

            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .toggleable(value = mantener, role = Role.Checkbox, onValueChange = { mantener = it }),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = mantener,
                    onCheckedChange = null,
                    colors = CheckboxDefaults.colors(checkedColor = AzulPrimario)
                )
                Spacer(Modifier.width(8.dp))
                Text("Mantener sesión iniciada", style = MaterialTheme.typography.bodyLarge, color = AzulTexto)
            }

            val mensaje = error
            if (mensaje != null) {
                Spacer(Modifier.height(8.dp))
                MensajeError(mensaje, Modifier.fillMaxWidth())
            }
        },
        pie = {
            PieAcceso(
                textoBoton = "Iniciar sesión",
                habilitado = puedeEnviar,
                onEnviar = { enviar() },
                pregunta = "¿No tienes cuenta?",
                accion = "Crear cuenta",
                onAccion = onCrearCuenta
            )
        }
    )
}


// CREAR CUENTA (validación en tiempo real con ValidadorRegistro)
@Composable
fun PantallaRegistro(
    vm: AppViewModel,
    onAtras: () -> Unit,
    onIniciarSesion: () -> Unit,
    onExito: (String) -> Unit
) {
    var usuario by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmar by rememberSaveable { mutableStateOf("") }
    var errorServidor by rememberSaveable { mutableStateOf<String?>(null) }
    var enProceso by remember { mutableStateOf(false) }

    // Nombre de usuario: el mensaje aparece apenas la persona empieza a escribir.
    val errorUsuario = if (usuario.isNotEmpty()) ValidadorRegistro.validarNombreUsuario(usuario) else null
    val nombreValido = usuario.isNotEmpty() && errorUsuario == null

    // Contraseña: cada requisito se marca conforme se cumple.
    val requisitos = ValidadorRegistro.requisitosPassword(password)
    val passwordValida = requisitos.all { it.cumplido }

    val noCoinciden = confirmar.isNotEmpty() && confirmar != password
    val puedeEnviar = nombreValido && passwordValida && confirmar == password && !enProceso

    fun enviar() {
        if (!puedeEnviar) return
        enProceso = true
        errorServidor = null
        vm.registrarse(usuario, password) { resultado ->
            enProceso = false
            if (resultado.error != null) errorServidor = resultado.error
            else resultado.destino?.let(onExito)
        }
    }

    PlantillaAcceso(
        titulo = "Crear cuenta",
        onAtras = onAtras,
        contenido = {
            Text("Comencemos", style = MaterialTheme.typography.titleLarge, color = AzulTexto)
            Spacer(Modifier.height(4.dp))
            Text(
                "Crea tu espacio personal de bienestar.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextoSecundario,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))

            CampoTexto(
                etiqueta = "Nombre de usuario",
                valor = usuario,
                onCambio = { usuario = it; errorServidor = null },
                icono = Icons.Outlined.Person,
                isError = errorUsuario != null
            )
            if (errorUsuario != null) {
                Spacer(Modifier.height(4.dp))
                MensajeError(errorUsuario, Modifier.fillMaxWidth())
            }

            Spacer(Modifier.height(16.dp))
            CampoTexto(
                etiqueta = "Contraseña",
                valor = password,
                onCambio = { password = it; errorServidor = null },
                icono = Icons.Outlined.Lock,
                esPassword = true,
                isError = password.isNotEmpty() && !passwordValida
            )

            Spacer(Modifier.height(8.dp))
            Column(Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
                Text(
                    text = "La contraseña debe contener:",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextoSecundario,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                requisitos.forEach { ItemRequisito(cumplido = it.cumplido, texto = it.texto) }
            }

            Spacer(Modifier.height(16.dp))
            CampoTexto(
                etiqueta = "Confirmar contraseña",
                valor = confirmar,
                onCambio = { confirmar = it; errorServidor = null },
                icono = Icons.Outlined.LockReset,
                esPassword = true,
                imeAction = ImeAction.Done,
                isError = noCoinciden
            )

            if (noCoinciden) {
                Spacer(Modifier.height(8.dp))
                MensajeError("Las contraseñas no coinciden", Modifier.fillMaxWidth())
            }
            val mensaje = errorServidor
            if (mensaje != null) {
                Spacer(Modifier.height(8.dp))
                MensajeError(mensaje, Modifier.fillMaxWidth())
            }
        },
        pie = {
            PieAcceso(
                textoBoton = "Crear cuenta",
                habilitado = puedeEnviar,
                onEnviar = { enviar() },
                pregunta = "¿Ya tienes cuenta?",
                accion = "Iniciar sesión",
                onAccion = onIniciarSesion
            )
        }
    )
}

// Un requisito de contraseña: ícono distinto (palomita / x) y color, no solo color.
@Composable
private fun ItemRequisito(cumplido: Boolean, texto: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 2.dp)
    ) {
        Icon(
            imageVector = if (cumplido) Icons.Outlined.CheckCircle else Icons.Outlined.Cancel,
            contentDescription = null,
            tint = if (cumplido) VerdeExito else TextoSecundario,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = texto,
            style = MaterialTheme.typography.bodySmall,
            color = if (cumplido) VerdeExito else TextoSecundario
        )
    }
}
