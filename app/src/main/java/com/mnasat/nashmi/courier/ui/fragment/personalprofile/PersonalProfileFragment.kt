package com.mnasat.nashmi.courier.ui.fragment.personalprofile


import android.app.Activity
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
import kotlinx.android.synthetic.main.fragment_personal_profile.*
import kotlinx.android.synthetic.main.fragment_personal_profile.view.*
import pl.aprilapps.easyphotopicker.DefaultCallback
import pl.aprilapps.easyphotopicker.EasyImage
import java.io.File
import android.arch.lifecycle.Observer
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.User
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.ProfileResponse


class PersonalProfileFragment : Fragment() {
    var profilePicture: Bitmap? = null
    var user: User = User()
    var profileInfo: ProfileResponse.ProfileInfo = ProfileResponse().ProfileInfo()
    lateinit var rootView: View
   lateinit var model: PersonalProfileViewModel
    //observables
    var editedName: String = ""
    var editedEmail: String = ""
    var editedGender: String = ""

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {

        val token = getTokenFromsharedPreference(this.context!!)

        //init
        rootView = inflater.inflate(R.layout.fragment_personal_profile, container, false)
        model = ViewModelProviders.of(this).get(PersonalProfileViewModel::class.java)


        //observables
        editedName = PrefsUtils.getUserInfo(this.context!!).name
        editedEmail = PrefsUtils.getUserInfo(this.context!!).email
        editedGender = PrefsUtils.getUserInfo(this.context!!).gender

        //actions
        actions()


        model.getUser(FastSave.getInstance().getString(USER_ACCESS_TOKEN,""))

        //load info from local
        user = PrefsUtils.getUserInfo(this.context!!)
        /*rootView.et_full_name_personal_profile.setText(user.name)
        rootView.et_email_personal_profile.setText(user.email)
        if (user.gender == GENDER_MALE)
            rootView.radioMale_personal_profile.isChecked = true
        else
            rootView.radioFemale_personal_profile.isChecked = true*/
        setImage(user.profilePicturePath, rootView.iv_profile_picture_personal_profile, context = this.context!!)


        //update profile
        rootView.btn_save_profile_edits.setOnClickListener {
            if (validate(rootView)) {
                val profileInfo: ProfileResponse.ProfileInfo = ProfileResponse().ProfileInfo()
                profileInfo.fullName = rootView.et_full_name_personal_profile.text.toString()
                profileInfo.email = rootView.et_email_personal_profile.text.toString()
                profileInfo.gender = if (rootView.radioMale_personal_profile.isChecked) GENDER_MALE else GENDER_FEMALE
                if (rootView.iv_profile_picture_personal_profile.drawable != null) {
                    profileInfo.profilePicture = (rootView.iv_profile_picture_personal_profile.getDrawable() as BitmapDrawable).bitmap.toBase64()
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

                rootView.btn_save_profile_edits.isEnabled = false
            }
        }

        return rootView
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        model.profileInfo.observe(this, Observer {
            if (it !=null){
                et_full_name_personal_profile.setText(it.fullName)
                et_email_personal_profile.setText(it.email)
                if (it.gender == GENDER_MALE)
                    radioMale_personal_profile.isChecked = true
                else
                    radioFemale_personal_profile.isChecked = true
            }
        })
    }
    override fun onActivityResult(requestCode: Int, resultCode: Int, intent: Intent?) {

        if (resultCode == Activity.RESULT_OK) {
            if (requestCode == RC_OPEN_CAMERA) {
                EasyImage.handleActivityResult(requestCode, resultCode, intent, activity, object : DefaultCallback() {
                    override fun onImagePickerError(e: Exception?, source: EasyImage.ImageSource?, type: Int) {
                        e!!.printStackTrace()
                    }

                    override fun onImagesPicked(imageFiles: List<File>, source: EasyImage.ImageSource, easyImageType: Int) {
                        user.profilePicturePath = imageFiles[0].absoluteFile.toString()
                        setImage(user.profilePicturePath, rootView.iv_profile_picture_personal_profile, context = requireContext())


                    }
                })
            }

            if (requestCode == RC_OPEN_GALLERY) {
                profilePicture = getSelectedImageFromGallery(this.activity!!, intent)
                if (profilePicture == null) {
                    Toast.makeText(context, "invalid image", Toast.LENGTH_SHORT).show()
                    return
                }
                rootView.iv_profile_picture_personal_profile.setImageBitmap(profilePicture)


            }

            //enable save button because user chosse another photo
            btn_save_profile_edits.isEnabled = true
        }
    }

    private fun validate(rootView: View): Boolean {

        //check InternetConnection
        if (!isInternetConnected(this.context!!)) {
            activity!!.startActivity(Intent(activity, NoInternetConnection::class.java))
            return false
        }

        //check is fullname is empty
        if (rootView.et_full_name_personal_profile.text.toString() == "") {
            rootView.et_full_name_personal_profile.error = getString(R.string.name_is_required)
            return false
        }

        //check is fullname is less than minimum
        if (rootView.et_full_name_personal_profile.text!!.length < 3) {
            rootView.et_full_name_personal_profile.error = getString(R.string.enter_minimum_3_letters)
            return false
        }

        // check email is entered but not valid
        val emailStr: String = rootView.et_email_personal_profile.text.toString()
        if (!Patterns.EMAIL_ADDRESS.matcher(emailStr).matches() && emailStr != "") {
            rootView.et_email_personal_profile.error = getString(R.string.enter_valid_mail)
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
        rootView.iv_profile_picture_personal_profile.setOnClickListener {
            openPickupImageDialog(activity!!)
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

}
