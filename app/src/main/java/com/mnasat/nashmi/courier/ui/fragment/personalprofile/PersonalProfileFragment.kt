package com.mnasat.nashmi.courier.ui.fragment.personalprofile


import android.app.Activity
import android.app.Activity.RESULT_OK
import android.arch.lifecycle.ViewModelProviders
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.os.Bundle
import android.support.v4.app.Fragment
import android.text.Editable
import android.text.TextWatcher
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.mnasat.nashmi.courier.ui.activity.nointernetconnection.NoInternetConnection
import com.mnasat.nashmi.courier.utilis.*

import pl.aprilapps.easyphotopicker.DefaultCallback
import pl.aprilapps.easyphotopicker.EasyImage
import java.io.File
import android.arch.lifecycle.Observer
import android.graphics.BitmapFactory
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.User
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.ProfileResponse
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.regions.RegionResponse
import com.mnasat.nashmi.courier.ui.activity.completeprofile.CompleteProfileViewModel
import com.mnasat.nashmi.courier.ui.dialogs.RegionsCustomDialog
import com.squareup.picasso.Picasso
import kotlinx.android.synthetic.main.activity_complete_profile.*
import kotlinx.android.synthetic.main.activity_complete_profile.view.*
import pl.tajchert.nammu.Nammu


class PersonalProfileFragment : Fragment(), RegionsCustomDialog.RegionsListener {


    override fun regionCities(regionObject: RegionResponse, position: Int, type: Int) {
        if (type == 1) {
            tvRegion.text = regionObject.name
            regionId = regionObject.id
            citiesList = regionObject.cities
            user.areaId = regionId
            tvCity.text = ""
            user.cityId = 0

        } else {
            tvCity.text = regionObject.name
            cityId = regionObject.id
            user.cityId = cityId
        }
    }


    private var bitmap: Bitmap? = null

    var cityId = 0
    var regionId = 0
    var citiesList: List<RegionResponse>? = null
    var profilePicture: Bitmap? = null
    var user: User = User()
    var profileInfo: ProfileResponse.ProfileInfo = ProfileResponse().ProfileInfo()
    lateinit var rootView: View
    lateinit var model: PersonalProfileViewModel
    //observables
    var editedName: String = ""
    var editedEmail: String = ""
    var editedGender: String = ""

    var base64Image: String = ""

    var regionList: List<RegionResponse>? = null
    var type: Int = 0


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {

        val token = getTokenFromsharedPreference(this.context!!)

        askForWriteToExternalStoragePermission(activity!!)

        //init
        rootView = inflater.inflate(R.layout.activity_complete_profile, container, false)
        model = ViewModelProviders.of(this).get(PersonalProfileViewModel::class.java)

        //observables
        editedName = PrefsUtils.getUserInfo(this.context!!).name
        editedEmail = PrefsUtils.getUserInfo(this.context!!).email
        editedGender = PrefsUtils.getUserInfo(this.context!!).gender

        //actions


        model.getUser(FastSave.getInstance().getString(USER_ACCESS_TOKEN, ""))

        //load info from local
        user = PrefsUtils.getUserInfo(this.context!!)
        setImage(user.profilePicturePath, rootView.iv_profile_picture, context = this.context!!)


        //update profile
        rootView.btn_finish_profile.setOnClickListener {
            if (validate(rootView)) {
                val profileInfo: ProfileResponse.ProfileInfo = ProfileResponse().ProfileInfo()
                profileInfo.fullName = rootView.et_full_name.text.toString()
                profileInfo.email = rootView.et_email.text.toString()
                profileInfo.gender = if (rootView.radioMale.isChecked) GENDER_MALE else GENDER_FEMALE
                if (rootView.iv_profile_picture.drawable != null) {
                    profileInfo.profilePicture = (rootView.iv_profile_picture.getDrawable() as BitmapDrawable).bitmap.toBase64()
                }
                //save in backend
                model.updateUser(profileInfo, token)

                //save in shared preference
                user.name = profileInfo.fullName
                user.email = profileInfo.email
                user.gender = profileInfo.gender


                PrefsUtils.setUserInfo(user, this.context!!)

                //get message
                model.responseMessage.observe(this, Observer {
                    Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                })

                rootView.btn_finish_profile.isEnabled = false
            }
        }



        return rootView
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        model.profileInfo.observe(this, Observer {
            if (it != null) {
                et_email.setText(it.fullName)
                et_email.setText(it.email)
                if (it.gender == GENDER_MALE)
                    radioMale.isChecked = true
                else
                    radioFemale.isChecked = true
            }
        })

        val completeProfileModel = ViewModelProviders.of(this).get(CompleteProfileViewModel::class.java)
        completeProfileModel.getRegions()
        completeProfileModel.regionListResponse.observe(this, Observer {
            regionList = it
        })

        et_full_name.setText(FastSave.getInstance().getString(USER_NAME, ""))
        btn_finish_profile.text = getString(R.string.save)
        et_idNumber.setText(FastSave.getInstance().getString(USER_PHONE_NUMBER, ""))

        val nationalImage = FastSave.getInstance().getString(NATIONAL_ID_IMAGE, "")

        if (nationalImage != null && nationalImage.isNotEmpty()) {
            Picasso.with(activity).load(nationalImage)
                    .into(ivIdPhoto)
        }


        actions()


        regionContainer.setOnClickListener {
            val dialog = RegionsCustomDialog()
            dialog.showRegionDialog(regionList!!, activity!!, 1, this)
        }


        cityContainer.setOnClickListener {
            val dialog = RegionsCustomDialog()
            if (citiesList != null)
                dialog.showRegionDialog(citiesList!!, activity!!, 2, this)
            else
                showErrorToast(activity!!, getString(R.string.please_select_region))
        }

    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        Nammu.onRequestPermissionsResult(requestCode, permissions, grantResults)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, intent: Intent?) {

        super.onActivityResult(requestCode, resultCode, intent)
        /*if (resultCode == Activity.RESULT_OK) {
            if (requestCode == RC_OPEN_CAMERA) {
                EasyImage.handleActivityResult(requestCode, resultCode, intent, activity, object : DefaultCallback() {
                    override fun onImagePickerError(e: Exception?, source: EasyImage.ImageSource?, type: Int) {
                        e!!.printStackTrace()
                    }

                    override fun onImagesPicked(imageFiles: List<File>, source: EasyImage.ImageSource, easyImageType: Int) {
                        user.profilePicturePath = imageFiles[0].absoluteFile.toString()
                        setImage(user.profilePicturePath, rootView.iv_profile_picture, context = requireContext())
                    }
                })
            }

            if (requestCode == RC_OPEN_GALLERY) {
                profilePicture = getSelectedImageFromGallery(this.activity!!, intent)
                if (profilePicture == null) {
                    Toast.makeText(context, "invalid image", Toast.LENGTH_SHORT).show()
                    return
                }
                rootView.iv_profile_picture.setImageBitmap(profilePicture)


            }

            //enable save button because user chosse another photo
            btn_finish_profile.isEnabled = true
        }*/

        if (resultCode == Activity.RESULT_OK) {

            if (requestCode == RC_OPEN_GALLERY) {

                var mimeType = getMimeType(activity!!.baseContext, intent)

                if (mimeType!!.contains("image")) {
                    bitmap = getSelectedImageFromGallery(activity!!, intent)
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
                    Toast.makeText(activity!!, "Invalid format", Toast.LENGTH_SHORT).show()
                }
            } else {
                EasyImage.handleActivityResult(requestCode, resultCode, intent, activity!!, object : DefaultCallback() {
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

                            1 -> {
                                if (imageFiles[0].absoluteFile != null && imageFiles[0].absoluteFile.length() > 0) {
                                    user.profilePicture = base64Image
                                    userImageContainer.setBackgroundResource(android.R.color.transparent)
//                                    Picasso.with(activity).load(imageFiles[0].absoluteFile).fit().into(iv_profile_picture)
                                    iv_profile_picture.setImageBitmap(BitmapFactory.decodeFile(imageFiles[0].absolutePath.toString()))
                                }
                            }
                            2 -> {
                                if (imageFiles[0].absoluteFile != null && imageFiles[0].absoluteFile.length() > 0) {
                                    user.nationalIdPicture = base64Image
//                                    Picasso.with(activity).load(imageFiles[0].absoluteFile).fit().into(ivIdPhoto)
                                    ivIdPhoto.setImageBitmap(BitmapFactory.decodeFile(imageFiles[0].absolutePath.toString()))
                                }
                            }
                        }
                    }

                    override fun onCanceled(source: EasyImage.ImageSource?, type: Int) {
                        //Cancel handling, you might wanna remove taken photo if it was canceled
                        if (source == EasyImage.ImageSource.CAMERA_IMAGE) {
                            val photoFile = EasyImage.lastlyTakenButCanceledPhoto(activity!!)
                            photoFile?.delete()
                        }
                    }
                })
            }
        }else{
            Toast.makeText(activity,"onActivity result not called",Toast.LENGTH_SHORT).show()
        }

    }

    private fun validate(rootView: View): Boolean {

        //check InternetConnection
        if (!isInternetConnected(this.context!!)) {
            activity!!.startActivity(Intent(activity, NoInternetConnection::class.java))
            return false
        }

        //check is fullname is empty
        if (rootView.et_full_name.text.toString() == "") {
            rootView.et_full_name.error = getString(R.string.name_is_required)
            return false
        }

        //check is fullname is less than minimum
        if (rootView.et_full_name.text!!.length < 3) {
            rootView.et_full_name.error = getString(R.string.enter_minimum_3_letters)
            return false
        }

        // check email is entered but not valid
        val emailStr: String = rootView.et_email.text.toString()
        if (!Patterns.EMAIL_ADDRESS.matcher(emailStr).matches() && emailStr != "") {
            rootView.et_email.error = getString(R.string.enter_valid_mail)
            return false
        }


        //check if token not found
        if (getTokenFromsharedPreference(this.context!!) == "") {
            Toast.makeText(context, getString(R.string.toke_not_found), Toast.LENGTH_SHORT).show()
            return false
        }

        return true
    }

    fun actions() {
        rootView.iv_profile_picture.setOnClickListener {
            type = 1
            openPickupImageDialog(this@PersonalProfileFragment,activity!!)
        }

        rootView.idPhotoContainer.setOnClickListener {
            type = 2
            openPickupImageDialog(this@PersonalProfileFragment,activity!!)
        }

        rootView.et_full_name.addTextChangedListener(object : TextWatcher {

            override fun afterTextChanged(s: Editable) {}

            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                editedName = s.toString()
                rootView.btn_finish_profile.isEnabled = !isSameData()

            }
        })

        rootView.et_email.addTextChangedListener(object : TextWatcher {

            override fun afterTextChanged(s: Editable) {}

            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                editedEmail = s.toString()
                rootView.btn_finish_profile.isEnabled = !isSameData()

            }
        })

        rootView.radiogroup_gender.setOnCheckedChangeListener { group, checkedId ->

            editedGender = if (rootView.radioMale.isChecked) GENDER_MALE else GENDER_FEMALE
            rootView.btn_finish_profile.isEnabled = !isSameData()

        }


    }

    fun isSameData(): Boolean {
        return (user.name == editedName && user.email == editedEmail && user.gender == editedGender)
    }

}
