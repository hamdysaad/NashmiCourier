package base.shgardi.basestructure.app_base.attachments.image_from_camera

import android.content.ContentValues
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.provider.MediaStore.Images
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import java.io.BufferedOutputStream
import java.io.File


/**
 * Created by Your name on 2/5/2020.
 */
open class ImageFromCameraSaveGallery : ImageFileFromCamera {


    constructor(
        activity: AppCompatActivity,
        isMulti: Boolean = false,
        onTakePhotoListener: OnSelectImageCamListener? = null
    ) : super(activity, isMulti) {

        this.onTakePhotoListener = onTakePhotoListener
    }


    constructor(
        fragment: Fragment?,
        isMulti: Boolean = false,
        onTakePhotoListener: OnSelectImageCamListener? = null
    ) : super(fragment, isMulti) {
        this.onTakePhotoListener = onTakePhotoListener
    }


    private var onTakePhotoListener: OnSelectImageCamListener? = null


    override fun onActivityResultCallBack(intent: Intent?) {

        val imageBitmap = currentPhotoPath?.let { ImageFileFromCamUtils.getThumbnailBitmap(it) }

        val fullBitmap = BitmapFactory.decodeFile(currentPhotoPath)

        val uri = imageFile?.name?.let { addImageToGallery(it,fullBitmap ) }

        deleteImageFile()

        onTakePhotoListener?.OnTakePhoto(imageBitmap,uri?.path?.let { File(it) }  , uri)

    }




    fun addImageToGallery(
        fileName: String,
        bitmap: Bitmap
    ): Uri? {

        val values = ContentValues()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.put(Images.Media.DATE_TAKEN, System.currentTimeMillis())
        }
        values.put(Images.Media.MIME_TYPE, "image/jpeg")
        values.put(Images.ImageColumns.DISPLAY_NAME, fileName)
        values.put(Images.ImageColumns.TITLE, fileName)

        val uri: Uri? = context?.contentResolver?.insert(
            Images.Media.EXTERNAL_CONTENT_URI,
            values
        )

        uri?.let {
            context?.contentResolver?.openOutputStream(uri)?.let { stream ->
                val oStream =
                    BufferedOutputStream(stream)
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, oStream)
                oStream.close()
            }
        }

        return uri

    }

}