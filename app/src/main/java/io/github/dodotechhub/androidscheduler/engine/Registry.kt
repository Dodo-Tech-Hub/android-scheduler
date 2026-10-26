package io.github.dodotechhub.androidscheduler.engine

import kotlinx.serialization.json.JsonObject

/** Maps stable type ids to factories so a feature adds a type without touching engine code. */
class TypeRegistry {
    private val triggers = mutableMapOf<String, (JsonObject) -> Trigger>()
    private val constraints = mutableMapOf<String, (JsonObject) -> Constraint>()
    private val actions = mutableMapOf<String, (JsonObject) -> Action>()

    fun trigger(id: String, factory: (JsonObject) -> Trigger) = register(triggers, id, factory)
    fun constraint(id: String, factory: (JsonObject) -> Constraint) = register(constraints, id, factory)
    fun action(id: String, factory: (JsonObject) -> Action) = register(actions, id, factory)

    /** Unknown ids return an [Unknown*] placeholder that keeps its config so the macro can be saved unchanged. */
    fun createTrigger(id: String, config: JsonObject): Trigger = triggers[id]?.invoke(config) ?: UnknownTrigger(id, config)
    fun createConstraint(id: String, config: JsonObject): Constraint = constraints[id]?.invoke(config) ?: UnknownConstraint(id, config)
    fun createAction(id: String, config: JsonObject): Action = actions[id]?.invoke(config) ?: UnknownAction(id, config)

    fun hasTrigger(id: String) = id in triggers
    fun hasConstraint(id: String) = id in constraints
    fun hasAction(id: String) = id in actions

    private fun <T> register(map: MutableMap<String, T>, id: String, factory: T) {
        require(id !in map) { "Type id '$id' already registered" }
        map[id] = factory
    }
}

class UnknownTrigger(override val typeId: String, override val config: JsonObject) : Trigger {
    override fun arm(onEvent: (Map<String, String>) -> Unit) = Unit
    override fun disarm() = Unit
}

class UnknownConstraint(override val typeId: String, override val config: JsonObject) : Constraint {
    override suspend fun check(event: Event) = false
}

class UnknownAction(override val typeId: String, override val config: JsonObject) : Action {
    override suspend fun run(event: Event) = throw IllegalStateException("Unknown action type '$typeId'")
}
