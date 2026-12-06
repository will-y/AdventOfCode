package puzzles.year26.day6

import util.Puzzle
import kotlin.math.absoluteValue

class Part2 : Puzzle<String?> {
    override fun getAnswer(inputString: String): String {
        // Idea 1: Start with 3 known coords, go until something doesn't work, backtrace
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

        val points = BiMap<Pair<Int, Int>, Int>()
        // Test
//        points.put(11 to 20, 1)
//        points.put(10 to 22, 2)
//        points.put(12 to 20, 3)

        points.put(47 to 30, 1)
        points.put(29 to 59, 2)
        points.put(56 to 35, 3)

        val result = backtrace(points, 1, totalConnections)

        return result?.reverseGet(2026).toString()
    }

    fun backtrace(currentMap: BiMap<Pair<Int, Int>, Int>, currentIndex: Int, totalConnections: HashMap<Int, HashSet<Int>>): BiMap<Pair<Int, Int>, Int>? {
        var currentMapCopy = currentMap
        // current will always have a position
        val connections = totalConnections[currentIndex]!!

        if (connections.all { isConnectionValid(currentMapCopy.reverseGet(it), currentMapCopy.reverseGet(currentIndex)) }) return currentMapCopy

        for (connection in connections) {
            if (currentMapCopy.reverseGet(connection) != null) continue

            val validPositions = findValidPositions(totalConnections[connection]!!, currentMapCopy, currentMapCopy.reverseGet(currentIndex)!!)
            if (validPositions.isEmpty()) return null

            var success = false
            for (validPosition in validPositions) {
                // Another node has this position
                if (currentMapCopy.get(validPosition) != null) continue

                val copy = currentMapCopy.copy()
                copy.put(validPosition, connection)
                val result = backtrace(copy, connection, totalConnections)
                if (result == null) {
                    continue
                } else {
                    success = true
                    currentMapCopy = result
                    break
                }
            }

            if (!success) {
                return null
            }
        }

        return currentMapCopy
    }

    fun findValidPositions(connections: HashSet<Int>, currentMap: BiMap<Pair<Int, Int>, Int>, knownPosition: Pair<Int, Int>): List<Pair<Int, Int>> {
        val allPositions = allPositions(knownPosition)

        val iterator = allPositions.iterator()

        while (iterator.hasNext()) {
            val testingPosition = iterator.next()
            var valid = true
            for (connection in connections) {
                val connectionPosition = currentMap.reverseGet(connection)
                if (connectionPosition != null && !isConnectionValid(testingPosition, connectionPosition)) {
                    valid = false
                    break
                }
            }

            if (!valid) iterator.remove()
        }

        return allPositions

    }

    fun allPositions(pos: Pair<Int, Int>): MutableList<Pair<Int, Int>> {
        return mutableListOf(Pair(pos.first + 1, pos.second), Pair(pos.first - 1, pos.second), Pair(pos.first, pos.second + 1), Pair(pos.first, pos.second - 1))
    }

    fun isConnectionValid(pos1: Pair<Int, Int>?, pos2: Pair<Int, Int>?): Boolean {
        if (pos1 == null || pos2 == null) return false

        return pos1.first == pos2.first && (pos1.second - pos2.second).absoluteValue == 1 ||
                pos1.second == pos2.second && (pos1.first - pos2.first).absoluteValue == 1
    }

    class BiMap<K, V>(val forward: HashMap<K, V>, val backward: HashMap<V, K>) {
        constructor() : this(HashMap(), HashMap())

        fun put(key: K, value: V) {
            forward[key] = value
            backward[value] = key
        }

        fun get(key: K): V? {
            return forward[key]
        }

        fun reverseGet(value: V): K? {
            return backward[value]
        }

        fun copy(): BiMap<K, V> {
            return BiMap(HashMap(forward), HashMap(backward))
        }
    }
}
