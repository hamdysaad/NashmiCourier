package com.mnasat.nashmi.courier.presentation.splash

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import base.shgardi.basestructure.base.BaseActivity
import base.shgardi.basestructure.base.FlavorType
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.presentation.authentication.AuthScreenName
import com.mnasat.nashmi.courier.BuildConfig
import com.mnasat.nashmi.courier.CommonPrefs
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivitySplashBinding
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.authentication.loginandsignup.CourierLoginAndSignupActivity
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity
import com.mnasat.nashmi.courier.presentation.authentications.CourierCreatePasswordActivity
import com.mnasat.nashmi.courier.presentation.authentications.forgetpassword.CourierForgetPasswordActivity
import com.mnasat.nashmi.courier.presentation.authentications.login.CourierLoginWithPhoneActivity
import com.mnasat.nashmi.courier.presentation.completeprofile.NewestCourierCompleteProfileActivity
import com.mnasat.nashmi.courier.presentation.forceupdate.ForceUpdateActivity
import com.mnasat.nashmi.courier.presentation.shagardicourierpending.PendingActivity
import com.mnasat.nashmi.courier.presentation.utiles.isInternetConnected
import com.mnasat.nashmi.courier.presentation.utiles.orderId
import org.koin.androidx.viewmodel.ext.android.viewModel
import timber.log.Timber

@SuppressLint("CustomSplashScreen")
class SplashActivity : BaseActivity<ActivitySplashBinding>() {

    private val viewModel: SplashActivityViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
    }

    private fun getConfigThenPrepareApp() {
        viewModel.getGeneralConfig().observe(this) {
            when (it.status) {
                Status.LOADING -> {
                }
                else -> prepareApp()
            }
        }
    }

    private fun prepareApp() {
        viewModel.prepareApp(this).observe(this) {
            when (it) {

                is PrepareAppForceUpdate -> {
                    openForceUpdateActivity(it)
                }
                is PrepareAppCompleteProfileAction -> {
                    openCompleteProfileActivity(it)
                }
                is PrepareAppCreateOpenHomeAction -> {
                    openHomeActivity(it)
                }
                is PrepareAppCreatePasswordAction -> {
                    openCreatePasswordActivity(it)
                }
                is PrepareAppLogoutAction -> {
                    logout(it)
                }
                is PrepareAppChangePassword -> {
                    openResetPassword()
                }
                is PrepareAppSuspendAction -> {
                    openSuspendActivity()
                }
                is PrepareAppErrorAction -> {

                    val msg = if (isInternetConnected(this)) {
                        it.message ?: getString(R.string.anErrorOccured)
                    } else
                        getString(R.string.no_internet_connection)

                    AlertDialog.Builder(this)
                        .setMessage(msg)
                        .setPositiveButton(R.string.retry) { p0, p1 ->
                            getConfigThenPrepareApp()
                            p0.dismiss()
                        }
                        .setNegativeButton(R.string.close) { p0, p1 -> finish() }
                        .create()
                        .show()
                }
            }

        }
    }

    private fun openResetPassword() {
        CourierLoginAndSignupActivity.start(this,AuthScreenName.ResetPassword)
        finish()
    }

    private fun openSuspendActivity() {
        startActivity(Intent(this, PendingActivity::class.java))
        finish()
    }

    private fun logout(it: PrepareAppLogoutAction) {
        CourierLoginAndSignupActivity.start(this,AuthScreenName.VerifyAccount)
        finish()
    }

    private fun openCreatePasswordActivity(it: PrepareAppCreatePasswordAction) {
        CourierLoginAndSignupActivity.start(this,AuthScreenName.CreatePassword)
        finish()
    }

    private fun openHomeActivity(it: PrepareAppCreateOpenHomeAction?) {
        val id = intent?.getStringExtra(orderId)
        val notificationType = intent?.getStringExtra("notificationType")
        Timber.e("checkNotificaiton $notificationType $id")
        startActivity(Intent(this@SplashActivity, MainActivity::class.java).apply {
            putExtra(orderId, id)
            putExtra("notificationType", notificationType)
        })
        finish()
    }

    private fun openCompleteProfileActivity(it: PrepareAppCompleteProfileAction) {
        CourierLoginAndSignupActivity.start(this,AuthScreenName.CreateProfile)
        finish()
    }

    private fun openForceUpdateActivity(it: PrepareAppForceUpdate) {
        if (BuildConfig.QA != FlavorType.PROD.value)
            openHomeActivity(null)
        else
            startActivity(Intent(this@SplashActivity, ForceUpdateActivity::class.java))
    }

    override val layoutRes: Int
        get() = R.layout.activity_splash

    override fun initUI(savedInstanceState: Bundle?) {
        binding.slogan = CommonPrefs.getSlogan()

        getConfigThenPrepareApp()
    }


}
