package puzzles.year26.day4

import util.Puzzle

class Part1 : Puzzle<Int?> {
    private val colors = arrayListOf('r', 'o', 'y', 'g', 'b', 'v')

    override fun getAnswer(inputString: String): Int {
        val barCodes = inputString.lines().toList()

        var total = 0
        for (barCode in barCodes) {
            val min = minInstructions(barCode)
            println("min = $min")
            total += min
        }

        return total
    }

    fun minInstructions(inputString: String): Int {
        for (i in 1..inputString.length) {
            val instruction = inputString.substring(0, i)
            if (instruction.contains('?')) {
                val instructions = allPossibleWildCardValues(instruction)
                for (instruction in instructions) {
                    if (testInstructions(inputString, instruction)) {
                        return i
                    }
                }
            } else {
                if (testInstructions(inputString, instruction)) {
                    return i
                }
            }
        }

        return -1
    }

    fun testInstructions(inputString: String, instruction: String): Boolean {
        val length = inputString.length
        val instructionLength = instruction.length

        val instructions = (length / instructionLength) + 1

        return startsWithWildcard(instruction.repeat(instructions), inputString)
    }

    fun startsWithWildcard(s1: String, s2: String): Boolean {
        for (i in s2.indices) {
            if (s2[i] == '?') {
                continue
            }

            if (s1[i] != s2[i]) {
                return false
            }
        }

        return true
    }

    fun allPossibleWildCardValues(instruction: String): List<String> {
        if (!instruction.contains('?')) {
            return arrayListOf(instruction)
        } else {
            val result = ArrayList<String>()
            for (color in colors) {
                result.addAll(allPossibleWildCardValues(instruction.replaceFirst('?', color)))
            }
            return result
        }
    }
}
