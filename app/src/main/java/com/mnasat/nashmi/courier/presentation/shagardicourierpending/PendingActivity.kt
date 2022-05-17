package com.mnasat.nashmi.courier.presentation.shagardicourierpending


import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.lifecycle.Observer
import base.shgardi.basestructure.app_base.auth.Auth
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.base.authentication.completeProfile.User
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.presentation.authentication.AuthScreenName
import base.shgardi.basestructure.utils.ToastUtils
import com.appizona.yehiahd.fastsave.FastSave
import com.google.firebase.auth.FirebaseAuth
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.base.NashmiApplication
import com.mnasat.nashmi.courier.clean.presentation.order_process.handlers.NavigationHandler
import com.mnasat.nashmi.courier.domain.models.responses.ProfileResponse
import com.mnasat.nashmi.courier.notifications.fcm.FCMManager
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.MainActivityViewModel
import com.mnasat.nashmi.courier.presentation.authentication.CourierAuthenticationActivity
import com.mnasat.nashmi.courier.presentation.base.BaseActivity
import com.mnasat.nashmi.courier.presentation.courierprofile.ProfileViewModel
import com.mnasat.nashmi.courier.presentation.logout.LogoutDialog
import com.mnasat.nashmi.courier.presentation.nointernetconnection.NoInternetConnection
import com.mnasat.nashmi.courier.presentation.settings.SettingViewModel
import com.mnasat.nashmi.courier.presentation.splash.SplashActivity
import com.mnasat.nashmi.courier.presentation.utiles.*
import kotlinx.android.synthetic.main.activity_pending.*
import kotlinx.android.synthetic.main.main_toolbar.view.*
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class PendingActivity : BaseActivity(), View.OnClickListener {
    private val logoutUtils by inject<LogoutUtils>()

    val auth by inject<Auth>()
    val profilePref by inject<ProfilePref>()
    val logoutDialog = LogoutDialog()

    var isSuspended: String? = ""
    private val settingViewModel: SettingViewModel by viewModel()
    private val profileViewModel by  viewModel<ProfileViewModel>()

    val mainActivityViewModel: MainActivityViewModel by viewModel()
    private val pendingActivityViewModel: PendingActivityViewModel by viewModel()
    var user: User = User()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pending)

        val intent = intent
        if (intent?.getStringExtra(IS_SUSPENDED) != null) {
            isSuspended = intent.getStringExtra(IS_SUSPENDED)
//            if (isSuspended == "1") {
//                tvSuspended.visibility = View.VISIBLE
//                tvWaiting.text = getString(R.string.make_sure_account_is_activated)
//                imageView.setImageResource(R.drawable.ic_user_suspended)
//            }
        }


        mainActivityViewModel.isSuspended.observe(this, Observer {isCourierSuspended->
            if (isCourierSuspended?.isSuspend == false) {
                if (auth.isLoggedIn()) {
                    val intent = Intent(this, MainActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    NashmiApplication.context.startActivity(intent)
                } else {
                    val intent = Intent(
                        this,
                        //CourierLoginWithPhoneActivity::class.java
                        CourierAuthenticationActivity::class.java
                    )
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    NashmiApplication.context.startActivity(intent)
                }
            }
        })

        logoutDialog.initialize(this,object : LogoutDialog.LogoutDialogListener {
            override fun onLogout() {
                this@PendingActivity.settingViewModel.logout()
            }
        })

        when {
            NetworkingUtils.isNetworkConnected -> {
                profileViewModel.getUser()
                observeDriverActivationStatus()
            }

            else ->
                startActivity(Intent(this, NoInternetConnection::class.java))
        }

        this.settingViewModel.logoutLiveData.observe(this, {
            hideDialogLoading()
            when (it.status) {
                Status.LOADING -> showDialogLoading()
                Status.SUCCESS -> {
                    val isLoggedOut = it.data ?: false
                    doLogout(isLoggedOut)
                }
                else -> ToastUtils.showErrorToast(
                    this,
                    it.message ?: getString(R.string.anErrorOccured)
                )
            }
        })

        btnLogout.setOnClickListener(this)
        btnIntercom.setOnClickListener(this)
        //    btnTwokolna.setOnClickListener(this)
    }

    override fun onClick(v: View?) {
        when (v) {
            btnLogout -> {
                logoutDialog.showDialog()
            }

            btnIntercom -> {
                NavigationHandler.navigateToCustomerSupport(this)
            }
//            btnTwokolna -> {
//                when {
//                    NetworkingUtils.isNetworkConnected -> openWebViewActivity(
//                        APPLY_TAWAKKALNA_URL,
//                        getString(R.string.apply_tawakkalna),
//                        this
//                    )
//                    else -> Toast.makeText(
//                        this,
//                        getString(R.string.no_internet),
//                        Toast.LENGTH_SHORT
//                    ).show()
//                }
//            }
        }
    }


    private fun observeDriverActivationStatus() {
        pendingActivityViewModel.driverActivateResponse.observe(this, { driverStatusResponse ->
            if (driverStatusResponse != null) {
                val isActivated = driverStatusResponse.data?.isActivated ?: false
                val isSuspended = driverStatusResponse.data?.isSuspended ?: false
                val userAccessToken = auth.getAccessToken()

                if (!userAccessToken.isNullOrEmpty()) {
                    if (isActivated && !isSuspended) {
                        val intent = Intent(this, MainActivity::class.java)
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        startActivity(intent)
                    }
                } else {
                    startActivity(Intent(this, SplashActivity::class.java))
                    finish()
                }
            }
        })
    }

    private fun doLogout(isLoggedOut: Boolean) {
        if (isLoggedOut) {
            try {
                logoutUtils.logOut()
            } catch (e: Exception) {

                FCMManager.deleteFCMToken()
                FastSave.getInstance().clearSession()
                FirebaseAuth.getInstance().signOut()
                FastSave.getInstance().saveString(IS_FIRST_LOGIN, FALSE)
//                val restartApp = Intent(this,
//                  // CourierLoginWithPhoneActivity::class.java
//                     CourierAuthenticationActivity::class.java
//                )
//                restartApp.flags = Intent.FLAG_ACTIVITY_NEW_TASK
//                restartApp.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
//                restartApp.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK
//
//
//                startActivity(restartApp)
                CourierAuthenticationActivity.start(this,AuthScreenName.VerifyAccount)
                finish()
            }
        } else {
            doToast(this, getString(R.string.failed_to_logout))
        }
    }

//    override fun onBackPressed() {
//        val intent = Intent(this, CourierLoginWithPhoneActivity::class.java)
//        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
//        startActivity(intent)
//        finish()
//    }
}
