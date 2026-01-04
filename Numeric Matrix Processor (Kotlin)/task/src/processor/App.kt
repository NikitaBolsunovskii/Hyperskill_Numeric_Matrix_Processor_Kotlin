package processor

import processor.Matrix.Companion.readMatrix
import processor.Matrix.Companion.transpositionTypeOf

class App {

    private val menu = mapOf(
        1 to "1. Add matrices",
        2 to "2. Multiply matrix by a constant",
        3 to "3. Multiply matrices",
        4 to "4. Transpose matrix",
        5 to "5. Calculate a determinant",
        6 to "6. Inverse matrix",
        0 to "0. Exit"
    )

    fun run() {
        while (true) {

            listMenu()
            val input = processMenuInput()
            when (input) {
                1 -> processAddition()
                2 -> processScalarMultiplication()
                3 -> processMultiplication()
                4 -> processMatrixTranspositionStart()
                5 -> processDeterminantCalculation()
                6 -> processMatrixInversion()
                0 -> return
                else -> println("Invalid option. Please choose 1, 2, 3 or 0.")
            }

        }
    }


    private fun processMenuInput(): Int {
        while (true) {
            println("Your choice:")
            val input = readln().toIntOrNull()
            if (input == null) {
                println("Invalid input. Please enter a number.")
                continue
            }
            return input
        }
    }

    private fun processAddition() {
        val first = readMatrix("first")
        val second = readMatrix("second")
        try {
            println("The result is:")
            println(first + second)
        } catch (_: IllegalArgumentException) {
            println("The operation cannot be performed.")
        }
    }
    private fun processScalarMultiplication() {
        val matrix = readMatrix()
        println("Enter constant:")
        val scalar = readln().toIntOrNull() ?: return
        println("The result is:")
        println(matrix * scalar)
    }
    private fun processMultiplication() {
        val first = readMatrix("first")
        val second = readMatrix("second")
        try {
            println("The result is:")
            println(first * second)
        } catch (_: IllegalArgumentException) {
            println("The operation cannot be performed.")
        }
    }

    private fun processMatrixTranspositionStart() {
        val transpositionMenu = mapOf(
            1 to "1. Main diagonal",
            2 to "2. Side diagonal",
            3 to "3. Vertical line",
            4 to "4. Horizontal line",
        )
        while (true) {
            transpositionMenu.values.forEach { println(it) }
            when (val input = processMenuInput()) {
                in 1..4 -> processMatrixTransposition(input)
                else -> {
                    println("Invalid option. Please choose 1, 2, 3 or 4.")
                    continue
                }
            }
            break
        }
    }

    /**
     * Processes the transposition of a matrix based on the selected option.
     * The specific transposition type is determined by the option parameter:
     * 1 - Main diagonal transposition
     * 2 - Side diagonal transposition
     * 3 - Vertical line transposition
     * 4 - Horizontal line transposition
     *
     * @param option the transposition type, represented as an integer
     *               (1 for Main diagonal, 2 for Side diagonal,
     *               3 for Vertical line, 4 for Horizontal line)
     */
    private fun processMatrixTransposition(option: Int) {
        val m = readMatrix()
        println("The result is:")
        println(m.transpose(transpositionTypeOf(option)))
    }

    private fun processMatrixInversion() {
        val m = readMatrix()
        println("The result is:")
        try {
            println(m.inverse())
        } catch (_: ArithmeticException) {
            println("This matrix doesn't have an inverse.")
        }
    }

    private fun processDeterminantCalculation() {
        val m = readMatrix()
        println("The result is:")
        println(m.determinant())
    }

    private fun listMenu() {
        menu.values.forEach { println(it) }
    }
}