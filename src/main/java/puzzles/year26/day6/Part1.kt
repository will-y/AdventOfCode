package puzzles.year26.day6

import util.Puzzle

class Part1 : Puzzle<Int?> {
    override fun getAnswer(inputString: String): Int {
        val inputs = inputString.lines().toList()
        val totalConnections = HashMap<Int, HashSet<Int>>()
        for (input in inputs) {
            val split = input.split("-")
            val input = split[0].toInt()
            val connections = split[1].split(",").map{ it.toInt() }.toHashSet()
            totalConnections.getOrPut(input, { HashSet() }).addAll(connections)

            for (connection in connections) {
                totalConnections.getOrPut(connection, { HashSet() }).add(input)
            }
        }

        val distances = HashMap<Int, Int>()
        val seeds = ArrayDeque<Pair<Int, Int>>()

        for (i in totalConnections.keys) {
            if (totalConnections[i]?.size == 2) {
                distances[i] = 0
                seeds.add(i to 0)
            }
        }

        while (seeds.isNotEmpty()) {
            val current = seeds.removeFirst()
            val connections = totalConnections[current.first]!!

            for (connection in connections) {
                val newDistance = current.second + 1
                val oldDistance = distances[connection]
                if (oldDistance == null || newDistance < oldDistance) {
                    distances[connection] = newDistance
                    seeds.add(connection to newDistance)
                }
            }
        }

        return distances.maxBy { it.value }.key
    }
}
