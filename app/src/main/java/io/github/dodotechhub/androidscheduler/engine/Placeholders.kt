package io.github.dodotechhub.androidscheduler.engine

private val PLACEHOLDER = Regex("""\{([A-Za-z0-9_]+)\}""")

/** Replaces each `{name}` with the event detail of that name; a name with no detail stays as typed. */
fun fillPlaceholders(text: String, details: Map<String, String>): String =
    PLACEHOLDER.replace(text) { details[it.groupValues[1]] ?: it.value }
