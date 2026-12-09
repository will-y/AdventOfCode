package puzzles.year26.day8

import util.Puzzle
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sqrt

class Part2 : Puzzle<Int?> {
    override fun getAnswer(inputString: String): Int {
        val input = inputString.trim().lines()
        val seed = input[0].split(": ")[1]
        val start = input[1].split(": ")[1].toLong() + 100000000000000
        val length = input[2].split(": ")[1].toInt()


        for (i in start - 1 .. start + length - 2) {
            print(seed[f(i, seed.length).toInt()])
        }

        println()

        return 0
    }

    fun f(x: Long, s: Int): Long {
        if (x < s) {
            return x
        }

        val y = floor((sqrt(1 + 8 * (x - s).toDouble()) - 1) / 2)

        return f((y.pow(2) / 2 + 2.5 * y - x + s).toLong(), s)
    }
}
