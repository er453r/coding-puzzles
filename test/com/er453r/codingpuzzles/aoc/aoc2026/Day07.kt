package com.er453r.codingpuzzles.aoc.aoc2026

import com.er453r.codingpuzzles.aoc.AoCTestBase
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
    puzzleTarget2 = null,
) {
    fun fixFor(fixNode:String, instructions:Map<String,String>):Map<String,String> {
        val newInstructions = mutableMapOf<String,String>()
        val instructionsToRemove = mutableSetOf<String>()

        println("Fixing $fixNode")

        val instructionsToFix = instructions.filter { it.value.split(" ").contains(fixNode) }

        println("Found ${instructionsToFix.size} instructions to fix")

        println(instructions["KRHNWN"])

        instructionsToFix.forEach { (node, instruction) ->
            println("Found in $node $instruction")

            if(instruction.contains("from")){
                val (x, y) = instruction.ints()
                val from = instruction.split(" ").last()

                if(from !in instructions) {
                    newInstructions[from] = "is ${-x},${-y} from $node"
                    instructionsToRemove.add(node)
                }
            }
            else if(instruction.contains("between $fixNode")){
                val parts = instruction.split(" ")

                newInstructions[fixNode] = "is jump ${parts[4]} $node"
                instructionsToRemove.add(node)
            }
            else
                println("Do not know how to fix :/")
        }

        return instructions + newInstructions - instructionsToRemove
    }

    fun find(node:String, originalInstructions:Map<String,String>):Vector2d {
        println("Finding $node")

        var instructions = originalInstructions

        if(node !in instructions)
            instructions = fixFor(node, instructions)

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
        else if(instruction.contains("jump")){
            val parts = instruction.split(" ")
            val a = find(parts[2], instructions - node)
            val b = find(parts[3], instructions - node)

            val jump = b -a

            return a + jump + jump
        }
        else
            throw Impossible()
    }

    override fun part1(input: List<String>): Vector2d {
        val instructions = input.map { it.split(" ") }.associate { it[0] to it.drop(1).joinToString(" ") }

        return find("SHOVEL", instructions)
    }

    override fun part2(input: List<String>): Vector2d {
        val instructions = input.map { it.split(" ") }.associate { it[0] to it.drop(1).joinToString(" ") }

        val needle = if (input.size > 16) "X" else "SHOVEL"

        return find(needle, instructions)
    }
}
