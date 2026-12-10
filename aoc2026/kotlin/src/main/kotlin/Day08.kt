import arrow.core.mapValuesNotNull
import util.AdventOfCode
import util.Direction
import util.Down
import util.Left
import util.Point2d
import util.Point2dRange
import util.Right
import util.Up
import kotlin.text.mapIndexed

object Day08 : AdventOfCode() {
    sealed class Tile(val symbol: Char, val openEdges: Set<Direction>, val msec: Long) {
        data object Obstruction : Tile('#', setOf(), 0)
        data object Damaged : Tile('.', Direction.all.toSet(), 0)
        data object Vertical : Tile('|', setOf(Up, Down), 2)
        data object Horizontal : Tile('-', setOf(Left, Right), 3) {}
        data object TopLeft : Tile('F', setOf(Right, Down), 5)
        data object TopRight : Tile('7', setOf(Left, Down), 7)
        data object BottomLeft : Tile('L', setOf(Up, Right), 11)
        data object BottomRight : Tile('J', setOf(Left, Up), 13)

        fun acceptsConnectionsFrom(d: Direction) = d.flip() in openEdges
        fun printTime(p: Point2d): Long {
            return msec * (1L + p.y + 1000L * p.x)
        }
    }

    fun Char.toTile(): Tile = when (this) {
        Tile.Obstruction.symbol -> Tile.Obstruction
        Tile.Damaged.symbol -> Tile.Damaged
        Tile.Vertical.symbol -> Tile.Vertical
        Tile.Horizontal.symbol -> Tile.Horizontal
        Tile.TopLeft.symbol -> Tile.TopLeft
        Tile.TopRight.symbol -> Tile.TopRight
        Tile.BottomLeft.symbol -> Tile.BottomLeft
        Tile.BottomRight.symbol -> Tile.BottomRight
        else -> throw IllegalArgumentException("Invalid tile $this")
    }

    fun Set<Direction>.toTile(): Tile? = when (this) {
        Tile.Obstruction.openEdges -> Tile.Obstruction
        Tile.Damaged.openEdges -> Tile.Damaged
        Tile.Vertical.openEdges -> Tile.Vertical
        Tile.Horizontal.openEdges -> Tile.Horizontal
        Tile.TopLeft.openEdges -> Tile.TopLeft
        Tile.TopRight.openEdges -> Tile.TopRight
        Tile.BottomLeft.openEdges -> Tile.BottomLeft
        Tile.BottomRight.openEdges -> Tile.BottomRight
        else -> null
    }

    @JvmStatic
    fun main(args: Array<String>) {
        println("Day 1")
        println("\tPart 1: ${part1(inputFileLines)}")
        println("\tPart 2: ${part2(inputFileLines)}")
    }

    private fun part2(input: List<String>): String {
        val points = input.flatMapIndexed { y, line ->
            line.mapIndexed { x, c ->
                Point2d(x, y) to c.toTile()
            }
        }.toMap()

        val solvedPoints = simpleSolve(points)


    }

    private fun part1(input: List<String>): Long {
        val points = input.flatMapIndexed { y, line ->
            line.mapIndexed { x, c ->
                Point2d(x, y) to c.toTile()
            }
        }.toMap()
        println(Point2dRange(points).joinToString { points[it]?.symbol.toString() })

        val solvedPoints = simpleSolve(points)

        println()
        println(
            Point2dRange(solvedPoints).joinToString
            { solvedPoints[it]?.symbol.toString() },
        )

        return solvedPoints.asSequence().sumOf { [p, tile] -> tile.printTime(p) }
    }

    private tailrec fun simpleSolve(points: Map<Point2d, Tile>): Map<Point2d, Tile> {
        val twoNeighborPoints: Map<Point2d, Tile> = points.filterValues { it is Tile.Damaged }.mapValuesNotNull { [point, _] ->
            val openEdges = Direction.all.filter { dir ->
                val neighborPoint = dir.offset + point
                val neighbor = points[neighborPoint]
                neighbor?.acceptsConnectionsFrom(dir) ?: false
            }.toSet()
            val knownTiles = openEdges.map { it to points.getValue(point + it.offset) }
                .filter { [_, it] -> it != Tile.Obstruction && it != Tile.Damaged }
                .map { it.first }.toSet()
            if (openEdges.size == 2) {
                openEdges.toTile()
            } else if (knownTiles.size == 2) {
                knownTiles.toTile()
            } else {
                null
            }
        }


        val newPoints = (points + twoNeighborPoints)

        return if (twoNeighborPoints.isNotEmpty()) {
            simpleSolve(newPoints)
        } else {
            newPoints
        }
    }
}
