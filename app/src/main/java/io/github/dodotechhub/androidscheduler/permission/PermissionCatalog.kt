package io.github.dodotechhub.androidscheduler.permission

import android.content.Intent
import io.github.dodotechhub.androidscheduler.engine.Macro

/** How the user grants a permission. */
sealed interface RequestKind {
    /** System dialog. [fallback] opens the page to use once the system stops showing the dialog (default: the app's own settings). */
    class Runtime(val names: List<String>, val fallback: (() -> Intent)? = null) : RequestKind

    /** A system settings page, for access that has no dialog. */
    class Settings(val intent: () -> Intent) : RequestKind
}

/** One row of the Permissions tab. [id] is the string a trigger, constraint or action lists in `permissions`. */
class PermissionInfo(
    val id: String,
    val label: String,
    val reason: String,
    val kind: RequestKind,
    val isAllowed: () -> Boolean,
)

/**
 * Every permission or special access the app can use. A feature registers its own entry beside its type.
 * [fallback] answers for ids no entry knows (plain `checkSelfPermission`).
 */
class PermissionCatalog(private val fallback: (String) -> Boolean = { true }) {
    private val entries = LinkedHashMap<String, PermissionInfo>()

    fun register(info: PermissionInfo) {
        require(info.id !in entries) { "Permission '${info.id}' already registered" }
        entries[info.id] = info
    }

    fun all(): List<PermissionInfo> = entries.values.toList()

    fun isAllowed(id: String) = entries[id]?.isAllowed?.invoke() ?: fallback(id)

    /** Ids from [needed] that are not allowed and that the catalog knows how to request, in catalog order. */
    fun missing(needed: Set<String>): List<PermissionInfo> = entries.values.filter { it.id in needed && !it.isAllowed() }

    /** The permissions any trigger, constraint or action of [macro] needs. */
    fun missing(macro: Macro): List<PermissionInfo> =
        missing((macro.triggers + macro.constraints + macro.actions).flatMapTo(mutableSetOf()) { it.permissions })
}
