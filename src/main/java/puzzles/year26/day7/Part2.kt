package puzzles.year26.day7

import util.Puzzle

class Part2 : Puzzle<String?> {
    val knownPlaces = HashMap<String, Pair<Int, Int>>()


    // Rule to add: if right is the same, left is the same
    override fun getAnswer(inputString: String): String {
        knownPlaces.clear()
        val input = inputString.lines().withIndex()
        val instructions = input.map {
            val split = it.value.split(" ")
            split[0] to Pair(it.index, split.subList(1, split.size).joinToString(" "))
        }.groupBy({it.first}, {it.second}).toMutableMap()

        // Right side of equation equals
        val instructionList = instructions.entries.toList()
        val equalValues = arrayListOf<HashSet<String>>()
        for (i in instructionList.indices) {
            for (i2 in i + 1..<instructions.entries.size) {
                for (instr1 in instructionList[i].value) {
                    for (instr2 in instructionList[i2].value) {
                        if (instr1.second == instr2.second) {
                            equalValues.add(hashSetOf(instructionList[i].key, instructionList[i2].key))
                        }
                    }
                }
            }
        }

        // Other equal pairs (doubles in instruction list)
        for (equalPair in equalValues) {
            val first = equalPair.first()
            val allInstructions = equalPair.flatMap { instructions[it]?: arrayListOf() }
            for (x in equalPair) {
                instructions.remove(x)
            }

            instructions[first] = allInstructions

            for (instruction in instructions) {
                val list = mutableListOf<Pair<Int, String>>()
                for (i in instruction.value) {
                    var string = i.second
                    for (x in equalPair) {
                        string = string.replace(x, first)
                    }
                    list.add(i.first to string)
                }
                instructions[instruction.key] = list
            }
        }

        val reverseInstructions = instructions.entries.flatMap { reverseInstruction(it.key, it.value) }
            .groupBy({ it.first }, {it.second })

        instructions.forEach {
            for (i in it.value) {
                if (i.second.contains("is at")) {
                    val stringPair = i.second.split(" ").last().split(",")
                    knownPlaces[it.key] = stringPair[0].toInt() to stringPair[1].toInt()
                }
            }
        }

        return nextValueTree(instructions, reverseInstructions,"X", hashSetOf()).toString()
    }

    fun reverseInstruction(key: String, instructions: List<Pair<Int, String>>): List<Pair<String, Pair<Int, String>>> {
        val toReturn = arrayListOf<Pair<String, Pair<Int, String>>>()
        for (instruction in instructions) {
            if (instruction.second.contains("is at")) {
                continue
            }

            if (instruction.second.contains("from")) {
                val split = instruction.second.split(" ")
                val value = split[3]
                toReturn.addAll(arrayListOf(value to Pair(instruction.first, instruction.second.replace(value, key))))
            }

            if (instruction.second.contains("between")) {
                val split = instruction.second.split(" ")
                val first = split[2]
                val second = split[4]

                toReturn.addAll(arrayListOf(first to Pair(instruction.first, "$key xxx $second"), second to Pair(instruction.first, "$first xxx $key")))
            }
        }

        return toReturn
    }

    fun nextValueTree(instructions: Map<String, List<Pair<Int, String>>>, reverseInstructions: Map<String, List<Pair<Int, String>>>, currentKey: String, path: Set<String>): Pair<Int, Int>? {
        if (knownPlaces.containsKey(currentKey)) {
            return knownPlaces[currentKey]!!
        }

        if (path.contains(currentKey)) {
            return null
        }

        val instruction = instructions[currentKey]
        val reverseInstruction = ArrayList(reverseInstructions[currentKey] ?: arrayListOf())
        if (instruction != null) {
            reverseInstruction.addAll(instruction)
        }

        for (instruction in reverseInstruction) {
            if (instruction.second.contains("from")) {
                val split = instruction.second.split(" ")
                val coords = split[1].split(",")
                val fromKey = split[3]

                val x = coords.first().toInt()
                val y = coords.last().toInt()

                val newPath = HashSet<String>(path)
                newPath.add(currentKey)

                val from = nextValueTree(instructions, reverseInstructions, fromKey, newPath) ?: continue
                val result = from.first + x to from.second + y
                knownPlaces[currentKey] = result

                return result
            } else if (instruction.second.contains("between")) {
                val split = instruction.second.split(" ")
                val firstKey = split[2]
                val secondKey = split[4]

                val newPath = HashSet<String>(path)
                newPath.add(currentKey)

                val first = nextValueTree(instructions, reverseInstructions, firstKey, newPath) ?: continue
                val second = nextValueTree(instructions, reverseInstructions,secondKey, HashSet(newPath)) ?: continue

                val result = (first.first + second.first) / 2 to (second.second + first.second) / 2
                knownPlaces[currentKey] = result
                return result
            } else if (instruction.second.contains("xxx")) {
                val split = instruction.second.split(" ")
                val firstKey = split[0]
                val secondKey = split[2]

                val newPath = HashSet<String>(path)
                newPath.add(currentKey)
                val first = nextValueTree(instructions, reverseInstructions, firstKey, newPath) ?: continue
                val second = nextValueTree(instructions, reverseInstructions,secondKey, HashSet(newPath)) ?: continue

                val result = (2 * first.first - second.first) to (2 * first.second + second.second)
                knownPlaces[currentKey] = result
                return result
            }
        }

        return null
    }





    fun nextValue(instructions: Map<String, Pair<Int, String>>, reverseInstructions: Map<String, List<Pair<Int, String>>>, currentKey: String, previousIndex: Int, path: Set<String>): Pair<Int, Int> {
        if (knownPlaces.containsKey(currentKey)) {
            return knownPlaces[currentKey]!!
        }

        var instruction = instructions[currentKey]

        if (instruction == null) {
            val reverseInstructions = reverseInstructions[currentKey]!!
            instruction = if (reverseInstructions.size == 1) {
                reverseInstructions.first()
            } else {
                reverseInstructions.first { it.first != previousIndex }
            }
        }

        if (instruction.second.contains("from")) {
            val split = instruction.second.split(" ")
            val coords = split[1].split(",")
            val fromKey = split[3]

            if (path.contains(fromKey)) {
                print("here")
            }

            val x = coords.first().toInt()
            val y = coords.last().toInt()

            val newPath = HashSet<String>(path)
            newPath.add(currentKey)

            val from = nextValue(instructions, reverseInstructions, fromKey, instruction.first, newPath)
            val result = from.first + x to from.second + y
            knownPlaces[currentKey] = result

            return result
        } else if (instruction.second.contains("between")) {
            val split = instruction.second.split(" ")
            val firstKey = split[2]
            val secondKey = split[4]

            if (path.contains(firstKey) || path.contains(secondKey)) {
                print("here")
            }

            val newPath = HashSet<String>(path)
            newPath.add(currentKey)

            val first = nextValue(instructions, reverseInstructions, firstKey, instruction.first, newPath)
            val second = nextValue(instructions, reverseInstructions,secondKey, instruction.first, HashSet(newPath))

            val result = (first.first + second.first) / 2 to (second.second + first.second) / 2
            knownPlaces[currentKey] = result
            return result
        } else if (instruction.second.contains("xxx")) {
            val split = instruction.second.split(" ")
            val firstKey = split[0]
            val secondKey = split[2]

            if (path.contains(firstKey) || path.contains(secondKey)) {
                print("here")
            }

            val newPath = HashSet<String>(path)
            newPath.add(currentKey)
            val first = nextValue(instructions, reverseInstructions, firstKey, instruction.first, newPath)
            val second = nextValue(instructions, reverseInstructions,secondKey, instruction.first, HashSet(newPath))

            val result = (2 * first.first - second.first) to (2 * first.second + second.second)
            knownPlaces[currentKey] = result
            return result
        }

        throw IllegalArgumentException("Failed to parse instruction")
    }
}
