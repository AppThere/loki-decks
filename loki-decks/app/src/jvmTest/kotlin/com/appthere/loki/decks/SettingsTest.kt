package com.appthere.loki.decks

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SettingsTest {
    @Test
    fun whatIsKeptComesBackAfterARestart() {
        val kept = Settings().copy(theme = "dark").withRecent("/home/a/Pitch.pptx", 1_000L).withRecent("/home/a/Review.pptx", 2_000L)
        val back = Settings.parse(kept.toJson())
        assertEquals("dark", back.theme)
        assertEquals(listOf("Review.pptx", "Pitch.pptx"), back.recents.map { it.name }, "newest first")
    }

    @Test
    fun aDamagedSettingsFileNeverStopsTheApp() {
        for (text in listOf(null, "", "not json", "[]", """{"theme": 3, "recents": {}}""", """{"theme": "neon"}""")) {
            val s = Settings.parse(text)
            assertEquals("system", s.theme, "$text")
            assertTrue(s.recents.isEmpty(), "$text")
        }
    }
}
