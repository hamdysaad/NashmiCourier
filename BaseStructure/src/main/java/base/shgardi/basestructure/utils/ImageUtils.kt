package base.shgardi.basestructure.utils

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.provider.MediaStore
import android.util.Base64
import android.view.View
import android.webkit.URLUtil
import android.widget.ImageView
import androidx.exifinterface.media.ExifInterface
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.RC_OPEN_GALLERY
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetDialog
import pl.aprilapps.easyphotopicker.EasyImage
import java.io.*
import java.util.*


fun encodeToBase64(
    bitmap: Bitmap,
    compressFormat: Bitmap.CompressFormat = Bitmap.CompressFormat.JPEG,
    quality: Int = 50
): String? {
    val byteArrayOS = ByteArrayOutputStream()
    bitmap.compress(compressFormat, quality, byteArrayOS)
    return Base64.encodeToString(byteArrayOS.toByteArray(), Base64.DEFAULT)
}

fun getSelectedImageFromGallery(activity: Activity, intent: Intent?): Bitmap? {
    val uri = intent!!.data
    var bitmap: Bitmap? = null
    try {
        bitmap = MediaStore.Images.Media.getBitmap(activity.contentResolver, uri)
    } catch (e: IOException) {
        e.printStackTrace()
    }
    return bitmap
}

fun openPickupImageDialog(activity: Activity) {
    //create BottomSheetDialog
    val view = activity.layoutInflater.inflate(R.layout.bottom_sheet_pick_photo, null)
    val dialog = BottomSheetDialog(activity)
    dialog.setContentView(view)

    //init custom_views using dialog.findViewById()
    val galleryView = dialog.findViewById<View>(R.id.view_gallery)
    val cameraView = dialog.findViewById<View>(R.id.view_camera)


    //actions
    galleryView!!.setOnClickListener {
        openGallery(activity)
        dialog.dismiss()
    }
    cameraView!!.setOnClickListener {
        EasyImage.openCameraForImage(activity, 0)
        dialog.dismiss()
    }

    dialog.show()
}

fun openGallery(activity: Activity) {
    val intent = Intent()
    intent.type = "image/*"
    intent.action = Intent.ACTION_GET_CONTENT
    activity.startActivityForResult(Intent.createChooser(intent, "Select Picture"), RC_OPEN_GALLERY)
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

fun setImage(imgPath: String?, imageView: ImageView, context: Context) {

    try {
        if (imgPath.isNullOrEmpty())
            return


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

        Glide.with(context).load(imgFile).into(imageView)

    } catch (e: Exception) {

    }
}

fun File.isImageFile(): Boolean {
    val options = BitmapFactory.Options()
    options.inJustDecodeBounds = true
    val bitmap = BitmapFactory.decodeFile(this.path, options)
    return (options.outWidth != -1 && options.outHeight != -1)
}

fun compressBitmap(context: Context, bitmap: Bitmap?): File? {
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


fun compressFile(context: Context, file: File): File? {
    try {

        val exif = ExifInterface(file)
        val orientation: Int = exif.getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_UNDEFINED
        )


        val bitMap = BitmapFactory.decodeFile(file.path)
        val rotatedBitMap = rotateBitmap(bitMap, orientation)

        return compressBitmap(context, rotatedBitMap)

    } catch (e: Exception) {
        e.printStackTrace()
        return null
    }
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
        val bmRotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        bitmap.recycle()
        bmRotated
    } catch (e: OutOfMemoryError) {
        e.printStackTrace()
        null
    }
}
