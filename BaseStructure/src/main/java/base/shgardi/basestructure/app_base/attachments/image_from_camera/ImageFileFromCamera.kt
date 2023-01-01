package base.shgardi.basestructure.app_base.attachments.image_from_camera

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import base.shgardi.basestructure.app_base.attachments.BaseAttachment
import base.shgardi.basestructure.app_base.attachments.image_from_camera.ImageFileFromCamUtils.THUMBSIZE
import java.io.File
import java.io.IOException
import java.lang.Exception
import java.text.SimpleDateFormat
import java.util.*


/**
 * Created by Your name on 2/5/2020.
 */
open class ImageFileFromCamera : BaseAttachment {


    constructor(
        activity: AppCompatActivity,
        isMulti: Boolean = false,
        onTakePhotoListener: OnSelectImageCamListener? = null,
        externalDirPath: String = Environment.DIRECTORY_PICTURES,
        thumbWidth: Int = THUMBSIZE,
        thumbHeight: Int = THUMBSIZE
    ) : super(activity, isMulti) {

        this.thumbWidth = thumbWidth
        this.thumbHeight = thumbHeight

        this.onTakePhotoListener = onTakePhotoListener
        this.externalDirPath = externalDirPath
    }


    constructor(
        fragment: Fragment?,
        isMulti: Boolean = false,
        onTakePhotoListener: OnSelectImageCamListener? = null,
        externalDirPath: String = Environment.DIRECTORY_PICTURES,
        thumbWidth: Int = THUMBSIZE,
        thumbHeight: Int = THUMBSIZE
    ) : super(fragment, isMulti) {

        this.thumbWidth = thumbWidth
        this.thumbHeight = thumbHeight

        this.onTakePhotoListener = onTakePhotoListener
        this.externalDirPath = externalDirPath
    }


    protected var imageFile: File? = null
    protected var photoURI: Uri?  = null
    protected var thumbWidth: Int = THUMBSIZE
    protected var thumbHeight: Int = THUMBSIZE
    protected var externalDirPath: String? = null
    private var onTakePhotoListener: OnSelectImageCamListener? = null

    protected var currentPhotoPath: String? = null


    override fun onActivityResultCallBack(intent: Intent?) {

        val imageBitmap = currentPhotoPath?.let { ImageFileFromCamUtils.getThumbnailBitmap(it) }

        onTakePhotoListener?.OnTakePhoto(imageBitmap, currentPhotoPath?.let { File(it) }, photoURI)
    }

    protected fun deleteImageFile() {
        try {
            currentPhotoPath?.let { File(it).delete() }
        }catch (ex : Exception){ex.printStackTrace()}
    }

    override fun createIntent(): Intent? {

        try {

            val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            // Ensure that there's a camera activity to handle the intent
            if (activity?.packageManager?.let { takePictureIntent.resolveActivity(it) } != null) {
                // Create the File where the photo should go
                var photoFile: File? = null
                try {
                    photoFile = createImageFile()
                } catch (ex: IOException) {
                    // Error occurred while creating the File
                }
                // Continue only if the File was successfully created
                if (photoFile != null) {
                    photoURI = activity?.let {
                        FileProvider.getUriForFile(
                            it,
                            activity?.applicationContext?.packageName.toString() + ".fileprovider",
                            photoFile
                        )
                    }

                    takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI)
                }

                return takePictureIntent
            }

        }catch (ex : Exception){
            ex.printStackTrace()
        }

        return null
    }


    @SuppressLint("SimpleDateFormat")
    @Throws(IOException::class)
    open fun createImageFile(): File? {

        // Create an image file name
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss").format(Date())

        val imageFileName = "JPEG_" + timeStamp + "_"

        //Environment.getExternalStoragePublicDirectory(

        val storageDir: File? = getDir()
        imageFile = File.createTempFile(
            imageFileName,  /* prefix */
            ".jpeg",  /* suffix */
            storageDir /* directory */
        )

        // Save a file: path for use with ACTION_VIEW intents
        currentPhotoPath = imageFile?.absolutePath

        return imageFile
    }

    private fun getDir(): File? {
      return  activity?.getExternalFilesDir(externalDirPath)
    }


    override fun checkPermision(): Boolean {
        return context?.let {
            ContextCompat.checkSelfPermission(
                it,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            )
        } == PackageManager.PERMISSION_GRANTED && super.checkPermision()
    }

}