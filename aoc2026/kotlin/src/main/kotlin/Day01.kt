import util.AdventOfCode
import util.frequency
import java.math.BigInteger

object Day01 : AdventOfCode() {

    private const val HOW_MANY = 3

    private fun List<Int>.sortInput() = frequency().toList().sortedBy { [_, v] -> v }

    private fun List<Pair<Int, Int>>.product() = fold(BigInteger.ONE) { bd, [k, _] -> bd.times(k.toBigInteger()) }

    private fun part1(input: List<Int>) = input.sortInput().takeLast(HOW_MANY).product()
    private fun part2(input: List<Int>) = input.sortInput().take(HOW_MANY).product()

    @JvmStatic
    fun main(args: Array<String>) {
        println("Day 1")
        println("\tPart 1: ${part1(inputFileInts)}")
        println("\tPart 2: ${part2(inputFileInts)}")
    }
}

