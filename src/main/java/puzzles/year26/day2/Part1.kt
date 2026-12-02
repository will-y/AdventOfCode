package puzzles.year26.day2

import util.Puzzle

class Part1 : Puzzle<Int?> {

    // r o y g b v
    // 0 1 2 3 4 5
    override fun getAnswer(inputString: String): Int {
        val input = inputString.trim().toCharArray().map {
            when (it) {
                'r' -> 0
                'o' -> 1
                'y' -> 2
                'g' -> 3
                'b' -> 4
                'v' -> 5
                else -> -1
            }
        }.toList()

        var pos = 0
        var steps = 0

        for (i in input) {
            if (i == pos) {
                steps += 6
                pos = i
            } else {
                steps += ((i - pos).mod (6))
                pos = i
            }
        }
        return steps
    }
}
