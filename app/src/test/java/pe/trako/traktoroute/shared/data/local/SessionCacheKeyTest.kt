package pe.trako.traktoroute.shared.data.local

import org.junit.Assert.*
import org.junit.Test

class SessionCacheKeyTest {
    private fun name(server: String = "https://local.test/", user: String = "u", org: String = "o", role: String = "OPERATOR", token: String = "synthetic-token") =
        SessionCacheKey.databaseName(server, user, org, role, token)

    @Test fun stableForRestoredSession() { assertEquals(name(), name()) }
    @Test fun isolatesEveryScopeDimension() {
        assertEquals(6, setOf(name(), name(server="https://other.test/"), name(user="v"), name(org="p"), name(role="ADMIN"), name(token="another-token")).size)
    }
    @Test fun onlyManagedNamesAndNoRawIdentity() {
        assertTrue(SessionCacheKey.isManagedDatabase(name()))
        assertTrue(SessionCacheKey.isManagedDatabase("trakto.db"))
        assertFalse(SessionCacheKey.isManagedDatabase("unrelated.db"))
        assertFalse(name().contains("synthetic-token"))
    }
    @Test(expected=IllegalArgumentException::class) fun rejectsBlankScope() { name(org="") }
}
