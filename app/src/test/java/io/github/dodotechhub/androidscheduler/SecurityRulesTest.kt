package io.github.dodotechhub.androidscheduler

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import java.io.File

class SecurityRulesTest {
    // Gradle runs unit tests with the module dir (app/) as working directory.
    private val main = File("src/main")
    private val manifest = File(main, "AndroidManifest.xml").readText()
    private val components = Regex("""<(activity|service|receiver|provider)\b[^>]*>""").findAll(manifest).map { it.value }.toList()

    /** Components allowed to be exported. Add a receiver here only with a reason in docs/RELEASING.md. */
    private val exportedAllowlist = setOf(".MainActivity")

    @Test fun `every component declares exported explicitly`() {
        val missing = components.filter { !it.contains("android:exported=") }
        assertEquals("components without android:exported: $missing", emptyList<String>(), missing)
    }

    @Test fun `only allowlisted components are exported`() {
        val exported = components.filter { it.contains("""android:exported="true"""") }
            .map { Regex("""android:name="([^"]+)"""").find(it)!!.groupValues[1] }
        assertEquals(exportedAllowlist, exported.toSet())
    }

    @Test fun `no cleartext and no backup`() {
        assertFalse(manifest.contains("""usesCleartextTraffic="true""""))
        assertFalse(manifest.contains("""allowBackup="true""""))
        assert(manifest.contains("""allowBackup="false""""))
    }

    @Test fun `PendingIntent get only in the helper`() {
        val offenders = main.walkTopDown()
            .filter { it.extension == "kt" || it.extension == "java" }
            .filter { it.name != "PendingIntents.kt" && Regex("""PendingIntent\s*\.\s*get""").containsMatchIn(it.readText()) }
            .map { it.path }.toList()
        assertEquals("PendingIntent.get outside PendingIntents.kt: $offenders", emptyList<String>(), offenders)
    }
}
