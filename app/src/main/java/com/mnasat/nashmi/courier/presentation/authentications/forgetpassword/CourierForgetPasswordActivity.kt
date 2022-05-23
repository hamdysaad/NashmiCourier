package com.mnasat.nashmi.courier.presentation.authentications.forgetpassword

import android.content.Context
import android.content.Intent
import androidx.lifecycle.LiveData
import androidx.lifecycle.observe
import base.shgardi.basestructure.base.authentication.createPassword.base.AbstractCreatePasswordActivity
import base.shgardi.basestructure.base.authentication.verificationActivity.model.SetUserPasswordResponse
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.presentation.authentication.AuthScreenName
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.local.prefrences.UserSettingPrefs
import com.mnasat.nashmi.courier.presentation.authentication.loginandsignup.CourierLoginAndSignupActivity
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity
import com.mnasat.nashmi.courier.presentation.utiles.LogoutUtils
import org.koin.android.ext.android.inject

@Deprecated("")
class CourierForgetPasswordActivity : AbstractCreatePasswordActivity() {


    private val logoutUtils by inject<LogoutUtils>()

    override fun onCreatePasswordSuccess(phoneNumber: String?) {

        getCreatePasswordViewModel().getProfile().observe(this) {

            hideDialogLoading()

            when (it.status) {

                Status.LOADING -> showDialogLoading()

                Status.SUCCESS -> {
                    UserSettingPrefs.setOpenChangePassword(false)
                    MainActivity.start(this)
                    toast(it.message ?: getString(R.string.password_changed_successfully))
                    finish()
                }
                else -> {
                    logoutUtils.logOut()
                    UserSettingPrefs.setOpenChangePassword(false)
                    CourierLoginAndSignupActivity.start(
                        this,
                        AuthScreenName.LoginWithPassword,
                        phoneNumber
                    )
                    finish()
                    toast(it.message ?: getString(R.string.anErrorOccured))
                }
            }

        }

    }


    override fun createPassword(pass: String): LiveData<Resource<SetUserPasswordResponse?>> {
        return getCreatePasswordViewModel().forgetPassword(pass)
    }


    companion object {

        fun start(context: Context?) {
            UserSettingPrefs.setOpenChangePassword(true)
            context?.startActivity(Intent(context, CourierForgetPasswordActivity::class.java))
        }
    }

}