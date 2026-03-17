package dev.mitask.betaedit

import com.google.common.math.IntMath.pow
import kotlin.math.abs
import kotlin.math.sqrt
import kotlin.random.Random

fun main() {
//    val x1 = Random.nextInt(0, 10000)
//    val x2 = Random.nextInt(0, 10000)
//    val y1 = Random.nextInt(0, 10000)
//    val y2 = Random.nextInt(0, 10000)
//    val iterations = 100_000_000//_000
//
////    println("$x1, $x2, $y1, $y2")
//
//    println()
//    println("Optimized method:")
//    testTime1(iterations, x1, x2, y1, y2)
//    testTime1(iterations, x1, x2, y1, y2)
//
//    println()
//    println("Euclid method:")
//    testTime2(iterations, x1, x2, y1, y2)
//    testTime2(iterations, x1, x2, y1, y2)
//
//    println()
//    println("Error is around:")
//    val dx = abs(x2 - x1)
//    val dy = abs(y2 - y1)
//    val distance1 = if(dy > dx) (0.41 * dx + 0.942246 * dy) else (0.942246 * dx + 0.41 * dy)
//    val distance2 = sqrt((pow(x2 - x1, 2) + pow(y2 - y1, 2)).toDouble())
//    println(abs(distance2 - distance1)/distance2 * 100)

    println()
    var iterations = 500_000_000//_000
    println("Average error over $iterations runs (Random 2 points each run):")
    var totalError = 0.0
    for (i in 0..<iterations) {
        val x1 = Random.nextInt(0, 10000)
        val x2 = Random.nextInt(0, 10000)
        val y1 = Random.nextInt(0, 10000)
        val y2 = Random.nextInt(0, 10000)

        val dx = abs(x2 - x1)
        val dy = abs(y2 - y1)
        val distance1 = if(dy > dx) (0.41 * dx + 0.942246 * dy) else (0.942246 * dx + 0.41 * dy)
        val distance2 = sqrt((pow(x2 - x1, 2) + pow(y2 - y1, 2)).toDouble())
        if(distance1 == 0.0 || distance2 == 0.0) {
            iterations++
            continue
        }
        totalError += (abs(distance2 - distance1)/distance2 * 100)
    }
    println("~${totalError/iterations}%")
}

fun testTime1(iterations: Int, x1: Int, x2: Int, y1: Int, y2: Int) {
    val startTime = System.nanoTime()

    for (i in 0..<iterations) {
        val dx = abs(x2 - x1)
        val dy = abs(y2 - y1)
        val distance = if(dy > dx) (0.41 * dx + 0.942246 * dy) else (0.942246 * dx + 0.41 * dy) // A2+B2=C2 gave around 2050 while this gave around 1970. Close enough
        val isCloseEnough = distance < 2560
//        println(isCloseEnough)
    }

    val endTime = System.nanoTime()
    val durationInNs = (endTime - startTime)
    val averageTimePerRun = durationInNs.toDouble() / iterations

    println("Total operation time: $durationInNs ns")
    println("Average operation time: $averageTimePerRun ns/op")
}

fun testTime2(iterations: Int, x1: Int, x2: Int, y1: Int, y2: Int) {
    val startTime = System.nanoTime()

    for (i in 0..<iterations) {
        val distance = sqrt((pow(x2 - x1, 2) + pow(y2 - y1, 2)).toDouble())
        val isCloseEnough = distance < 2560
//        println(isCloseEnough)
    }

    val endTime = System.nanoTime()
    val durationInNs = (endTime - startTime)
    val averageTimePerRun = durationInNs.toDouble() / iterations

    println("Total operation time: $durationInNs ns")
    println("Average operation time: $averageTimePerRun ns/op")
}