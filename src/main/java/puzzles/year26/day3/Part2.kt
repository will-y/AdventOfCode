package puzzles.year26.day3

import util.Puzzle
import kotlin.math.pow

class Part2 : Puzzle<Int?> {
    override fun getAnswer(inputString: String): Int {
        val size = inputString.lines()[0].length

        val trees = ArrayList<Pair<Int, Int>>()
        var i = 0
        for (l in inputString.lines()) {
            var j = 0
            for (c in l) {
                if (c == '#') {
                    trees.add(Pair(j, i))
                }
                j++
            }
            i++
        }

        // Do part 1 but check all rotations by transforming the positions, then just check if all 4 exist
        var count = 0

        for (tree in trees) {
            for (i in 1..size) {
                for (rotation in 0..<i) {
                    val tree1 = Pair(tree.first + i - rotation, tree.second + rotation)
                    val dx = tree1.first - tree.first
                    val dy = tree1.second - tree.second
                    val tree2 = Pair(tree1.first - dy, tree1.second + dx)
                    val tree3 = Pair(tree2.first - dx, tree2.second - dy)
                    if (trees.contains(tree1) && trees.contains(tree2) && trees.contains(tree3)) {
                        count++
                    }
                }
            }
        }

        return count
    }
}
