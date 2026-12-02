package puzzles.year26.day2

import util.Puzzle

class Part2 : Puzzle<Int?> {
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
        }.toList().sortedWith(Comparator {a, b ->
            if (a == 0) return@Comparator -1
            if (b == 0) return@Comparator 1
            else return@Comparator b.compareTo(a)
        })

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

    fun distance(i: Int, pos: Int): Int {
        return ((i - pos).mod (6))
    }
}
