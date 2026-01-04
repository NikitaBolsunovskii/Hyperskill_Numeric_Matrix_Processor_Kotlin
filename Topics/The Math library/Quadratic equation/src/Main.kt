import kotlin.math.*

fun main() {
    val a = readln().toDouble()
    val b = readln().toDouble()
    val c = readln().toDouble()

    val discriminant = b * b - 4 * a * c
    println(if (discriminant >= 0) listOf((-b - sqrt(discriminant)) / (2 * a), (-b + sqrt(discriminant)) / (2 * a)).sorted().joinToString(" ") else "No real roots")

}