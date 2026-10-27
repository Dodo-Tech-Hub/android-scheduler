package io.github.dodotechhub.androidscheduler

import io.github.dodotechhub.androidscheduler.engine.Action
import io.github.dodotechhub.androidscheduler.engine.Event
import io.github.dodotechhub.androidscheduler.engine.Trigger
import io.github.dodotechhub.androidscheduler.engine.TypeRegistry
import java.util.Timer
import kotlin.concurrent.timer

/** Debug builds only: a trigger firing every 15 s and a no-op action, to prove the engine on device. */
fun registerDebugTypes(r: TypeRegistry) {
    r.trigger("debug.timer") { DebugTimerTrigger() }
    r.action("debug.noop") { DebugNoopAction() }
}

class DebugTimerTrigger : Trigger {
    override val typeId = "debug.timer"
    private var t: Timer? = null
    override fun arm(onEvent: (Map<String, String>) -> Unit) {
        t = timer(period = 15_000L, initialDelay = 15_000L) { onEvent(emptyMap()) }
    }
    override fun disarm() { t?.cancel(); t = null }
}

class DebugNoopAction : Action {
    override val typeId = "debug.noop"
    override suspend fun run(event: Event) = Unit
}
