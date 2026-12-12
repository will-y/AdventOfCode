package puzzles.year26.day11

import util.Puzzle
import java.util.TreeSet
import kotlin.math.max
import kotlin.math.min

class Part2 : Puzzle<Long?> {
    override fun getAnswer(inputString: String): Long {
        // This is going to have to be ranges
        // Starts as [2026, 2026]
        // If no if, [2026-x, 2026-x]
        // If if, split at the number in the if into 2 ranges, apply x to correct side
        // Then merge ranges
        val instructions = inputString.lines().reversed().toList()

        var result = mutableSetOf(Range(2026L, 2026L))
        var i = 0

        for (instruction in instructions) {
            val newResult = TreeSet<Range>()

            for (r in result) {
                if (instruction.contains(" if ")) {
                    val split = instruction.split(" if ")
                    val cond = split[1].split(" ")
                    val operation = cond[1]
                    val reverse = reverseInstruction(r, split[0])

                    val original = r.matches(cond[2].toLong(), operation, true)
                    val transformed = reverse.matches(cond[2].toLong(), operation, false)

                    if (original != null) {
                        newResult.add(original)
                    }

                    if (transformed != null) {
                        newResult.add(transformed)
                    }


//                    if (operation == ">") {
//                        if (r <= cond[2].toLong()) {
//                            newResult.add(r)
//                        }
//
//                        if (reverse > cond[2].toLong()) {
//                            newResult.add(reverse)
//                        }
//                    } else {
//                        if (r >= cond[2].toLong()) {
//                            newResult.add(r)
//                        }
//
//                        if (reverse < cond[2].toLong()) {
//                            newResult.add(reverse)
//                        }
//                    }
                } else {
                    newResult.add(reverseInstruction(r, instruction))
                }
            }
            val collapsed = collapseRanges(newResult)
//            if (collapsed.size < 10) {
//                println(collapsed)
//                println(instruction)
//            }

            result = collapsed
//            println("$i: ${result.size}")
            i++
        }

        return result.sumOf { it.size() }
    }

    fun collapseRanges(ranges: TreeSet<Range>): TreeSet<Range> {
        val result = TreeSet<Range>()
        var previous = ranges.first

        for (range in ranges) {
            // if overlap, remove and add new?
            if (previous.overlaps(range)) {
                val new = Range(min(previous.start, range.start), max(previous.end, range.end))
                result.remove(previous)
                result.add(new)
                previous = new
            } else if (previous.end + 1 == range.start){
                result.remove(previous)
                val new = Range(previous.start, range.end)
                result.add(new)
                previous = new
            } else {
                result.add(range)
                previous = range
            }
        }

        return result
    }

    fun reverseInstruction(r: Range, instruction: String): Range {
        val split = instruction.split(" ")
        if (split[3] == "+") {
//            return i - split[4].toLong()
            return r.add(-split[4].toLong()).order()
        } else {
//            return split[2].toLong() - i
            return r.sub(split[2].toLong()).order()
        }
    }

    class Range(val start: Long, val end: Long) : Comparable<Range> {
        fun add(value: Long): Range {
            return Range(start + value, end + value)
        }

        fun sub(value: Long): Range {
            return Range(value - start, value - end)
        }

        fun overlaps(other: Range): Boolean {
            return other.start in start..end
        }

        fun order(): Range {
            return Range(min(start, end), max(end, start))
        }

        fun size(): Long {
            return end - start + 1
        }

        fun matches(value: Long, operation: String, reverse: Boolean): Range? {
            if (operation == ">") {
                if (start > value && end > value) {
                    // All matches
                    return if (reverse) null else this
                } else if (start <= value && end <= value) {
                    // None matches
                    return if (reverse) this else null
                } else {
                    return if (reverse) Range(start, value) else Range(value + 1, end)
                }
            } else {
                if (start < value && end < value) {
                    // All matches
                    return if (reverse) null else this
                } else if (start >= value && end >= value) {
                    return if (reverse) this else null
                } else {
                    return if (reverse) Range(value, end) else Range(start, value - 1)
                }
            }
        }

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (javaClass != other?.javaClass) return false

            other as Range

            if (start != other.start) return false
            if (end != other.end) return false

            return true
        }

        override fun hashCode(): Int {
            var result = start.hashCode()
            result = 31 * result + end.hashCode()
            return result
        }

        override fun toString(): String {
            return "[$start,$end]"
        }

        override fun compareTo(other: Range): Int {
            val startComp = start.compareTo(other.start)

            return if (startComp == 0) {
                end.compareTo(other.end)
            } else {
                startComp
            }
        }
    }
}
