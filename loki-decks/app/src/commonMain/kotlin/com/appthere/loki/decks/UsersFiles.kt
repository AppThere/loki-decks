package com.appthere.loki.decks

import com.appthere.loki.kit.RecentDocument

// What stays with Loki Decks when the save flow is in the kit (see the kit's SaveFlow.kt): how this app reaches the
// person's files on each platform, and the messages that name the app or its formats.

/**
 * What the app does with the person's files, by the platform's means. On the desktop a picker gives a real path, so a
 * save is done once the engine has written it: these defaults. On Android the engine works on copies in the app's
 * storage, and a save is sent on to the person's file (the kit's `Staging`).
 */
interface UsersFiles {
    /** Asks for a file: one to read, or (with [save]) a place to write. Null when cancelled; [failed] says why a picked file couldn't be used. Blocks: call it off the UI thread. */
    fun pick(save: Boolean, suggestedName: String, failed: (String) -> Unit): String?

    /** Marks the app's copy at [path] as not yet in the person's file, before the engine writes it; answers how to take that back, or null when it can't be marked (nothing is then written). */
    fun prepare(path: String): (() -> Unit)? = {}

    /** Gets what the engine wrote at [path] to the person's file; null when it did, or what to tell them. */
    fun publish(path: String, document: Boolean): String? = null

    /** Is [path] a copy whose latest version never reached the person's file? It opens as unsaved. */
    fun isUnsent(path: String): Boolean = false

    /** What [path] is sent to: saves to one destination take turns. */
    fun destination(path: String): String = path

    /** Where the presentation open at [path] really lives when that is not a path (Android: the picked document's URI), for the recent list. */
    fun source(path: String): String? = null

    /** Can [r] still be opened: its file is there, or the system still lets the app read where it came from? */
    fun available(r: RecentDocument): Boolean = false

    /** A path the engine can open for [r] (on Android a fresh copy of the document), or null when it can't be had. Blocks. */
    fun reopen(r: RecentDocument): String? = null
}

/** No files at all: the UI on the recorded command list, with no engine. */
object NoFiles : UsersFiles {
    override fun pick(save: Boolean, suggestedName: String, failed: (String) -> Unit): String? = null
}

/** Does [id] write a file that the person picked (Save, Save As, an export), rather than read one? */
fun writesFile(id: String): Boolean = id.startsWith("file.") && ("save" in id.lowercase() || "export" in id.lowercase())

/** The name a Save As picker offers for a presentation called [title]: the title, as a PowerPoint file unless it names a format. */
fun suggestedFileName(title: String): String {
    val name = title.substringAfterLast('/').substringAfterLast('\\').trim().ifEmpty { "Presentation" }
    return if ('.' in name) name else "$name.pptx"
}

internal fun fileAccessLost(): String =
    "Loki Decks may no longer change this file, so it still holds what it held before. Use Save As to choose the file again."

internal fun fileLinkLost(): String = "Loki Decks no longer knows which file this is a copy of. Use Save As to choose the file again."
