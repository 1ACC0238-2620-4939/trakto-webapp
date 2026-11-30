package pe.trako.traktoroute.features.auth.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedButton
import pe.trako.traktoroute.shared.presentation.i18n.LocalizedText as Text
import androidx.compose.material3.Text as RawText
import pe.trako.traktoroute.shared.presentation.i18n.UiLanguage
import androidx.compose.material3.TextButton
import androidx.compose.material3.Checkbox
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import pe.trako.traktoroute.BuildConfig
import pe.trako.traktoroute.features.auth.data.AuthSession
import pe.trako.traktoroute.features.auth.data.AuthTokenResponse
import pe.trako.traktoroute.features.auth.data.DemoPinRequest
import pe.trako.traktoroute.features.auth.data.IamApi
import pe.trako.traktoroute.features.auth.data.SessionStore
import pe.trako.traktoroute.features.auth.data.SignInRequest
import pe.trako.traktoroute.features.auth.data.SignUpRequest
import pe.trako.traktoroute.features.auth.data.TermsDto
import pe.trako.traktoroute.shared.data.remote.backendCall
import pe.trako.traktoroute.shared.presentation.view.components.BadgeTone
import pe.trako.traktoroute.shared.presentation.view.components.ButtonPrimaryComponent
import pe.trako.traktoroute.shared.presentation.view.components.Field
import pe.trako.traktoroute.shared.presentation.view.components.Page
import pe.trako.traktoroute.shared.presentation.view.components.Panel
import pe.trako.traktoroute.shared.presentation.view.components.SecondaryText
import pe.trako.traktoroute.shared.presentation.view.components.SectionTitle
import pe.trako.traktoroute.shared.presentation.view.components.StatusBadge

@Composable
internal fun AuthScreen(
    iamApi: IamApi,
    sessionStore: SessionStore
) {
    val scope = rememberCoroutineScope()
    val currentUrl by sessionStore.baseUrl.collectAsStateWithLifecycle()

    var isRegister by rememberSaveable { mutableStateOf(false) }
    var email by rememberSaveable { mutableStateOf("") }
    var password by androidx.compose.runtime.remember { mutableStateOf("") }
    var confirmation by androidx.compose.runtime.remember { mutableStateOf("") }
    var terms by androidx.compose.runtime.remember { mutableStateOf<TermsDto?>(null) }
    var showTerms by androidx.compose.runtime.remember { mutableStateOf(false) }
    var accepted by androidx.compose.runtime.remember { mutableStateOf(false) }
    var fullName by rememberSaveable { mutableStateOf("") }
    var organizationName by rememberSaveable { mutableStateOf("") }
    var serverUrl by rememberSaveable { mutableStateOf(currentUrl) }
    var showServerConfig by rememberSaveable { mutableStateOf(false) }
    var busy by androidx.compose.runtime.remember { mutableStateOf(false) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    val isLocalTarget = currentUrl.contains("10.0.2.2") || currentUrl.contains("127.0.0.1") || currentUrl.contains("localhost")

    fun handleAuthResult(res: AuthTokenResponse) {
        val token = res.token?.takeIf(String::isNotBlank)
            ?: throw IllegalStateException("El servidor no devolvió un token válido.")
        val role = res.role.orEmpty()
        if (role == "CLIENT") {
            throw IllegalStateException("Esta aplicación es para transportistas. Las cuentas de cliente deben usar Trakto Client (Flutter).")
        }
        sessionStore.saveSession(
            AuthSession(
                token = token,
                userId = res.userId.orEmpty(),
                email = res.email.orEmpty(),
                fullName = res.fullName.orEmpty(),
                role = role.ifBlank { "OPERATOR" },
                organizationId = res.organizationId.orEmpty(),
                organizationName = res.organizationName.orEmpty()
            )
        )
    }

    Page(
        title = "Trakto Route",
        subtitle = "Aplicación móvil para empresas transportistas y supervisores de flota."
    ) {
        Panel {
            StatusBadge("Segmento Transportista · Android", BadgeTone.INFO)
            SectionTitle(if (isRegister) "Crear cuenta de transportista" else "Iniciar sesión")

            if (isRegister) {
                Field("Nombre completo", fullName, enabled = !busy) { fullName = it }
                Field("Empresa transportista", organizationName, enabled = !busy) { organizationName = it }
            }
            Field(
                label = "Correo corporativo",
                value = email,
                enabled = !busy,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, autoCorrectEnabled = false)
            ) { email = it }
            Field(
                label = "Contraseña",
                value = password,
                enabled = !busy,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false)
            ) { password = it }
            if (isRegister) {
                Field("Confirmar contraseña", confirmation, enabled = !busy,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false)) { confirmation = it }
                TextButton(enabled = !busy, onClick = {
                    scope.launch {
                        try { terms = iamApi.currentTerms(UiLanguage.language); accepted = false; showTerms = true }
                        catch (e: Exception) { errorMessage = "No se pudieron cargar los términos." }
                    }
                }) { Text("Leer términos y condiciones") }
                Row {
                    Checkbox(checked = accepted, enabled = terms != null && !busy, onCheckedChange = { accepted = it })
                    Text("Acepto los términos y condiciones")
                }
            }
            if (showTerms && terms != null) {
                AlertDialog(onDismissRequest = { showTerms = false },
                    title = { Text("Términos · ${terms?.version}") },
                    text = { androidx.compose.foundation.layout.Column(modifier = Modifier.verticalScroll(rememberScrollState())) { RawText(terms?.text.orEmpty()) } },
                    confirmButton = { TextButton(onClick = { showTerms = false }) { Text("Cerrar") } })
            }

            errorMessage?.let { msg ->
                StatusBadge(msg, BadgeTone.ERROR)
            }

            ButtonPrimaryComponent(
                text = if (busy) "Conectando..." else if (isRegister) "Registrarme" else "Ingresar",
                enabled = !busy && email.isNotBlank() && password.length >= 8 && (!isRegister || (fullName.isNotBlank() && organizationName.isNotBlank() && password == confirmation && accepted && terms != null))
            ) {
                scope.launch {
                    busy = true
                    errorMessage = null
                    try {
                        val response = backendCall {
                            if (isRegister) {
                                iamApi.signUp(
                                    SignUpRequest(
                                        email = email.trim(),
                                        password = password,
                                        fullName = fullName.trim(),
                                        role = "OPERATOR",
                                        organizationName = organizationName.trim().ifBlank { null },
                                        acceptTerms = accepted,
                                        termsVersion = terms?.version,
                                        termsLanguage = terms?.language
                                    )
                                )
                            } else {
                                iamApi.signIn(SignInRequest(email.trim(), password))
                            }
                        }
                        handleAuthResult(response)
                    } catch (e: Exception) {
                        errorMessage = e.message ?: "No se pudo autenticar con el servidor."
                    } finally {
                        busy = false
                    }
                }
            }

            TextButton(onClick = { isRegister = !isRegister; errorMessage = null }, enabled = !busy) {
                Text(if (isRegister) "¿Ya tienes cuenta? Inicia sesión" else "¿Nuevo transportista? Crear cuenta")
            }
        }

        if (BuildConfig.DEBUG && isLocalTarget) {
            Panel {
                SectionTitle("Acceso rápido de demostración local")
                SecondaryText("Disponible solo en entorno local de pruebas. En nube se usan credenciales estándar.")
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            busy = true
                            errorMessage = null
                            try {
                                val res = backendCall { iamApi.demoPin(DemoPinRequest("4939")) }
                                handleAuthResult(res)
                            } catch (e: Exception) {
                                errorMessage = e.message ?: "No se pudo iniciar la demostración local."
                            } finally {
                                busy = false
                            }
                        }
                    },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Entrar como Supervisor (Carlos Mendoza · PIN local)")
                }
            }
        }

        Panel {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                SectionTitle("Servidor backend")
                TextButton(onClick = { showServerConfig = !showServerConfig }) {
                    Text(if (showServerConfig) "Ocultar" else "Configurar")
                }
            }
            SecondaryText("Actual: $currentUrl")
            if (showServerConfig) {
                Field("URL del backend", serverUrl, enabled = !busy) {
                    serverUrl = it
                }
                OutlinedButton(
                    onClick = {
                        try {
                            sessionStore.updateBaseUrl(serverUrl)
                            showServerConfig = false
                        } catch (_: Exception) { errorMessage = "URL del servidor no válida." }
                    },
                    enabled = !busy && serverUrl.startsWith("http")
                ) {
                    Text("Guardar URL")
                }
            }
        }
    }
}
