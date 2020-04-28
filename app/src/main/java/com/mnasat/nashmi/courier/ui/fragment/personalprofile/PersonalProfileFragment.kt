package com.mnasat.nashmi.courier.ui.fragment.personalprofile


import android.app.Activity
import android.content.Context
import androidx.lifecycle.ViewModelProviders
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.os.Bundle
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
import android.util.Log
import androidx.activity.addCallback
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.User
import com.mnasat.nashmi.courier.model.auth.change_password.ChangePasswordResponse
import com.mnasat.nashmi.courier.model.auth.change_password.ChangeUserPasswordModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.ProfileResponse
import com.mnasat.nashmi.courier.ui.activity.auth.AuthViewModel
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivityViewModel
import com.mnasat.nashmi.courier.ui.activity.auth.change_phone_number.ChangePhoneNumberActivity
import com.mnasat.nashmi.courier.ui.activity.nointernetconnection.NoInternetConnection
import com.mnasat.nashmi.courier.ui.dialogs.AuthCustomDialog
import com.mnasat.nashmi.courier.ui.dialogs.ChangePasswordCustomDialog
import com.mnasat.nashmi.courier.ui.fragment.BaseFragment
import kotlinx.android.synthetic.main.fragment_personal_profile.*
import kotlinx.android.synthetic.main.fragment_personal_profile.view.*
import pl.tajchert.nammu.Nammu


class PersonalProfileFragment : BaseFragment(), View.OnClickListener {
    override fun onClick(v: View?) {
        when (v) {
            phoneNumberContainer -> {
                startActivity(Intent(activity!!, ChangePhoneNumberActivity::class.java))
            }

            passwordContainer -> {
                dialog.showDialog(activity!!, object : ChangePasswordCustomDialog.ChangePasswordListener {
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
    private val profileInfo: ProfileResponse.ProfileInfo = ProfileResponse().ProfileInfo()


    private var bitmap: Bitmap? = null
    var base64Image: String = ""

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        rootView = inflater.inflate(R.layout.fragment_personal_profile, container, false)
        authViewModel = ViewModelProviders.of(this).get(AuthViewModel::class.java)

        askForWriteToExternalStoragePermission(activity!!)
        val model: PersonalProfileViewModel = ViewModelProviders.of(this).get(PersonalProfileViewModel::class.java)


        rootView.btn_save_profile_edits.setOnClickListener {
            if (!NetworkingUtils.isNetworkConnected)
                return@setOnClickListener

            if (!MainActivity.isOrderFinished) {
                showErrorToast(activity!!, getString(R.string.you_have_running_order))
                return@setOnClickListener
            }

            if (validate(rootView)) {

                profileInfo.fullName = rootView.et_full_name_personal_profile.text.toString().trim()
                profileInfo.email = rootView.et_email_personal_profile.text.toString()
                profileInfo.gender = if (rootView.radioMale_personal_profile.isChecked) GENDER_MALE else GENDER_FEMALE
                if (rootView.iv_profile_picture_personal_profile.drawable != null) {
                    val bitmap = (rootView.iv_profile_picture_personal_profile.drawable as BitmapDrawable).bitmap
                    profileInfo.profilePicture = encodeToBase64(bitmap, Bitmap.CompressFormat.JPEG, 50, "")!!
                }

                profileInfo.nationalIdPicture = FastSave.getInstance().getString(USER_IMAGE, "")
                if(rootView.etNationalId_personal_profile.text!!.isNotEmpty())
                    profileInfo.nationalId = etNationalId_personal_profile.text.toString()
                //save in backend
                model.updateUser(profileInfo)

                doToast(this.context!!, getString(R.string.updating_your_info))


                disableConfirmButton()


                hideKeyboardFromFragment(context!!, rootView)
            }
        }

        model.completeProfileResponse.observe(this, Observer {

            doToast(this.context!!, getString(R.string.save_user_info_successfully))
            (activity as MainActivity).navController!!.popBackStack()
            (activity as MainActivity).navController!!.navigate(R.id.personalProfileFragment)


            if (it == null || it.response == null) return@Observer
            user.accessToken = it.response.accessToken
            user.refreshToken = it.response.refreshToken

            Log.d("TestingImage", "fragment observeCompleteProfile before"+user.profilePicturePath)

            FastSave.getInstance().saveString(USER_ACCESS_TOKEN, it.response.accessToken)
            FastSave.getInstance().saveString(REFRESH_TOKEN, it.response.refreshToken)
            getProfile()
            Log.d("TestingImage", "fragment observeCompleteProfile after"+user.profilePicturePath)



        })

        model.failureMessage.observe(this, Observer {
            Toast.makeText(context, getString(R.string.server_failure_message).plus(R.string.new_line).plus(it), Toast.LENGTH_LONG).show()
        })

        return rootView
    }

    private fun disableConfirmButton() {
        rootView.btn_save_profile_edits.isEnabled = false
        rootView.btn_save_profile_edits.setBackgroundResource(R.drawable.btn_confirm_inactive_bg)
    }


    private fun observeChangePasswordLiveData() {
        authViewModel.changePasswordLiveData.observe(this, Observer {
            if (it?.response == null) return@Observer

            dialog.dismissDialog()

            checkDriverState(it)
            //show password changed dialog
        })

    }

    private fun observeErrorMessage() {
        authViewModel.errorMessageLiveData.observe(this, Observer {
            //if (it == null) return@Observer
            Toast.makeText(activity, getString(R.string.old_password_is_long), Toast.LENGTH_SHORT).show()
        })
    }

    private fun checkDriverState(it: ChangePasswordResponse) {

        val userAccessToken = it.response!!.accessToken
        val refreshToken = it.response!!.refreshToken

        AuthCustomDialog().showDialog(activity!!, CHANGE_PASSWORD)

        FastSave.getInstance().saveString(USER_ACCESS_TOKEN, userAccessToken)
        FastSave.getInstance().saveString(REFRESH_TOKEN, refreshToken)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        rootView.layoutDirection = setAppViewDirection()

        actions()

        getProfile()
        Log.d("TestingImage", "fragment onViewCreated"+user.profilePicturePath)

        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            (activity as MainActivity).navController!!.popBackStack()
            (activity as MainActivity).navController!!.navigate(R.id.mainFragment)
        })

        etPhoneNumber.text = FastSave.getInstance().getString(DRIVER_PHONE_NUMBER, "")

        phoneNumberContainer.setOnClickListener(this)
        passwordContainer.setOnClickListener(this)

        observeChangePasswordLiveData()
        observeErrorMessage()
    }

    private fun getProfile() {
        if(user.name.isEmpty() || user.email.isEmpty() || user.gender.isEmpty() || user.profilePictureUrl.isEmpty() || user.nationalId.isEmpty())
        {
            val model = MainActivityViewModel()
            model.getUser()
            model.profileInfo.observe(this, Observer {
                saveLocal(it)
                updateUI(it)
            })
        }else {
            updateUIFromLocale()
        }

    }

    private fun saveLocal(it: ProfileResponse.ProfileInfo?) {
        user = PrefsUtils.getUserInfo(context!!)
        user.name = it!!.fullName
        user.email = it.email
        user.updateProfile = false
        if (it.gender != null)
            user.gender = it.gender
        user.profilePictureUrl = it.profilePictureUrl
        user.nationalId = it.nationalId
        mListener?.onPersonalProfileFragmentInteraction(user)
        PrefsUtils.setUserInfo(user, context!!)
        FastSave.getInstance().saveString(USER_IMAGE, it.profilePictureUrl)

    }

    private fun updateUI(it: ProfileResponse.ProfileInfo) {
        rootView.et_full_name_personal_profile.setText(it.fullName)
        rootView.et_email_personal_profile.setText(it.email)
        rootView.etPhoneNumber.setText(it.phoneNumber)
        if (it.gender == GENDER_MALE)
            rootView.radioMale_personal_profile.isChecked = true
        else
            rootView.radioFemale_personal_profile.isChecked = true
        setImage(it.profilePictureUrl, rootView.iv_profile_picture_personal_profile, context = this.context!!)

        if( it.nationalId.isEmpty() || it.nationalId.length > 10){
            doToast(activity!!, activity!!.getString(R.string.update_national_id))
            rootView.etNationalId_personal_profile.setText("")

        }else{
            rootView.etNationalId_personal_profile.setText(it.nationalId.toString())
        }
//        if(it.nationalId.isNotEmpty()){
//            doToast(activity!!, it.nationalId.toString())
//            rootView.etNationalId_personal_profile.visibility = View.GONE
//            rootView.textView512.visibility = View.GONE
//        }else {
//            rootView.etNationalId_personal_profile.visibility = View.VISIBLE
//            rootView.textView512.visibility = View.VISIBLE
//        }

    }
    private fun updateUIFromLocale() {
        rootView.et_full_name_personal_profile.setText(user.name)
        rootView.et_email_personal_profile.setText(user.email)
        if (user.gender == GENDER_MALE)
            rootView.radioMale_personal_profile.isChecked = true
        else
            rootView.radioFemale_personal_profile.isChecked = true
        setImage(user.profilePictureUrl, rootView.iv_profile_picture_personal_profile, context = this.context!!)

//        if(it.nationalId.isNotEmpty()){
//            doToast(activity!!, it.nationalId.toString())
//            rootView.etNationalId_personal_profile.visibility = View.GONE
//            rootView.textView512.visibility = View.GONE
//        }else {
//            rootView.etNationalId_personal_profile.visibility = View.VISIBLE
//            rootView.textView512.visibility = View.VISIBLE
//        }

    }


    override fun onResume() {
        super.onResume()
        etPhoneNumber.text = FastSave.getInstance().getString(DRIVER_PHONE_NUMBER, "")
        (activity as MainActivity).setToolbarTitle(getString(R.string.personal_profile))
        if(PrefsUtils.getUserInfo(context!!).updateProfile){
            val model = MainActivityViewModel()
            model.getUser()
            model.profileInfo.observe(this, Observer {
                saveLocal(it)
                updateUI(it)
            })
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        Nammu.onRequestPermissionsResult(requestCode, permissions, grantResults)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, intent: Intent?) {

        super.onActivityResult(requestCode, resultCode, intent)
        if (resultCode == Activity.RESULT_OK) {


            enableConfirmButton()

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
                    } catch (e: RuntimeException) {
                        Toast.makeText(activity, "Can't load image", Toast.LENGTH_SHORT).show()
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

    private fun enableConfirmButton() {
        rootView.btn_save_profile_edits.isEnabled = true
        rootView.btn_save_profile_edits.setBackgroundResource(R.drawable.btn_confirm_active_bg)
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


        //check is national ID is less than minimum
        if (rootView.etNationalId_personal_profile.text!!.trim().length < 10) {
            rootView.etNationalId_personal_profile.error = getString(R.string.enter_minimum_10_letters)
            return false
        }



        // check email is entered but not valid
        val emailStr: String = rootView.et_email_personal_profile.text.toString()
        if (!Patterns.EMAIL_ADDRESS.matcher(emailStr).matches() && emailStr != "") {
            rootView.et_email_personal_profile.error = getString(R.string.enter_valid_mail)
            return false
        }


        //check if accessToken not found
        if (FastSave.getInstance().getString(USER_ACCESS_TOKEN, "") == "") {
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
                if (user.name == s.toString()) {
                    disableConfirmButton()
                } else {
                    enableConfirmButton()
                }

            }
        })

        rootView.et_email_personal_profile.addTextChangedListener(object : TextWatcher {

            override fun afterTextChanged(s: Editable) {}

            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                if (user.email == s.toString()) {
                    disableConfirmButton()
                } else {
                    enableConfirmButton()
                }

            }
        })

        rootView.radiogroup_gender_personal_profile.setOnCheckedChangeListener { group, checkedId ->

            if (user.gender == if (rootView.radioMale_personal_profile.isChecked) GENDER_MALE else GENDER_FEMALE)
                disableConfirmButton()
            else
                enableConfirmButton()

        }

        rootView.etNationalId_personal_profile.addTextChangedListener(object : TextWatcher {

            override fun afterTextChanged(s: Editable) {}

            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                if (user.nationalId == s.toString()) {
                    disableConfirmButton()
                } else {
                    enableConfirmButton()
                }

            }
        })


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
        fun onPersonalProfileFragmentInteraction(user: User)
    }
}
