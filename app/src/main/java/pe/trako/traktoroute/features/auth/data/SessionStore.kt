package pe.trako.traktoroute.features.auth.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import pe.trako.traktoroute.BuildConfig

internal data class AuthSession(
    val token: String,
    val userId: String,
    val email: String,
    val fullName: String,
    val role: String,
    val organizationId: String,
    val organizationName: String
)

internal class SessionStore(context: Context) {
    private val prefs = context.getSharedPreferences("trakto_carrier_session", Context.MODE_PRIVATE)

    private val mutableSession = MutableStateFlow(loadSession())
    val session: StateFlow<AuthSession?> = mutableSession.asStateFlow()

    private val mutableBaseUrl = MutableStateFlow(loadBaseUrl())
    val baseUrl: StateFlow<String> = mutableBaseUrl.asStateFlow()

    val currentToken: String?
        get() = mutableSession.value?.token

    val currentBaseUrl: String
        get() = mutableBaseUrl.value

    fun saveSession(session: AuthSession) {
        prefs.edit()
            .putString(KEY_TOKEN, session.token)
            .putString(KEY_USER_ID, session.userId)
            .putString(KEY_EMAIL, session.email)
            .putString(KEY_FULL_NAME, session.fullName)
            .putString(KEY_ROLE, session.role)
            .putString(KEY_ORG_ID, session.organizationId)
            .putString(KEY_ORG_NAME, session.organizationName)
            .apply()
        mutableSession.value = session
    }

    fun clearSession() {
        prefs.edit()
            .remove(KEY_TOKEN)
            .remove(KEY_USER_ID)
            .remove(KEY_EMAIL)
            .remove(KEY_FULL_NAME)
            .remove(KEY_ROLE)
            .remove(KEY_ORG_ID)
            .remove(KEY_ORG_NAME)
            .apply()
        mutableSession.value = null
    }

    fun updateBaseUrl(rawUrl: String) {
        val cleaned = rawUrl.trim().trimEnd('/').ifBlank { BuildConfig.BACKEND_URL.trimEnd('/') } + "/"
        prefs.edit().putString(KEY_BASE_URL, cleaned).apply()
        mutableBaseUrl.value = cleaned
    }

    private fun loadSession(): AuthSession? {
        val token = prefs.getString(KEY_TOKEN, null)?.takeIf(String::isNotBlank) ?: return null
        val userId = prefs.getString(KEY_USER_ID, "").orEmpty()
        val email = prefs.getString(KEY_EMAIL, "").orEmpty()
        val fullName = prefs.getString(KEY_FULL_NAME, "").orEmpty()
        val role = prefs.getString(KEY_ROLE, "OPERATOR").orEmpty()
        val orgId = prefs.getString(KEY_ORG_ID, "").orEmpty()
        val orgName = prefs.getString(KEY_ORG_NAME, "").orEmpty()
        return AuthSession(token, userId, email, fullName, role, orgId, orgName)
    }

    private fun loadBaseUrl(): String {
        val stored = prefs.getString(KEY_BASE_URL, null)?.trim()?.takeIf(String::isNotBlank)
        val raw = stored ?: BuildConfig.BACKEND_URL
        return raw.trimEnd('/') + "/"
    }

    companion object {
        private const val KEY_TOKEN = "jwt_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_EMAIL = "email"
        private const val KEY_FULL_NAME = "full_name"
        private const val KEY_ROLE = "role"
        private const val KEY_ORG_ID = "org_id"
        private const val KEY_ORG_NAME = "org_name"
        private const val KEY_BASE_URL = "backend_base_url"
    }
}
