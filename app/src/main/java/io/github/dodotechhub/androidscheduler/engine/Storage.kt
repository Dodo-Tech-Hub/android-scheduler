package io.github.dodotechhub.androidscheduler.engine

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.io.File
import java.util.UUID

const val FORMAT_VERSION = 1

class LoadResult(
    val macros: List<Macro>,
    /** Raw JSON of macros that could not be read; written back on save so no data is lost. */
    val unreadable: List<JsonElement>,
    val errors: List<String>,
    /** True when the file was written by a newer app version; nothing was loaded and saving is refused. */
    val newerVersion: Boolean = false,
)

/** "<name> (copy)", else the lowest free "<name> (copy N)" with N >= 2. Exact match only. */
fun copyName(name: String, taken: Set<String>): String {
    val first = "$name (copy)"
    if (first !in taken) return first
    return generateSequence(2) { it + 1 }.map { "$name (copy $it)" }.first { it !in taken }
}

class MacroStorage(private val file: File, private val registry: TypeRegistry) {
    private val json = Json { prettyPrint = true }

    fun load(): LoadResult {
        if (!file.exists()) return LoadResult(emptyList(), emptyList(), emptyList())
        val root = try {
            json.parseToJsonElement(file.readText()).jsonObject
        } catch (e: Exception) {
            // The next save would replace the file, so keep the damaged bytes.
            file.copyTo(File(file.parentFile, file.name + ".bad"), overwrite = true)
            return LoadResult(emptyList(), emptyList(), listOf("Macro file unreadable (copy kept as ${file.name}.bad): ${e.message}"))
        }
        if ((root["version"]?.jsonPrimitive?.int ?: 0) > FORMAT_VERSION) {
            return LoadResult(emptyList(), emptyList(), listOf("Macro data is from a newer app version"), newerVersion = true)
        }
        val macros = mutableListOf<Macro>()
        val bad = mutableListOf<JsonElement>()
        val errors = mutableListOf<String>()
        for ((i, el) in (root["macros"]?.jsonArray ?: JsonArray(emptyList())).withIndex()) {
            try {
                val m = decode(el.jsonObject)
                if (m.error != null) errors += m.error
                macros += m
            } catch (e: Exception) {
                val name = (el as? JsonObject)?.get("name")?.let { (it as? JsonPrimitive)?.content } ?: "#${i + 1}"
                bad += el
                errors += "Macro '$name' could not be loaded: ${e.message}"
            }
        }
        return LoadResult(macros, bad, errors)
    }

    /** Writes a temp file then renames it, so an interrupted write cannot corrupt the stored file. */
    fun save(macros: List<Macro>, unreadable: List<JsonElement> = emptyList()) {
        check(!isNewer()) { "Stored data is from a newer app version; refusing to overwrite" }
        val text = json.encodeToString(JsonObject.serializer(), buildJsonObject {
            put("version", FORMAT_VERSION)
            put("macros", JsonArray(macros.map(::encode) + unreadable))
        })
        val tmp = File(file.parentFile, file.name + ".tmp")
        tmp.writeText(text)
        check(tmp.renameTo(file) || (file.delete() && tmp.renameTo(file))) { "Could not replace ${file.name}" }
    }

    private fun isNewer(): Boolean = file.exists() && try {
        (json.parseToJsonElement(file.readText()).jsonObject["version"]?.jsonPrimitive?.int ?: 0) > FORMAT_VERSION
    } catch (e: Exception) {
        false
    }

    /** A copy with fresh item instances (via encode/decode), a new id and name, switched off. */
    fun copyOf(m: Macro, id: String, name: String): Macro = decode(
        JsonObject(encode(m) + mapOf("id" to JsonPrimitive(id), "name" to JsonPrimitive(name), "enabled" to JsonPrimitive(false))),
    )

    private fun typed(t: Typed) = buildJsonObject { put("type", t.typeId); put("config", t.config) }

    private fun encode(m: Macro) = buildJsonObject {
        put("id", m.id)
        put("name", m.name)
        put("enabled", m.enabled)
        put("triggers", JsonArray(m.triggers.map(::typed)))
        put("constraints", JsonArray(m.constraints.map(::typed)))
        put("actions", JsonArray(m.actions.map(::typed)))
    }

    private fun decode(o: JsonObject): Macro {
        fun items(key: String) = o[key]?.jsonArray?.map { it.jsonObject } ?: emptyList()
        fun id(it: JsonObject) = it.getValue("type").jsonPrimitive.content
        fun cfg(it: JsonObject) = it["config"]?.jsonObject ?: JsonObject(emptyMap())
        val triggers = items("triggers").map { registry.createTrigger(id(it), cfg(it)) }
        val constraints = items("constraints").map { registry.createConstraint(id(it), cfg(it)) }
        val actions = items("actions").map { registry.createAction(id(it), cfg(it)) }
        val name = o.getValue("name").jsonPrimitive.content
        val unknown = (triggers + constraints + actions).filter {
            it is UnknownTrigger || it is UnknownConstraint || it is UnknownAction
        }.map { it.typeId }.distinct()
        val error = if (unknown.isEmpty()) null else "Macro '$name' uses unknown type: ${unknown.joinToString()}"
        return Macro(
            id = o.getValue("id").jsonPrimitive.content,
            name = name,
            enabled = o.getValue("enabled").jsonPrimitive.boolean && error == null,
            triggers = triggers,
            constraints = constraints,
            actions = actions,
            error = error,
        )
    }
}

/** In-memory macro list backed by [MacroStorage]; every change is saved before the call returns. */
class MacroRepository(private val storage: MacroStorage) {
    private val loaded = storage.load()
    private val _macros = MutableStateFlow(loaded.macros)
    val macros: StateFlow<List<Macro>> = _macros
    val errors: List<String> = loaded.errors

    @Synchronized
    private fun commit(next: List<Macro>) {
        storage.save(next, loaded.unreadable)
        _macros.value = next
    }

    fun create(macro: Macro) = synchronized(this) {
        require(_macros.value.none { it.id == macro.id }) { "Macro id '${macro.id}' exists" }
        commit(_macros.value + macro)
    }

    fun update(macro: Macro) = synchronized(this) {
        check(_macros.value.any { it.id == macro.id }) { "No macro '${macro.id}'" }
        commit(_macros.value.map { if (it.id == macro.id) macro else it })
    }

    fun delete(id: String) = synchronized(this) { commit(_macros.value.filterNot { it.id == id }) }

    /** Adds a switched-off copy right after the original and returns it. */
    fun duplicate(id: String): Macro = synchronized(this) {
        val list = _macros.value
        val i = list.indexOfFirst { it.id == id }
        check(i >= 0) { "No macro '$id'" }
        val copy = storage.copyOf(list[i], UUID.randomUUID().toString(), copyName(list[i].name, list.map { it.name }.toSet()))
        commit(list.take(i + 1) + copy + list.drop(i + 1))
        copy
    }

    fun setEnabled(id: String, enabled: Boolean) = synchronized(this) {
        commit(_macros.value.map { if (it.id == id) it.withEnabled(enabled) else it })
    }
}
