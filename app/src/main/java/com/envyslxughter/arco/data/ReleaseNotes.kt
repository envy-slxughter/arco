package com.envyslxughter.arco.data

/** The app's own name as the user sees it: never "Arco" or "Arco Arco". */
private val OLD_BRAND_TITLE = Regex("""^(\s*#*\s*)Arco(?: Arco)?\b""")

/**
 * Release notes open with a title line naming the version. Releases published
 * before the app went by "Arco" alone call it "Arco Arco 1.4.1", and the
 * update sheet shows that line as-is under "What's new", so it is renamed here.
 * Only the first line is touched: notes that mention Arco further down are
 * talking about it on purpose.
 */
internal fun dialReleaseNotes(notes: String): String {
    val end = notes.indexOf('\n').let { if (it < 0) notes.length else it }
    val first = notes.substring(0, end).replaceFirst(OLD_BRAND_TITLE, "$1Dial")
    return first + notes.substring(end)
}

/** A title line that only names the release ("Arco 1.8.7", "# v1.8.7"). */
private val VERSION_TITLE = Regex("""^\s*#*\s*(?:Arco(?: Arco)?|Arco)?\s*v?\d+(?:\.\d+)+(?:-[\w.]+)?\s*$""", RegexOption.IGNORE_CASE)

/**
 * [notes] without their opening title line when it only names the version:
 * the update notice already says which version it is at its head.
 */
internal fun withoutVersionTitle(notes: String): String {
    val body = notes.trimStart('\n', '\r')
    val end = body.indexOf('\n').let { if (it < 0) body.length else it }
    if (!VERSION_TITLE.matches(body.substring(0, end).trimEnd('\r'))) return notes
    return body.substring(end).trimStart('\n', '\r', ' ')
}