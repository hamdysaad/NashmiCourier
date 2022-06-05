package com.mnasat.nashmi.courier.presentation

import android.os.Bundle
import androidx.lifecycle.observe
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.intercom.logoutFromIntercom
import base.shgardi.basestructure.presentation.suspention.TempSuspendedActivity
import com.appizona.yehiahd.fastsave.FastSave
import com.google.firebase.auth.FirebaseAuth
import com.mnasat.nashmi.courier.clean.presentation.order_process.handlers.NavigationHandler
import com.mnasat.nashmi.courier.notifications.fcm.FCMManager
import com.mnasat.nashmi.courier.presentation.authentication.CompleteProfilePrefs
import com.mnasat.nashmi.courier.presentation.authentication.loginandsignup.CourierLoginAndSignupActivity
import com.mnasat.nashmi.courier.presentation.logout.LogoutDialog
import com.mnasat.nashmi.courier.presentation.settings.SettingViewModel
import com.mnasat.nashmi.courier.presentation.utiles.FALSE
import com.mnasat.nashmi.courier.presentation.utiles.IS_FIRST_LOGIN
import com.mnasat.nashmi.courier.presentation.utiles.IS_TOKEN_REFRESHED
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class CourierSuspensionActivity : TempSuspendedActivity() {
    private val profilePref by inject<ProfilePref>()
    private  val settingViewModel : SettingViewModel by viewModel()
    val logoutDialog = LogoutDialog()

    override fun onContactBtnClicked() {
        NavigationHandler.navigateToCustomerSupport(this)
    }

    override fun onDoneBtnClicked() {
       if (isLoggedIn) {
           performLogoutAction()
       }else {
           performDoneAction()
       }
    }

    private fun performDoneAction() {
        finish()
    }
    private fun performLogoutAction() {
        logoutDialog.showDialog()
        logoutDialog.initialize(this, object : LogoutDialog.LogoutDialogListener{
            override fun onLogout() {
                logout()
            }

        })
    }

    private fun logout() {
        settingViewModel.logout()
        settingViewModel.logoutLiveData.observe(this) {
            when (it.status) {

                Status.LOADING -> showDialogLoading()

                else ->{
                    hideDialogLoading()
                    FirebaseAuth.getInstance().signOut()
                    profilePref.clear()
                    CompleteProfilePrefs.clear()
                    FCMManager.deleteFCMToken()
                    FastSave.getInstance().clearSession()
                    FastSave.getInstance().saveString(IS_FIRST_LOGIN, FALSE)
                    FastSave.getInstance().saveString(IS_TOKEN_REFRESHED, "false")
                    logoutFromIntercom()
                    CourierLoginAndSignupActivity.start(this)
                    finish()
                }

            }
        }
    }

    override fun onTimerFinished() {
        toast("timer finished")
    }

}