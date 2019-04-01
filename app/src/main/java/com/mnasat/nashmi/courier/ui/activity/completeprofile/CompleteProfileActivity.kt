package com.mnasat.nashmi.courier.ui.activity.completeprofile

import android.Manifest
import android.app.Activity
import android.arch.lifecycle.Observer
import android.arch.lifecycle.ViewModelProviders
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.User
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import com.mnasat.nashmi.courier.ui.activity.enablelocation.EnableLocationActivity
import com.mnasat.nashmi.courier.ui.activity.nointernetconnection.NoInternetConnection
import com.mnasat.nashmi.courier.utilis.*
import kotlinx.android.synthetic.main.activity_complete_profile.*
import android.content.pm.PackageManager
import pl.tajchert.nammu.PermissionCallback
import android.Manifest.permission
import android.Manifest.permission.WRITE_EXTERNAL_STORAGE
import android.graphics.BitmapFactory
import pl.tajchert.nammu.Nammu
import android.graphics.Bitmap
import android.support.v4.content.ContextCompat
import com.appizona.yehiahd.fastsave.FastSave
import pl.aprilapps.easyphotopicker.EasyImage
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.squareup.picasso.Picasso
import pl.aprilapps.easyphotopicker.DefaultCallback
import java.io.File


class CompleteProfileActivity : BaseActivity() {
    var user: User = User()
    var type: Int = 0
    internal var baseImageUrl = ""
    var base64Image: String = ""
    private var bitmap: Bitmap? = null
    var isSuccess = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        hideActionBar(supportActionBar = supportActionBar)
        setContentView(R.layout.activity_complete_profile)
        Nammu.init(this)
        val model = ViewModelProviders.of(this).get(CompleteProfileViewModel::class.java)


        askForWriteToExternalStoragePermission(this)

        EasyImage.configuration(this)
                .setImagesFolderName("Nashmi images")
                .setCopyTakenPhotosToPublicGalleryAppFolder(true)
                .setCopyPickedImagesToPublicGalleryAppFolder(true)
                .setAllowMultiplePickInGallery(true)




        btn_finish_profile.setOnClickListener { it ->

            //check Validation
            if (!validate()) {
                return@setOnClickListener
            }
            // saving is success
//            model.saveUserInfo(user = user)
            model.callUserCompleteProfile(user = user)

            //observe status
            model.state.observe(this, Observer<String> {
                if (it == STATUS_SUCCESS) {
                    isSuccess = true
                    Toast.makeText(this, getString(R.string.save_user_info_successfully), Toast.LENGTH_SHORT).show()
                    this.finish()
                    startActivity(Intent(this, EnableLocationActivity::class.java))
                }

            })

            model.message.observe(this, Observer<String> {
                if (!isSuccess)
                    Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
            })


        }

        btn_skip_finish_profile.setOnClickListener {
            startActivity(Intent(this, EnableLocationActivity::class.java))
        }

        iv_profile_picture.setOnClickListener {
            type = 1
            openPickupImageDialog(this)
        }

        idPhotoContainer.setOnClickListener {
            type = 2
            openPickupImageDialog(this)
        }
    }


    private fun checkGalleryAppAvailability() {
        if (!EasyImage.canDeviceHandleGallery(this)) {
            //Device has no app that handles gallery intent
//            galleryButton.setVisibility(View.GONE)
        }
    }


    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        Nammu.onRequestPermissionsResult(requestCode, permissions, grantResults)
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int,
                                  data: Intent?) {
        if (resultCode == Activity.RESULT_OK) {

            if (requestCode == RC_OPEN_GALLERY) {
                /* iv_profile_picture.isDrawingCacheEnabled = true
                 val imageBitmap = iv_profile_picture.getDrawingCache()*/
                var mimeType = getMimeType(baseContext, data)

                if (mimeType!!.contains("image")) {
                    bitmap = getSelectedImageFromGallery(this, data)
                    if (bitmap != null) {
                        base64Image = encodeToBase64(bitmap!!, Bitmap.CompressFormat.JPEG, 10)
                    }

                    when (type) {
                        1 -> {
                            userImageContainer.setBackgroundResource(android.R.color.transparent)
                            iv_profile_picture.setImageBitmap(bitmap)
                            user.profilePicture = base64Image

                        }
                        2 -> {
                            ivIdPhoto.setImageBitmap(bitmap)
                            user.nationalIdPicture = base64Image

                        }
                    }
                } else {
                    Toast.makeText(this@CompleteProfileActivity, "Invalid format", Toast.LENGTH_SHORT).show()
                }
            } else {
                EasyImage.handleActivityResult(requestCode, resultCode, data, this, object : DefaultCallback() {
                    override fun onImagePickerError(e: Exception?, source: EasyImage.ImageSource?, type: Int) {
                        //Some error handling
                        e!!.printStackTrace()
                    }

                    override fun onImagesPicked(imageFiles: List<File>, source: EasyImage.ImageSource, easyImageType: Int) {

                        val bitmap = BitmapFactory.decodeFile(imageFiles[0].absolutePath)
                        if (bitmap != null) {
                            base64Image = encodeToBase64(bitmap, Bitmap.CompressFormat.JPEG, 10)
                        }
                        when (type) {
                            /*   1 -> iv_profile_picture.setImageBitmap(BitmapFactory.decodeFile(imageFiles[0].absolutePath))
                               2 -> ivIdPhoto.setImageBitmap(BitmapFactory.decodeFile(imageFiles[0].absolutePath))*/

                            1 -> {
                                if (imageFiles[0].absoluteFile != null && imageFiles[0].absoluteFile.length() > 0) {
                                    user.profilePicture = base64Image
                                    userImageContainer.setBackgroundResource(android.R.color.transparent)
//                                    Picasso.with(this@CompleteProfileActivity).load(imageFiles[0].absoluteFile).fit().into(iv_profile_picture)
                                    iv_profile_picture.setImageBitmap(BitmapFactory.decodeFile(imageFiles[0].absolutePath))
                                }
                            }
                            2 -> {
                                if (imageFiles[0].absoluteFile != null && imageFiles[0].absoluteFile.length() > 0) {
                                    user.nationalIdPicture = base64Image
//                                    Picasso.with(this@CompleteProfileActivity).load(imageFiles[0].absoluteFile).fit().into(ivIdPhoto)
                                    ivIdPhoto.setImageBitmap(BitmapFactory.decodeFile(imageFiles[0].absolutePath))
                                }
                            }
                        }
                    }

                    override fun onCanceled(source: EasyImage.ImageSource?, type: Int) {
                        //Cancel handling, you might wanna remove taken photo if it was canceled
                        if (source == EasyImage.ImageSource.CAMERA_IMAGE) {
                            val photoFile = EasyImage.lastlyTakenButCanceledPhoto(this@CompleteProfileActivity)
                            photoFile?.delete()
                        }
                    }
                })
            }
        }
    }


    private fun validate(): Boolean {

        //check InternetConnection
        if (!isInternetConnected(this)) {
            startActivity(Intent(this, NoInternetConnection::class.java))
            return false
        }

        //check is fullname is empty
        if (et_full_name.text.toString() == "") {
            et_full_name.error = getString(R.string.name_is_required)
            return false
        }

        //check is fullname is less than minimum
        if (et_full_name.text!!.length < 3) {
            et_full_name.error = getString(R.string.enter_minimum_3_letters)
            return false
        }

        // check email is entered but not valid
        if (!Patterns.EMAIL_ADDRESS.matcher(et_email.text.toString()).matches()) {
            et_email.error = getString(R.string.enter_valid_mail)
            return false
        }
        if (et_email.text.toString().isEmpty()) {
            et_email.error = getString(R.string.mail_address_required)
        }

        if (et_idNumber.text.toString() == "") {
            et_idNumber.error = getString(R.string.id_number_is_required)
            return false
        }

        iv_profile_picture.isDrawingCacheEnabled = true
        ivIdPhoto.isDrawingCacheEnabled = true

        val profilePictureBitmap = iv_profile_picture.drawingCache
        val idPictureBitmap = ivIdPhoto.drawingCache

        if (profilePictureBitmap == null || idPictureBitmap == null) {
            return false
        }
        //check if token not found
        if (getTokenFromsharedPreference(context = baseContext) == "") {
            Toast.makeText(this, getString(R.string.toke_not_found), Toast.LENGTH_SHORT).show()
            return false
        }


        //collect data and save it in user object
        user.name = et_full_name.text.toString()
        user.email = et_email.text.toString()
//        user.token = getTokenFromsharedPreference(context = baseContext)
        user.token = FastSave.getInstance().getString(USER_ACCESS_TOKEN, "")
        user.gender = if (radioMale.isChecked) GENDER_MALE else GENDER_FEMALE

        return true
    }


}


