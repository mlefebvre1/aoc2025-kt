package aoc.day2

import aoc.fetchPuzzleInput
import arrow.core.Either
import arrow.core.left
import arrow.core.right


suspend fun solve(): Pair<String, String> {
    val puzzleInput = fetchPuzzleInput(2)
    val ranges = puzzleInput.split(",").mapNotNull { s -> Range.from(s).getOrNull() }
    val part1Ans = part1(ranges = ranges)
    val part2Ans = part2(ranges = ranges)
    return Pair(part1Ans, part2Ans)
}

fun part1(ranges: List<Range>): String {
    return ranges.flatMap { range -> range.findInvalidsPart1() }.sum().toString()
}

fun part2(ranges: List<Range>): String {
    return ranges.flatMap { range -> range.findInvalidsPart2() }.sum().toString()
}

data class Range(val start: ULong, val end: ULong) {
    companion object {
        fun from(s: String): Either<String, Range> {
            val s = s.replace("\n", "").split("-")
            val start = s.getOrNull(0)?.toULong() ?: return "failed to get start".left()
            val end = s.getOrNull(1)?.toULong() ?: return "failed to get end".left()
            return Range(start = start, end = end).right()
        }
    }

    fun findInvalidsPart1(): Sequence<ULong> {
        return (start..end).asSequence().filter { x ->
            val digits = x.toString()
            val mid = digits.length / 2
            digits.substring(0, mid) == digits.substring(mid)
        }
    }

    fun findInvalidsPart2(): Sequence<ULong> =
        (start..end)
            .asSequence()
            .filter { x ->
                val digits = x.toString()
                for (n in 1..digits.length / 2) {
                    /*
                     * We can't only check the lower and upper half only anymore. Instead we need to check from 1 digit to digits.len() / 2 possibilities.
                     * Ex: for the number 565656 we would check the following possibilities:
                     * n = 1 -> 5 6 5 6 5 6        token = 5       invalid = false
                     * n = 2 -> 56 56 56           token = 56      invalid = true
                     * n = 3 -> 565 565            token = 565     invalid = false <- would not be checked because it would return from n = 2
                     */
                    val token = digits.substring(0, n)
                    // if all the chunks equal the token, then we have found an invalid id, we can return true!
                    val allMatch = (0..<digits.length step n)
                        .asSequence()
                        .map { i -> digits.substring(i, minOf(i + n, digits.length)) }
                        .all { chunk -> chunk == token }

                    if (allMatch) return@filter true
                }
                // None of the possibilities worked, so we don't have an invalid id
                false
            }

}
