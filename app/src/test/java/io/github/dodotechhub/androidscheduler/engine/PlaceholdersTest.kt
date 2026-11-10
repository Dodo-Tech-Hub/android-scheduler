package io.github.dodotechhub.androidscheduler.engine

import org.junit.Assert.assertEquals
import org.junit.Test

class PlaceholdersTest {
    private val d = mapOf("level" to "19", "weekday" to "Monday")

    @Test fun `known key is filled`() = assertEquals("Battery is 19%", fillPlaceholders("Battery is {level}%", d))
    @Test fun `unknown key stays as typed`() = assertEquals("Hello {nobody}", fillPlaceholders("Hello {nobody}", d))
    @Test fun `no braces is unchanged`() = assertEquals("plain text", fillPlaceholders("plain text", d))
    @Test fun `repeated key`() = assertEquals("19 and 19", fillPlaceholders("{level} and {level}", d))
    @Test fun `empty details leaves everything`() = assertEquals("{level}", fillPlaceholders("{level}", emptyMap()))
    @Test fun `braces with spaces are left alone`() = assertEquals("{ level }", fillPlaceholders("{ level }", d))
    @Test fun `detail value with braces is not filled again`() =
        assertEquals("{weekday}", fillPlaceholders("{x}", mapOf("x" to "{weekday}", "weekday" to "Monday")))
}
