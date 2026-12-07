package ie.setu.ui

/** Error when input is closed (ctrl+d), so app saves data and exit instead of crash. */
class EndOfInputException : RuntimeException("Input closed")

/** Read users input from keyboard, check every type of input until it match. */
object ScannerInput {

    fun readLine(prompt: String): String {
        print(prompt)
        return readlnOrNull()?.trim() ?: throw EndOfInputException()
    }

    fun readNonBlank(prompt: String): String {
        while (true) {
            val text = readLine(prompt)
            if (text.isNotBlank()) return text
            Messages.error("This field cannot be empty.")
        }
    }

    fun readInt(prompt: String): Int {
        while (true) {
            val number = readLine(prompt).toIntOrNull()
            if (number != null) return number
            Messages.error("Please enter a whole number.")
        }
    }

    fun readIntInRange(prompt: String, range: IntRange): Int {
        while (true) {
            val number = readInt(prompt)
            if (number in range) return number
            Messages.error("Please enter a number from ${range.first} to ${range.last}.")
        }
    }

    fun readOptionalInt(prompt: String): Int? {
        while (true) {
            val text = readLine(prompt)
            if (text.isEmpty()) return null
            text.toIntOrNull()?.let { return it }
            Messages.error("Please enter a whole number, or press Enter to skip.")
        }
    }

    fun readYesNo(prompt: String): Boolean {
        while (true) {
            when (readLine(prompt).lowercase()) {
                "y", "yes" -> return true
                "n", "no" -> return false
                else -> Messages.error("Please answer y or n.")
            }
        }
    }

    fun <T> readChoice(prompt: String, options: List<T>, label: (T) -> String): T {
        options.forEachIndexed { index, option -> println("  ${index + 1}) ${label(option)}") }
        return options[readIntInRange(prompt, 1..options.size) - 1]
    }
}
