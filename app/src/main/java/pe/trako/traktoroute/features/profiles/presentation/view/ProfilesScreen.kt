package pe.trako.traktoroute.features.profiles.presentation.view

import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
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
    var termsText by rememberSaveable { mutableStateOf<String?>(null) }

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
                OutlinedButton(enabled = backendAllowed, onClick = {
                    scope.launch {
                        try {
                            val response = iamApi.acceptedTerms()
                            termsText = when {
                                response.code() == 204 -> "No existe una aceptación registrada."
                                response.isSuccessful -> response.body()?.let { "Versión ${it.version} · ${it.acceptedAt}\n\n${it.text}" } ?: "Sin datos."
                                else -> "No se pudieron consultar los términos."
                            }
                        } catch (e: Exception) { termsText = "No se pudieron consultar los términos." }
                    }
                }) { Text("Consultar términos aceptados") }
                termsText?.let { text ->
                    AlertDialog(onDismissRequest = { termsText = null }, title = { Text("Términos aceptados") },
                        text = { Text(text) }, confirmButton = { TextButton(onClick = { termsText = null }) { Text("Cerrar") } })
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
