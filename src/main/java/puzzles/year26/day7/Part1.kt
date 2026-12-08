package puzzles.year26.day7

import util.Puzzle

class Part1 : Puzzle<String?> {
    val knownInstructions = HashMap<String, Pair<Int, Int>>()

    override fun getAnswer(inputString: String): String {
        knownInstructions.clear()
        val input = inputString.lines()
        val instructions = input.associate {
            val split = it.split(" ")
            split[0] to split.subList(1, split.size).joinToString(" ")
        }

        instructions.forEach {
            if (it.value.contains("is at")) {
                val stringPair = it.value.split(" ").last().split(",")
                knownInstructions[it.key] = stringPair[0].toInt() to stringPair[1].toInt()
            }
        }


        return nextValue(instructions, "SHOVEL").toString()
    }

    fun nextValue(instructions: Map<String, String>, currentKey: String): Pair<Int, Int> {
        if (knownInstructions.containsKey(currentKey)) {
            return knownInstructions[currentKey]!!
        }

        val instruction = instructions[currentKey]!!
        if (instruction.contains("from")) {
            val split = instruction.split(" ")
            val coords = split[1].split(",")
            val fromKey = split[3]

            val x = coords.first().toInt()
            val y = coords.last().toInt()

            val from = nextValue(instructions, fromKey)
            val result = from.first + x to from.second + y
            knownInstructions[currentKey] = result

            return result
        } else if (instruction.contains("between")) {
            val split = instruction.split(" ")
            val firstKey = split[2]
            val secondKey = split[4]

            val first = nextValue(instructions, firstKey)
            val second = nextValue(instructions, secondKey)

            val result = (first.first + second.first) / 2 to (second.second + first.second) / 2
            knownInstructions[currentKey] = result
            return result
        }

        throw IllegalArgumentException("Failed to parse instruction")
    }
}
