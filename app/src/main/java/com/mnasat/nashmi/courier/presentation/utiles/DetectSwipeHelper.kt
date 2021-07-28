package com.mnasat.nashmi.courier.ui.supportChat.ui.chatFragment

fun isSwipingLeftOrRight(x1Coordinate: Float, x2Coordinate: Float,y1Coordinate:Float ,y2Coordinate: Float): Boolean{
    val xDiff = x2Coordinate - x1Coordinate
    val yDiff = y2Coordinate - y1Coordinate
    return Math.abs(xDiff) > Math.abs(yDiff)
}