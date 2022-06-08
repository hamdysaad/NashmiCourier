package com.mnasat.nashmi.courier.presentation.authentication.suspension

import android.content.Context
import android.content.Intent
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.presentation.authentication.suspention.TempSuspendedActivity
import com.google.firebase.auth.FirebaseAuth
import com.mnasat.nashmi.courier.clean.presentation.order_process.handlers.NavigationHandler
import com.mnasat.nashmi.courier.presentation.authentication.CompleteProfilePrefs
import com.mnasat.nashmi.courier.presentation.authentication.loginandsignup.CourierLoginAndSignupActivity
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity
import com.mnasat.nashmi.courier.presentation.settings.SettingViewModel
import io.intercom.android.sdk.Intercom
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class CourierSuspensionActivity : TempSuspendedActivity() {
    private val profilePref by inject<ProfilePref>()
    private val settingViewModel: SettingViewModel by viewModel()

    override fun onContactBtnClicked() {
        if (!isLoggedIn)
            Intercom.client().registerUnidentifiedUser()
        NavigationHandler.navigateToCustomerSupport(this)
    }

    override fun onDoneBtnClicked() {
        if (isLoggedIn) {
            performLogoutAction()
        } else {
            performDoneAction()
        }
    }

    private fun performDoneAction() {
        finish()
    }

    private fun performLogoutAction() {
        logout()
    }

    private fun logout() {
        settingViewModel.logout()
        settingViewModel.logoutLiveData.observe(this) {
            when (it.status) {

                Status.LOADING -> showDialogLoading()

                else -> {
                    hideDialogLoading()
                    FirebaseAuth.getInstance().signOut()
                    profilePref.clear()
                    CompleteProfilePrefs.clear()
                    CourierLoginAndSignupActivity.start(this)
                    finish()
                }

            }
        }
    }

    override fun onTimerFinished() {
        MainActivity.start(this, showUnsuspendedDialog = true)
        finish()
    }

    override fun onBackPressed() {
        return
    }

    companion object {
        fun start(
            context: Context,
            reason: String,
            isTemp: Boolean,
            time: Long,
            loggedIn: Boolean
        ) {
            val intent = Intent(context, CourierSuspensionActivity::class.java)
            intent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        or Intent.FLAG_ACTIVITY_CLEAR_TOP
                        or Intent.FLAG_ACTIVITY_CLEAR_TASK
            )
            intent.putExtra(SUSPENDED_REASON, reason)
            intent.putExtra(IS_TEMP_SUSPENDED, isTemp)
            intent.putExtra(SUSPENDED_TIME, time)
            intent.putExtra(IS_LOGGED_IN, loggedIn)
            context.startActivity(intent)
        }
    }

}