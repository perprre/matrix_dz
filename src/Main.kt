
import kotlin.random.Random
import kotlin.math.abs

open class Matrix(
    val rows: Int,
    val cols: Int,
    protected val data: Array<DoubleArray>
) {
    init {
        require(rows > 0 && cols > 0) {
            "Размеры матрицы должны быть положительными"
        }
        require(data.size == rows && data.all { it.size == cols }) {
            "Неверные размеры матрицы"
        }
    }

    constructor(rows: Int, cols: Int) : this(
        rows,
        cols,
        Array(rows) {
            DoubleArray(cols) { Random.nextDouble(0.0, 10.0) }
        }
    )

    constructor(values: Array<DoubleArray>) : this(
        values.size,
        values.firstOrNull()?.size ?: 0,
        Array(values.size) { values[it].copyOf() }
    )

    operator fun plus(other: Matrix): Matrix {
        require(rows == other.rows && cols == other.cols) {
            "Размеры матриц должны совпадать"
        }

        val result = Array(rows) { i ->
            DoubleArray(cols) { j ->
                data[i][j] + other.data[i][j]
            }
        }

        return Matrix(result)
    }

    operator fun minus(other: Matrix): Matrix {
        require(rows == other.rows && cols == other.cols) {
            "Размеры матриц должны совпадать"
        }

        val result = Array(rows) { i ->
            DoubleArray(cols) { j ->
                data[i][j] - other.data[i][j]
            }
        }

        return Matrix(result)
    }

    operator fun times(other: Matrix): Matrix {
        require(cols == other.rows) {
            "Умножение невозможно"
        }

        val result = Array(rows) { DoubleArray(other.cols) }

        for (i in 0 until rows) {
            for (j in 0 until other.cols) {
                for (k in 0 until cols) {
                    result[i][j] += data[i][k] * other.data[k][j]
                }
            }
        }

        return Matrix(result)
    }

    fun transpose(): Matrix {
        val result = Array(cols) { DoubleArray(rows) }

        for (i in 0 until rows) {
            for (j in 0 until cols) {
                result[j][i] = data[i][j]
            }
        }

        return Matrix(result)
    }

    open fun print() {
        for (i in 0 until rows) {
            println(data[i].joinToString(" ") {
                "%.2f".format(it)
            })
        }
    }
}

class SquareMatrix : Matrix {

    constructor(size: Int) : super(size, size)

    constructor(values: Array<DoubleArray>) : super(values) {
        require(rows == cols) {
            "Матрица должна быть квадратной"
        }
    }

    fun determinant(): Double {
        val a = Array(rows) { data[it].copyOf() }
        var det = 1.0

        for (i in 0 until rows) {
            var maxRow = i

            for (j in i + 1 until rows) {
                if (abs(a[j][i]) > abs(a[maxRow][i])) {
                    maxRow = j
                }
            }

            if (abs(a[maxRow][i]) < 1e-10) {
                return 0.0
            }

            if (maxRow != i) {
                val temp = a[i]
                a[i] = a[maxRow]
                a[maxRow] = temp
                det = -det
            }

            det *= a[i][i]

            for (j in i + 1 until rows) {
                val factor = a[j][i] / a[i][i]

                for (k in i until rows) {
                    a[j][k] -= factor * a[i][k]
                }
            }
        }

        return det
    }

    fun inverse(): SquareMatrix {
        require(abs(determinant()) > 1e-10) {
            "Обратной матрицы не существует"
        }

        val a = Array(rows) { i ->
            DoubleArray(2 * rows) { j ->
                when {
                    j < rows -> data[i][j]
                    j - rows == i -> 1.0
                    else -> 0.0
                }
            }
        }

        for (i in 0 until rows) {
            var maxRow = i

            for (j in i + 1 until rows) {
                if (abs(a[j][i]) > abs(a[maxRow][i])) {
                    maxRow = j
                }
            }

            val temp = a[i]
            a[i] = a[maxRow]
            a[maxRow] = temp

            val divisor = a[i][i]

            for (j in 0 until 2 * rows) {
                a[i][j] /= divisor
            }

            for (j in 0 until rows) {
                if (j != i) {
                    val factor = a[j][i]

                    for (k in 0 until 2 * rows) {
                        a[j][k] -= factor * a[i][k]
                    }
                }
            }
        }

        val result = Array(rows) { i ->
            DoubleArray(rows) { j ->
                a[i][j + rows]
            }
        }

        return SquareMatrix(result)
    }
}

fun main() {
    try {
        println("Введите количество строк первой матрицы:")
        val rows = readln().toInt()

        println("Введите количество столбцов первой матрицы:")
        val cols = readln().toInt()

        val a = Matrix(rows, cols)

        println("Первая матрица:")
        a.print()

        println("Введите количество строк второй матрицы:")
        val rows2 = readln().toInt()

        println("Введите количество столбцов второй матрицы:")
        val cols2 = readln().toInt()

        val b = Matrix(rows2, cols2)

        println("Вторая матрица:")
        b.print()

        println("Сложение:")
        if (rows == rows2 && cols == cols2) {
            (a + b).print()
        } else {
            println("Сложение невозможно")
        }

        println("Вычитание:")
        if (rows == rows2 && cols == cols2) {
            (a - b).print()
        } else {
            println("Вычитание невозможно")
        }

        println("Умножение:")
        if (cols == rows2) {
            (a * b).print()
        } else {
            println("Умножение невозможно")
        }

        println("Транспонированная первая матрица:")
        a.transpose().print()

        println("Введите размер квадратной матрицы:")
        val n = readln().toInt()

        val square = SquareMatrix(n)

        println("Квадратная матрица:")
        square.print()

        println("Определитель: ${square.determinant()}")

        println("Обратная матрица:")
        square.inverse().print()

    } catch (e: NumberFormatException) {
        println("Введите целое число")
    } catch (e: IllegalArgumentException) {
        println("Неверные размеры матрицы или операция невозможна")
    }
}
