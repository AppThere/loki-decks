package com.appthere.loki.decks

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import com.appthere.loki.kit.CommandInfo
import com.appthere.loki.kit.KeptCustomization
import com.appthere.loki.kit.KeytipState
import com.appthere.loki.kit.RibbonParts
import com.appthere.loki.kit.RibbonTab
import com.appthere.loki.kit.builtInKeys
import kotlinx.serialization.json.JsonElement

/**
 * The tabs' letters after Alt, as a presentation program's ribbon has them: Home H, Insert N, Draw D, Design G,
 * Transitions K, Animations A, Slide Show S, Review R, View W, and File F and Edit E. Draw takes D, as in Loki Text.
 * Loki Decks shows every tool tab all the time, more than J and a digit can number (J1 would be the start of J10), so
 * each has J and a letter of its own.
 */
internal val TAB_KEYTIPS = mapOf(
    "Home" to "H", "Insert" to "N", "Draw" to "D", "Design" to "G", "Transitions" to "K", "Animations" to "A",
    "Slide Show" to "S", "Review" to "R", "View" to "W", "File" to "F", "Edit" to "E",
    "Window" to "JW", "Chart Design" to "JC", "SmartArt Design" to "JD", "Shape Format" to "JS", "Selection Pane" to "JP",
    "Picture Format" to "JI", "Playback" to "JY", "Arrange" to "JA", "Tools" to "JT", "Format" to "JO",
    "Format Shape" to "JH", "Format Background" to "JB", "Handout Master" to "JM", "Notes Master" to "JN",
    "Slide Master" to "JE", "Animation Pane" to "JX", "Table Layout" to "JL", "Table Design" to "JG",
    "Comments" to "JK", "Video Format" to "JV",
)

/** The search box's keytip beside the tab letters, as in Loki Text. */
internal const val SEARCH_KEYTIP = "Q"

/** The Quick Access Toolbar's commands until the person changes them. */
internal val DEFAULT_QAT = listOf("file.save", UNDO_COMMAND, REDO_COMMAND)

/** The window's keytips with Loki Decks' letters. */
internal fun keytipState(): KeytipState = KeytipState().apply {
    tabLetters = TAB_KEYTIPS
    searchKeytip = SEARCH_KEYTIP
}

/** What Loki Decks draws in the kit's ribbon: a command's icon, where it has one. */
internal object DecksRibbonParts : RibbonParts {
    override fun hasIcon(id: String) = commandIcon(id) != null
}

/**
 * The person's ribbon, Quick Access Toolbar and keys, which the kit keeps for Loki Decks, as its engine has no commands
 * for them: [ribbon] is the ribbon as the engine's commands make it, [catalog] every command, and [savedRibbon] and
 * [savedKeys] what the settings kept.
 */
internal fun keptCustomization(ribbon: List<RibbonTab>, catalog: List<CommandInfo>, savedRibbon: JsonElement?, savedKeys: JsonElement?) =
    KeptCustomization(
        builtInTabs = ribbon.map { it.name },
        // Every tab Loki Decks has is always shown, so none is a tool tab that comes and goes.
        reservedTabs = emptySet(),
        defaultQat = DEFAULT_QAT.filter { id -> catalog.any { it.id == id } },
        known = catalog.map { it.id }.toSet(),
        builtInKeys = builtInKeys(catalog),
        savedRibbon = savedRibbon,
        savedKeys = savedKeys,
    )

/** [CommandIcon] as the kit's ribbon draws a command's icon ([com.appthere.loki.kit.LocalCommandIcon]). */
internal val drawCommandIcon: @Composable (id: String, size: Dp) -> Unit = { id, size -> CommandIcon(id, size) }
