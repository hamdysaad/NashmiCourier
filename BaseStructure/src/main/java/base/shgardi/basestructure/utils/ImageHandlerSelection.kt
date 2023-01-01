package base.shgardi.basestructure.utils

import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import base.shgardi.basestructure.app_base.attachments.BaseAttachment
import base.shgardi.basestructure.app_base.attachments.OnAttachmentSelectedListener
import base.shgardi.basestructure.app_base.attachments.image_from_camera.ImageFileFromCamera
import base.shgardi.basestructure.app_base.attachments.image_from_camera.OnSelectImageCamListener
import base.shgardi.basestructure.app_base.attachments.image_from_gallary.ImageFromGallary
import base.shgardi.basestructure.app_base.attachments.models.AttachmentModel
import base.shgardi.basestructure.R
import com.google.android.material.bottomsheet.BottomSheetDialog
import java.io.File


class ImageHandlerSelection {

    private var requestPermissionLauncher: ActivityResultLauncher<String>? = null

    private var onImageSelectedAttachmentModelCallback: ((AttachmentModel?) -> Unit)? = null

    private var selectedAttachmentModel: AttachmentModel? = null
    private var isImageFromGallery: Boolean = true
    private var imageView: ImageView? = null
    var activity: FragmentActivity? = null
    var fragment: Fragment? = null
    var context: Context? = null

    private var uploadImageFromCam: ImageFileFromCamera? = null
    private var uploadImageFromGallery: ImageFromGallary? = null


    val onGalleryImageSelected = object : OnAttachmentSelectedListener {

        override fun onAttachmentsSelected(attachments: List<AttachmentModel?>) {

            if (!attachments.isNullOrEmpty()) {

                val bitmap = attachments?.first()?.filePath?.let { BitmapFactory.decodeFile(it) }

                if (bitmap == null) {
                    Toast.makeText(context, "invalid image", Toast.LENGTH_SHORT).show()
                    return
                }

                showImage(attachments.first())
            }
        }
    }

    val onCameraImagePickedUp = object : OnSelectImageCamListener {

        override fun OnTakePhoto(file1: Bitmap?, file: File?, photoURI: Uri?) {
            showImage(AttachmentModel(file))
        }
    }

    constructor(
        activity: AppCompatActivity,
        imageView: ImageView?= null,
        onImageSelectedCallback: ((AttachmentModel?) -> Unit)? = null,
        isImageFromGallery: Boolean = true
    ) {

        this.onImageSelectedAttachmentModelCallback = onImageSelectedCallback
        this.activity = activity
        this.isImageFromGallery = isImageFromGallery
        context = activity
        this.imageView = imageView

        uploadImageFromGallery = ImageFromGallary(activity, false, onGalleryImageSelected)

        uploadImageFromCam = ImageFileFromCamera(activity, false, onCameraImagePickedUp)
    }


    constructor(
        fragment: Fragment,
        imageView: ImageView? = null,
        onImageSelectedCallback: ((AttachmentModel?) -> Unit)? = null,
        isImageFromGallery: Boolean = true
    ) {

        this.onImageSelectedAttachmentModelCallback = onImageSelectedCallback

        this.fragment = fragment

        this.isImageFromGallery = isImageFromGallery

        context = fragment.context

        this.imageView = imageView

        uploadImageFromGallery = ImageFromGallary(fragment, false, onGalleryImageSelected)

        uploadImageFromCam = ImageFileFromCamera(fragment, false, onCameraImagePickedUp)
    }


    fun openPickupImageDialog(
        activity: Activity,
        imageFromGallery: BaseAttachment?,
        imageFromCam: BaseAttachment? = null
    ) {
        //create BottomSheetDialog
        val view = activity.layoutInflater.inflate(R.layout.bottom_sheet_pick_photo, null)
        val dialog = BottomSheetDialog(activity)
        dialog.setContentView(view)

        //init custom_views using dialog.findViewById()
        val galleryView = dialog.findViewById<View>(R.id.view_gallery)
        val cameraView = dialog.findViewById<View>(R.id.view_camera)


        //actions
        galleryView?.setOnClickListener {
            imageFromGallery?.openSAF()
            dialog.dismiss()
        }
        cameraView?.setOnClickListener {
            openCamera()
            dialog.dismiss()
        }

        dialog.show()
    }

    fun openPickupImageFromGallery(){
        uploadImageFromGallery?.openSAF()

    }

    fun openPickupImageFromCamera(){
        openCamera()
    }

    fun openPickupImageDialog( onImageSelectedCallback: (AttachmentModel?) -> Unit) {
        this.onImageSelectedAttachmentModelCallback = onImageSelectedCallback
        openPickupImageDialog()
    }

    fun openPickupImageDialog() {
        //create BottomSheetDialog
        val view = LayoutInflater.from(context).inflate(R.layout.bottom_sheet_pick_photo, null)
        val dialog = context?.let { BottomSheetDialog(it) }
        dialog?.setContentView(view)

        //init custom_views using dialog.findViewById()
        val galleryView = dialog?.findViewById<View>(R.id.view_gallery)
        val cameraView = dialog?.findViewById<View>(R.id.view_camera)


        //actions
        galleryView?.setOnClickListener {
            uploadImageFromGallery?.openSAF()
            dialog.dismiss()
        }

        cameraView?.setOnClickListener {
            openCamera()
            dialog.dismiss()
        }

        if (!isImageFromGallery)
            galleryView?.visibility = View.GONE

        dialog?.show()
    }

    private fun openCamera() {
        uploadImageFromCam?.openSAF()
    }


    fun getSelectedImageBase64(): String? {
        return convertFilePathToBase64(selectedAttachmentModel?.file?.absolutePath)
    }

    fun getSelectedAttachmentModel() = selectedAttachmentModel

    private fun showImage(model: AttachmentModel?) {
        selectedAttachmentModel = model
        onImageSelectedAttachmentModelCallback?.invoke(selectedAttachmentModel)

//        Glide.with(context ?: return)
//            .load(model?.toBitmap())
//            .override(2048, 1600).centerInside()
//            .into(imageView ?: return)


           imageView?.setImageURI(model?.fileUri)
    }

    fun getSelectedImagePath(): String? = getSelectedAttachmentModel()?.file?.absolutePath


    companion object {

        fun convertFilePathToBase64(path: String?): String? {
            val bitMap = BitmapFactory.decodeFile(path)
            return bitMap?.let { finalEncodeToBase64(it) }
        }
    }

}


