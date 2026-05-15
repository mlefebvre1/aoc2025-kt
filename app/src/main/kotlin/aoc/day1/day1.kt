package aoc.day1

import aoc.fetchPuzzleInput
import arrow.core.Either
import arrow.core.right
import arrow.core.left
import kotlin.math.absoluteValue


sealed class Rotation {
    data class Right(val degress: Int) : Rotation()
    data class Left(val degress: Int) : Rotation()
    companion object {
        fun from(s: String): Either<String, Rotation> = when {
            s.startsWith("R") -> Rotation.Right(s.removePrefix("R").toInt()).right()
            s.startsWith("L") -> Rotation.Left(s.removePrefix("L").toInt())
                .right()  // .right() not .left()!
            else -> "Failed to parse rotation: $s".left()
        }
    }

}


suspend fun solve(): Pair<String, String> {
    val puzzleInput = fetchPuzzleInput(1);
    val rotations: List<Rotation> = puzzleInput.split("\n").mapNotNull { s ->
        Rotation.from(s).getOrNull()
    }

    val ans_part1 = part1(rotations = rotations)
    val ans_part2 = part2(rotations = rotations)


    return Pair(ans_part1, ans_part2)
}

fun part1(rotations: List<Rotation>): String {
    var dial = 50
    return rotations.map { rot ->
        dial = when (rot) {
            is Rotation.Right -> dial - rot.degress
            is Rotation.Left -> dial + rot.degress
        }.mod(100)
        dial
    }.filter { d ->
        d == 0
    }.count().toString()
}

fun part2(rotations: List<Rotation>): String {
    var dial = 50
    return rotations.map { rot ->
        when (rot) {
            is Rotation.Right -> {
                val (d, crossings) = rotateLeft(dial, rot.degress)
                dial = d
                crossings
            }

            is Rotation.Left -> {
                val (d, crossings) = rotateRight(dial, rot.degress)
                dial = d
                crossings
            }
        }
    }.sum().toString()
}

fun rotateRight(dial: Int, value: Int): Pair<Int, Int> {
    var crossings = (value / 100).absoluteValue
    val value = value.mod(100)

    if ((dial + value) >= 100) {
        crossings += 1;
    }
    val dial = (dial + value).rem(100);
    return Pair(dial, crossings)
}

fun rotateLeft(dial: Int, value: Int): Pair<Int, Int> {
    var crossings = (value / 100).absoluteValue
    val value = value.mod(100)

    if ((dial > 0) && ((dial - value) <= 0)) {
        crossings += 1;
    }

    val dial = (dial - value).mod(100)
    return Pair(dial, crossings)
}

