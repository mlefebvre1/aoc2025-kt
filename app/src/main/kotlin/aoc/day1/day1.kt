package aoc.day1

import aoc.fetchPuzzleInput
import arrow.core.Either
import arrow.core.right
import arrow.core.left
import kotlin.math.absoluteValue


sealed class Rotation {
    data class Right(val degrees: Int) : Rotation()
    data class Left(val degrees: Int) : Rotation()
    companion object {
        fun from(s: String): Either<String, Rotation> = when {
            s.startsWith("R") -> Right(s.removePrefix("R").toInt()).right()
            s.startsWith("L") -> Left(s.removePrefix("L").toInt())
                .right()  // .right() not .left()!
            else -> "Failed to parse rotation: $s".left()
        }
    }

}


suspend fun solve(): Pair<String, String> {
    val puzzleInput = fetchPuzzleInput(1)
    val rotations: List<Rotation> = puzzleInput.split("\n").mapNotNull { s ->
        Rotation.from(s).getOrNull()
    }

    val ansPart1 = part1(rotations = rotations)
    val ansPart2 = part2(rotations = rotations)


    return Pair(ansPart1, ansPart2)
}

fun part1(rotations: List<Rotation>): String {
    var dial = 50
    return rotations.map { rot ->
        dial = when (rot) {
            is Rotation.Right -> dial - rot.degrees
            is Rotation.Left -> dial + rot.degrees
        }.mod(100)
        dial
    }.count { d ->
        d == 0
    }.toString()
}

fun part2(rotations: List<Rotation>): String {
    var dial = 50
    return rotations.sumOf { rot ->
        when (rot) {
            is Rotation.Right -> {
                val (d, crossings) = rotateLeft(dial, rot.degrees)
                dial = d
                crossings
            }

            is Rotation.Left -> {
                val (d, crossings) = rotateRight(dial, rot.degrees)
                dial = d
                crossings
            }
        }
    }.toString()
}

fun rotateRight(dial: Int, value: Int): Pair<Int, Int> {
    var crossings = (value / 100).absoluteValue
    val value = value.mod(100)

    if ((dial + value) >= 100) {
        crossings += 1
    }
    val dial = (dial + value).rem(100)
    return Pair(dial, crossings)
}

fun rotateLeft(dial: Int, value: Int): Pair<Int, Int> {
    var crossings = (value / 100).absoluteValue
    val value = value.mod(100)

    if ((dial > 0) && ((dial - value) <= 0)) {
        crossings += 1
    }

    val dial = (dial - value).mod(100)
    return Pair(dial, crossings)
}

