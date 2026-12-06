package puzzles.year26.day6

import util.Puzzle
import kotlin.math.absoluteValue
import kotlin.math.min

class Part2 : Puzzle<String?> {
    override fun getAnswer(inputString: String): String {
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

        // 1. Figure out top row
        // 2. Go down
        // 3. Profit

        var corner = -1
        for ((key, value) in totalConnections) {
            if (value.size == 2) {
                corner = key
            }
        }

        // Try corner 1 first
        val firstRow = ArrayList<Int>()
        val allSeen = HashSet<Int>()
        val grid = ArrayList<ArrayList<Int>>()
        val cornerConnections = totalConnections[corner]!!
        val firstCornerConnection = cornerConnections.first()

        firstRow.add(corner)
        firstRow.add(firstCornerConnection)
        var current = firstCornerConnection
        var previous = corner

        while (true) {
            val next = totalConnections[current]!!.find { it != previous && totalConnections[it]!!.size == 3 }

            if (next == null) {
                firstRow.add(totalConnections[current]!!.find { totalConnections[it]!!.size == 2 }!!)
                break
            }

            firstRow.add(next)
            previous = current
            current = next
        }

        allSeen.addAll(firstRow)
        grid.add(firstRow)


        var nextRow = firstRow

        for (i in 1..<firstRow.size) {
            nextRow = nextRow(nextRow, allSeen, totalConnections)
            allSeen.addAll(nextRow)
            grid.add(nextRow)
        }

        val actualOne = 47 to 30
        val actualTwo = 29 to 59

        var one = 0 to 0
        var two = 0 to 0
        var ans = 0 to 0
        for (x in grid.indices) {
            for (y in grid[x].indices) {
                if (grid[x][y] == 1 || grid[x][y] == 2 || grid[x][y] == 3 || grid[x][y] == 7 || grid[x][y] == 2026) {
                    if (grid[x][y] == 1) {
                        one = x to y
                    } else if (grid[x][y] == 2) {
                        two = x to y
                    } else if (grid[x][y] == 2026) {
                        ans = x to y
                    }
                    println("${grid[x][y]}: $x,$y")
                }
            }
        }

        println(diff(actualOne, actualTwo))
        println(diff(one, two))
        println(diff(rotate(one), rotate(two)))
        println(diff(rotate(rotate(one)), rotate(rotate(two))))
        println(diff(rotate(rotate(rotate(one))), rotate(rotate(rotate(two)))))

        println("Ans:")
        println(rotate(ans))
        println(rotate(one))
        println(diff(rotate(one), actualOne))

        return ""
    }

    fun rotate(p: Pair<Int, Int>): Pair<Int, Int> {
        val minus = p.first - 41 to p.second - 41
        val rot =  -minus.second to minus.first
        return rot.first + 41 to rot.second + 41
    }

    fun diff(p1: Pair<Int, Int>, p2: Pair<Int, Int>): Pair<Int, Int> {
        return p2.first - p1.first to p2.second - p1.second
    }

    fun nextRow(previousRow: ArrayList<Int>, allSeen: HashSet<Int>, totalConnections: HashMap<Int, HashSet<Int>>): ArrayList<Int> {
        val newRow = ArrayList<Int>()
        for (i in previousRow.indices) {
            for (connection in totalConnections[previousRow[i]]!!) {
                if (!allSeen.contains(connection)) {
                    newRow.add(connection)
                    break
                }
            }
        }

        return newRow
    }
}
