package ie.setu.ui

/** All types of messages to user (success, error, info), easy to reuse. */
object Messages {
    fun success(message: String) = println("✔ $message")

    fun error(message: String) = println("✖ $message")

    fun info(message: String) = println("ℹ $message")

    fun header(title: String) = println("\n===== $title =====")
}
