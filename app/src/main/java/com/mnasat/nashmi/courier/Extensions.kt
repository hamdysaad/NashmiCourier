package com.mnasat.nashmi.courier

import android.view.View
import timber.log.Timber
import java.util.*
import kotlin.math.roundToInt


fun Double.to2DigitString(): String {

    return try {

        Timber.e("Double.to2DigitString()")
        if(isHasDecimal(this.toString())){
            String.format(Locale.ENGLISH ,  "%.2f" , this )
        }else
            this.toString()

    }catch (ex : Exception){
        "0.0"
    }
}

fun Double.to2DigitDouble(): Double {
    return try {
        Timber.e("Double.to2DigitDouble() $this")

        if(isHasDecimal(this.toString())){
            String.format(Locale.ENGLISH ,  "%.2f" , this ).toDouble()
        }else
            this


    }catch (ex : Exception){
        0.0
    }
}



fun Double.to2DigitFloat(): Float {
    return try {
        Timber.e("Double.to2DigitFloat()")

        if(isHasDecimal(this.toString())){
            String.format(Locale.ENGLISH ,  "%.2f" , this ).toFloat()
        }else
            this.toFloat()

    }catch (ex : Exception){
        0f
    }
}

fun Double.to1DigitFloat(): Float {
    return try {
        Timber.e("Double.to1DigitFloat()")

        if(isHasDecimal(this.toString())){
            String.format(Locale.ENGLISH ,  "%.1f" , this ).toFloat()
        }else
            this.toFloat()

    }catch (ex : Exception){
        0f
    }
}



fun Float.to2DigitString(): String{

    return try {
        Timber.e("Float.to2DigitString()")

        if(isHasDecimal(this.toString())){
            String.format(Locale.ENGLISH ,  "%.2f" , this )
        }else
            this.toString()

    }catch (ex : Exception){
        "0.0"
    }
}


fun Float.to2DigitFloat(): Float {

    return try {

        Timber.e("Float.to2DigitFloat()")

        if(isHasDecimal(this.toString())){
            String.format(Locale.ENGLISH ,  "%.2f" , this ).toFloat()
        }else
            this


    }catch (ex : Exception){
        0f
    }
}

fun Float.toPercentageStr() = this.toDouble().times(100).roundToInt().toString().plus("%")


fun Float.to2DigitDouble(): Double {

    return try {

        Timber.e("Float.to2DigitDouble()")

        if(isHasDecimal(this.toString())){
            String.format(Locale.ENGLISH ,  "%.2f" , this ).toDouble()
        }else
            this.toDouble()


    }catch (ex : Exception){
        0.0
    }
}

fun String.to2DigitString(): String {
    return try {
        Timber.e("String.to2DigitString()")

        if(isHasDecimal(this.toString())){
            String.format(Locale.ENGLISH ,  "%.2f" , this.toFloat() )
        }else
            this


    }catch (ex : Exception){
        "0.0"
    }
}

fun Double.to1DigitString(): String {

    return try {
        Timber.e("Double.to1DigitString()")

        if(isHasDecimal(this.toString())){
            String.format(Locale.ENGLISH ,  "%.1f" , this )
        }else
            this.toString()

    }catch (ex : Exception){
        "0.0"
    }
}

fun isHasDecimal(n: String) : Boolean {


    return (n.toFloat().rem(1) > 0.0).let {
        Timber.e("factor10 n.toFloat().rem(1) : ${n.toFloat().rem(1)}")
        Timber.e("factor10 n : $n , it : $it")
        it
    }

//    return (n.toDouble() % 10.0 == 0.0).let {
//        Timber.e("factor10 n : $n , it : $it")
//        it
//    }
}

fun View.visible() {
    visibility = View.VISIBLE
}

fun View.invisible() {
    visibility = View.INVISIBLE
}

fun View.gone() {
    visibility = View.GONE
}

infix fun View.visibleIf(boolean: Boolean) {
    visibility = if (boolean) View.VISIBLE else View.GONE
}
