package com.mnasat.nashmi.courier.utilis

import android.graphics.Bitmap
import android.util.Base64
import java.io.ByteArrayOutputStream

//add extention function to Bitmap Class
fun Bitmap.toBase64(): String {
    val byteArrayOutputStream = ByteArrayOutputStream()
    this.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream)
    val byteArray = byteArrayOutputStream.toByteArray()
    return Base64.encodeToString(byteArray, Base64.DEFAULT)
}


fun Bitmap.compressSize(w: Int, h: Int): Bitmap {
    return Bitmap.createScaledBitmap(this, w, h, true)

}
