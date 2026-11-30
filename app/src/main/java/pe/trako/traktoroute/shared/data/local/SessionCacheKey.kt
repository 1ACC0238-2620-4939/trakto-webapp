package pe.trako.traktoroute.shared.data.local

import java.security.MessageDigest

internal object SessionCacheKey {
    private val scoped = Regex("trakto-session-[0-9a-f]{64}\\.db")
    fun databaseName(server: String, user: String, organization: String, role: String, token: String): String {
        val parts = listOf(server, user, organization, role, token)
        require(parts.all { it.isNotBlank() })
        val canonical = parts.joinToString("") { "${it.length}:$it" }
        val hash = MessageDigest.getInstance("SHA-256").digest(canonical.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it.toInt() and 255) }
        return "trakto-session-$hash.db"
    }
    fun isManagedDatabase(name: String): Boolean = name == "trakto.db" || scoped.matches(name)
}
