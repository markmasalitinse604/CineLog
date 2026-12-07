package ie.setu.ui

class MenuOption(val label: String, val action: () -> Unit)

/** Loop for all menus, printing all options, read number, run it, repeat until 0. */
abstract class Menu(private val title: String, private val exitLabel: String = "Back") {

    protected abstract val options: List<MenuOption>

    fun run() {
        while (true) {
            Messages.header(title)
            options.forEachIndexed { index, option -> println("  ${index + 1}) ${option.label}") }
            println("  0) $exitLabel")
            val choice = ScannerInput.readIntInRange("> ", 0..options.size)
            if (choice == 0) return
            options[choice - 1].action()
        }
    }
}
