package ie.setu.persistence

import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.io.File

/** Realisation of Serializer, saves data to json file or return empty list if data is not exist yet. */
class JSONSerializer<T>(private val file: File, itemSerializer: KSerializer<T>) : Serializer<T> {

    private val listSerializer = ListSerializer(itemSerializer)
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    override fun read(): List<T> {
        if (!file.exists()) return emptyList()
        val text = file.readText()
        return if (text.isBlank()) emptyList() else json.decodeFromString(listSerializer, text)
    }

    override fun write(items: List<T>) {
        file.parentFile?.mkdirs()
        file.writeText(json.encodeToString(listSerializer, items))
    }
}
