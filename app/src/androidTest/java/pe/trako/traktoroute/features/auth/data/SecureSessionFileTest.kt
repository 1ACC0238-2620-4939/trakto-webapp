package pe.trako.traktoroute.features.auth.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.security.KeyStore

@RunWith(AndroidJUnit4::class)
class SecureSessionFileTest {
    @Test fun encryptRestoreTamperAndClear() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "trakto-session-r12-instrumentation"
        val file = File(context.noBackupFilesDir, "$name.bin")
        val storage = SecureSessionFile(context, name)
        val value = "synthetic-test-session"
        try {
            storage.clear()
            storage.write(value)
            val first = file.readBytes()
            assertFalse(first.toString(Charsets.UTF_8).contains(value))
            assertEquals(value, SecureSessionFile(context, name).read())
            storage.write(value)
            assertFalse(first.contentEquals(file.readBytes()))
            val tampered = file.readBytes()
            tampered[tampered.lastIndex] = (tampered.last().toInt() xor 1).toByte()
            file.writeBytes(tampered)
            assertNull(storage.read())
            storage.write(value)
            storage.clear()
            assertNull(storage.read())
        } finally {
            storage.clear()
            KeyStore.getInstance("AndroidKeyStore").apply { load(null); deleteEntry("$name-aes") }
        }
    }
}
