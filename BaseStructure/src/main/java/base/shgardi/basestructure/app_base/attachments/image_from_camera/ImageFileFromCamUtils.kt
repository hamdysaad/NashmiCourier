package base.shgardi.basestructure.app_base.attachments.image_from_camera

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.ThumbnailUtils

object ImageFileFromCamUtils {


    val THUMBSIZE = 200


    @JvmStatic
    fun getThumbnailBitmap(path : String , thumbWidth : Int = THUMBSIZE, thumbHeight : Int = THUMBSIZE): Bitmap? {




        return ThumbnailUtils.extractThumbnail(
            BitmapFactory.decodeFile(path),
            thumbWidth,
            thumbHeight
        )
    }
}