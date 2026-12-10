import util.AdventOfCode

object Day02 : AdventOfCode() {

    private const val PATH_COLORS = "roygbv"

    private fun dist(curr: Char, target: Char): Int {
        val currIndex = PATH_COLORS.indexOf(curr)
        val targetIndex = PATH_COLORS.indexOf(target)
        return when {
            currIndex < targetIndex -> targetIndex - currIndex
            else -> PATH_COLORS.length + targetIndex - currIndex
        }
    }

    private fun part1(input: String) =
        input.fold('r' to 0) { [curr, distance], target -> target to distance + dist(curr, target) }.second

    private fun part2(input: String): Int {
        val longestPath = input.asSequence().sortedByDescending { PATH_COLORS.indexOf(it) }.joinToString("")
        return part1(longestPath)
    }

    @JvmStatic
    fun main(args: Array<String>) {
        println("Day 2")
        println("\tPart 1: ${part1(inputFileString)}")
        println("\tPart 2: ${part2(inputFileString)}")
    }
}

