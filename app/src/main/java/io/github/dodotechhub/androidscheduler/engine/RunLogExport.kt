package io.github.dodotechhub.androidscheduler.engine

import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val lineJson = Json { encodeDefaults = true }

/** The log as JSON lines, oldest first, one entry per line; empty for an empty log. */
fun runLogLines(entries: List<LogEntry>): String =
    entries.joinToString("") { lineJson.encodeToString(LogEntry.serializer(), it) + "\n" }

/** Suggested export name, `scheduler-run-log-yyyyMMdd-HHmmss.jsonl`, so repeated exports do not collide. */
fun runLogFileName(now: Date = Date()): String =
    "scheduler-run-log-" + SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(now) + ".jsonl"
