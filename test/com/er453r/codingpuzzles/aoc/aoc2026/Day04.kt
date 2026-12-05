package com.er453r.codingpuzzles.aoc.aoc2026

import com.er453r.codingpuzzles.aoc.AoCTestBase
import org.junit.jupiter.api.DisplayName

@DisplayName("AoC 2026 - Day 04")
class Day04 : AoCTestBase<Int>(
    year = 2026,
    day = 4,
    testTarget1 = 31,
    puzzleTarget1 = 8005,
    testTarget2 = 16,
    puzzleTarget2 = 1965,
) {
    fun decode(code:String): Int{
        val knownWithIndex = code.mapIndexed { index, ch -> index to ch }.filter { it.second != '?' }

        if(code.replace("?", "").isEmpty() || code.replace("?", "").toCharArray().distinct().size == 1)
            return 1

        for(offset in 2..<code.length){
            val conflict = knownWithIndex.any {
                val (index, ch) = it

                for(testIndex in index + offset ..< code.length step offset)
                    if(code[testIndex] != '?' && code[testIndex] != ch)
                        return@any true

                for(testIndex in index - offset downTo 0 step offset)
                    if(code[testIndex] != '?' && code[testIndex] != ch)
                        return@any true

                return@any false
            }

            if(conflict)
                continue

            return offset
        }

        return code.length
    }

    override fun part1(input: List<String>): Int {
        return input.sumOf { decode(it) }
    }

    override fun part2(input: List<String>): Int {
        return decode(input.joinToString(""))
    }
}
