package processor

class Matrix private constructor(
    val rows: Int,
    val cols: Int,
    private val data: Array<DoubleArray>
) {

    operator fun plus(other: Matrix): Matrix {
        require(rows == other.rows && cols == other.cols) {
            "Matrices must have the same dimensions for addition"
        }

        val result = Array(rows) { r ->
            DoubleArray(cols) { c ->
                data[r][c] + other.data[r][c]
            }
        }

        return Matrix(rows, cols, result)
    }

    operator fun times(scalar: Int): Matrix {
        val result = Array(rows) { r ->
            DoubleArray(cols) { c ->
                data[r][c] * scalar
            }
        }
        return Matrix(rows, cols, result)
    }

    operator fun times(other: Matrix): Matrix {
        require(cols == other.rows) {
            "First matrix must have the same number of columns as the second matrix's rows"
        }
        val result = Array(rows) { rowIndex ->
            DoubleArray(other.cols) { colIndex ->
                (0 until cols).sumOf { data[rowIndex][it] * other[it][colIndex] }
            }
        }
        return Matrix(rows, other.cols, result)
    }

    operator fun get(row: Int): DoubleArray =
        data[row]

    override fun toString(): String = data.joinToString("\n") { row -> row.joinToString(" ") }
    
    fun transpose(option: TranspositionType): Matrix {
        return when (option) {
            TranspositionType.MAIN_DIAGONAL -> {
                val result = Array(cols) { colIndex ->
                    DoubleArray(rows) { rowIndex ->
                        data[rowIndex][colIndex]
                    }
                }
                Matrix(cols, rows, result)
            }
            TranspositionType.SIDE_DIAGONAL -> {
                val result = Array(cols) { colIndex ->
                    DoubleArray(rows) { rowIndex ->
                        data[rows - rowIndex - 1][cols - colIndex - 1]
                    }
                }
                Matrix(cols, rows, result)
            }
            TranspositionType.VERTICAL_LINE -> {
                val result = Array(rows) { rowIndex ->
                    DoubleArray(cols) { colIndex ->
                        data[rowIndex][cols - colIndex - 1]
                    }
                }
                Matrix(cols, rows, result)
            }
            TranspositionType.HORIZONTAL_LINE -> {
                val result = Array(rows) { rowIndex ->
                    DoubleArray(cols) { colIndex ->
                        data[rows - rowIndex - 1][colIndex]
                    }
                }
                Matrix(cols, rows, result)
            }
        }
    }

    fun determinant(): Double {
        require(rows == cols) {
            "Matrix must be square to calculate determinant."
        }

        val n = rows
        val m = Array(n) { data[it].clone() }

        var sign = 1

        for (i in 0 until n) {

            // Partial pivoting
            var pivot = i
            for (r in i until n) {
                if (kotlin.math.abs(m[r][i]) > kotlin.math.abs(m[pivot][i])) {
                    pivot = r
                }
            }

            // Zero pivot → determinant is zero
            if (kotlin.math.abs(m[pivot][i]) < 1e-12) {
                return 0.0
            }

            // Swap rows if needed
            if (pivot != i) {
                val tmp = m[i]
                m[i] = m[pivot]
                m[pivot] = tmp
                sign *= -1
            }

            // Eliminate below (NO normalization)
            for (r in i + 1 until n) {
                val factor = m[r][i] / m[i][i]
                for (c in i until n) {
                    m[r][c] -= factor * m[i][c]
                }
            }
        }

        // Determinant = product of diagonal * sign
        var det = sign.toDouble()
        for (i in 0 until n) {
            det *= m[i][i]
        }

        return det
    }

    fun inverse(): Matrix {
        require(rows == cols) {
            "Matrix must be square to be invertible."
        }

        val n = rows
        val eps = 1e-12

        // Create augmented matrix [A | I]
        val aug = Array(n) { i ->
            DoubleArray(2 * n) { j ->
                when {
                    j < n -> data[i][j]
                    j - n == i -> 1.0
                    else -> 0.0
                }
            }
        }

        // Gauss–Jordan elimination
        for (i in 0 until n) {

            // Find pivot
            var pivot = i
            for (r in i until n) {
                if (kotlin.math.abs(aug[r][i]) > kotlin.math.abs(aug[pivot][i])) {
                    pivot = r
                }
            }

            // Singular matrix
            if (kotlin.math.abs(aug[pivot][i]) < eps) {
                throw ArithmeticException("Matrix is singular and cannot be inverted.")
            }

            // Swap rows
            if (pivot != i) {
                val tmp = aug[i]
                aug[i] = aug[pivot]
                aug[pivot] = tmp
            }

            // Normalize pivot row
            val pivotValue = aug[i][i]
            for (j in 0 until 2 * n) {
                aug[i][j] /= pivotValue
            }

            // Eliminate other rows
            for (r in 0 until n) {
                if (r == i) continue
                val factor = aug[r][i]
                for (c in 0 until 2 * n) {
                    aug[r][c] -= factor * aug[i][c]
                }
            }
        }

        // Extract inverse from augmented matrix
        val inv = Array(n) { i ->
            DoubleArray(n) { j ->
                aug[i][j + n]
            }
        }

        return Matrix(n, n, inv)
    }

    enum class TranspositionType {
        MAIN_DIAGONAL, SIDE_DIAGONAL, VERTICAL_LINE, HORIZONTAL_LINE
    }
    
    // ----------------- DSL --------------------

    companion object {
        fun build(
            rows: Int,
            cols: Int,
            block: Builder.() -> Unit
        ): Matrix =
            Builder(rows, cols)
                .apply(block)
                .build()
        fun readMatrix(messageName: String = "a"): Matrix {
            println("Enter size of $messageName matrix:")
            val (rows, cols) = readln().split(" ").filter { it.isNotEmpty() }.map { it.toInt() }
            println("Enter $messageName matrix:")
            return Matrix.build(rows, cols) {
                repeat(rows) {
                    row(*readln().split(" ").filter { it.isNotEmpty() }.map { it.toDouble() }.toDoubleArray())
                }
            }
        }
        
        fun transpositionTypeOf(option: Int): TranspositionType = when (option) {
            1 -> TranspositionType.MAIN_DIAGONAL
            2 -> TranspositionType.SIDE_DIAGONAL
            3 -> TranspositionType.VERTICAL_LINE
            4 -> TranspositionType.HORIZONTAL_LINE
            else -> throw IllegalArgumentException("Invalid option")
        }
        
    }

    @DslMarker
    annotation class MatrixDsl

    @MatrixDsl
    class Builder internal constructor (
        private val rows: Int,
        private val cols: Int
    ) {
        private val data = mutableListOf<DoubleArray>()

        fun row(vararg values: Double) {
            require(values.size == cols) {
                "Expected $cols values, got ${values.size}"
            }
            require(data.size < rows) {
                "Too many rows defined"
            }

            data += values.copyOf()
        }

        fun row(vararg values: Int) {
            require(values.size == cols) {
                "Expected $cols values, got ${values.size}"
            }
            require(data.size < rows) {
                "Too many rows defined"
            }

            data += values.map { it.toDouble() }.toDoubleArray()
        }

        fun build(): Matrix {
            require(data.size == rows) {
                "Expected $rows rows, got ${data.size}"
            }

            return Matrix(
                rows,
                cols,
                data.map { it.copyOf() }.toTypedArray()
            )
        }

    }
}