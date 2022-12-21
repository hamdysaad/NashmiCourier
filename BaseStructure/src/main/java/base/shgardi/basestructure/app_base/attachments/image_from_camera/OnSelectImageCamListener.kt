package base.shgardi.basestructure.app_base.attachments.image_from_camera

import android.graphics.Bitmap
import android.net.Uri
import java.io.File

/**
 * Created by Your name on 2/5/2020.
 */
interface OnSelectImageCamListener {
    fun OnTakePhoto(file1: Bitmap?, file: File?, photoURI: Uri?)
}