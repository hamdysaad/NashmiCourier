package com.mnasat.nashmi.courier.utilis

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.support.design.widget.BottomSheetDialog
import android.view.View
import com.mnasat.nashmi.courier.R
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

private var mCurrentPhotoPath: String = ""


fun openGallery(activity: Activity) {
    val intent = Intent()
    intent.type = "image/*"
    intent.action = Intent.ACTION_GET_CONTENT
    activity.startActivityForResult(Intent.createChooser(intent, "Select Picture"), RC_OPEN_GALLERY)
}

fun openPickupImageDialog(activity: Activity) {
    //create BottomSheetDialog
    val view = activity.layoutInflater.inflate(R.layout.bottom_sheet_pick_photo, null)
    val dialog = BottomSheetDialog(activity)
    dialog.setContentView(view)

    //init views using dialog.findViewById()
    val galleryView = dialog.findViewById<View>(R.id.view_gallery)
    val cameraView = dialog.findViewById<View>(R.id.view_camera)


    //actions
    galleryView!!.setOnClickListener {
        openGallery(activity)
        dialog.hide()
    }
    cameraView!!.setOnClickListener {
        openCamera(activity)
        dialog.hide()
    }

    dialog.show()
}

fun getCapturedImageFromCamera(activity: Activity): Bitmap {
    return MediaStore.Images.Media.getBitmap(activity.contentResolver, Uri.parse(mCurrentPhotoPath))
}

fun getSelectedImageFromGallery(activity: Activity, intent: Intent?): Bitmap {
    val uri = intent!!.getData()
    return MediaStore.Images.Media.getBitmap(activity.contentResolver, uri)
}


private fun createImageFile(): File {
    // Create an image file name
    val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss").format(Date())
    val imageFileName = "JPEG_" + timeStamp + "_"
    val storageDir = Environment.getExternalStoragePublicDirectory(
            Environment.DIRECTORY_PICTURES)
    val image = File.createTempFile(
            imageFileName, // prefix
            ".jpg", // suffix
            storageDir      // directory
    )

    // Save a file: path for use with ACTION_VIEW intents
    mCurrentPhotoPath = "file:" + image.absolutePath
    return image
}

fun openCamera(activity: Activity) {
    val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
    if (cameraIntent.resolveActivity(activity.packageManager) != null) {
        // Create the File where the photo should go
        var photoFile: File? = null
        try {
            photoFile = createImageFile()
        } catch (ex: IOException) {
            // Error occurred while creating the File
        }

        // Continue only if the File was successfully created
        if (photoFile != null) {
            cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, Uri.fromFile(photoFile))
            activity.startActivityForResult(cameraIntent, RC_OPEN_CAMERA)
        }
    }
}


