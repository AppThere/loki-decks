package com.appthere.loki.decks

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.focusable
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.appthere.loki.kit.AllCommandsDialog
import com.appthere.loki.kit.Chord
import com.appthere.loki.kit.CommandIconButton
import com.appthere.loki.kit.KeptCustomization
import com.appthere.loki.kit.KeyCustom
import com.appthere.loki.kit.KeyboardDialog
import com.appthere.loki.kit.KeytipDropdownMenu
import com.appthere.loki.kit.KeytipFocus
import com.appthere.loki.kit.KeytipTarget
import com.appthere.loki.kit.LocalCommandIcon
import com.appthere.loki.kit.LocalKeytips
import com.appthere.loki.kit.Ribbon
import com.appthere.loki.kit.RibbonDialog
import com.appthere.loki.kit.RibbonLayout
import com.appthere.loki.kit.SearchKeytipBadge
import com.appthere.loki.kit.SizeClass
import com.appthere.loki.kit.applyKeyOverrides
import com.appthere.loki.kit.applyKeyText
import com.appthere.loki.kit.applyRibbonKeyText
import com.appthere.loki.kit.applyRibbonLayout
import com.appthere.loki.kit.chordOf
import com.appthere.loki.kit.isShortcutChord
import com.appthere.loki.kit.parseKeyCustom
import com.appthere.loki.kit.parseShortcuts
import com.appthere.loki.kit.ribbonCommandState
import com.appthere.loki.kit.tr
import com.appthere.loki.kit.NoFiles
import com.appthere.loki.kit.UsersFiles
import com.appthere.loki.kit.CommandFormDialog
import com.appthere.loki.kit.formDefaults
import com.appthere.loki.kit.CommandInfo
import com.appthere.loki.kit.CraftTheme
import com.appthere.loki.kit.craftTypography
import com.appthere.loki.kit.EngineClient
import com.appthere.loki.kit.EngineException
import com.appthere.loki.kit.SaveFailureDialog
import com.appthere.loki.kit.SaveOutcome
import com.appthere.loki.kit.engineFailed
import com.appthere.loki.kit.saveToUsersFile
import com.appthere.loki.kit.savesDocument
import com.appthere.loki.kit.EngineTransport
import com.appthere.loki.kit.PaneContent
import com.appthere.loki.kit.PaneList
import com.appthere.loki.kit.PaneRow
import com.appthere.loki.kit.ResultDialog
import com.appthere.loki.kit.StartScreen
import com.appthere.loki.kit.nowMillis
import com.appthere.loki.kit.RibbonTab
import com.appthere.loki.kit.describeResult
import com.appthere.loki.kit.parseCommands
import com.appthere.loki.kit.parseRibbon
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Menu
import com.composables.icons.lucide.Search
import com.appthere.loki.decks.dialogs.TRANSLATED_DIALOGS
import com.appthere.loki.decks.dialogs.TranslatedDialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.put

// Generated by egui2compose as the app's first shell. It is the app's to keep and change.
//
// What works as generated: every engine command is on the command bar or in the all-commands
// list; one that needs values opens a form built from its params doc; one that reports shows its
// answer; panels and tools from the desktop front end are listed; light, dark and system themes.
// What is a placeholder: the SURFACE (see [surface]) and whatever REPORT.md lists as not translated.

const val APP_NAME = "Loki Decks"

/**
 * The engine's dialogs that have a dialog translated from the desktop front end, by the name the engine asks for.
 * Any other dialog opens the form of the command that asked for it, starting with the values the engine sent.
 */
private val REQUEST_DIALOGS = mapOf(
    "font" to "Font font dialog",
    "paragraph" to "Paragraph paragraph dialog",
    "tabs" to "Tabs tabs dialog",
    "themeColors" to "Theme colors theme colors dialog",
    "themeFonts" to "Theme fonts theme fonts dialog",
    "dateTime" to "Date time date time dialog",
)

/**
 * `{"disabled": {id: reason}, "on": [id…], "toggles": [id…]}` from `loki.commandState`; anything else is "nothing
 * disabled, nothing on, no toggles".
 */
private fun parseState(e: JsonElement?): Triple<Map<String, String>, Set<String>, Set<String>> {
    val o = e as? JsonObject ?: return Triple(emptyMap(), emptySet(), emptySet())
    val disabled = (o["disabled"] as? JsonObject).orEmpty().mapNotNull { (id, why) -> (why as? JsonPrimitive)?.contentOrNull?.let { id to it } }.toMap()
    fun ids(k: String) = (o[k] as? JsonArray).orEmpty().mapNotNull { (it as? JsonPrimitive)?.contentOrNull }.toSet()
    return Triple(disabled, ids("on"), ids("toggles"))
}

/**
 * The app. [transport] is the engine's one JSON call (the platform binding, or [FixtureTransport]
 * to look at the UI with no engine). [files] is how this platform reaches the person's files: pickers, and on Android
 * the copies a save is sent on from. [surface] draws the document: the page, canvas or timeline the
 * engine renders. It gets a number that changes after every command, to re-render on.
 */
@Composable
fun App(
    transport: EngineTransport,
    files: UsersFiles = NoFiles,
    surface: @Composable (revision: Int, modifier: Modifier) -> Unit = { _, modifier -> SurfacePlaceholder(modifier) },
    /** Set where the platform has a menu bar (macOS): it shows the engine's menus beside the ribbon, with their key equivalents. */
    menuBridge: com.appthere.loki.kit.MenuBridge? = null,
) = CraftTheme(LightColors, DarkColors, craftTypography(), AppSettings.value.theme) { themeChoice, setChoice, _ ->
    // The theme is kept between launches.
    val setTheme: (String) -> Unit = { c -> setChoice(c); AppSettings.update { it.copy(theme = c) } }
    val engine = remember(transport) { EngineClient(transport) }
    DisposableEffect(engine) { onDispose { engine.close() } }
    val scope = rememberCoroutineScope()
    // The session is not thread-safe and calls block: every call goes through this lock, off the UI thread.
    val lock = remember { Mutex() }
    var revision by remember { mutableStateOf(0) }
    var status by remember { mutableStateOf("") }
    var catalog by remember { mutableStateOf<List<CommandInfo>>(emptyList()) }
    var ribbon by remember { mutableStateOf<List<RibbonTab>>(emptyList()) }
    var disabled by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var on by remember { mutableStateOf<Set<String>>(emptySet()) }
    var toggles by remember { mutableStateOf<Set<String>>(emptySet()) }
    var showCommands by remember { mutableStateOf(false) }
    var form by remember { mutableStateOf<CommandInfo?>(null) }
    // What the form starts with when a command's own request opened it (the engine's values for its fields).
    var formAsked by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    // The form's starting values, by command: what the presentation has now (FORM_DEFAULTS), then what the request asked.
    var formStart by remember { mutableStateOf<Pair<String, Map<String, String>>?>(null) }
    // Something the engine said, or something it asked for that Loki Decks can't do yet, shown until dismissed.
    var notice by remember { mutableStateOf<String?>(null) }
    // What shows before a presentation is open: new, a starter template, open, or one of the recent presentations.
    var start by remember { mutableStateOf(true) }
    var recentsRevision by remember { mutableStateOf(0) }
    // The engine's starter templates, by name, for the start screen.
    var templates by remember { mutableStateOf<List<String>>(emptyList()) }
    // A save that didn't reach the person's file: a dialog, which can't be missed.
    var saveFailure by remember { mutableStateOf<String?>(null) }
    // The presentation's title, which a Save As picker offers as the file's name.
    var title by remember { mutableStateOf("Presentation") }
    val pickFile: (Boolean) -> String? = { save -> files.pick(save, suggestedFileName(title)) { why -> saveFailure = why } }
    var result by remember { mutableStateOf<Pair<CommandInfo, JsonElement?>?>(null) }
    var dialog by remember { mutableStateOf<TranslatedDialog?>(null) }
    var openPanel by remember { mutableStateOf<Panel?>(null) }
    var tool by remember { mutableStateOf(TOOLS.firstOrNull()?.id.orEmpty()) }
    val byId = remember(catalog) { catalog.associateBy { it.id } }
    // The person's ribbon, Quick Access Toolbar and keys, which the kit keeps (the engine has no commands for them), and
    // the engine's shortcuts they change. Read once the engine's commands are.
    var kept by remember { mutableStateOf<KeptCustomization?>(null) }
    var layout by remember { mutableStateOf<RibbonLayout?>(null) }
    var keyCustom by remember { mutableStateOf(KeyCustom(emptyList())) }
    var shortcuts by remember { mutableStateOf<Map<Chord, String>>(emptyMap()) }
    var ribbonDialog by remember { mutableStateOf<RibbonLayout?>(null) }
    var keyboardDialog by remember { mutableStateOf<KeyCustom?>(null) }
    var ribbonCollapsed by remember { mutableStateOf(false) }
    // What menus, tooltips and the ribbon show: the person's keys and layout over the engine's.
    val keyedCatalog = remember(catalog, keyCustom) { applyKeyText(catalog, keyCustom) }
    val keyedById = remember(keyedCatalog) { keyedCatalog.associateBy { it.id } }
    val keyedRibbon = remember(ribbon, keyCustom) { applyRibbonKeyText(ribbon, keyCustom) }
    val shownRibbon = remember(keyedRibbon, layout, keyedById) { layout?.let { applyRibbonLayout(keyedRibbon, it, keyedById) } ?: keyedRibbon }
    val keyMap = remember(shortcuts, keyCustom) { applyKeyOverrides(shortcuts, keyCustom) }

    suspend fun <T> onEngine(block: EngineClient.() -> T): Result<T> =
        runCatching { lock.withLock { withContext(Dispatchers.Default) { engine.block() } } }

    // Runs a command and returns why it failed, or null. What the command asks of the window is answered here, in
    // order: a picker whose file goes back to the command, a dialog, a message (the playbook, "Requests from the
    // engine"). What Loki Decks can't do yet (a pane, the slide show, media) is said, not skipped.
    suspend fun execute(c: CommandInfo, params: JsonObject, show: Boolean): String? {
        // A command that writes a file goes through to the person's own (the kit's saveToUsersFile): on Android the
        // engine writes the app's copy, which is then sent on, and the presentation counts as unsaved until it got there.
        var note = ""
        var savedDocument = false
        val r = if (writesFile(c.id)) {
            runCatching { saveToUsersFile(engine, lock, c.id, params, files::prepare, files::destination, onHeld = { revision++ }, publish = files::publish) }.map { outcome ->
                val saves = savesDocument(c.id, params)
                when (outcome) {
                    is SaveOutcome.Refused -> return outcome.why
                    is SaveOutcome.CopyFailed -> saveFailure = if (saves) outcome.why + "\n\nYour presentation is still open, and not saved." else outcome.why
                    is SaveOutcome.Saved -> {
                        // An export is a copy: the presentation keeps its own file, which is what the recent list names.
                        savedDocument = saves
                        if (saves && !(outcome.upToDate && outcome.keepsAll)) note = "Saved, but the presentation has changes that are not in the file yet."
                    }
                    is SaveOutcome.NotSaved -> {}
                }
                val answer = (outcome as? SaveOutcome.Saved)?.result ?: (outcome as? SaveOutcome.NotSaved)?.result
                answer to outcome.requests
            }
        } else {
            onEngine { execute(c.id, params) to runCatching { uiRequests() }.getOrDefault(emptyList()) }
        }
        val (answer, requests) = r.getOrElse { return (it as? EngineException)?.message ?: engineFailed(it) }
        revision++
        status = note
        // A copy whose latest version never reached the person's file opens as unsaved.
        if (c.id == "file.open") {
            val path = (params["path"] as? JsonPrimitive)?.contentOrNull
            if (path != null && files.isUnsent(path)) onEngine { call("loki.holdUnsaved") }
        }
        // The recent list: a presentation opened, or saved as its own file (not an export or a copy).
        fun pathOf(e: JsonElement?) = ((e as? JsonObject)?.get("path") as? JsonPrimitive)?.takeIf { it.isString }?.contentOrNull
        val opened = if (c.id == "file.open") pathOf(params) else if (savedDocument) pathOf(answer) ?: pathOf(params) else null
        opened?.let { path ->
            val uri = withContext(Dispatchers.Default) { files.source(path) }
            AppSettings.update { it.withRecent(path, nowMillis(), uri) }
            recentsRevision++
        }
        if (show && PROFILE.showsResult(c, answer)) result = c to answer
        for (q in requests) {
            fun text(k: String) = (q[k] as? JsonPrimitive)?.contentOrNull
            val asks = text("dialog")
            when {
                // The engine wants a file: a presentation never saved goes to Save As with the place picked; any other
                // file goes back to the command that asked.
                text("pickFile") != null -> {
                    val saving = text("pickFile") == "saveAs"
                    val path = withContext(Dispatchers.Default) { pickFile(saving) } ?: continue
                    val target = if (saving) byId["file.saveAs"] else c
                    val withPath = if (saving) JsonObject(mapOf("path" to JsonPrimitive(path))) else JsonObject(params + ("path" to JsonPrimitive(path)))
                    if (target == null) {
                        status = "Save As is not available"
                    } else {
                        execute(target, withPath, show = false)?.let { status = it }
                    }
                }
                asks != null -> {
                    val asked = (q["params"] as? JsonObject) ?: JsonObject(emptyMap())
                    val translated = REQUEST_DIALOGS[asks]?.let { title -> TRANSLATED_DIALOGS.firstOrNull { it.title == title } }
                    val viaForm = translated?.command?.let { byId[it] }
                    when {
                        viaForm != null -> form = viaForm
                        translated != null -> dialog = translated
                        c.hasParams -> {
                            formAsked = asked.mapNotNull { (k, v) -> (v as? JsonPrimitive)?.contentOrNull?.let { k to it } }.toMap()
                            form = c
                        }
                        else -> notice = "Loki Decks has no $asks dialog yet."
                    }
                }
                text("message") != null -> notice = text("message")
                text("pane") != null -> notice = "Loki Decks has no ${text("pane")} pane yet."
                q.containsKey("startShow") -> notice = "Loki Decks can't play a slide show yet."
                q.containsKey("media") -> notice = "Loki Decks can't play audio or video yet."
            }
        }
        return null
    }

    // A tool the engine has (`ui.tool.select`) is what the pointer then draws or edits with.
    fun pickTool(id: String) {
        scope.launch { onEngine { call("ui.tool.select", buildJsonObject { put("tool", engineTool(id)) }) } }
    }

    fun run(id: String) {
        val c = byId[id] ?: return
        // A required value or a label ending in "…" (CommandInfo.asksFirst), or a setting whose form starts with the
        // presentation's values, opens the form.
        if (c.asksFirst || (FORM_DEFAULTS[id]?.opensForm == true && c.hasParams)) { form = c; return }
        scope.launch { execute(c, JsonObject(emptyMap()), show = true)?.let { status = it } }
    }

    // A change in the Customize Ribbon or Customize Keyboard dialog: shown at once and kept in the settings.
    fun keepCustomization(k: KeptCustomization) {
        layout = k.layout
        keyCustom = k.keys
        AppSettings.update { it.copy(ribbon = k.ribbonToSave(), keys = k.keysToSave()) }
    }
    fun ribbonCall(p: JsonObject): Result<JsonElement> {
        val k = kept ?: return Result.failure(IllegalStateException(tr("The ribbon isn't ready yet")))
        return runCatching { k.customizeRibbon(p) }.also { keepCustomization(k) }
    }
    fun keyboardCall(p: JsonObject): Result<KeyCustom> {
        val k = kept ?: return Result.failure(IllegalStateException(tr("The keys aren't ready yet")))
        return runCatching { parseKeyCustom(k.customizeKeyboard(p)) }.also { keepCustomization(k) }
    }
    val customizeRibbon: () -> Unit = { kept?.let { ribbonDialog = it.layout } }
    val customizeKeyboard: () -> Unit = { kept?.let { keyboardDialog = it.keys } }

    LaunchedEffect(engine) {
        val commands = onEngine { commands() }.getOrElse { status = "engine.commands failed: ${it.message}"; null }
        catalog = parseCommands(commands, PROFILE)
        ribbon = parseRibbon(commands, PROFILE)
        shortcuts = commands?.let { parseShortcuts(it) }.orEmpty()
        val settings = AppSettings.value
        kept = keptCustomization(ribbon, catalog, settings.ribbon, settings.keys).also { k -> layout = k.layout; keyCustom = k.keys }
        val starters = onEngine { execute("file.templates") }.getOrNull()
        templates = ((starters as? JsonObject)?.get("templates") as? JsonArray).orEmpty()
            .mapNotNull { (((it as? JsonObject)?.get("name")) as? JsonPrimitive)?.contentOrNull }
    }
    LaunchedEffect(revision) {
        onEngine { execute("file.info") }.getOrNull()?.let { info ->
            ((info as? JsonObject)?.get("title") as? JsonPrimitive)?.contentOrNull?.takeIf { it.isNotBlank() }?.let { title = it }
        }
        val (d, o, t) = parseState(onEngine { commandState() }.getOrNull())
        disabled = d
        on = o
        toggles = t
    }

    // The current values a form starts with: read from the engine (see FORM_DEFAULTS), never by running the command.
    LaunchedEffect(form) {
        val c = form
        if (c == null) {
            formStart = null
            return@LaunchedEffect
        }
        val source = FORM_DEFAULTS[c.id]
        val current = if (source == null) emptyMap() else onEngine { formDefaults(source, execute(source.reader)) }.getOrDefault(emptyMap())
        formStart = c.id to current + formAsked
    }

    if (menuBridge != null) {
        SideEffect {
            menuBridge.catalog = keyedById
            menuBridge.ribbon = keyedRibbon
            menuBridge.disabled = disabled
            menuBridge.on = on
            menuBridge.runner = { id -> if (id == com.appthere.loki.kit.MENU_COMMANDS) showCommands = true else run(id) }
        }
    }

    if (showCommands) {
        AllCommandsDialog(keyedCatalog, PROFILE, null, disabled, on, icon = { CommandIcon(it) }, onRun = ::run, onOptions = { id -> form = byId[id] }, onDismiss = { showCommands = false })
    }
    // The form opens once the values it starts with have been read (a moment, or none for most commands).
    val started = formStart
    form?.let { c ->
        if (started != null && started.first == c.id) CommandFormDialog(
            c, pickFile = pickFile, writesFile = ::writesFile, run = { p -> execute(c, p, show = true) },
            onDismiss = { form = null; formAsked = emptyMap() }, initial = started.second,
        )
    }
    saveFailure?.let { why -> SaveFailureDialog(why, onDismiss = { saveFailure = null }) }
    ribbonDialog?.let { l -> RibbonDialog(l, byId, { p -> ribbonCall(p) }, launch = { b -> scope.launch { b() } }) { ribbonDialog = null } }
    keyboardDialog?.let { k -> KeyboardDialog(k, byId, { p -> keyboardCall(p) }, launch = { b -> scope.launch { b() } }) { keyboardDialog = null } }
    notice?.let { text ->
        AlertDialog(onDismissRequest = { notice = null }, confirmButton = { TextButton(onClick = { notice = null }) { Text("OK") } }, text = { Text(text) })
    }
    result?.let { (c, answer) -> ResultDialog(c, answer, onChange = if (c.hasParams) ({ result = null; form = c }) else null, onDismiss = { result = null }) }
    dialog?.let { d ->
        d.show({ id, params -> byId[id]?.let { c -> scope.launch { execute(c, params, show = false)?.let { status = it } } } ?: run { status = "no such command: $id" } }, { dialog = null })
    }

    // Opens the presentation at [path] (execute holds a copy that never reached the person's file as unsaved).
    suspend fun openPath(path: String) {
        val open = byId["file.open"] ?: run { status = "Open is not available"; return }
        execute(open, JsonObject(mapOf("path" to JsonPrimitive(path))), show = false)?.let { status = it }
    }

    // The starter templates under the start screen's Templates heading: a new presentation from the one picked.
    val gallery: @Composable () -> Unit = {
        StarterTemplates(templates) { name ->
            scope.launch {
                val new = byId["file.new"] ?: run { status = "New is not available"; return@launch }
                start = false
                execute(new, JsonObject(mapOf("template" to JsonPrimitive(name))), show = false)?.let { status = it }
            }
        }
    }

    // Alt (or F10) shows the tabs' letters; then letters open a tab and press its controls.
    val keytips = remember { keytipState() }
    SideEffect {
        keytips.onCommand = { id -> run(id) }
        keytips.onSearch = { showCommands = true }
    }
    val keytipFocus = remember { FocusRequester() }
    KeytipFocus(keytips, keytipFocus) {}
    // The Quick Access Toolbar: the menu, the person's commands numbered from 1 for their keytips, and search.
    val quickAccess: @Composable () -> Unit = {
        AppMenu(
            themeChoice, setTheme,
            onDialog = { d -> val c = d.command?.let { byId[it] }; if (c != null) form = c else dialog = d },
            onCustomizeRibbon = customizeRibbon.takeIf { kept != null },
            onCustomizeKeyboard = customizeKeyboard.takeIf { kept != null },
        )
        (layout?.qat ?: DEFAULT_QAT).mapNotNull { keyedById[it] }.forEachIndexed { i, c ->
            CommandIconButton(c.id, c.label, c.shortcut, disabled[c.id], c.id in on, c.id in toggles, keytip = if (i < 9) "${i + 1}" else null) { run(c.id) }
        }
        Box {
            IconButton(onClick = { showCommands = true }, modifier = Modifier.size(36.dp)) { Icon(Lucide.Search, contentDescription = "Search all commands", modifier = Modifier.size(18.dp)) }
            SearchKeytipBadge()
        }
    }

    if (start) Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).windowInsetsPadding(WindowInsets.safeDrawing)) {
        StartScreen(
            appName = APP_NAME,
            recents = remember(recentsRevision) { AppSettings.value.recents }, exists = files::available, now = nowMillis(),
            // Loki Decks doesn't keep recovery copies yet, so there is no unsaved work to offer back.
            recoveryCopies = emptyList(), onRestore = {}, onDiscard = {},
            // A blank presentation is already open under the start screen.
            onNew = { start = false },
            onOpen = {
                scope.launch {
                    // Cancelling the picker leaves the start screen where it is.
                    val path = withContext(Dispatchers.Default) { pickFile(false) } ?: return@launch
                    start = false
                    openPath(path)
                }
            },
            onOpenRecent = { r ->
                scope.launch {
                    val path = withContext(Dispatchers.Default) { files.reopen(r) }
                    if (path == null) {
                        // Out of reach for now is not gone: it stays listed.
                        if (withContext(Dispatchers.Default) { files.available(r) }) {
                            notice = "That file couldn't be read. It may be out of reach just now. If it has been moved or deleted, use Remove."
                        } else {
                            AppSettings.update { it.withoutRecent(r) }
                            recentsRevision++
                        }
                        return@launch
                    }
                    start = false
                    openPath(path)
                }
            },
            onForget = { r -> AppSettings.update { it.withoutRecent(r) }; recentsRevision++ },
            newLabel = "New presentation",
            templates = gallery.takeIf { templates.isNotEmpty() },
        )
    } else BoxWithConstraints(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).windowInsetsPadding(WindowInsets.safeDrawing)) {
        val sizeClass = if (maxWidth < 600.dp) SizeClass.Compact else if (maxWidth < 900.dp) SizeClass.Medium else SizeClass.Expanded
        CompositionLocalProvider(LocalKeytips provides keytips, LocalCommandIcon provides drawCommandIcon) {
        Column(Modifier.fillMaxSize().focusRequester(keytipFocus).focusable().onPreviewKeyEvent { e -> keytips.onKey(e) }.onKeyEvent { e ->
            // Ctrl+F1 collapses the ribbon to its tabs and brings it back, as in Loki Text.
            if (e.type == KeyEventType.KeyDown && e.key == Key.F1 && e.isCtrlPressed) { ribbonCollapsed = !ribbonCollapsed; return@onKeyEvent true }
            // A shortcut, with the person's keys. The same press may also reach the menu bar's key equivalent:
            // whichever comes second is dropped.
            val id = chordOf(e)?.takeIf(::isShortcutChord)?.let { keyMap[it] } ?: return@onKeyEvent false
            if (menuBridge?.allow(id, fromMenu = false) != false) run(id)
            true
        }) {
            // A wide window shows the whole tab, with the Quick Access Toolbar in a row of its own above it (or in the
            // tab bar while the ribbon is collapsed); a narrower one puts it at the start of the ribbon's row.
            if (sizeClass == SizeClass.Expanded && !ribbonCollapsed) Row(Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) { quickAccess() }
            Ribbon(
                shownRibbon, ribbonCommandState(disabled, on, toggles), ::run, DecksRibbonParts,
                sizeClass = sizeClass,
                leading = quickAccess,
                collapsed = ribbonCollapsed,
                onCollapse = { ribbonCollapsed = it },
            )
            // A smaller window moves a feature, it never removes one: tools and panels go above the surface.
            if (sizeClass == SizeClass.Compact) {
                ToolStrip(tool, horizontal = true) { t -> tool = t.id; if (t.command.isNotEmpty()) run(t.command) else pickTool(t.id) }
                PanelChips(openPanel) { openPanel = if (openPanel == it) null else it }
                openPanel?.let { p -> PanelView(p, revision, { cmd -> onEngine { execute(cmd) }.getOrNull() }, { openPanel = null }, Modifier.fillMaxWidth().height(260.dp)) }
            }
            Row(Modifier.weight(1f).fillMaxWidth()) {
                if (sizeClass != SizeClass.Compact) ToolStrip(tool, horizontal = false) { t -> tool = t.id; if (t.command.isNotEmpty()) run(t.command) else pickTool(t.id) }
                surface(revision, Modifier.weight(1f).fillMaxHeight())
                if (sizeClass != SizeClass.Compact && PANELS.isNotEmpty()) {
                    Column(Modifier.width(320.dp).fillMaxHeight()) {
                        PanelChips(openPanel) { openPanel = if (openPanel == it) null else it }
                        openPanel?.let { p -> PanelView(p, revision, { cmd -> onEngine { execute(cmd) }.getOrNull() }, { openPanel = null }, Modifier.fillMaxWidth().weight(1f)) }
                    }
                }
            }
            HorizontalDivider()
            Text(
                status.ifEmpty { "${catalog.size} commands" }, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis,
                color = if (status.isEmpty()) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.error, modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
            )
        }
        }
    }
}

/** The engine's starter templates, one button each: a new presentation built from the one picked. */
@Composable
private fun StarterTemplates(names: List<String>, onPick: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for (name in names) OutlinedButton(onClick = { onPick(name) }, modifier = Modifier.fillMaxWidth()) { Text(name) }
    }
}

/** Where the document goes. Replace it: pass `surface` to [App] with what the engine renders. */
@Composable
fun SurfacePlaceholder(modifier: Modifier) {
    Box(modifier.background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
        Text("The document surface goes here.\nIt is drawn by hand on the desktop and is not translated.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/**
 * The app's own menu: the theme, customizing the ribbon and the keys, and the dialogs translated from the desktop
 * front end. Its keytip is M, beside the tabs' letters.
 */
@Composable
private fun AppMenu(
    themeChoice: String,
    setTheme: (String) -> Unit,
    onDialog: (TranslatedDialog) -> Unit,
    onCustomizeRibbon: (() -> Unit)?,
    onCustomizeKeyboard: (() -> Unit)?,
) {
    var open by remember { mutableStateOf(false) }
    @Composable
    fun Item(label: String, enabled: Boolean = true, onClick: () -> Unit) {
        val choose = { open = false; onClick() }
        KeytipTarget(label, choose, enabled = enabled, badge = Alignment.CenterEnd) { DropdownMenuItem(text = { Text(label) }, onClick = choose, enabled = enabled) }
    }
    KeytipTarget("Menu", { open = true }, fixed = "M", opensMenu = true) {
        IconButton(onClick = { open = true }, modifier = Modifier.size(36.dp)) {
            Icon(Lucide.Menu, contentDescription = "Menu", modifier = Modifier.size(18.dp))
        }
        KeytipDropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            for (choice in listOf("system", "light", "dark")) {
                Item((if (choice == themeChoice) "✓ " else "") + "Theme: " + choice.replaceFirstChar { it.uppercase() }) { setTheme(choice) }
            }
            HorizontalDivider()
            // Not ready until the engine's commands are read.
            Item(tr("Customize Ribbon…"), enabled = onCustomizeRibbon != null) { onCustomizeRibbon?.invoke() }
            Item(tr("Customize Keyboard…"), enabled = onCustomizeKeyboard != null) { onCustomizeKeyboard?.invoke() }
            if (TRANSLATED_DIALOGS.any { !it.hidden }) HorizontalDivider()
            for (d in TRANSLATED_DIALOGS.filter { !it.hidden }) Item(d.title + "…") { onDialog(d) }
        }
    }
}

/** The desktop front end's tools: a column beside the surface, or a row above it in a narrow window. */
@Composable
private fun ToolStrip(current: String, horizontal: Boolean, onPick: (Tool) -> Unit) {
    if (TOOLS.isEmpty()) return
    val content: @Composable () -> Unit = {
        for (t in TOOLS) FilterChip(
            t.id == current, { onPick(t) }, label = { Text(t.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            leadingIcon = toolIcon(t.id)?.let { icon -> { Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp)) } },
            modifier = Modifier.padding(horizontal = 2.dp),
        )
    }
    Surface(tonalElevation = 1.dp) {
        if (horizontal) Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 4.dp)) { content() }
        else Column(Modifier.width(184.dp).fillMaxHeight().verticalScroll(rememberScrollState()).padding(4.dp)) { content() }
    }
}

@Composable
private fun PanelChips(open: Panel?, onToggle: (Panel) -> Unit) {
    if (PANELS.isEmpty()) return
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        for (p in PANELS) FilterChip(p == open, { onToggle(p) }, label = { Text(p.title, maxLines = 1) })
    }
}

/** A panel: what its source command answers, as lines; or a note that the desktop draws it by hand. */
@Composable
private fun PanelView(panel: Panel, revision: Int, read: suspend (String) -> JsonElement?, onClose: () -> Unit, modifier: Modifier) {
    var rows by remember(panel) { mutableStateOf<List<PaneRow>>(emptyList()) }
    LaunchedEffect(panel, revision) {
        rows = if (panel.source.isEmpty()) emptyList() else describeResult(read(panel.source)).map { PaneRow(it.name.ifEmpty { it.value }, if (it.name.isEmpty()) "" else it.value) }
    }
    val empty = if (panel.source.isEmpty()) "This panel is drawn by hand on the desktop and has not been built here yet." else "Nothing to show."
    Surface(tonalElevation = 2.dp, modifier = modifier) { PaneList(panel.title, PaneContent(rows, empty), "", {}, onClose) }
}

/**
 * A stand-in engine for looking at the UI before the FFI crate exists: it answers `engine.commands`
 * with a recorded list and refuses everything else, so menus, forms and the command list can be
 * seen and tested with nothing native.
 */
class FixtureTransport(private val commandsJson: String) : EngineTransport {
    override fun callRaw(method: String, paramsJson: String?): String = when (method) {
        "engine.commands" -> """{"ok":true,"result":$commandsJson}"""
        "loki.commandState" -> """{"ok":true,"result":{"disabled":{},"on":[]}}"""
        "loki.uiRequests" -> """{"ok":true,"result":[]}"""
        else -> """{"ok":false,"error":"preview: no engine is attached, so nothing runs"}"""
    }
    override fun close() {}
}
