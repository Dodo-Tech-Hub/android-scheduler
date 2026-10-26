package io.github.dodotechhub.androidscheduler.engine

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class FakeTrigger(override val typeId: String = "fake.trigger") : Trigger {
    var listener: ((Map<String, String>) -> Unit)? = null
    var armed = false
    override fun arm(onEvent: (Map<String, String>) -> Unit) { listener = onEvent; armed = true }
    override fun disarm() { listener = null; armed = false }
    fun fire(details: Map<String, String> = emptyMap()) = listener?.invoke(details)
}

class FakeConstraint(private val result: Boolean) : Constraint {
    override val typeId = "fake.constraint"
    override suspend fun check(event: Event) = result
}

class FakeAction(
    override val typeId: String = "fake.action",
    override val permissions: Set<String> = emptySet(),
    private val error: Exception? = null,
    val seen: MutableList<Event> = mutableListOf(),
) : Action {
    override val config: JsonObject = buildJsonObject { put("x", typeId) }
    override suspend fun run(event: Event) { seen += event; error?.let { throw it } }
}

fun testRegistry() = TypeRegistry().apply {
    trigger("fake.trigger") { FakeTrigger() }
    constraint("fake.constraint") { FakeConstraint(true) }
    action("fake.action") { FakeAction() }
}
