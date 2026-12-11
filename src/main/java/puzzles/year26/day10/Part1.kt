package puzzles.year26.day10

import util.Puzzle
import java.util.PriorityQueue
import kotlin.math.absoluteValue

class Part1 : Puzzle<Long?> {
    override fun getAnswer(inputString: String): Long {
        val grids = inputString.split(System.lineSeparator() + System.lineSeparator())

        var result = 1L

        for (grid in grids) {
            val robots = HashSet<Pair<Int, Int>>()
            val goals = HashSet<Pair<Int, Int>>()
            val paths = HashSet<Pair<Int, Int>>()

            val points = grid.lines().map { it.toCharArray() }
            for (y in points.indices) {
                for (x in points[0].indices) {
                    if (points[y][x] == '.') {
                        paths.add(Pair(x, y))
                    } else if (points[y][x] == '@') {
                        robots.add(Pair(x, y))
                    } else if (points[y][x] == 'S') {
                        goals.add(Pair(x, y))
                        paths.add(Pair(x, y))
                    }
                }
            }

            var mapResult = 0
            for (robot in robots) {
                val result = findPath(robot, goals, paths)
                mapResult += result
            }

            result *= mapResult
        }

        return result
    }

    fun fScore(robot: Pair<Int, Int>, goals: HashSet<Pair<Int, Int>>): Int {
        return goals.map { (it.first - robot.first).absoluteValue + (it.second - robot.second).absoluteValue }.min()
    }

    fun findPath(robot: Pair<Int, Int>, goals: HashSet<Pair<Int, Int>>, paths: HashSet<Pair<Int, Int>>): Int {
        val visited = HashSet<Node>()
        val toVisit = PriorityQueue<Node>(compareBy { n -> n.g })

        toVisit.add(Node(robot, fScore(robot, goals), 0))

        while (toVisit.isNotEmpty()) {
            val current = toVisit.poll()!!

            if (!visited.add(current)) {
                continue
            }

            if (goals.contains(current.p)) {
                goals.remove(current.p)
                paths.remove(current.p)
                return current.g
            }

            toVisit.addAll(otherPaths(current, paths, goals))
        }

        return -1
    }

    fun otherPaths(node: Node, paths: HashSet<Pair<Int, Int>>, goals: HashSet<Pair<Int, Int>>): Set<Node> {
        val options = hashSetOf<Pair<Int, Int>>()
        val current = node.p
        options.add(current.first + 1 to current.second)
        options.add(current.first - 1 to current.second)
        options.add(current.first to current.second + 1)
        options.add(current.first to current.second - 1)

        return options.filter { paths.contains(it) }.map { Node(it, fScore(it, goals), node.g + 1) }.toSet()
    }

    class Node(val p: Pair<Int, Int>, val f: Int, val g: Int) {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (javaClass != other?.javaClass) return false

            other as Node

            if (f != other.f) return false
            if (g != other.g) return false
            if (p != other.p) return false

            return true
        }

        override fun hashCode(): Int {
            var result = f
            result = 31 * result + g
            result = 31 * result + p.hashCode()
            return result
        }
    }
}
