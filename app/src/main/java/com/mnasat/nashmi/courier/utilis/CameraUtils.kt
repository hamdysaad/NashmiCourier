package com.mnasat.nashmi.courier.utilis

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import com.google.android.material.bottomsheet.BottomSheetDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import android.view.View
import com.mnasat.nashmi.courier.R
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*
import android.os.Build
import androidx.core.app.ActivityCompat.startActivityForResult
import androidx.fragment.app.Fragment
import pl.aprilapps.easyphotopicker.EasyImage
import pl.tajchert.nammu.Nammu
import pl.tajchert.nammu.PermissionCallback
import java.io.ByteArrayOutputStream


private var mCurrentPhotoPath: String = ""


fun openGallery(activity: Activity) {
    val intent = Intent()
    intent.action = Intent.ACTION_GET_CONTENT
    intent.type = "image/jpeg"
    activity.startActivityForResult(Intent.createChooser(intent, "Select Picture"), RC_OPEN_GALLERY)
}


fun openGalleryFromFragment(activity: Activity) {
    val intent = Intent()
    intent.action = Intent.ACTION_GET_CONTENT
    intent.type = "image/jpeg"
    startActivityForResult(activity, Intent.createChooser(intent, "Select Picture"), RC_OPEN_GALLERY, null)
}

fun openGallery(fragment: androidx.fragment.app.Fragment) {
    val intent = Intent()
    intent.type = "image/*"
    intent.action = Intent.ACTION_GET_CONTENT
    fragment.startActivityForResult(Intent.createChooser(intent, "Select Picture"), RC_OPEN_GALLERY)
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
        dialog.dismiss()
    }
    cameraView!!.setOnClickListener {

        openEasyCamera(activity)
        dialog.dismiss()
    }

    dialog.show()
}


fun openPickupImageDialog(fragment: androidx.fragment.app.Fragment, activity: Activity) {
    //create BottomSheetDialog
    val view = fragment.layoutInflater.inflate(R.layout.bottom_sheet_pick_photo, null)
    val dialog = BottomSheetDialog(activity)
    dialog.setContentView(view)

    //init views using dialog.findViewById()
    val galleryView = dialog.findViewById<View>(R.id.view_gallery)
    val cameraView = dialog.findViewById<View>(R.id.view_camera)


    //actions
    galleryView!!.setOnClickListener {
        openGallery(fragment)
        dialog.dismiss()
    }
    cameraView!!.setOnClickListener {
//        openEasyCamera(fragment, context)
        openEasyCamera(fragment, activity)
        dialog.dismiss()
    }

    dialog.show()
}

fun finalOpenPickupImageDialog(fragment: androidx.fragment.app.Fragment, activity: Activity) {
    //create BottomSheetDialog
    val view = fragment.layoutInflater.inflate(R.layout.bottom_sheet_pick_photo, null)
    val dialog = BottomSheetDialog(activity)
    dialog.setContentView(view)

    //init views using dialog.findViewById()
    val galleryView = dialog.findViewById<View>(R.id.view_gallery)
    val cameraView = dialog.findViewById<View>(R.id.view_camera)


    //actions
    galleryView!!.setOnClickListener {
        openGallery(fragment)
        dialog.dismiss()
    }
    cameraView!!.setOnClickListener {
//        openEasyCamera(fragment, context)
        finalOpenEasyCamera(fragment, activity)
        dialog.dismiss()
    }

    dialog.show()
}

fun askForWriteToExternalStoragePermission(activity: Activity) {
    val permissionCheck = ContextCompat.checkSelfPermission(activity, Manifest.permission.WRITE_EXTERNAL_STORAGE)
    if (permissionCheck != PackageManager.PERMISSION_GRANTED) {
        Nammu.askForPermission(activity, Manifest.permission.WRITE_EXTERNAL_STORAGE, object : PermissionCallback {
            override fun permissionGranted() {
                //Nothing, this sample saves to Public gallery so it needs permission
            }

            override fun permissionRefused() {
//                activity.finish()
            }
        })
    }
}


fun openEasyCamera(activity: Activity) {
    val permissionCheck = ContextCompat.checkSelfPermission(activity, Manifest.permission.WRITE_EXTERNAL_STORAGE)
    if (permissionCheck == PackageManager.PERMISSION_GRANTED) {
        askForCameraPermission(activity)
    } else {
        Nammu.askForPermission(activity, Manifest.permission.WRITE_EXTERNAL_STORAGE, object : PermissionCallback {
            override fun permissionGranted() {
                askForCameraPermission(activity)
            }

            override fun permissionRefused() {
            }
        })
    }
}

fun openEasyCamera(fragment: androidx.fragment.app.Fragment, context: Context) {
    EasyImage.openCameraForImage(fragment, 0)
}

fun openEasyCamera(fragment: androidx.fragment.app.Fragment, activity: Activity) {
    val permissionCheck = ContextCompat.checkSelfPermission(activity, Manifest.permission.WRITE_EXTERNAL_STORAGE)
    if (permissionCheck == PackageManager.PERMISSION_GRANTED) {
        askForCameraPermission(activity,fragment)
    } else {
        Nammu.askForPermission(activity, Manifest.permission.WRITE_EXTERNAL_STORAGE, object : PermissionCallback {
            override fun permissionGranted() {
                askForCameraPermission(activity,fragment)
            }

            override fun permissionRefused() {
            }
        })
    }

}

fun askForStoragePermissionInFragment(activity: Activity, fragment: Fragment):Boolean{
    if (ContextCompat.checkSelfPermission(
                    activity,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
            )
            != PackageManager.PERMISSION_GRANTED
    ) {
        val requestCode = REQUEST_EXTERNAL_STORE
        fragment.requestPermissions(
                arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE),
                requestCode
        )
        return false
    }
    return true
}
fun askForCameraPermissionInFragment(activity: Activity, fragment: Fragment) {
    if (ContextCompat.checkSelfPermission(
                    activity,
                    Manifest.permission.CAMERA
            )
            != PackageManager.PERMISSION_GRANTED
    ) {
        val requestCode = REQUEST_CAMERA_PERMISSION
        fragment.requestPermissions(
                arrayOf(Manifest.permission.CAMERA),
                requestCode
        )
    }
    else
        EasyImage.openCameraForImage(fragment, 0)

}
fun finalOpenEasyCamera(fragment: androidx.fragment.app.Fragment, activity: Activity) {
    if(askForStoragePermissionInFragment(activity, fragment))
        askForCameraPermissionInFragment(activity, fragment)
   



}
fun askForCameraPermission(activity: Activity) {
    val cameraPermissionCheck = ContextCompat.checkSelfPermission(activity, Manifest.permission.CAMERA)
    if (cameraPermissionCheck == PackageManager.PERMISSION_GRANTED) {
        EasyImage.openCameraForImage(activity, 0)
    } else {
        Nammu.askForPermission(activity, Manifest.permission.CAMERA, object : PermissionCallback {
            override fun permissionGranted() {
                EasyImage.openCameraForImage(activity, 0)
            }

            override fun permissionRefused() {

            }
        })
    }
}

fun askForCameraPermission(activity: Activity,fragment: androidx.fragment.app.Fragment) {
    val cameraPermissionCheck = ContextCompat.checkSelfPermission(activity, Manifest.permission.CAMERA)
    if (cameraPermissionCheck == PackageManager.PERMISSION_GRANTED) {
        EasyImage.openCameraForImage(fragment, 0)
    } else {
        Nammu.askForPermission(activity, Manifest.permission.CAMERA, object : PermissionCallback {
            override fun permissionGranted() {
                EasyImage.openCameraForImage(fragment, 0)
            }

            override fun permissionRefused() {

            }
        })
    }
}




fun getCapturedImageFromCamera(activity: Activity): Bitmap {
    return MediaStore.Images.Media.getBitmap(activity.contentResolver, Uri.parse(mCurrentPhotoPath))
}

fun getSelectedImageFromGallery(activity: Activity, intent: Intent?): Bitmap {
    val uri = intent!!.getData()
    return MediaStore.Images.Media.getBitmap(activity.contentResolver, uri)
}

fun getImageFromGallery(activity: Activity, intent: Intent?): Bitmap {
    val uri = intent!!.data
    return handleSamplingAndRotationBitmap(activity,uri!!)!!
}

/*fun getSelectedImageUriFromGallery(activity: Activity, intent: Intent?): Bitmap {
    val outputBuffer = ByteArrayOutputStream()
    val uri = intent!!.getData()

    if (uri !=null) {
        val bitmapImage = BitmapFactory.decodeStream(
                activity.contentResolver.openInputStream(uri))

    }
    return MediaStore.Images.Media.getBitmap(activity.contentResolver, uri)
}*/


fun getMimeType(context: Context, intent: Intent?): String? {
    var strMimeType: String? = ""
    val uri = intent?.data

    if (uri != null) {
        val cursor = context.contentResolver.query(uri,
                arrayOf(MediaStore.MediaColumns.MIME_TYPE), null, null, null)

        if (cursor != null && cursor.moveToNext()) {
            strMimeType = cursor.getString(0)
        }
    }
    return strMimeType
}


private fun createImageFile(): File {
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




