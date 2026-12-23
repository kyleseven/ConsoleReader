package me.kyleseven.consolereader.commands

// Removes the slash, namespace, and extra spaces, i.e. "/minecraft:op  Steve" becomes "op steve"
private fun cleanCommand(command: String): String {
    return command.trim().removePrefix("/").lowercase()
        .replace("\\s+".toRegex(), " ")
        .replace("^[^ :]+:".toRegex(), "")
}

// Returns the forbidden command that would be executed, or null if there isn't one
fun findForbiddenCommand(command: String, forbiddenCommands: List<String>): String? {
    val cleanedCommand = cleanCommand(command)
    val commandsToCheck = mutableListOf(cleanedCommand)

    // These can execute another command, i.e. "execute as Steve run op Steve"
    if (cleanedCommand.startsWith("execute ") || cleanedCommand.startsWith("return ")) {
        val args = cleanedCommand.split(" ")
        for ((i, arg) in args.withIndex()) {
            if (arg == "run") {
                commandsToCheck.add(cleanCommand(args.drop(i + 1).joinToString(" ")))
            }
        }
    }

    for (forbiddenCommand in forbiddenCommands) {
        val cleanedForbiddenCommand = cleanCommand(forbiddenCommand)
        if (cleanedForbiddenCommand.isEmpty()) {
            continue
        }

        for (commandToCheck in commandsToCheck) {
            // The space keeps "op" from matching commands like "openinv"
            if ("$commandToCheck ".startsWith("$cleanedForbiddenCommand ")) {
                return cleanedForbiddenCommand
            }
        }
    }

    return null
}
