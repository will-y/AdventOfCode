package puzzles.year26.day11

import util.Puzzle

class Part1 : Puzzle<Long?> {
    override fun getAnswer(inputString: String): Long {
        val instructions = inputString.lines().toList()

        var acc = 2026L
        for (instruction in instructions) {
            if (instruction.contains("if")) {
                val split = instruction.split(" if ")
                val cond = split[1].split(" ")
                val operation = cond[1]
                if (operation == ">") {
                    if (acc > cond[2].toLong()) {
                        acc = runInstruction(acc, split[0])
                    }
                } else {
                    if (acc < cond[2].toLong()) {
                        acc = runInstruction(acc, split[0])
                    }
                }
            } else {
                acc = runInstruction(acc, instruction)
            }
        }

        return acc
    }

    fun runInstruction(i: Long, instruction: String): Long {
        val split = instruction.split(" ")
        if (split[3] == "+") {
            return i + split[4].toLong()
        } else {
            return split[2].toLong() - i
        }
    }
}
