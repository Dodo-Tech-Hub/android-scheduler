package io.github.dodotechhub.androidscheduler.permission

import android.content.Intent
import io.github.dodotechhub.androidscheduler.engine.Macro

/** Remembers which runtime permissions the app has asked for before. */
interface AskedStore {
    fun wasAsked(name: String): Boolean
    fun markAsked(name: String)
}

/**
 * Starts requests. Android stops showing a runtime dialog after two denials, so a denial of a permission
 * that was asked before, with no rationale left, opens the fallback settings page instead.
 * The Android calls come in as lambdas so the decisions are testable.
 */
class PermissionRequester(
    private val asked: AskedStore,
    private val launchRuntime: (Array<String>) -> Unit,
    private val openSettings: (Intent) -> Unit,
    private val appDetails: () -> Intent,
    private val showRationale: (String) -> Boolean,
) {
    private class Pending(val askedBefore: Set<String>, val fallback: () -> Intent)

    private var pending: Pending? = null

    fun request(info: PermissionInfo) = requestAll(listOf(info))

    /** Runtime entries go in one dialog round; of the settings pages only the first opens (the tab lists the rest). */
    fun requestAll(infos: List<PermissionInfo>) {
        val runtime = infos.map { it.kind }.filterIsInstance<RequestKind.Runtime>()
        val settings = infos.map { it.kind }.filterIsInstance<RequestKind.Settings>()
        if (runtime.isNotEmpty()) {
            val names = runtime.flatMap { it.names }.distinct()
            pending = Pending(names.filterTo(mutableSetOf(), asked::wasAsked), runtime.first().fallback ?: appDetails)
            names.forEach(asked::markAsked)
            launchRuntime(names.toTypedArray())
        } else {
            settings.firstOrNull()?.let { openSettings(it.intent()) }
        }
    }

    /** Starts the requests for whatever [macro] needs and the user has not allowed. Does nothing when nothing is missing. */
    fun requestMissing(macro: Macro, catalog: PermissionCatalog) {
        catalog.missing(macro).takeIf { it.isNotEmpty() }?.let(::requestAll)
    }

    /** Result of the system dialog round: permission name to granted. */
    fun onResult(results: Map<String, Boolean>) {
        val p = pending ?: return
        pending = null
        val stuck = results.any { (name, granted) -> !granted && name in p.askedBefore && !showRationale(name) }
        if (stuck) openSettings(p.fallback())
    }
}
