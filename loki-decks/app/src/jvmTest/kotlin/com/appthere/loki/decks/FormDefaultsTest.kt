package com.appthere.loki.decks

import com.appthere.loki.kit.EngineClient
import com.appthere.loki.kit.buildParams
import com.appthere.loki.kit.formDefaults
import com.appthere.loki.kit.parseParamForm
import com.appthere.loki.kit.pointer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** The forms that start with the presentation's values, on the real engine. */
class FormDefaultsTest {
    private fun withEngine(block: (EngineClient) -> Unit) {
        val native = assertNotNull(NativeEngine.open(), "the engine library did not load")
        try {
            block(EngineClient(native))
        } finally {
            native.close()
        }
    }

    private fun obj(vararg p: Pair<String, Any>) = JsonObject(p.associate { (k, v) -> k to if (v is Number) JsonPrimitive(v) else JsonPrimitive(v.toString()) })

    /**
     * A form opened on an object and a slide with settings of their own starts with each of them, and OK on it as it
     * opened changes nothing: each value is read into a field the command documents, in the type it takes back.
     */
    @Test
    fun aFormLeftAsItOpenedSetsWhatIsAlreadyThere() = withEngine { engine ->
        val subtitle = (engine.execute("slide.inspect") as JsonObject)["shapes"]!!.jsonArray[1].jsonObject["id"]!!
        engine.execute("text.edit", JsonObject(mapOf("id" to subtitle)))
        engine.execute("text.insert", obj("text" to "A year of small wins"))
        engine.execute("text.exit")
        engine.execute("selection.select", JsonObject(mapOf("id" to subtitle)))
        engine.execute("format.font", obj("family" to "Georgia"))
        engine.execute("format.size", obj("size" to 31))
        engine.execute("format.lineSpacing", obj("lines" to 1.5))
        engine.execute("shape.rename", obj("name" to "Strapline"))
        engine.execute("shape.altText", obj("text" to "The year in one line"))
        engine.execute("shape.resize", obj("w" to 500, "h" to 120))
        engine.execute("slide.rename", obj("name" to "Opening"))
        val docs: Map<String, String> = engine.commands().jsonArray.associate { it.jsonObject["id"]!!.jsonPrimitive.content to it.jsonObject["params"]!!.jsonPrimitive.content }
        val before: JsonElement = engine.execute("loki.formValues")
        for ((id, source) in FORM_DEFAULTS) {
            val form = parseParamForm(assertNotNull(docs[id], "$id is not an engine command"))
            assertEquals(emptySet(), source.fields.keys - form.fields.map { it.name }.toSet(), "$id: fields its params doc doesn't name")
            val reported = engine.execute(source.reader)
            val start = formDefaults(source, reported)
            assertTrue(start.isNotEmpty(), "$id starts with none of its values: $reported")
            val params = buildParams(form, start).getOrThrow()
            for ((field, text) in start) {
                val sent = params[field] as? JsonPrimitive
                val read = pointer(reported, source.fields.getValue(field)) as JsonPrimitive
                assertEquals(read.isString, sent?.isString, "$id: $field is sent as ${sent ?: "nothing"} for $text, read as $read")
            }
            engine.execute(id, params)
        }
        assertEquals(before, engine.execute("loki.formValues"), "OK on the forms as they opened changed a value")
    }
}
