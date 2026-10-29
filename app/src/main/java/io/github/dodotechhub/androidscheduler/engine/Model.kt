package io.github.dodotechhub.androidscheduler.engine

import kotlinx.serialization.json.JsonObject

/** Fired by a trigger. [details] is free text data (e.g. a sender name) readable by constraints and actions. */
data class Event(val trigger: String, val details: Map<String, String> = emptyMap())

/** Permission names are free strings checked by [PermissionChecker], e.g. an Android permission or "accessibility". */
interface Typed {
    val typeId: String
    val permissions: Set<String> get() = emptySet()
    /** Saved settings of this instance; rebuilt by the registry factory on load. */
    val config: JsonObject get() = JsonObject(emptyMap())
}

interface Trigger : Typed {
    /** Start listening. Call [onEvent] with event details each time the trigger fires. */
    fun arm(onEvent: (Map<String, String>) -> Unit)
    fun disarm()
}

interface Constraint : Typed {
    suspend fun check(event: Event): Boolean
}

interface Action : Typed {
    suspend fun run(event: Event)
}

class Macro(
    val id: String,
    val name: String,
    val enabled: Boolean,
    val triggers: List<Trigger>,
    val constraints: List<Constraint> = emptyList(),
    val actions: List<Action> = emptyList(),
    /** Set when the macro loaded with a problem (e.g. unknown type id); such a macro is always disabled. */
    val error: String? = null,
) {
    init {
        require(triggers.isNotEmpty()) { "Macro '$name' has no trigger" }
        require(error == null || !enabled) { "Macro '$name' has an error and cannot be enabled" }
    }

    fun withEnabled(value: Boolean) = Macro(id, name, value, triggers, constraints, actions, error)
}

fun interface PermissionChecker {
    /** Returns the first permission in [needed] that is not granted, or null if all are. */
    fun firstMissing(needed: Set<String>): String?
}

/** An action failure whose [reason] is a fixed, developer-written string, safe to show in the run log (never event data). */
class ActionFailure(val reason: String) : Exception(reason)
