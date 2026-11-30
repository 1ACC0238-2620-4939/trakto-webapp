package pe.trako.traktoroute.features.profiles.presentation.view

import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import pe.trako.traktoroute.features.auth.data.TermsDto
import pe.trako.traktoroute.features.auth.data.AcceptTermsRequest
import androidx.compose.material3.OutlinedButton
import pe.trako.traktoroute.shared.presentation.i18n.LocalizedText as Text
import androidx.compose.material3.Text as RawText
import pe.trako.traktoroute.shared.presentation.i18n.UiLanguage
import pe.trako.traktoroute.shared.presentation.i18n.ui
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import pe.trako.traktoroute.features.auth.data.IamApi
import pe.trako.traktoroute.features.auth.data.SessionStore
import pe.trako.traktoroute.features.auth.data.UpdateMyProfileRequest
import pe.trako.traktoroute.features.profiles.presentation.viewmodels.ProfilesViewModel
import pe.trako.traktoroute.shared.data.remote.backendCall
import pe.trako.traktoroute.shared.presentation.view.components.BadgeTone
import pe.trako.traktoroute.shared.presentation.view.components.ButtonPrimaryComponent
import pe.trako.traktoroute.shared.presentation.view.components.EmptyState
import pe.trako.traktoroute.shared.presentation.view.components.Field
import pe.trako.traktoroute.shared.presentation.view.components.ListPage
import pe.trako.traktoroute.shared.presentation.view.components.Panel
import pe.trako.traktoroute.shared.presentation.view.components.RequestFeedback
import pe.trako.traktoroute.shared.presentation.view.components.SecondaryText
import pe.trako.traktoroute.shared.presentation.view.components.SectionTitle
import pe.trako.traktoroute.shared.presentation.view.components.StatusBadge

@Composable
internal fun ProfilesScreen(
    model: ProfilesViewModel,
    iamApi: IamApi,
    sessionStore: SessionStore,
    backendAllowed: Boolean
) {
    val scope = rememberCoroutineScope()
    val session by sessionStore.session.collectAsStateWithLifecycle()
    val profiles by model.profiles.collectAsStateWithLifecycle(initialValue = emptyList())
    val state by model.requestState.collectAsStateWithLifecycle()

    var givenNames by rememberSaveable { mutableStateOf("") }
    var paternalSurname by rememberSaveable { mutableStateOf("") }
    var maternalSurname by rememberSaveable { mutableStateOf("") }
    var savingProfile by rememberSaveable { mutableStateOf(false) }
    var profileFeedback by rememberSaveable { mutableStateOf<String?>(null) }
    var termsText by remember { mutableStateOf<String?>(null) }
    var pendingTerms by remember { mutableStateOf<TermsDto?>(null) }
    var checked by remember { mutableStateOf(false) }
    var termsBusy by remember { mutableStateOf(false) }
    var termsFeedback by remember { mutableStateOf<String?>(null) }

    suspend fun loadTermsHistory() {
        val owner = sessionStore.connectionSnapshot()
        termsBusy = true
        termsFeedback = null
        try {
            val response = iamApi.termsHistory()
            if (owner != sessionStore.connectionSnapshot()) return
            if (response.code() == 404) {
                val legacy = iamApi.acceptedTerms()
                if (owner != sessionStore.connectionSnapshot()) return
                termsText = when {
                    legacy.code() == 204 -> "No existe una aceptación registrada. Historial por versión no disponible en este servidor."
                    legacy.isSuccessful -> legacy.body()?.let { "Versión ${it.version} · ${UiLanguage.date(it.acceptedAt)} · ${it.language}\n\n${it.text ?: "Texto no disponible"}" } ?: "Sin datos."
                    else -> "No se pudieron consultar los términos."
                }
                return
            }
            val history = response.body()
            if (!response.isSuccessful || history == null) {
                termsFeedback = "No se pudo consultar el historial de términos (HTTP ${response.code()})."
                return
            }
            val entries = history.acceptances.joinToString("\n\n────────\n\n") {
                "${ui("Versión "+it.version)} · ${it.language}\n${if (UiLanguage.english) "Accepted" else "Aceptada"}: ${UiLanguage.date(it.acceptedAt)}\n\n${it.text ?: ui("Texto no disponible")}"
            }.ifBlank { ui("No existen aceptaciones registradas.") }
            termsText = "${if (UiLanguage.english) "Current version" else "Versión vigente"}: ${history.currentVersion}\n${ui(if (history.requiresAcceptance) "Aceptación pendiente" else "Versión vigente aceptada")}\n\n$entries"
            if (history.requiresAcceptance) {
                val current = iamApi.currentTerms(UiLanguage.language)
                if (owner != sessionStore.connectionSnapshot()) return
                if (current.version != history.currentVersion || current.language != UiLanguage.language || current.text.isBlank()) {
                    termsFeedback = "Los términos cambiaron. Actualiza la consulta antes de aceptar."
                    return
                }
                checked = false
                pendingTerms = current
            }
        } catch (e: CancellationException) { throw e }
        catch (_: Exception) { termsFeedback = "No se pudieron consultar los términos." }
        finally { termsBusy = false }
    }

    LaunchedEffect(backendAllowed) {
        if (backendAllowed) {
            model.refresh()
            runCatching { iamApi.getMyProfile() }.onSuccess { me ->
                givenNames = me.givenNames.orEmpty()
                paternalSurname = me.paternalSurname.orEmpty()
                maternalSurname = me.maternalSurname.orEmpty()
            }
        }
    }

    ListPage("Perfiles", "Edita tu perfil de supervisor y consulta los perfiles de conductores.") {
        item {
            Panel {
                SectionTitle("Mi perfil (US03 / US04)")
                session?.let { s ->
                    SecondaryText("${s.email} · ${s.organizationName} (${s.role})")
                }
                OutlinedButton(enabled = backendAllowed && !termsBusy, onClick = {
                    scope.launch { loadTermsHistory() }
                }) { Text(if (termsBusy) "Consultando..." else "Consultar términos e historial") }
                termsFeedback?.let { SecondaryText(it) }
                if (pendingTerms == null) termsText?.let { text ->
                    AlertDialog(onDismissRequest = { termsText = null }, title = { Text("Historial de términos") },
                        text = { RawText(text, modifier = Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState())) },
                        confirmButton = { TextButton(onClick = { termsText = null }) { Text("Cerrar") } })
                }
                pendingTerms?.let { current ->
                    AlertDialog(onDismissRequest = { if (!termsBusy) { pendingTerms = null; checked = false } },
                        title = { Text("Aceptar términos vigentes") },
                        text = {
                            Column {
                                Text("Versión ${current.version} · ${current.language}")
                                RawText(current.text, modifier = Modifier.heightIn(max = 280.dp).verticalScroll(rememberScrollState()))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = checked, onCheckedChange = { checked = it }, enabled = !termsBusy)
                                    Text("He leído y acepto esta versión.")
                                }
                                termsFeedback?.let { Text(it) }
                            }
                        },
                        confirmButton = { TextButton(enabled = checked && !termsBusy && backendAllowed, onClick = {
                            scope.launch {
                                val owner = sessionStore.connectionSnapshot()
                                termsBusy = true
                                termsFeedback = null
                                try {
                                    val response = iamApi.acceptCurrentTerms(AcceptTermsRequest(true, current.version, current.language))
                                    if (owner != sessionStore.connectionSnapshot()) return@launch
                                    if (response.isSuccessful || response.code() == 409) {
                                        pendingTerms = null
                                        checked = false
                                        termsText = null
                                        loadTermsHistory()
                                    } else {
                                        termsFeedback = "No se registró la aceptación (HTTP ${response.code()})."
                                    }
                                } catch (e: CancellationException) { throw e }
                                catch (_: Exception) { termsFeedback = "No se pudo confirmar la aceptación. Actualiza el historial." }
                                finally { termsBusy = false }
                            }
                        }) { Text("Aceptar") } },
                        dismissButton = { TextButton(enabled = !termsBusy, onClick = { pendingTerms = null; checked = false }) { Text("Ahora no") } })
                }
                Field("Nombres", givenNames, enabled = backendAllowed && !savingProfile) { givenNames = it }
                Field("Apellido paterno", paternalSurname, enabled = backendAllowed && !savingProfile) { paternalSurname = it }
                Field("Apellido materno", maternalSurname, enabled = backendAllowed && !savingProfile) { maternalSurname = it }
                profileFeedback?.let { StatusBadge(it, BadgeTone.POSITIVE) }
                ButtonPrimaryComponent(
                    text = if (savingProfile) "Guardando..." else "Guardar mi perfil",
                    enabled = backendAllowed && !savingProfile && givenNames.isNotBlank() && paternalSurname.isNotBlank() && maternalSurname.isNotBlank()
                ) {
                    scope.launch {
                        savingProfile = true
                        profileFeedback = null
                        runCatching {
                            backendCall {
                                iamApi.updateMyProfile(
                                    UpdateMyProfileRequest(givenNames.trim(), paternalSurname.trim(), maternalSurname.trim())
                                )
                            }
                        }.onSuccess {
                            profileFeedback = "Perfil actualizado correctamente."
                            model.refresh()
                        }.onFailure {
                            profileFeedback = it.message ?: "No se pudo actualizar el perfil."
                        }
                        savingProfile = false
                    }
                }
                OutlinedButton(onClick = { sessionStore.clearSession() }) {
                    Text("Cerrar sesión")
                }
            }
        }
        item {
            OutlinedButton(onClick = model::refresh, enabled = backendAllowed && !state.busy) {
                Text("Actualizar perfiles del equipo")
            }
        }
        item { RequestFeedback(state) }
        if (profiles.isEmpty() && !state.busy) {
            item { EmptyState("Sin perfiles disponibles", "Los perfiles se consultan desde el backend.") }
        }
        items(profiles, key = { it.id }) { profile ->
            Panel { SectionTitle(profile.fullName) }
        }
    }
}
