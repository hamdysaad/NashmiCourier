package com.mnasat.nashmi.courier.ui.fragment.personalprofile


import android.app.Activity
import android.content.Context
import androidx.lifecycle.ViewModelProviders
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.text.Editable
import android.text.TextWatcher
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.mnasat.nashmi.courier.utilis.*

import pl.aprilapps.easyphotopicker.DefaultCallback
import pl.aprilapps.easyphotopicker.EasyImage
import java.io.File
import androidx.lifecycle.Observer
import android.graphics.BitmapFactory
import androidx.activity.addCallback
import androidx.core.view.GravityCompat
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.User
import com.mnasat.nashmi.courier.model.auth.change_password.ChangePasswordResponse
import com.mnasat.nashmi.courier.model.auth.change_password.ChangeUserPasswordModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.ProfileResponse
import com.mnasat.nashmi.courier.model.regions.RegionResponse
import com.mnasat.nashmi.courier.ui.activity.PendingActivity
import com.mnasat.nashmi.courier.ui.activity.auth.AuthViewModel
import com.mnasat.nashmi.courier.ui.activity.auth.change_phone_number.ChangePhoneNumberActivity
import com.mnasat.nashmi.courier.ui.activity.completeprofile.CompleteProfileViewModel
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.nointernetconnection.NoInternetConnection
import com.mnasat.nashmi.courier.ui.activity.splash.SplashActivity
import com.mnasat.nashmi.courier.ui.dialogs.ChangePasswordCustomDialog
import com.mnasat.nashmi.courier.ui.dialogs.RegionsCustomDialog
import com.squareup.picasso.Picasso
import kotlinx.android.synthetic.main.activity_complete_profile.*
import kotlinx.android.synthetic.main.activity_complete_profile.view.*
import kotlinx.android.synthetic.main.fragment_personal_profile.*
import kotlinx.android.synthetic.main.fragment_personal_profile.view.*
import pl.tajchert.nammu.Nammu


class PersonalProfileFragment : androidx.fragment.app.Fragment(), View.OnClickListener {
    override fun onClick(v: View?) {
        when(v){
            phoneNumberContainer ->{
               startActivity(Intent(activity!!,ChangePhoneNumberActivity::class.java))
            }

            passwordContainer ->{
                dialog.showDialog(activity!!, object :  ChangePasswordCustomDialog.ChangePasswordListener {
                    override fun onChangePasswordDialogListener(changePasswordModel: ChangeUserPasswordModel) {
                        authViewModel.changePassword(changePasswordModel)
                    }

                })
            }
        }
    }


    var user: User = User()
    lateinit var rootView: View
    val dialog = ChangePasswordCustomDialog()
    //observables
    var editedName: String = ""
    var editedEmail: String = ""
    private var editedGender: String = ""
    private var mListener: OnPersonalProfileInteractionListener? = null
    private lateinit var authViewModel: AuthViewModel


    private var bitmap: Bitmap? = null
    var base64Image: String = ""

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        rootView = inflater.inflate(R.layout.fragment_personal_profile, container, false)
        authViewModel = ViewModelProviders.of(this).get(AuthViewModel::class.java)

        askForWriteToExternalStoragePermission(activity!!)

        //init
        val model: PersonalProfileViewModel = ViewModelProviders.of(this).get(PersonalProfileViewModel::class.java)

        //observables
        editedName = PrefsUtils.getUserInfo(activity!!).name
        editedEmail = PrefsUtils.getUserInfo(activity!!).email
        editedGender = PrefsUtils.getUserInfo(activity!!).gender


        //load info from local
        user = PrefsUtils.getUserInfo(activity!!)
        rootView.et_full_name_personal_profile.setText(FastSave.getInstance().getString(USER_NAME,""))
        rootView.et_email_personal_profile.setText(FastSave.getInstance().getString(USER_EMAIL,""))
        if (user.gender == GENDER_MALE)
            rootView.radioMale_personal_profile.isChecked = true
        else
            rootView.radioFemale_personal_profile.isChecked = true
        setImage(FastSave.getInstance().getString(USER_IMAGE,""), rootView.iv_profile_picture_personal_profile, context = this.context!!)

        //update profile
        rootView.btn_save_profile_edits.setOnClickListener {
            if (!NetworkingUtils.isNetworkConnected)
                return@setOnClickListener

            if (!MainActivity.isOrderFinished) {
                showErrorToast(activity!!, getString(R.string.you_have_running_order))
                return@setOnClickListener
            }

            if (validate(rootView)) {
                val profileInfo: ProfileResponse.ProfileInfo = ProfileResponse().ProfileInfo()
                profileInfo.fullName = rootView.et_full_name_personal_profile.text.toString().trim()
                profileInfo.email = rootView.et_email_personal_profile.text.toString()
                profileInfo.gender = if (rootView.radioMale_personal_profile.isChecked) GENDER_MALE else GENDER_FEMALE
                if (rootView.iv_profile_picture_personal_profile.drawable != null) {
                    val bitmap = (rootView.iv_profile_picture_personal_profile.drawable as BitmapDrawable).bitmap
                    profileInfo.profilePicture = encodeToBase64(bitmap, Bitmap.CompressFormat.JPEG, 50, "")!!
                }

                profileInfo.nationalIdPicture = FastSave.getInstance().getString(USER_IMAGE,"")
                //save in backend
                model.updateUser(profileInfo)



                model.completeProfileResponse.observe(this, Observer {
                    if (it == null || it.response == null) return@Observer
                    user.accessToken = it.response.accessToken
                    user.refreshToken = it.response.refreshToken
                    user.name = profileInfo.fullName
                    user.email = profileInfo.email
                    user.gender = profileInfo.gender
                    user.profilePicturePath = profileInfo.profilePicture

                    FastSave.getInstance().saveString(USER_ACCESS_TOKEN,it.response.accessToken)
                    FastSave.getInstance().saveString(REFRESH_TOKEN,it.response.refreshToken)

                    PrefsUtils.setUserInfo(user, activity!!)

                    val message = it.message
                    doToast(this.context!!, message)
                })

                model.failureMessage.observe(this, Observer {
                    Toast.makeText(context, getString(R.string.server_failure_message).plus(R.string.new_line).plus(it), Toast.LENGTH_LONG).show()
                })

                model.status.observe(this, Observer {
                    if (it == STATUS_SUCCESS){
                        Toast.makeText(activity,getString(R.string.profile_updated),Toast.LENGTH_SHORT).show()
                    }
                })

                rootView.btn_save_profile_edits.isEnabled = false
                hideKeyboardFromFragment(context!!, rootView)
            }
        }



        return rootView
    }


    private fun observeChangePasswordLiveData(){
        authViewModel.changePasswordLiveData.observe(this, Observer {
            if (it?.response == null) return@Observer

            dialog.dismissDialog()

            checkDriverState(it)
            //show password changed dialog
        })
    }

    private fun checkDriverState(it: ChangePasswordResponse){
        val isActivated = it.response!!.isActivated
        val isSuspended = it.response!!.isSuspended
        val userAccessToken = it.response!!.accessToken
        val refreshToken = it.response!!.refreshToken

        FastSave.getInstance().saveString(USER_ACCESS_TOKEN, userAccessToken)
        FastSave.getInstance().saveString(REFRESH_TOKEN, refreshToken)

        if (userAccessToken!!.isNotEmpty()) {
            when {
                isActivated!! && !isSuspended!! -> {
                    val intent = Intent(activity, MainActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    startActivity(intent)
                }
                isSuspended!! || !isActivated -> {
                    startActivity(Intent(activity, PendingActivity::class.java))
                    activity?.finish()
                }
            }
        } else {
            startActivity(Intent(activity, SplashActivity::class.java))
            activity?.finish()
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        actions()
        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            (activity as MainActivity).navController!!.popBackStack()
            (activity as MainActivity).navController!!.navigate(R.id.pickupLocationFragment)
        })

        phoneNumberContainer.setOnClickListener(this)
        passwordContainer.setOnClickListener(this)

        observeChangePasswordLiveData()
    }


    override fun onResume() {
        super.onResume()
        (activity as MainActivity).setToolbarTitle(getString(R.string.personal_profile))
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        Nammu.onRequestPermissionsResult(requestCode, permissions, grantResults)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, intent: Intent?) {

        super.onActivityResult(requestCode, resultCode, intent)
        if (resultCode == Activity.RESULT_OK) {

            if (requestCode == RC_OPEN_GALLERY) {

                val mimeType = getMimeType(activity!!.baseContext, intent)
                if (mimeType!!.contains("image")) {
                    try {
                        bitmap = getSelectedImageFromGallery(activity!!, intent)
                        if (bitmap != null) {
                            base64Image = encodeToBase64(bitmap!!, Bitmap.CompressFormat.JPEG, 10)
                        }
                        iv_profile_picture_personal_profile.setImageBitmap(bitmap)
                        user.profilePicture = base64Image
                    }catch (e: RuntimeException){
                        Toast.makeText(activity,"Can't load image",Toast.LENGTH_SHORT).show()
                    }

                }else {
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

                        if (imageFiles[0].absoluteFile != null && imageFiles[0].absoluteFile.length() > 0) {
                            user.profilePicture = base64Image
                            iv_profile_picture_personal_profile.setImageBitmap(BitmapFactory.decodeFile(imageFiles[0].absolutePath.toString()))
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
        }
    }


    private fun validate(rootView: View): Boolean {

        //check InternetConnection
        if (!NetworkingUtils.isNetworkConnected) {
            activity!!.startActivity(Intent(activity, NoInternetConnection::class.java))
            return false
        }

        //check is fullname is empty
        if (rootView.et_full_name_personal_profile.text.toString() == "") {
            rootView.et_full_name_personal_profile.error = getString(R.string.name_is_required)
            return false
        }

        //check is fullname is less than minimum
        if (rootView.et_full_name_personal_profile.text!!.trim().length < 3) {
            rootView.et_full_name_personal_profile.error = getString(R.string.enter_minimum_3_letters)
            return false
        }

        if (rootView.et_full_name_personal_profile.text!!.trim().length > 50) {
            rootView.et_full_name_personal_profile.error = getString(R.string.maximum_50_letter)
            return false
        }

        // check email is entered but not valid
        val emailStr: String = rootView.et_email_personal_profile.text.toString()
        if (!Patterns.EMAIL_ADDRESS.matcher(emailStr).matches() && emailStr != "") {
            rootView.et_email_personal_profile.error = getString(R.string.enter_valid_mail)
            return false
        }


        //check if accessToken not found
        if (FastSave.getInstance().getString(USER_ACCESS_TOKEN,"") == "") {
            Toast.makeText(context, getString(R.string.toke_not_found), Toast.LENGTH_SHORT).show()
            return false
        }

        return true
    }


    private fun actions() {
        rootView.iv_profile_picture_personal_profile.setOnClickListener {
            openPickupImageDialog(this, activity!!)
        }

        rootView.et_full_name_personal_profile.addTextChangedListener(object : TextWatcher {

            override fun afterTextChanged(s: Editable) {}

            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                editedName = s.toString()
                rootView.btn_save_profile_edits.isEnabled = !isSameData()

            }
        })

        rootView.et_email_personal_profile.addTextChangedListener(object : TextWatcher {

            override fun afterTextChanged(s: Editable) {}

            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                editedEmail = s.toString()
                rootView.btn_save_profile_edits.isEnabled = !isSameData()

            }
        })

        rootView.radiogroup_gender_personal_profile.setOnCheckedChangeListener { group, checkedId ->

            editedGender = if (rootView.radioMale_personal_profile.isChecked) GENDER_MALE else GENDER_FEMALE
            rootView.btn_save_profile_edits.isEnabled = !isSameData()

        }

    }

    fun isSameData(): Boolean {
        return (user.name == editedName && user.email == editedEmail && user.gender == editedGender)
    }


    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is OnPersonalProfileInteractionListener) {
            mListener = context
        } else {
            throw RuntimeException(context.toString() + " must implement OnFragmentInteractionListener")
        }
    }

    override fun onDetach() {
        super.onDetach()
        mListener = null
    }
    interface OnPersonalProfileInteractionListener {
        fun onPersonalProfileFragmentInteraction()
    }
}
