package com.appthere.loki.decks

import com.appthere.loki.kit.DefaultsSource

/** Read by the engine binding (`ffi/src/forms.rs`): the selected object's, its text's and the slide's values, as their commands take them. */
private const val FORM_VALUES = "loki.formValues"

private fun from(vararg fields: Pair<String, String>) = DefaultsSource(FORM_VALUES, mapOf(*fields))

/**
 * The commands whose forms start with what the presentation has now: the selected object's name, alt text and size,
 * its text's font, size and line spacing, and the slide's name. Only listed commands do, each with the field its value
 * goes in. The Font, Paragraph, Columns, Tabs and Size and Position forms already start with the selection's values,
 * which the engine sends when it asks for them. Left out for now: Rotation, whose generated form sends `deg` as text
 * (its params doc gives no number word), which the engine ignores. `loki.formValues` reports the angle already.
 */
internal val FORM_DEFAULTS: Map<String, DefaultsSource> = mapOf(
    "format.font" to from("family" to "font"),
    "format.size" to from("size" to "size"),
    // Spacing is a multiple of single spacing (`lines`) or exact (`pt`); the reader reports whichever it is.
    "format.lineSpacing" to from("lines" to "lineSpacing.lines", "pt" to "lineSpacing.pt"),
    "shape.rename" to from("name" to "shapeName"),
    "shape.altText" to from("text" to "altText", "decorative" to "decorative"),
    "shape.resize" to from("w" to "width", "h" to "height"),
    "slide.rename" to from("name" to "slideName"),
)
