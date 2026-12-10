import Day07.Instruction.OffsetFrom
import arrow.core.Either
import arrow.core.Either.Left
import arrow.core.Either.Right
import util.AdventOfCode
import util.Point2d

object Day07 : AdventOfCode() {


    typealias Value = Either<Point2d, String>

    fun Value.unwrap(): String {
        return when (this) {
            is Right -> this.value
            is Left<Point2d> -> this.value.let { [x, y] -> "$x,$y" }
        }
    }

    fun Value.point(): Point2d {
        return when (this) {
            is Right -> throw IllegalArgumentException("$this is not a point value")
            is Left<Point2d> -> this.value.let { Point2d(it.x, it.y) }
        }
    }

    operator fun Value.times(other: Int): Value {
        if (this is Left) {
            return Left(this.value * other)
        }
        throw IllegalArgumentException("$this must be Point")
    }


    operator fun Value.minus(other: Value): Value {
        if (this is Left && other is Left) {
            return Left(this.value - other.value)
        }
        throw IllegalArgumentException("Both $this and $other must be Points")
    }

    operator fun Value.plus(other: Value): Value {
        if (this is Left && other is Left) {
            return Left(this.value + other.value)
        }
        throw IllegalArgumentException("Both $this and $other must be Points")
    }

    sealed interface Instruction : Comparable<Instruction> {
        data class PointAt(val a: Value, val b: Value) : Instruction {
            constructor(a: String, b: Point2d) : this(Right(a), Left(b))

            // a = p
            override val labels: Set<String> = setOf(a, b).mapNotNull { it.getOrNull() }.toSet()
            override fun contains(label: String) = label in labels


            override fun merge(instr: Instruction): List<Instruction> {
                return when (instr) {
                    is Between -> when {
                        a == instr.a -> listOf(PointAt(instr.a, b), OffsetFrom(b, instr.b, instr.c))
                        a == instr.b -> listOf(PointAt(instr.b, b), Between(instr.a, b, instr.c))
                        a == instr.c -> listOf(Between(instr.a, b, instr.b), PointAt(instr.c, b))
                        else -> listOf()
                    }

                    is OffsetFrom -> {
                        when {
                            a == instr.a -> listOf(PointAt(instr.a, b), OffsetFrom(b, instr.b, instr.c))
                            a == instr.b -> listOf(PointAt(instr.b, b), OffsetFrom(instr.a, b, instr.c))
                            a == instr.c -> listOf(OffsetFrom(instr.a, b, instr.b), PointAt(instr.c, b))
                            else -> listOf()
                        }
                    }

                    is OffsetMinus -> {
                        when {
                            a == instr.a -> when (instr.b) {
                                is Left -> listOf(PointAt(instr.c, b + instr.b))
                                is Right -> listOf()
                            }
                            a == instr.b -> listOf(PointAt(instr.b, b), OffsetFrom(b, instr.a, instr.c))
                            a == instr.c -> listOf(OffsetFrom(instr.b, instr.a, b), PointAt(instr.c, b))
                            else -> listOf()
                        }
                    }

                    else -> listOf()
                }
            }

            override fun display() = "${a.unwrap()} = ${b.unwrap()}"
            override fun compareTo(other: Instruction): Int {
                return when (other) {
                    is Between -> -1
                    is OffsetFrom -> -1
                    is PointAt -> a.unwrap().compareTo(other.a.unwrap())
                    is OffsetMinus -> -1
                }
            }

            override fun simplify(): Instruction = when {
                a.isLeft() && b.isRight() -> PointAt(b, a)
                else -> this
            }
        }

        fun simplify(): Instruction = this

        data class OffsetMinus(val a: Value, val b: Value, val c: Value) : Instruction {
            constructor(a: String, b: Point2d, c: String) : this(Right(a), Left(b), Right(c))

            override val labels: Set<String> = setOf(a, b, c).mapNotNull { it.getOrNull() }.toSet()
            override fun contains(label: String) = label in labels
            override fun display() = "${a.unwrap()} = ${b.unwrap()} - ${c.unwrap()}"
            override fun merge(instr: Instruction): List<Instruction> {
                return listOf()
            }

            override fun simplify(): Instruction {
                return when {
                    b.isLeft { it == Point2d(0, 0) } -> PointAt(a, c)
                    c.isLeft { it == Point2d(0, 0) } -> PointAt(a, b)
                    a.isLeft() && b.isLeft() -> PointAt(c, b - a)
                    a.isLeft() && c.isLeft() -> PointAt(b, c - a)
                    b.isLeft() && c.isLeft() -> PointAt(a, b - c)
                    // p = b - c
                    a.isLeft() -> OffsetMinus(b, a, c)
                    c.isLeft() -> OffsetMinus(a, c, b)
                    else -> this
                }

            }

            override fun compareTo(other: Instruction): Int {
                return when (other) {
                    is Between -> -1
                    is OffsetFrom -> 1
                    is PointAt -> 1
                    is OffsetMinus -> a.unwrap().compareTo(other.a.unwrap())
                }
            }
        }

        data class OffsetFrom(val a: Value, val b: Value, val c: Value) :
            Instruction {
            constructor(a: String, b: Point2d, c: String) : this(Right(a), Left(b), Right(c))

            // a == b + c
            override val labels: Set<String> = setOf(a, b, c).mapNotNull { it.getOrNull() }.toSet()
            override fun display() = "${a.unwrap()} = ${b.unwrap()} + ${c.unwrap()}"

            override fun contains(label: String) = label in labels
            override fun merge(instr: Instruction): List<Instruction> {
                return when (instr) {
                    is OffsetFrom -> {
                        if (instr.b.isLeft() && b.isLeft()) {
                            if (a == instr.a) {
                                listOf(OffsetFrom(a, b, c), OffsetFrom(a, instr.b, instr.c))
                            } else if (a == instr.c) {
                                listOf(OffsetFrom(a, b, c), OffsetFrom(instr.a, a, instr.b))
                            } else {
                                listOf()
                            }
                        } else {
                            listOf()
                        }
                    }

                    else -> listOf()
                }
            }

            override fun simplify(): Instruction {
                if (b == Point2d(0, 0)) {
                    return PointAt(a, c)
                }
                return when (a) {
                    is Left -> when (b) {
                        is Left -> when (c) {
                            is Left -> this
                            is Right -> PointAt(c, a - b)
                        }

                        is Right -> when (c) {
                            is Left -> PointAt(b, a - c)
                            is Right -> OffsetMinus(b, a, c)
                        }
                    }

                    is Right -> when (b) {
                        is Left -> when (c) {
                            is Left -> PointAt(a, b + c)
                            is Right -> this
                        }

                        is Right -> when (c) {
                            is Left -> OffsetFrom(a, c, b)
                            is Right -> this
                        }
                    }

                }
            }

            override fun compareTo(other: Instruction): Int {
                return when (other) {
                    is Between -> -1
                    is OffsetFrom -> a.unwrap().compareTo(other.a.unwrap())
                    is PointAt -> 1
                    is OffsetMinus -> -1
                }
            }
        }

        // A + B = C + D


        data class Between(val a: Value, val b: Value, val c: Value) : Instruction {
            constructor(a: String, b: String, c: String) : this(Right(a), Right(b), Right(c))

            override val labels: Set<String> = setOf(a, b, c).mapNotNull { it.getOrNull() }.toSet()
            override fun contains(label: String) = label in labels
            override fun display() = "${a.unwrap()} = (${b.unwrap()} + ${c.unwrap()}) / 2"
            override fun compareTo(other: Instruction): Int {
                return when (other) {
                    is Between -> a.unwrap().compareTo(other.a.unwrap())
                    is OffsetFrom -> 1
                    is PointAt -> 1
                    is OffsetMinus -> 1
                }
            }

            override fun simplify(): Instruction {
                return when {
                    a.isLeft() && b.isLeft() -> PointAt(c, a * 2 - b)
                    a.isLeft() && c.isLeft() -> PointAt(b, a * 2 - c)
                    a.isLeft() -> OffsetFrom(a * 2, b, c)
                    b.isLeft() && c.isLeft() -> PointAt(a, b + c)
                    else -> this
                }
            }

            override fun merge(instr: Instruction): List<Instruction> {
                //
                return when (instr) {
                    is Between -> when {
                        a == instr.a && b == instr.b -> listOf(Between(a, b, c), Between(a, b, instr.c))
                        a == instr.a && b == instr.c -> listOf(Between(a, b, instr.b), Between(a, b, c))
                        else -> listOf()
                    }

                    else -> listOf()
                }
            }
        }

        fun display(): String
        operator fun contains(label: String): Boolean
        fun merge(instr: Instruction): List<Instruction>

        val labels: Set<String>

    }

    val pointAtRe = """(?<label>\w+) is at (?<x>-?\d+),(?<y>-?\d+)""".toRegex()
    val offsetRe = """(?<label>\w+) is \+?(?<x>-?\d+),\+?(?<y>-?\d+) from (?<from>\w+)""".toRegex()
    val betweenRe = """(?<label>\w+) is between (?<a>\w+) and (?<b>\w+)""".toRegex()

    fun String.toInstruction(): Instruction {
        pointAtRe.matchEntire(this)?.let {
            return Instruction.PointAt(
                it.groups["label"]!!.value,
                Point2d(it.groups["x"]!!.value.toInt(), it.groups["y"]!!.value.toInt()),
            )
        }
        offsetRe.matchEntire(this)?.let {
            return Instruction.OffsetFrom(
                it.groups["label"]!!.value,
                Point2d(
                    it.groups["x"]!!.value.toInt(),
                    it.groups["y"]!!.value.toInt(),
                ),
                it.groups["from"]!!.value,
            )
        }
        betweenRe.matchEntire(this)?.let {
            return Instruction.Between(it.groups["label"]!!.value, it.groups["a"]!!.value, it.groups["b"]!!.value)
        }
        throw IllegalArgumentException("Invalid input: '$this'")
    }


    @JvmStatic
    fun main(args: Array<String>) {
        println("Day 7")
        println("\tPart 1: ${part1(inputFileLines)}")
//        println("\tPart 2: ${part2(inputFileLines)}")
    }

    private fun part1(inputFileLines: List<String>): String {
        val instrs = inputFileLines.map { it.toInstruction() }.sorted()

        val steps = (0..20).fold(instrs.toMutableList()) { acc, _ -> stepThru(acc).toMutableList() }
        println(steps.map { it.display() }.sorted().joinToString("\n"))
        return "<unfinished>"
    }

    private tailrec fun stepThru(instrs: MutableList<Instruction>, count: Int = 0): List<Instruction> {
        if (count >= instrs.size) {
            return instrs
        }
        val newInstrs = mutableListOf<Instruction>()

        instrs.indices.forEach { i ->
            instrs.indices.forEach { j ->
                val a = instrs[i]
                val b = instrs[j]
                if (a is Instruction.PointAt && (a.a.unwrap() == "SHOVEL" || a.a.unwrap() == "X")) {
                    println("***")
                    println("* $a")
                    println("***")
                }
                if (i != j) {
                    val newInstr = a.merge(b).map { it.simplify() }
                    newInstrs.addAll(newInstr)
                }
                newInstrs.add(b)
            }
        }
        return instrs

    }


}
