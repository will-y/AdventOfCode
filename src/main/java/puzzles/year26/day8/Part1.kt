package puzzles.year26.day8

import util.Puzzle

class Part1 : Puzzle<String?> {
    override fun getAnswer(inputString: String): String {
        val input = inputString.trim().lines()
        val seed = input[0].split(": ")[1]
        val start = input[1].split(": ")[1].toInt()
        val length = input[2].split(": ")[1].toInt()

        var string = seed
        var i = 1
        while (string.length <= length + start) {
            string = string + string.substring(i - 1, 2 * i - 1).reversed()
            i++
        }

        return string.substring(start - 1, start+length - 1)
    }
}
