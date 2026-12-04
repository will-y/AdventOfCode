package puzzles.year26.day4

import util.Puzzle

class Part2 : Puzzle<Int?> {
    private val colors = arrayListOf('r', 'o', 'y', 'g', 'b', 'v')

    override fun getAnswer(inputString: String): Int {
        val barCode = inputString.trim().replace(System.lineSeparator().toRegex(), "")

        return minInstructions(barCode)
    }

    fun minInstructions(inputString: String): Int {
        for (i in 1..inputString.length) {
            val instruction = inputString.substring(0, i)
            if (instruction.contains('?')) {
                if (testInstructions(inputString, allPossibleWildCardValues(instruction, inputString))) {
                    return i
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

    fun allPossibleWildCardValues(instruction: String, inputString: String): String {
        var result = instruction
        for (i in instruction.indices) {
            if (instruction[i] == '?') {
                var charResult = '?'
                var i2 = 1
                while (charResult == '?') {
                    if (instruction.length * i2 + i >= inputString.length) {
                        charResult = 'r'
                        break
                    }
                    charResult = inputString[instruction.length * i2 + i]
                    i2++
                }
                result = result.replaceFirst('?', charResult)
            }
        }

        return result
    }
}
