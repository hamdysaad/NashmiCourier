package com.mnasat.nashmi.courier.presentation.authentication.loginandsignup

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import base.coreresource.BaseColors
import base.shgardi.basestructure.presentation.dialogs.UnSuspendDialog
import com.mnasat.nashmi.courier.presentation.authentication.suspension.CourierSuspensionActivity
import com.mnasat.nashmi.courier.presentation.authentication.verifyemail.CourierVerifyEmailActivity
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity
import com.mnasat.nashmi.courier.presentation.updatelocation.UpdateDriverLocationSingle
import com.shgardi.authentication.R
import com.shgardi.authentication.databinding.ActivityAuthenticationBinding
import com.shgardi.authentication.presentation.AuthScreenName
import com.shgardi.authentication.presentation.LoginAndSignupActivity
import com.shgardi.basecore.data.UserType
import com.shgardi.basecore.utils.setSystemBarAppearance
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class CourierLoginAndSignupActivity : LoginAndSignupActivity<ActivityAuthenticationBinding>() {

    @Inject
    lateinit var updateDriverLocationSingle: UpdateDriverLocationSingle

    private val getUserProfileViewModel by viewModels<GetCourierLoginAndSignupViewModel>()

    override fun getUserType(): Int = UserType.DRIVER.typeId

    override fun initUI(savedInstanceState: Bundle?) {
        super.initUI(savedInstanceState)
        if (intent.getBooleanExtra(OPEN_USER_UNSUSPENDED_DIALOG, false))
            UnSuspendDialog(this).showDialog { }

        setSystemBarAppearance(BaseColors.white)
    }

    override val layoutRes: Int
        get() = R.layout.activity_authentication

    override fun goToMainScreen(withoutLogin: Boolean) {
        getUserProfileViewModel.getLocaleUserData {

            updateDriverLocationSingle.setIsDedicated(it.isDedicatedCourier)

            if (it.shouldShowVerifyEmailScreen) {
                CourierVerifyEmailActivity.start(
                    this,
                    openHomeWhenClose = true,
                    openOnEnterConfirmEmailScreen = false
                )
            } else {
                MainActivity.start(this)
            }
            finish()
        }
    }

    override fun goToUserSuspendedScreen(
        reason: String,
        tempSuspended: Boolean,
        time: Long,
        loggedIn: Boolean
    ) {
        CourierSuspensionActivity.start(
            context = this,
            loggedIn = false
        )
    }

    companion object {

        const val OPEN_USER_UNSUSPENDED_DIALOG = "open_unsuspended_dialog"

        fun start(
            context: Context,
            authScreenName: AuthScreenName = AuthScreenName.VerifyAccount,
            phoneNumber: String? = null,
            openUserUnsuspendedDialog: Boolean = false
        ) {
            context.startActivity(Intent(context, CourierLoginAndSignupActivity::class.java)
                .apply {
                    putExtra(OPEN_ON_SCREEN, authScreenName)
                    putExtra(PHONE_NUMBER, phoneNumber)
                    putExtra(OPEN_USER_UNSUSPENDED_DIALOG, openUserUnsuspendedDialog)
                    addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK
                                or Intent.FLAG_ACTIVITY_CLEAR_TOP
                                or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    )
                })
        }
    }

}