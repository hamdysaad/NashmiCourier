package com.mnasat.nashmi.courier.ui.activity.completeprofile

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


class CompleteProfileActivity : BaseActivity() {
    var user: User = User()
    var type : Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        hideActionBar(supportActionBar = supportActionBar)
        setContentView(R.layout.activity_complete_profile)

        val model = ViewModelProviders.of(this).get(CompleteProfileViewModel::class.java)



        btn_finish_profile.setOnClickListener { it ->

            //check Validation
            if (!validate()) {
                return@setOnClickListener
            }

            // saving is success
            model.saveUserInfo(user = user)

            //observe status
            model.state.observe(this, Observer<String> {
                if (it == STATUS_SUCCESS) {
                    Toast.makeText(this, getString(R.string.save_user_info_successfully), Toast.LENGTH_SHORT).show()
                    this.finish()
                    startActivity(Intent(this, EnableLocationActivity::class.java))
                }

            })

            model.message.observe(this, Observer<String> {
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


    override fun onActivityResult(requestCode: Int, resultCode: Int,
                                  data: Intent?) {
        if (resultCode == Activity.RESULT_OK) {

            if (requestCode == RC_OPEN_CAMERA) {
                user.profilePicture = getCapturedImageFromCamera(this)
               when(type) {
                   1 -> iv_profile_picture.setImageBitmap(user.profilePicture)
                   2 -> ivIdPhoto.setImageBitmap(user.profilePicture)
               }

            }

            if (requestCode == RC_OPEN_GALLERY) {
                user.profilePicture = getSelectedImageFromGallery(this, data)
                when(type) {
                    1 -> iv_profile_picture.setImageBitmap(user.profilePicture)
                    2 -> ivIdPhoto.setImageBitmap(user.profilePicture)
                }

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
        if (!Patterns.EMAIL_ADDRESS.matcher(et_email.text.toString()).matches() && et_email.text.toString() != "") {
            et_email.error = getString(R.string.enter_valid_mail)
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
        user.token = getTokenFromsharedPreference(context = baseContext)
        user.gender = if (radioMale.isChecked) GENDER_MALE else GENDER_FEMALE

        return true
    }


}


