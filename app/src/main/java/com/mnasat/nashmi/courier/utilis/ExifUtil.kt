package com.mnasat.nashmi.courier.utilis

import android.graphics.Bitmap
import android.graphics.Matrix
import android.os.Build
import java.io.IOException
import java.lang.reflect.InvocationTargetException
import android.graphics.BitmapFactory
import android.provider.MediaStore
import android.provider.DocumentsContract
import android.annotation.SuppressLint
import android.content.Context
import android.net.Uri

/*


fun rotateBitmap(src: String, bitmap: Bitmap): Bitmap {
    try {
        val orientation = getExifOrientation(src)

        if (orientation == 1) {
            return bitmap
        }

        val matrix = Matrix()
        when (orientation) {
            2 -> matrix.setScale(-1f, 1f)
            3 -> matrix.setRotate(180f)
            4 -> {
                matrix.setRotate(180f)
                matrix.postScale(-1f, 1f)
            }
            5 -> {
                matrix.setRotate(90f)
                matrix.postScale(-1f, 1f)
            }
            6 -> matrix.setRotate(90f)
            7 -> {
                matrix.setRotate(-90f)
                matrix.postScale(-1f, 1f)
            }
            8 -> matrix.setRotate(-90f)
            else -> return bitmap
        }

        try {
            val oriented = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true)
            bitmap.recycle()
            return oriented
        } catch (e: OutOfMemoryError) {
            e.printStackTrace()
            return bitmap
        }

    } catch (e: IOException) {
        e.printStackTrace()
    }

    return bitmap
}

@Throws(IOException::class)
private fun getExifOrientation(src: String): Int {
    var orientation = 1

    try {
        */
/**
 * if your are targeting only api level >= 5
 * ExifInterface exif = new ExifInterface(src);
 * orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, 1);
 *//*

        if (Build.VERSION.SDK_INT >= 21) {
            val exifClass = Class.forName("android.media.ExifInterface")
            val exifConstructor = exifClass.getConstructor(*arrayOf<Class<*>>(String::class.java))
            val exifInstance = exifConstructor.newInstance(arrayOf<Any>(src))
            val getAttributeInt = exifClass.getMethod("getAttributeInt", *arrayOf<Class<*>>(String::class.java, Int::class.javaPrimitiveType!!))
            val tagOrientationField = exifClass.getField("TAG_ORIENTATION")
            val tagOrientation = tagOrientationField.get(null) as String
            orientation = getAttributeInt.invoke(exifInstance, arrayOf(tagOrientation, 1)) as Int
        }
    } catch (e: ClassNotFoundException) {
        e.printStackTrace()
    } catch (e: SecurityException) {
        e.printStackTrace()
    } catch (e: NoSuchMethodException) {
        e.printStackTrace()
    } catch (e: IllegalArgumentException) {
        e.printStackTrace()
    } catch (e: InstantiationException) {
        e.printStackTrace()
    } catch (e: IllegalAccessException) {
        e.printStackTrace()
    } catch (e: InvocationTargetException) {
        e.printStackTrace()
    } catch (e: NoSuchFieldException) {
        e.printStackTrace()
    }

    return orientation
}


fun decodeFile(filePath: String) :Bitmap {

    // Decode image size
    val o = BitmapFactory.Options()
    o.inJustDecodeBounds = true
    BitmapFactory.decodeFile(filePath, o)

    // The new size we want to scale to
    val REQUIRED_SIZE = 1024

    // Find the correct scale value. It should be the power of 2.
    var width_tmp = o.outWidth
    var height_tmp = o.outHeight
    var scale = 1
    while (true) {
        if (width_tmp < REQUIRED_SIZE && height_tmp < REQUIRED_SIZE)
            break
        width_tmp /= 2
        height_tmp /= 2
        scale *= 2
    }

    // Decode with inSampleSize
    val o2 = BitmapFactory.Options()
    o2.inSampleSize = scale
    val b1 = BitmapFactory.decodeFile(filePath, o2)
    val b = rotateBitmap(filePath, b1)

    return b
    // image.setImageBitmap(bitmap);
}



*/


@SuppressLint("NewApi")
//API 19 and above
fun getRealPathFromURI(context: Context, uri: Uri): String {
    var filePath = ""
//    try {
        val wholeID = DocumentsContract.getDocumentId(uri)

        // Split at colon, use second item in the array
        val id = wholeID.split(":".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()[1]

        val column = arrayOf(MediaStore.Images.Media.DATA)

        // where id is equal to
        val sel = MediaStore.Images.Media._ID + "=?"
        val cursor = context.getContentResolver().query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                column, sel, arrayOf(id), null)

        val columnIndex = cursor?.getColumnIndex(column[0])

        if (cursor!!.moveToFirst()) {
            filePath = cursor!!.getString(columnIndex!!)
        }
        cursor.close()
   /* } catch (e: IllegalArgumentException) {
        e.printStackTrace()
    }*/

    return filePath

}


 fun getRealPathFromURI(contentURI: Uri, context: Context): String? {
    var result: String = ""
    val cursor = context.contentResolver.query(contentURI, null, null, null, null)
    if (cursor == null) { // Source is Dropbox or other similar local file path
        result = contentURI.path!!
    } else {
        cursor!!.moveToFirst()
        val idx = cursor!!.getColumnIndex(MediaStore.Images.ImageColumns.DATA)
        result = cursor!!.getString(idx)
        cursor!!.close()
    }
    return result
}