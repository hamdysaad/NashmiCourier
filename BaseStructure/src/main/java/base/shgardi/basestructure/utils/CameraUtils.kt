package base.shgardi.basestructure.utils

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract
import android.provider.MediaStore
import com.bumptech.glide.load.resource.bitmap.TransformationUtils.rotateImage
import java.io.IOException
import java.lang.RuntimeException


fun getImageFromGallery(activity: Activity, intent: Intent?): Bitmap {
    val uri = intent!!.data
    return handleSamplingAndRotationBitmap(activity,uri!!)!!
}
fun handleSamplingAndRotationBitmap(context: Context, selectedImage: Uri): Bitmap? {
    val MAX_HEIGHT = 1024
    val MAX_WIDTH = 1024

    // First decode with inJustDecodeBounds=true to check dimensions
    val options = BitmapFactory.Options()
    options.inJustDecodeBounds = true

    var imageStream = context.contentResolver.openInputStream(selectedImage)
    BitmapFactory.decodeStream(imageStream, null, options)
    imageStream!!.close()

    // Calculate inSampleSize
    options.inSampleSize = calculateInSampleSize(options, MAX_WIDTH, MAX_HEIGHT)

    // Decode bitmap with inSampleSize set
    options.inJustDecodeBounds = false
    imageStream = context.contentResolver.openInputStream(selectedImage)
    var img = BitmapFactory.decodeStream(imageStream, null, options)

    try {
        img = rotateImageIfRequired(context, img!!, selectedImage)
    } catch (e: RuntimeException) {
        e.printStackTrace()
    }
    return img
}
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

private fun rotateImageIfRequired(context: Context, img: Bitmap, selectedImage: Uri): Bitmap {

    val input = context.contentResolver.openInputStream(selectedImage)
    var ei: androidx.exifinterface.media.ExifInterface
    if (Build.VERSION.SDK_INT > 23)
        ei = androidx.exifinterface.media.ExifInterface(input!!)
    else
        try {
            ei = androidx.exifinterface.media.ExifInterface(getRealPathFromURI(context, selectedImage))
        } catch (e: IllegalArgumentException) {

            ei = androidx.exifinterface.media.ExifInterface(getRealPathFromURI(selectedImage, context)!!)
        }


    val orientation = ei.getAttributeInt(androidx.exifinterface.media.ExifInterface.TAG_ORIENTATION, androidx.exifinterface.media.ExifInterface.ORIENTATION_NORMAL)

    when (orientation) {
        androidx.exifinterface.media.ExifInterface.ORIENTATION_ROTATE_90 -> return rotateImage(img, 90)
        androidx.exifinterface.media.ExifInterface.ORIENTATION_ROTATE_180 -> return rotateImage(img, 180)
        androidx.exifinterface.media.ExifInterface.ORIENTATION_ROTATE_270 -> return rotateImage(img, 270)
        else -> return img
    }
}

private fun calculateInSampleSize(options: BitmapFactory.Options,
                                  reqWidth: Int, reqHeight: Int): Int {
    // Raw height and width of image
    val height = options.outHeight
    val width = options.outWidth
    var inSampleSize = 1

    if (height > reqHeight || width > reqWidth) {

        // Calculate ratios of height and width to requested height and width
        val heightRatio = Math.round(height.toFloat() / reqHeight.toFloat())
        val widthRatio = Math.round(width.toFloat() / reqWidth.toFloat())

        // Choose the smallest ratio as inSampleSize value, this will guarantee a final image
        // with both dimensions larger than or equal to the requested height and width.
        inSampleSize = if (heightRatio < widthRatio) heightRatio else widthRatio

        // This offers some additional logic in case the image has a strange
        // aspect ratio. For example, a panorama may have a much larger
        // width than height. In these cases the total pixels might still
        // end up being too large to fit comfortably in memory, so we should
        // be more aggressive with sample down the image (=larger inSampleSize).

        val totalPixels = (width * height).toFloat()

        // Anything more than 2x the requested pixels we'll sample down further
        val totalReqPixelsCap = (reqWidth * reqHeight * 2).toFloat()

        while (totalPixels / (inSampleSize * inSampleSize) > totalReqPixelsCap) {
            inSampleSize++
        }
    }
    return inSampleSize
}


/*fun getSelectedImageUriFromGallery(activity: Activity, intent: Intent?): Bitmap {
    val outputBuffer = ByteArrayOutputStream()
    val uri = intent!!.getData()

    if (uri !=null) {
        val bitmapImage = BitmapFactory.decodeStream(
                activity.contentResolver.openInputStream(uri))

    }
    return MediaStore.Images.Media.getBitmap(activity.contentResolver, uri)
}*/


fun getMimeType(context: Context, intent: Intent?): String? {
    var strMimeType: String? = ""
    val uri = intent?.data

    if (uri != null) {
        val cursor = context.contentResolver.query(uri,
            arrayOf(MediaStore.MediaColumns.MIME_TYPE), null, null, null)

        if (cursor != null && cursor.moveToNext()) {
            strMimeType = cursor.getString(0)
        }
    }
    return strMimeType
}