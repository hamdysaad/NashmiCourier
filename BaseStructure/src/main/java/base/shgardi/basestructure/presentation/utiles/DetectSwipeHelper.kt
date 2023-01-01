package base.shgardi.basestructure.presentation.utiles

import kotlin.math.abs

fun isSwipingLeftOrRight(x1Coordinate: Float, x2Coordinate: Float): Boolean{
     val MIN_DISTANCE = 150

    val xDiff = x2Coordinate - x1Coordinate
    return abs(xDiff) > MIN_DISTANCE
}