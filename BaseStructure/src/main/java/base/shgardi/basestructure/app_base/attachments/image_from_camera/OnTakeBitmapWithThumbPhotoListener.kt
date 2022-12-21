package base.shgardi.basestructure.app_base.attachments.image_from_camera

import android.graphics.Bitmap

interface OnTakeBitmapWithThumbPhotoListener {

    fun OnTakePhoto(image: Bitmap? , imageThumb: Bitmap?)
}