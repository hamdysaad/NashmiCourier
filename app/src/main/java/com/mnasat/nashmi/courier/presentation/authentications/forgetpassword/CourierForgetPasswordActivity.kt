package com.mnasat.nashmi.courier.presentation.authentications.forgetpassword

import android.content.Context
import android.content.Intent
import androidx.lifecycle.LiveData
import androidx.lifecycle.observe
import base.shgardi.basestructure.base.authentication.createPassword.base.AbstractCreatePasswordActivity
import base.shgardi.basestructure.base.authentication.verificationActivity.model.SetUserPasswordResponse
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.presentation.authentications.login.CourierLoginWithPasswordActivity
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.local.prefrences.UserSettingPrefs

class CourierForgetPasswordActivity : AbstractCreatePasswordActivity() {

    override fun onCreatePasswordSuccess(phoneNumber: String?) {

        getCreatePasswordViewModel().getProfile().observe(this) {

            hideDialogLoading()

            when (it.status) {

                Status.LOADING -> showDialogLoading()

                Status.SUCCESS -> {
                    reOpenLoginWithFinish(phoneNumber)
                }
                else -> {
                    toast(it.message ?: getString(R.string.anErrorOccured))
                    reOpenLoginWithFinish(phoneNumber)
                }
            }

        }

    }

    private fun reOpenLoginWithFinish(phoneNumber: String?) {
        UserSettingPrefs.setOpenChangePassword(false)
        CourierLoginWithPasswordActivity.start(this, phoneNumber)
        finish()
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