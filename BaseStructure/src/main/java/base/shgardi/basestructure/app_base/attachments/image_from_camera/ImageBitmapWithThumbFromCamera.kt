package base.shgardi.basestructure.app_base.attachments.image_from_camera

import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Environment
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment


class ImageBitmapWithThumbFromCamera : ImageFileFromCamera {


    private var onTakePhotoListener: OnTakeBitmapWithThumbPhotoListener? = null

    constructor(
        activity: AppCompatActivity,
        isMulti: Boolean = false,
        onTakePhotoListener: OnTakeBitmapWithThumbPhotoListener? = null,
        externalDirPath: String = Environment.DIRECTORY_PICTURES,
        thumbWidth: Int = ImageFileFromCamUtils.THUMBSIZE,
        thumbHeight: Int = ImageFileFromCamUtils.THUMBSIZE
    ) : super(activity, isMulti, null, externalDirPath, thumbWidth, thumbHeight){

        this.onTakePhotoListener = onTakePhotoListener
    }


    constructor(
        fragment: Fragment?,
        isMulti: Boolean = false,
        onTakePhotoListener: OnTakeBitmapWithThumbPhotoListener? = null,
        externalDirPath: String = Environment.DIRECTORY_PICTURES,
        thumbWidth: Int = ImageFileFromCamUtils.THUMBSIZE,
        thumbHeight: Int = ImageFileFromCamUtils.THUMBSIZE
    ) : super(fragment, isMulti, null, externalDirPath, thumbWidth, thumbHeight){

        this.onTakePhotoListener = onTakePhotoListener
    }

    override fun onActivityResultCallBack(intent: Intent?) {
        val bitmap = BitmapFactory.decodeFile(currentPhotoPath)

        val imageThumb = currentPhotoPath?.let { ImageFileFromCamUtils.getThumbnailBitmap(it , thumbWidth , thumbHeight) }

        onTakePhotoListener?.OnTakePhoto(bitmap , imageThumb)

        deleteImageFile()

    }

}