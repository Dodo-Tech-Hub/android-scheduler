package io.github.dodotechhub.androidscheduler.trigger

import io.github.dodotechhub.androidscheduler.engine.Trigger
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/** One exact wake-up per armed trigger. [requestCode] identifies the alarm so a re-set replaces and a cancel finds it. */
interface AlarmScheduler {
    /** False when the system blocks exact alarms for the app ("Alarms & reminders" access). */
    fun canScheduleExact(): Boolean
    fun set(requestCode: Int, atMillis: Long)
    fun cancel(requestCode: Int)
}

/**
 * First selected-day instant strictly after [now]. [ZonedDateTime.of] resolves DST: a time in a gap shifts
 * forward by the gap length, a time in an overlap takes the earlier offset.
 */
fun nextFire(now: ZonedDateTime, time: LocalTime, days: Set<DayOfWeek>): ZonedDateTime {
    require(days.isNotEmpty()) { "No weekday selected" }
    for (i in 0L..7L) {
        val candidate = ZonedDateTime.of(now.toLocalDate().plusDays(i), time, now.zone)
        if (candidate.dayOfWeek in days && candidate.isAfter(now)) return candidate
    }
    throw IllegalStateException("unreachable: a selected weekday occurs within 8 days")
}

class DayTimeTrigger(
    val time: LocalTime,
    val days: Set<DayOfWeek>,
    private val alarms: AlarmScheduler,
    private val now: () -> ZonedDateTime = { ZonedDateTime.now() },
    private val onBlocked: () -> Unit = {},
) : Trigger {
    init { require(days.isNotEmpty()) { "Day/Time trigger needs at least one weekday" } }

    override val typeId = TYPE
    override val config: JsonObject = buildJsonObject {
        put("time", time.truncatedTo(ChronoUnit.MINUTES).toString())
        put("days", JsonArray(days.sortedBy { it.value }.map { JsonPrimitive(it.name) }))
    }

    internal val code = nextCode.incrementAndGet()
    private var onEvent: ((Map<String, String>) -> Unit)? = null
    private var scheduled: ZonedDateTime? = null

    @Synchronized
    override fun arm(onEvent: (Map<String, String>) -> Unit) {
        this.onEvent = onEvent
        armed[code] = this
        schedule()
    }

    @Synchronized
    override fun disarm() {
        alarms.cancel(code)
        armed.remove(code)
        onEvent = null
        scheduled = null
    }

    /** Recomputes the next fire from the current local time and replaces the alarm. */
    @Synchronized
    fun schedule() {
        if (onEvent == null) return
        if (!alarms.canScheduleExact()) {
            scheduled = null
            onBlocked()
            return
        }
        val next = nextFire(now(), time, days)
        scheduled = next
        alarms.set(code, next.toInstant().toEpochMilli())
    }

    /** Fires only when [atMillis] is the instant currently scheduled; a stale alarm returns false. */
    fun onAlarm(atMillis: Long): Boolean {
        val emit: (Map<String, String>) -> Unit
        val details: Map<String, String>
        synchronized(this) {
            val s = scheduled ?: return false
            if (s.toInstant().toEpochMilli() != atMillis) return false
            emit = onEvent ?: return false
            details = mapOf(
                "time" to s.toLocalTime().format(HH_MM),
                "weekday" to s.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.ENGLISH),
            )
            schedule()
        }
        // Outside the lock: the engine locks itself and calls arm/disarm under that lock.
        emit(details)
        return true
    }

    companion object {
        const val TYPE = "day_time"
        private val HH_MM = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)
        private val nextCode = AtomicInteger(1000)
        private val armed = ConcurrentHashMap<Int, DayTimeTrigger>()

        /** Entry point for the alarm receiver; false means no armed trigger took it. */
        fun dispatch(code: Int, atMillis: Long): Boolean = armed[code]?.onAlarm(atMillis) ?: false

        fun rearmAll() = armed.values.forEach { it.schedule() }

        fun fromConfig(cfg: JsonObject, alarms: AlarmScheduler, onBlocked: () -> Unit) = DayTimeTrigger(
            LocalTime.parse(cfg.getValue("time").jsonPrimitive.content),
            cfg.getValue("days").jsonArray.map { DayOfWeek.valueOf(it.jsonPrimitive.content) }.toSet(),
            alarms,
            onBlocked = onBlocked,
        )
    }
}
