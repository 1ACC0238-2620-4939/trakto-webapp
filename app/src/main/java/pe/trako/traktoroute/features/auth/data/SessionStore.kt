package pe.trako.traktoroute.features.auth.data

import android.content.Context
import com.google.gson.Gson
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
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
    private val secure = SecureSessionFile(context)
    private val gson = Gson()

    // Do not migrate unprotected tokens; require a fresh login after upgrade.
    init {
        check(prefs.edit().remove("jwt_token").remove("user_id").remove("email")
            .remove("full_name").remove("role").remove("org_id").remove("org_name").commit())
    }
    private val mutableBaseUrl = MutableStateFlow(loadBaseUrl())
    val baseUrl: StateFlow<String> = mutableBaseUrl.asStateFlow()
    private val mutableSession = MutableStateFlow(loadSession())
    val session: StateFlow<AuthSession?> = mutableSession.asStateFlow()
    val currentToken: String? get() = mutableSession.value?.token
    val currentBaseUrl: String get() = mutableBaseUrl.value

    @Synchronized fun connectionSnapshot(): Pair<String, String?> = currentBaseUrl to currentToken

    @Synchronized fun saveSession(session: AuthSession) {
        require(session.token.isNotBlank() && session.userId.isNotBlank() && session.organizationId.isNotBlank())
        secure.write(gson.toJson(StoredSession(currentBaseUrl, session)))
        mutableSession.value = session
    }

    @Synchronized fun clearSession() {
        mutableSession.value = null
        secure.clear()
    }

    @Synchronized fun clearIfCurrent(base: String, token: String) {
        if (currentBaseUrl == base && currentToken == token) clearSession()
    }

    @Synchronized fun updateBaseUrl(rawUrl: String) {
        val cleaned = rawUrl.trim().trimEnd('/').ifBlank { BuildConfig.BACKEND_URL.trimEnd('/') } + "/"
        val parsed = cleaned.toHttpUrlOrNull() ?: throw IllegalArgumentException("URL del servidor no válida.")
        require(parsed.username.isEmpty() && parsed.password.isEmpty() && parsed.encodedPath == "/" && parsed.query == null && parsed.fragment == null) { "URL del servidor no válida." }
        val normalized = parsed.toString()
        if (normalized != currentBaseUrl) clearSession()
        check(prefs.edit().putString(KEY_BASE_URL, normalized).commit())
        mutableBaseUrl.value = normalized
    }

    private fun loadSession(): AuthSession? = try {
        val raw = secure.read()
        if (raw == null) null else {
            val stored = gson.fromJson(raw, StoredSession::class.java)
            val s = stored.session
            if (stored.base == currentBaseUrl && s.token.isNotBlank() && s.userId.isNotBlank() && s.organizationId.isNotBlank()) s
            else { secure.clear(); null }
        }
    } catch (_: Exception) { null }

    private fun loadBaseUrl(): String {
        val raw = prefs.getString(KEY_BASE_URL, null)?.trim()?.takeIf(String::isNotBlank) ?: BuildConfig.BACKEND_URL
        return raw.trimEnd('/') + "/"
    }

    private data class StoredSession(val base: String, val session: AuthSession)
    companion object { private const val KEY_BASE_URL = "backend_base_url" }
}
