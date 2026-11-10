package io.github.dodotechhub.androidscheduler.action

import io.github.dodotechhub.androidscheduler.engine.Action
import io.github.dodotechhub.androidscheduler.engine.ActionFailure
import io.github.dodotechhub.androidscheduler.engine.Event
import io.github.dodotechhub.androidscheduler.engine.fillPlaceholders
import io.github.dodotechhub.androidscheduler.permission.ID_NOTIFICATIONS
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

/** Posts notifications; the Android side is [AndroidNotifier]. */
interface Notifier {
    /** An empty [title] means the app name. False when notifications are off for the app. */
    fun show(title: String, message: String): Boolean
}

class NotificationAction(val title: String, val message: String, private val notifier: Notifier) : Action {
    override val typeId = TYPE
    override val permissions = setOf(ID_NOTIFICATIONS)
    override val config: JsonObject = buildJsonObject {
        put("title", title)
        put("message", message)
    }

    override suspend fun run(event: Event) {
        val shown = notifier.show(fillPlaceholders(title, event.details), fillPlaceholders(message, event.details))
        if (!shown) throw ActionFailure("notifications are off")
    }

    companion object {
        const val TYPE = "notification"

        fun fromConfig(cfg: JsonObject, notifier: Notifier) = NotificationAction(titleOf(cfg), messageOf(cfg), notifier)

        fun titleOf(cfg: JsonObject) = cfg["title"]?.jsonPrimitive?.contentOrNull.orEmpty()
        fun messageOf(cfg: JsonObject) = cfg["message"]?.jsonPrimitive?.contentOrNull.orEmpty()
    }
}
