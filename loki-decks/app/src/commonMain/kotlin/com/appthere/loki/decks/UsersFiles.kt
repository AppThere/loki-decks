package com.appthere.loki.decks

import com.appthere.loki.kit.FilesConfig

// What stays with Loki Decks when the save flow and the platform's files are in the kit (see the kit's SaveFlow.kt and
// UsersFiles.kt): what the kit needs to know of the app's files, and the messages that name the app or its formats.

/** Loki Decks' files, for the kit's pickers (`usersFiles(DECKS_FILES)`): each format it writes, and its media type. */
val DECKS_FILES = FilesConfig(
    id = "com.appthere.loki.decks",
    defaultName = "Presentation.pptx",
    unnamed = "Presentation.pptx",
    mimeTypes = mapOf(
        "pptx" to "application/vnd.openxmlformats-officedocument.presentationml.presentation",
        "pdf" to "application/pdf",
        "png" to "image/png",
        "jpg" to "image/jpeg",
        "jpeg" to "image/jpeg",
        "gif" to "image/gif",
        "rtf" to "application/rtf",
        "txt" to "text/plain",
        "potx" to "application/vnd.openxmlformats-officedocument.presentationml.template",
        "ppsx" to "application/vnd.openxmlformats-officedocument.presentationml.slideshow",
    ),
    linkLost = ::fileLinkLost,
    accessLost = ::fileAccessLost,
)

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
