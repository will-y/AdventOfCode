package puzzles.year26.day3

import util.Puzzle

class Part1 : Puzzle<Int?> {

    override fun getAnswer(inputString: String): Int {
        val size = inputString.lines()[0].length

        val trees = HashSet<Pair<Int, Int>>()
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

        val squares = HashSet<HashSet<Pair<Int, Int>>>()

        for (tree in trees) {
            for (i in 1..size) {
                val newTree = HashSet<Pair<Int, Int>>()
                newTree.add(tree.copy())
                newTree.add(Pair(tree.first + i, tree.second + i))
                newTree.add(Pair(tree.first + i, tree.second))
                newTree.add(Pair(tree.first, tree.second + i))

                if (newTree.all { trees.contains(it) }) {
                    squares.add(newTree)
                }
            }
        }
        return squares.size
    }
}
