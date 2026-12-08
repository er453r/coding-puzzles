package com.er453r.codingpuzzles.aoc.aoc2026

import com.er453r.codingpuzzles.aoc.AoCTestBase
import com.er453r.codingpuzzles.utils.longs
import org.junit.jupiter.api.DisplayName

@DisplayName("AoC 2026 - Day 08")
class Day08 : AoCTestBase<String>(
    year = 2026,
    day = 8,
    testTarget1 = "dceacbed",
    puzzleTarget1 = "sjgdckfjgdpsdcsj",
    testTarget2 = "edebcaac",
    puzzleTarget2 = "psgcdpskfjjscdps",
) {
    fun previousPosition(index: Long, seedLength:Int):Long{
        val stepPart = index - seedLength

        var step = 0L

        for(n in 1L.. 100000000L){
            val stepSize = n*(n+1)/2

            if(stepSize > stepPart) {
                step = n
                break
            }
        }

        val stepSize = step*(step+1)/2
        val positionInStep = seedLength + stepSize - index - 1
        val oldIndex = step + positionInStep - 1

        return if(oldIndex < seedLength.toLong())
            oldIndex
        else
            previousPosition(oldIndex, seedLength)
    }

    override fun part1(input: List<String>): String {
        val seed = input.first().split(" ").last()
        val position = input[1].longs().first()
        val length = input[2].longs().first()

        return (position - 1..<position - 1 + length).map {
            val originalPositon = previousPosition(it, seed.length)

            seed[originalPositon.toInt()]
        }.joinToString("")
    }

    override fun part2(input: List<String>): String {
        val increment = 100000000000000

        val seed = input.first().split(" ").last()
        val position = input[1].longs().first() + increment
        val length = input[2].longs().first()

        return (position - 1..<position - 1 + length).map {
            val originalPositon = previousPosition(it, seed.length)

            seed[originalPositon.toInt()]
        }.joinToString("")
    }
}
