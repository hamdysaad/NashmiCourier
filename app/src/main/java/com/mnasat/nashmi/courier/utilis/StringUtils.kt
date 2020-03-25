package com.mnasat.nashmi.courier.utilis

fun replaceCommaAndRemoveDuplication(text : String):String{
    var modifiedText = ""

    if (text.contains(",")) {
        modifiedText = modifiedText.replace(",", ".", true)
        val charArr  = modifiedText.split(".")
        var secondHalfString = charArr[1]
        secondHalfString = secondHalfString.replace(".","")
        modifiedText = charArr[0]+secondHalfString
    }

    return modifiedText
}