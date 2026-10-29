package io.github.dodotechhub.androidscheduler.engine

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

enum class Outcome { RAN, SKIPPED_BY_CONSTRAINT, ACTION_FAILED }

@Serializable
data class LogEntry(val time: Long, val macro: String, val outcome: Outcome, val detail: String = "")

/** Keeps the newest [cap] entries; [onChange] lets the caller persist them. */
class RunLog(private val cap: Int = 500, initial: List<LogEntry> = emptyList(), private val onChange: (List<LogEntry>) -> Unit = {}) {
    private val items = ArrayDeque(initial.takeLast(cap))

    val entries: List<LogEntry> @Synchronized get() = items.toList()

    @Synchronized
    fun add(entry: LogEntry) {
        items.addLast(entry)
        while (items.size > cap) items.removeFirst()
        onChange(items.toList())
    }
}

class Runner(
    private val log: RunLog,
    private val permissions: PermissionChecker = PermissionChecker { null },
    private val clock: () -> Long = System::currentTimeMillis,
) {
    suspend fun run(macro: Macro, event: Event) {
        if (!macro.enabled) return
        for (c in macro.constraints) {
            val pass = try {
                c.check(event)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                log.add(LogEntry(clock(), macro.name, Outcome.SKIPPED_BY_CONSTRAINT, "${c.typeId} failed: ${e::class.simpleName}"))
                return
            }
            if (!pass) {
                log.add(LogEntry(clock(), macro.name, Outcome.SKIPPED_BY_CONSTRAINT, c.typeId))
                return
            }
        }
        for (a in macro.actions) {
            val missing = permissions.firstMissing(a.permissions)
            if (missing != null) {
                log.add(LogEntry(clock(), macro.name, Outcome.ACTION_FAILED, "${a.typeId}: missing permission $missing"))
                continue
            }
            try {
                a.run(event)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val why = if (e is ActionFailure) e.reason else e::class.simpleName
                log.add(LogEntry(clock(), macro.name, Outcome.ACTION_FAILED, "${a.typeId}: $why"))
            }
        }
        log.add(LogEntry(clock(), macro.name, Outcome.RAN))
    }
}

/** Arms triggers of enabled macros and disarms the rest. Call [sync] whenever the macro list changes. */
class Engine(private val runner: Runner, private val scope: CoroutineScope) {
    private val armed = mutableMapOf<String, Macro>()

    @Synchronized
    fun sync(macros: List<Macro>) {
        val byId = macros.associateBy { it.id }
        for ((id, old) in armed.toMap()) {
            val now = byId[id]
            if (now !== old || !now.enabled) {
                old.triggers.forEach { it.disarm() }
                armed.remove(id)
            }
        }
        for (m in macros) {
            if (m.enabled && m.id !in armed) {
                armed[m.id] = m
                m.triggers.forEach { t -> t.arm { details -> fire(m, Event(t.typeId, details)) } }
            }
        }
    }

    @Synchronized
    fun stop() = sync(emptyList())

    private fun fire(macro: Macro, event: Event) {
        synchronized(this) { if (armed[macro.id] !== macro) return }
        scope.launch { runner.run(macro, event) }
    }
}
