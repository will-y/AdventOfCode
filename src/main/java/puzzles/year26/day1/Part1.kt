package puzzles.year26.day1

import util.Puzzle

class Part1 : Puzzle<Int?> {
    override fun getAnswer(inputString: String): Int {
        val input = inputString.trim().split(System.lineSeparator()).map(String::toInt).toList()

        val result = HashMap<Int, Int>()

        for (i in input) {
            result[i] = result[i]?.plus(1) ?: 1
        }

        val best = result.keys.sortedBy{result[it]}.takeLast(3).toList()

        return best[0].times(best[1].times(best[2]))
    }
}
