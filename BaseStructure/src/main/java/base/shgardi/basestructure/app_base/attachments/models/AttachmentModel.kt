package base.shgardi.basestructure.app_base.attachments.models

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import java.io.ByteArrayOutputStream
import java.io.File

data class AttachmentModel(val file: File? = null) {

    val fileUri: Uri?
        get() = try { Uri.parse(file?.absolutePath) }catch (ex:Exception) {null}

    val filePath: String?
        get() = file?.absolutePath

    fun toBitmap() : Bitmap?{
        return toBitmap(filePath)
    }

    fun toBase64(compressFormat: Bitmap.CompressFormat = Bitmap.CompressFormat.JPEG, quality: Int = 50): String? {
        return toBase64(filePath , compressFormat, quality)
    }


    companion object{


        fun toBitmap(filePath : String?) : Bitmap?{
            return BitmapFactory.decodeFile(filePath)
        }
        fun toBase64(filePath : String? , compressFormat: Bitmap.CompressFormat = Bitmap.CompressFormat.JPEG, quality: Int = 50) : String? {
           return toBitmap(filePath)?.let { encodeToBase64(it , compressFormat,quality) }
        }

        fun encodeToBase64(bitmap: Bitmap, compressFormat: Bitmap.CompressFormat = Bitmap.CompressFormat.JPEG, quality: Int = 50): String? {
            val byteArrayOS = ByteArrayOutputStream()
            bitmap.compress(compressFormat, quality, byteArrayOS)
            return Base64.encodeToString(byteArrayOS.toByteArray(), Base64.DEFAULT)
        }
    }


}