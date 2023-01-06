package base.shgardi.basestructure.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.exifinterface.media.ExifInterface
import timber.log.Timber
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.util.*

object FileUtils {

    private const val COURIER_REGISTRATION_MAX_UPLOADED_IMAGE = 2000

    private const val COURIER_REGISTRATION_MAX_SELECTED_IMAGE = 10000
    fun isValidCourierRegistrationFileSize(image: File): Boolean {
        val originalFileSizeInKB = image.length() / 1024
        return originalFileSizeInKB <= COURIER_REGISTRATION_MAX_SELECTED_IMAGE
    }

    fun prepareCourierRegistrationImage(context: Context, image: File): File {
        return try {
            val originalFileSizeInKB = image.length() / 1024
            Timber.i("compressing file: original file size $originalFileSizeInKB")

            val compressRatio = getCompressRation(image.length() / 1024)
            Timber.i("compressing file: ratio $compressRatio")

            val orientation = getFileOrientation(image)
            val rotatedBitmap = rotateBitmap(BitmapFactory.decodeFile(image.path), orientation)

            val compressedFile = compressBitmapIntoFile(context, rotatedBitmap!!, compressRatio)
            Timber.i("compressing file: compressed file size ${compressedFile.length() / 1024}")
            return compressedFile

        } catch (e: Exception) {
            e.printStackTrace()
            image
        }
    }

    private fun compressBitmapIntoFile(context: Context, bitmap: Bitmap, ratio: Int): File {
        val filesDir: File = context.applicationContext.filesDir
        val imageFile = File(filesDir, "${UUID.randomUUID()}.jpg")

        val os: OutputStream
        try {
            os = FileOutputStream(imageFile)
            bitmap.compress(Bitmap.CompressFormat.JPEG, ratio, os)
            os.flush()
            os.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        Timber.i("compressing file: compressed file size ${imageFile.length().toDouble() / 1024}")
        return imageFile
    }


    private fun getCompressRation(byteCount: Long): Int {
        if (byteCount <= COURIER_REGISTRATION_MAX_UPLOADED_IMAGE) return 100
        val ratio = COURIER_REGISTRATION_MAX_UPLOADED_IMAGE * 100 / byteCount
        return ratio.toInt()
    }

    private fun getFileOrientation(file: File): Int {
        val exif = ExifInterface(file)
        return exif.getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_UNDEFINED
        )
    }

    private fun rotateBitmap(bitmap: Bitmap, orientation: Int): Bitmap? {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_NORMAL -> return bitmap
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.setScale(-1F, 1F)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.setRotate(180F)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> {
                matrix.setRotate(180F)
                matrix.postScale(-1F, 1F)
            }
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.setRotate(90F)
                matrix.postScale(-1F, 1F)
            }
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.setRotate(90F)
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.setRotate(-90F)
                matrix.postScale(-1F, 1F)
            }
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.setRotate(-90F)
            else -> return bitmap
        }
        return try {
            val bmRotated =
                Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            bitmap.recycle()
            bmRotated
        } catch (e: OutOfMemoryError) {
            e.printStackTrace()
            null
        }
    }
}