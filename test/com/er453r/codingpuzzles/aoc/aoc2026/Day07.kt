package com.er453r.codingpuzzles.aoc.aoc2026

import com.er453r.codingpuzzles.aoc.AoCTestBase
import com.er453r.codingpuzzles.utils.EquationSolver
import com.er453r.codingpuzzles.utils.Impossible
import com.er453r.codingpuzzles.utils.Vector2d
import com.er453r.codingpuzzles.utils.ints
import org.junit.jupiter.api.DisplayName

@DisplayName("AoC 2026 - Day 07")
class Day07 : AoCTestBase<Vector2d>(
    year = 2026,
    day = 7,
    testTarget1 = Vector2d(10185,13797),
    puzzleTarget1 = Vector2d(x=17123, y=16607),
    testTarget2 = Vector2d(10185,13797),
    puzzleTarget2 = Vector2d(x=15118, y=10591),
) {
    fun find(node:String, instructions:Map<String,String>):Vector2d {
        val instruction = instructions[node]!!

        if(instruction.startsWith("is at")){
            val (x, y) = instruction.ints()

            return Vector2d(x,y)
        }
        else if(instruction.contains("from")){
            val (x, y) = instruction.ints()
            val from = instruction.split(" ").last()

            return find(from, instructions - node) + Vector2d(x,y)
        }
        else if(instruction.contains("between")){
            val parts = instruction.split(" ")
            val a = find(parts[2], instructions - node)
            val b = find(parts[4], instructions - node)

            val middle = (a + b)

            return Vector2d(middle.x / 2,middle.y / 2)
        }
        else
            throw Impossible()
    }

    override fun part1(input: List<String>): Vector2d {
        val instructions = input.map { it.split(" ") }.associate { it[0] to it.drop(1).joinToString(" ") }

        return find("SHOVEL", instructions)
    }

    override fun part2(input: List<String>): Vector2d {
        val needle = if (input.size > 16) "X" else "SHOVEL"

        val solver = EquationSolver()

        input.forEach { instruction ->
            val parts = instruction.split(" ")

            if(instruction.contains("is at")){
                val (x, y) = instruction.ints()

                solver.addEquation("${parts.first()} = ($x, $y)")
            }
            else if(instruction.contains("from")){
                val (x, y) = instruction.ints()

                solver.addEquation("${parts.first()} = ${parts.last()} + ($x, $y)")
            }
            else if(instruction.contains("between")){
                solver.addEquation("${parts.first()} = (${parts[3]} + ${parts[5]})/2")
            }
            else
                throw Impossible()
        }

        val result = solver.solveForVector(needle)

        return Vector2d(result!!.x!!.toInt(), result.y!!.toInt())
    }
}
