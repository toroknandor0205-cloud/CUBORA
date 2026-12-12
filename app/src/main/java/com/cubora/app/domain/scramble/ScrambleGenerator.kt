package com.cubora.app.domain.scramble

import kotlin.random.Random

object ScrambleGenerator {

    private val faces = listOf("R", "L", "U", "D", "F", "B")
    private val modifiers = listOf("", "'", "2")

    /**
     * Generates a reasonable random-move scramble for 3x3.
     * For production quality random-state, a full cube solver would be used later.
     * This produces WCA-length (18-22) legal move sequences with no consecutive same-face moves.
     */
    fun generate3x3(length: Int = 20): String {
        val moves = mutableListOf<String>()
        var lastFace: String? = null
        var lastAxis: Char? = null

        repeat(length) {
            var face: String
            var axis: Char
            do {
                face = faces.random()
                axis = face[0]
            } while (face == lastFace || (axis == lastAxis && moves.size > 1 && moves.last().startsWith(opposite(face))))

            val mod = modifiers.random()
            moves.add("$face$mod")
            lastFace = face
            lastAxis = axis
        }
        return moves.joinToString(" ")
    }

    fun generate2x2(length: Int = 10): String {
        val faces2 = listOf("R", "U", "F")
        val moves = mutableListOf<String>()
        var lastFace: String? = null
        repeat(length) {
            var face: String
            do {
                face = faces2.random()
            } while (face == lastFace)
            moves.add("$face${modifiers.random()}")
            lastFace = face
        }
        return moves.joinToString(" ")
    }

    fun generate(puzzle: String = "333"): String {
        return when (puzzle) {
            "222" -> generate2x2()
            "333" -> generate3x3()
            else -> generate3x3()
        }
    }

    private fun opposite(face: String): String = when (face) {
        "R" -> "L"
        "L" -> "R"
        "U" -> "D"
        "D" -> "U"
        "F" -> "B"
        "B" -> "F"
        else -> face
    }
}
