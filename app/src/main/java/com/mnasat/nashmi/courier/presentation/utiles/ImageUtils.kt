package com.mnasat.nashmi.courier.presentation.utiles

import android.R
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.MediaStore.Images
import android.util.Base64
import android.webkit.URLUtil
import android.widget.ImageView
import androidx.exifinterface.media.ExifInterface
import base.shgardi.basestructure.utils.getRealPathFromURI
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions
import com.bumptech.glide.request.target.CustomTarget
import java.io.*
import java.util.*


fun setImage(imgPath: String?, imageView: ImageView, context: Context, placeHolder: Int? = null) {

    try {
        if (imgPath.isNullOrEmpty())
            return

        val requestOptions = RequestOptions()
        placeHolder?.let { requestOptions.placeholder(it) }
        placeHolder?.let { requestOptions.error(it) }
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

        Glide.with(context).load(imgFile).apply(requestOptions).into(imageView)

    } catch (e: Exception) {

    }
}

fun extractFileFromBitmap(context: Context, bitmap: Bitmap?): File? {
    val filesDir: File = context.applicationContext.filesDir
    val imageFile = File(filesDir, "${UUID.randomUUID()}.jpg")

    val os: OutputStream
    try {
        os = FileOutputStream(imageFile)
        bitmap?.compress(Bitmap.CompressFormat.JPEG, 100, os)
        os.flush()
        os.close()
    } catch (e: Exception) {
    }
    return imageFile
}

fun getFileFromImageView(imagePath: String?, context: Context, callback: (File?) -> Unit) {
    Glide.with(context).asBitmap().load(imagePath).into(object : CustomTarget<Bitmap>() {
        override fun onResourceReady(
            resource: Bitmap,
            transition: com.bumptech.glide.request.transition.Transition<in Bitmap>?
        ) {
            callback(extractFileFromBitmap(context, resource))
        }

        override fun onLoadCleared(placeholder: Drawable?) {

        }

    })
}


fun encodeToBase64(
    bitmap: Bitmap,
    compressFormat: Bitmap.CompressFormat = Bitmap.CompressFormat.JPEG,
    quality: Int = 50,
    dummyValue: String
): String? {
    val byteArrayOS = ByteArrayOutputStream()
    bitmap.compress(compressFormat, quality, byteArrayOS)
    return Base64.encodeToString(byteArrayOS.toByteArray(), Base64.DEFAULT)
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

fun encodeBitmapToBase64(
    bitmap: Bitmap?,
    compressFormat: Bitmap.CompressFormat = Bitmap.CompressFormat.JPEG,
    quality: Int = 50
): String? {
    val byteArrayOS = ByteArrayOutputStream()
    bitmap?.compress(compressFormat, quality, byteArrayOS)
    return Base64.encodeToString(byteArrayOS.toByteArray(), Base64.DEFAULT)
}

fun finalEncodeToBase64(
    bitmap: Bitmap,
    compressFormat: Bitmap.CompressFormat = Bitmap.CompressFormat.JPEG,
    quality: Int = 50
): String? {
    val byteArrayOS = ByteArrayOutputStream()
    bitmap.compress(compressFormat, quality, byteArrayOS)
    return Base64.encodeToString(byteArrayOS.toByteArray(), Base64.DEFAULT)
}

fun encodeToBase64(
    filePath: String,
    compressFormat: Bitmap.CompressFormat = Bitmap.CompressFormat.JPEG,
    quality: Int = 30
): String? {
    try {
        FileInputStream(File(filePath)).use {
            val bitmap = BitmapFactory.decodeStream(it)
            return encodeToBase64(bitmap, compressFormat, quality)
        }

    } catch (e: FileNotFoundException) {
        return null
    } catch (e: OutOfMemoryError) {
        return null
    }
}


/**
 * This method is responsible for solving the rotation issue if exist. Also scale the images to
 * 1024x1024 resolution
 *
 * @param context       The current context
 * @param selectedImage The Image URI
 * @return Bitmap image results
 * @throws IOException
 */
@Throws(IOException::class)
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

/**
 * Calculate an inSampleSize for use in a [BitmapFactory.Options] object when decoding
 * bitmaps using the decode* methods from [BitmapFactory]. This implementation calculates
 * the closest inSampleSize that will result in the final decoded bitmap having a width and
 * height equal to or larger than the requested width and height. This implementation does not
 * ensure a power of 2 is returned for inSampleSize which can be faster when decoding but
 * results in a larger bitmap which isn't as useful for caching purposes.
 *
 * @param options   An options object with out* params already populated (run through a decode*
 * method with inJustDecodeBounds==true
 * @param reqWidth  The requested width of the resulting bitmap
 * @param reqHeight The requested height of the resulting bitmap
 * @return The value to be used for inSampleSize
 */
private fun calculateInSampleSize(
    options: BitmapFactory.Options,
    reqWidth: Int, reqHeight: Int
): Int {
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


/**
 * Rotate an image if required.
 *
 * @param img           The image bitmap
 * @param selectedImage Image URI
 * @return The resulted Bitmap after manipulation
 */
@Throws(IOException::class)
private fun rotateImageIfRequired(context: Context, img: Bitmap, selectedImage: Uri): Bitmap {

    val input = context.contentResolver.openInputStream(selectedImage)
    var ei: androidx.exifinterface.media.ExifInterface
    if (Build.VERSION.SDK_INT > 23)
        ei = androidx.exifinterface.media.ExifInterface(input!!)
    else
        try {
            ei = androidx.exifinterface.media.ExifInterface(
                getRealPathFromURI(
                    context,
                    selectedImage
                )
            )
        } catch (e: IllegalArgumentException) {

            ei = androidx.exifinterface.media.ExifInterface(
                getRealPathFromURI(
                    selectedImage,
                    context
                )!!
            )
        }


    val orientation = ei.getAttributeInt(
        androidx.exifinterface.media.ExifInterface.TAG_ORIENTATION,
        androidx.exifinterface.media.ExifInterface.ORIENTATION_NORMAL
    )

    when (orientation) {
        androidx.exifinterface.media.ExifInterface.ORIENTATION_ROTATE_90 -> return rotateImage(
            img,
            90
        )
        androidx.exifinterface.media.ExifInterface.ORIENTATION_ROTATE_180 -> return rotateImage(
            img,
            180
        )
        androidx.exifinterface.media.ExifInterface.ORIENTATION_ROTATE_270 -> return rotateImage(
            img,
            270
        )
        else -> return img
    }
}

private fun rotateImage(img: Bitmap, degree: Int): Bitmap {
    val matrix = Matrix()
    matrix.postRotate(degree.toFloat())
    val rotatedImg = Bitmap.createBitmap(img, 0, 0, img.width, img.height, matrix, true)
    img.recycle()
    return rotatedImg
}


fun getImageUri(inContext: Context, inImage: Bitmap): Uri {
    val bytes = ByteArrayOutputStream()
    inImage.compress(Bitmap.CompressFormat.JPEG, 100, bytes)
    val path = Images.Media.insertImage(inContext.contentResolver, inImage, "Title", null)
    return Uri.parse(path)
}

fun createFileFromImage(context: Context, bitmap: Bitmap?): File? {
    val filesDir: File = context.applicationContext.filesDir
    val imageFile = File(filesDir, "${UUID.randomUUID()}.jpg")

    val os: OutputStream
    try {
        os = FileOutputStream(imageFile)
        bitmap?.compress(Bitmap.CompressFormat.JPEG, 50, os)
        os.flush()
        os.close()
    } catch (e: Exception) {
    }
    return imageFile
}