package com.appthere.loki.decks

import com.appthere.loki.kit.EngineClient
import com.appthere.loki.kit.SaveOutcome
import com.appthere.loki.kit.saveToUsersFile
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** The kit's save flow on the real engine: what Android does, with a folder standing in for the person's file. */
class SaveTest {
    private fun withEngine(block: suspend (EngineClient) -> Unit) = runBlocking {
        val native = assertNotNull(NativeEngine.open(), "the engine library did not load")
        try {
            val engine = EngineClient(native)
            engine.execute("slide.new")
            block(engine)
        } finally {
            native.close()
        }
    }

    private fun EngineClient.dirty() = ((execute("file.info") as? JsonObject)?.get("dirty") as? JsonPrimitive)?.booleanOrNull

    private fun saveAs(path: File) = JsonObject(mapOf("path" to JsonPrimitive(path.path)))

    @Test
    fun aSaveThatReachesThePersonsFileLeavesThePresentationSaved() = withEngine { engine ->
        val dir = Files.createTempDirectory("loki-decks-save").toFile()
        val copy = File(dir, "copy.pptx")
        val theirs = File(dir, "theirs.pptx")
        val outcome = saveToUsersFile(engine, Mutex(), "file.saveAs", saveAs(copy), prepare = { {} }) { path, _ ->
            File(path).copyTo(theirs, overwrite = true)
            null
        }
        assertIs<SaveOutcome.Saved>(outcome)
        assertTrue(outcome.upToDate && outcome.keepsAll)
        assertTrue(theirs.length() > 0, "the person's file holds the presentation")
        assertEquals(false, engine.dirty())
    }

    @Test
    fun aCopyThatFailsLeavesThePresentationUnsaved() = withEngine { engine ->
        val copy = File(Files.createTempDirectory("loki-decks-save").toFile(), "copy.pptx")
        val outcome = saveToUsersFile(engine, Mutex(), "file.saveAs", saveAs(copy), prepare = { {} }) { _, _ -> "the provider went away" }
        assertIs<SaveOutcome.CopyFailed>(outcome)
        assertEquals(true, engine.dirty(), "closing still asks")
    }
}
