package puzzles.year26.day5

import util.Puzzle

class Part2 : Puzzle<Int?> {
    val appendRegex = Regex("\\[(\\d)]")
    val multiplyRegex = Regex("\\[\\*(\\d)]")
    val divideRegex = Regex("\\[/(\\d)]")
    val replaceRegex = Regex("\\[(\\d)->(\\d)]")

    override fun getAnswer(inputString: String): Int {
        val commands = inputString.trim().split(" ")
        val seen =  dfs(commands)

        return seen.sum()
    }

    fun answerRecursively(seen: HashSet<Int>, commands: List<String>, current: Int) {
        for (command in commands) {
            val result = runCommandWithLimit(command, current)
            if (seen.add(result) && result != current) {
                answerRecursively(seen, commands, result)
            }
        }
    }

    fun dfs(commands: List<String>): HashSet<Int> {
        val seen = HashSet<Int>()
        val toVisit = ArrayDeque<Int>()

        toVisit.add(0)
        while (toVisit.isNotEmpty()) {
            val current = toVisit.removeFirst()
            for (command in commands) {
                val result = runCommandWithLimit(command, current)
                if (seen.add(result) && result != current) {
                    toVisit.add(result)
                }
            }
        }

        return seen
    }

    fun runCommandWithLimit(command: String, current: Int): Int {
        val result = runCommand(command, current)
        if (result >= 10000) {
            return current
        }

        return result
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
