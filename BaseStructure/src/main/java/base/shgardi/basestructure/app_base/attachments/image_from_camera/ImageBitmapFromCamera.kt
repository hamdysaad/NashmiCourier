package base.shgardi.basestructure.app_base.attachments.image_from_camera

import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Environment
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment


class ImageBitmapFromCamera : ImageFileFromCamera {


    private var onTakePhotoListener: OnTakeBitmapPhotoListener? = null

    constructor(
        activity: AppCompatActivity,
        isMulti: Boolean = false,
        onTakePhotoListener: OnTakeBitmapPhotoListener? = null,
        externalDirPath: String = Environment.DIRECTORY_PICTURES

    ) : super(activity, isMulti, null, externalDirPath){

        this.onTakePhotoListener = onTakePhotoListener
    }


    constructor(
        fragment: Fragment?,
        isMulti: Boolean = false,
        onTakePhotoListener: OnTakeBitmapPhotoListener? = null,
        externalDirPath: String = Environment.DIRECTORY_PICTURES
    ) : super(fragment, isMulti, null, externalDirPath){

        this.onTakePhotoListener = onTakePhotoListener
    }

    override fun onActivityResultCallBack(intent: Intent?) {
        val bitmap = BitmapFactory.decodeFile(currentPhotoPath)
        onTakePhotoListener?.OnTakePhoto(bitmap)
        deleteImageFile()


//        super.onActivityResultCallBack(intent)
//
//        val imageBitmap = intent?.extras?.get("data") as Bitmap
//        onTakePhotoListener?.OnTakePhoto(imageBitmap)
    }

}