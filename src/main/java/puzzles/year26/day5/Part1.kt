package puzzles.year26.day5

import util.Puzzle

class Part1 : Puzzle<Int?> {
    val appendRegex = Regex("\\[(\\d)]")
    val multiplyRegex = Regex("\\[\\*(\\d)]")
    val divideRegex = Regex("\\[/(\\d)]")
    val replaceRegex = Regex("\\[(\\d)->(\\d)]")

    override fun getAnswer(inputString: String): Int {

        val commands = inputString.trim().split(" ")

        val result = HashSet<Int>()
        val commandCombos = ArrayList<ArrayList<String>>()

        for (command1 in commands) {
            commandCombos.add(arrayListOf(command1))
            for (command2 in commands) {
                commandCombos.add(arrayListOf(command1, command2))
                for (command3 in commands) {
                    commandCombos.add(arrayListOf(command1, command2, command3))
                }
            }
        }

        for (commands in commandCombos) {
            var current = 0
            for (command in commands) {
                current = runCommand(command, current)
            }
            result.add(current)
        }

        return result.sum()
    }

    fun runCommand(command: String, current: Int): Int {
        var match: MatchResult? = null
        match = appendRegex.matchEntire(command)
        if (match != null) {
            val append = match.groupValues[1].toInt()
            return current * 10 + append
        }

        match = multiplyRegex.matchEntire(command)
        if (match != null) {
            val multiply = match.groupValues[1].toInt()
            return current * multiply
        }

        match = divideRegex.matchEntire(command)
        if (match != null) {
            val divide = match.groupValues[1].toInt()
            return current / divide
        }

        match = replaceRegex.matchEntire(command)
        if (match != null) {
            val toReplace = match.groupValues[1]
            val replace = match.groupValues[2]
            return current.toString().replace(toReplace, replace).toInt()
        }

        if (command == "[oct]") {
            return toOctal(current)
        }

        if (command == "[bksp]") {
            return current / 10
        }

        return -1
    }

    fun toOctal(int: Int): Int {
        if (int == 0) {
            return 0
        }

        var result = ""
        var q = int

        while (q != 0) {
            val remainder = q % 8
            q /= 8

            result = remainder.toString() + result
        }

        return result.toInt()
    }
}
