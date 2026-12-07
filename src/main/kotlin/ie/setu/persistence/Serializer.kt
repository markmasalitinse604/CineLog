package ie.setu.persistence

/** Universal interface to read and write any types of list. */
interface Serializer<T> {
    fun read(): List<T>

    fun write(items: List<T>)
}
