//package com.mnasat.nashmi.courier.utilis
//
//import android.Manifest
//import android.app.Activity
//import android.content.Context
//import android.content.Intent
//import android.content.pm.PackageManager
//import android.graphics.Bitmap
//import android.net.Uri
//import android.os.Environment
//import android.provider.MediaStore
//import androidx.core.app.ActivityCompat.startActivityForResult
//import androidx.core.content.ContextCompat
//import androidx.fragment.app.Fragment
//import pl.aprilapps.easyphotopicker.EasyImage
//import java.io.File
//import java.text.SimpleDateFormat
//import java.util.*
//
//
//private var mCurrentPhotoPath: String = ""
//
//
//fun openGallery(activity: Activity) {
//    val intent = Intent()
//    intent.action = Intent.ACTION_GET_CONTENT
//    intent.type = "image/jpeg"
//    activity.startActivityForResult(Intent.createChooser(intent, "Select Picture"), RC_OPEN_GALLERY)
//}
//
//
//fun openGalleryFromFragment(activity: Activity) {
//    val intent = Intent()
//    intent.action = Intent.ACTION_GET_CONTENT
//    intent.type = "image/jpeg"
//    startActivityForResult(activity, Intent.createChooser(intent, "Select Picture"), RC_OPEN_GALLERY, null)
//}
//
//fun openGallery(fragment: Fragment) {
//    val intent = Intent()
//    intent.type = "image/*"
//    intent.action = Intent.ACTION_GET_CONTENT
//    fragment.startActivityForResult(Intent.createChooser(intent, "Select Picture"), RC_OPEN_GALLERY)
//}
//
//
//
//
//fun askForCameraPermissionInFragment(activity: Activity, fragment: Fragment) {
//    if (ContextCompat.checkSelfPermission(
//                    activity,
//                    Manifest.permission.CAMERA
//            )
//            != PackageManager.PERMISSION_GRANTED
//    ) {
//        val requestCode = REQUEST_CAMERA_PERMISSION
//        fragment.requestPermissions(
//                arrayOf(Manifest.permission.CAMERA),
//                requestCode
//        )
//    } else
//        EasyImage.openCameraForImage(fragment, 0)
//
//}
//
//
//fun getCapturedImageFromCamera(activity: Activity): Bitmap {
//    return MediaStore.Images.Media.getBitmap(activity.contentResolver, Uri.parse(mCurrentPhotoPath))
//}
//
//fun getSelectedImageFromGallery(activity: Activity, intent: Intent?): Bitmap {
//    val uri = intent!!.getData()
//    return MediaStore.Images.Media.getBitmap(activity.contentResolver, uri)
//}
//
//fun getImageFromGallery(activity: Activity, intent: Intent?): Bitmap {
//    val uri = intent!!.data
//    return handleSamplingAndRotationBitmap(activity, uri!!)!!
//}
//
///*fun getSelectedImageUriFromGallery(activity: Activity, intent: Intent?): Bitmap {
//    val outputBuffer = ByteArrayOutputStream()
//    val uri = intent!!.getData()
//
//    if (uri !=null) {
//        val bitmapImage = BitmapFactory.decodeStream(
//                activity.contentResolver.openInputStream(uri))
//
//    }
//    return MediaStore.Images.Media.getBitmap(activity.contentResolver, uri)
//}*/
//
//
//fun getMimeType(context: Context, intent: Intent?): String? {
//    var strMimeType: String? = ""
//    val uri = intent?.data
//
//    if (uri != null) {
//        val cursor = context.contentResolver.query(uri,
//                arrayOf(MediaStore.MediaColumns.MIME_TYPE), null, null, null)
//
//        if (cursor != null && cursor.moveToNext()) {
//            strMimeType = cursor.getString(0)
//        }
//    }
//    return strMimeType
//}
//
//
//private fun createImageFile(): File {
//    val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss").format(Date())
//    val imageFileName = "JPEG_" + timeStamp + "_"
//    val storageDir = Environment.getExternalStoragePublicDirectory(
//            Environment.DIRECTORY_PICTURES)
//    val image = File.createTempFile(
//            imageFileName, // prefix
//            ".jpg", // suffix
//            storageDir      // directory
//    )
//
//    // Save a file: path for use with ACTION_VIEW intents
//    mCurrentPhotoPath = "file:" + image.absolutePath
//    return image
//}
//
//
//
//
