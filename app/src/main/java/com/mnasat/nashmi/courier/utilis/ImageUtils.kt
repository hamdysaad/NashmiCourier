package com.mnasat.nashmi.courier.utilis

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.util.Base64
import android.webkit.URLUtil
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.squareup.picasso.Picasso
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileNotFoundException


fun setImage(imgPath: String, imageView: ImageView, context: Context) {

    if (imgPath == "") {
        return
    }

    if (URLUtil.isValidUrl(imgPath)) {
        Glide.with(context).load(imgPath).into(imageView)
        return
    }

    val imgFile = File(imgPath)
    if (!imgFile.isFile) {
        return
    }

    if (!imgFile.exists()) {
        return
    }

    if (!imgFile.isImageFile()) {
        return
    }

    Picasso.with(context).load(imgFile).fit().into(imageView)

}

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

fun File.isImageFile(): Boolean {
    val options = BitmapFactory.Options()
    options.inJustDecodeBounds = true
    val bitmap = BitmapFactory.decodeFile(this.path, options)
    return (options.outWidth != -1 && options.outHeight != -1)
}
fun encodeBitmapToBase64(bitmap: Bitmap, compressFormat: Bitmap.CompressFormat = Bitmap.CompressFormat.JPEG, quality: Int = 100): String? {
    val byteArrayOS = ByteArrayOutputStream()
    bitmap.compress(compressFormat, quality, byteArrayOS)
    return Base64.encodeToString(byteArrayOS.toByteArray(), Base64.DEFAULT)
}

fun encodeToBase64(filePath: String, compressFormat: Bitmap.CompressFormat = Bitmap.CompressFormat.JPEG, quality: Int = 100): String? {
    try {
        FileInputStream(File(filePath)).use {
            val bitmap = BitmapFactory.decodeStream(it)
            return encodeToBase64(bitmap, compressFormat, quality)
        }

    } catch (e: FileNotFoundException) {
        return null
    }
}


fun rotateBitmapImage(image :Bitmap,width : Int,height :Int,degree : Float):Bitmap{
    val matrix = Matrix()
    matrix.postRotate(degree)
    val scaledBitmap = Bitmap.createScaledBitmap(image, width, height, true)
    val rotatedBitmap = Bitmap.createBitmap(scaledBitmap, 0, 0, scaledBitmap.width, scaledBitmap.height, matrix, true)

    return rotatedBitmap
}
