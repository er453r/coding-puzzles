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
        val newInstructions = mutableListOf<String>()

        input.forEach { instruction ->
            if(instruction.contains("from")){
                val (x, y) = instruction.ints()
                val parts = instruction.split(" ")
                val node = parts[0]
                val from = parts.last()

                newInstructions.add("$from is ${-x},${-y} from $node")
            }

            if(instruction.contains("between")){
                val parts = instruction.split(" ")
                val node = parts[0]
                val a = parts[3]
                val b = parts[5]

                newInstructions.add("$a is jump $b $node")
                newInstructions.add("$b is jump $a $node")
            }
        }

        val instructions = (input + newInstructions).toMutableList()

        val needle = if (input.size > 16) "X" else "SHOVEL"

        val found = mutableMapOf<String, Vector2d>()

        while(instructions.isNotEmpty()){
            val temp = instructions.toMutableList()

            println("Instructions left ${temp.size}")

            temp.forEach { instruction ->
                val parts = instruction.split(" ")

                if(parts[0] in found){
                    instructions.remove(instruction)
                }
                else if(instruction.contains("is at")){
                    val (x, y) = instruction.ints()

                    found[parts[0]] = Vector2d(x,y)

                    instructions.remove(instruction)
                }
                else if(instruction.contains("from")){
                    val (x, y) = instruction.ints()
                    val from = parts.last()

                    if(from in found){
                        found[parts[0]] = found[from]!! + Vector2d(x,y)

                        instructions.remove(instruction)
                    }
                }
                else if(instruction.contains("between")){
                    val a = parts[3]
                    val c = parts[5]

                    if(a in found && c in found){
                        val b = parts[0]
                        val apos = found[a]!!
                        val cpos = found[c]!!
                        val middle = (apos + cpos)
                        found[b] = Vector2d(middle.x / 2,middle.y / 2)

                        instructions.remove(instruction)
                    }
                }
                else if(instruction.contains("jump")){
                    val b = parts[3]
                    val c = parts[4]

                    if(b in found && c in found){
                        val a = parts[0]
                        val bpos = found[b]!!
                        val cpos = found[c]!!
                        val jump = cpos - bpos

                        found[a] = bpos + jump + jump

                        instructions.remove(instruction)
                    }
                }
                else
                    throw Impossible()
            }

            if(needle in found)
                return found[needle]!!

            Thread.sleep(1000)
        }

        return Vector2d(0,0)
    }
}
