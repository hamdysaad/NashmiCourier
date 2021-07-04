package com.mnasat.nashmi.courier.presentation.shagardicourierpending


import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.lifecycle.ViewModelProviders
import base.shgardi.basestructure.App_base.auth.Auth
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.base.authentication.completeProfile.User
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.utils.ToastUtils
import com.appizona.yehiahd.fastsave.FastSave
import com.google.firebase.auth.FirebaseAuth
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.ProfileResponse
import com.mnasat.nashmi.courier.notifications.fcm.FCMManager
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.MainActivityViewModel
import com.mnasat.nashmi.courier.presentation.authentications.login.CourierLoginWithPhoneActivity
import com.mnasat.nashmi.courier.presentation.base.BaseActivity
import com.mnasat.nashmi.courier.presentation.logout.LogoutDialog
import com.mnasat.nashmi.courier.presentation.nointernetconnection.NoInternetConnection
import com.mnasat.nashmi.courier.presentation.settings.SettingViewModel
import com.mnasat.nashmi.courier.presentation.splash.SplashActivity
import com.mnasat.nashmi.courier.presentation.supportchat.startSupportChat
import com.mnasat.nashmi.courier.presentation.utiles.*
import kotlinx.android.synthetic.main.activity_pending.*
import kotlinx.android.synthetic.main.main_toolbar.view.*
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class PendingActivity : BaseActivity(), View.OnClickListener {
    private val logoutUtils by inject<LogoutUtils>()

    val auth by inject<Auth>()
    val profilePref by inject<ProfilePref>()

    var isSuspended: String? = ""
    private lateinit var model: SettingViewModel
    val mainActivityViewModel: MainActivityViewModel by viewModel()
    private val pendingActivityViewModel : PendingActivityViewModel by viewModel()
    var user: User = User()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pending)
        model = ViewModelProviders.of(this).get(SettingViewModel::class.java)
       // viewModel = ViewModelProviders.of(this).get(SplashActivityViewModel::class.java)

        val intent = intent
        if (intent?.getStringExtra(IS_SUSPENDED) != null) {
            isSuspended = intent.getStringExtra(IS_SUSPENDED)
            if (isSuspended == "1") {
                tvSuspended.visibility = View.VISIBLE
                tvWaiting.text = getString(R.string.make_sure_account_is_activated)
                imageView.setImageResource(R.drawable.ic_user_suspended)
            }
        }


        toolbar.tvCustomToolbarText.text = getString(R.string.sagardi_agancy)
        toolbar.ib_menu_main_fragment.visibility = View.GONE
        toolbar.ibNotification.visibility = View.GONE
        when {
            NetworkingUtils.isNetworkConnected -> {
                mainActivityViewModel.getUser()
                observeDriverActivationStatus()
            }

            else ->
                startActivity(Intent(this, NoInternetConnection::class.java))
        }

        observeProfileInfo()

        model.logoutLiveData.observe(this, {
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
        btnTwokolna.setOnClickListener(this)
    }

    override fun onClick(v: View?) {
        when (v) {
            btnLogout -> {
                LogoutDialog.showDialog(this, object : LogoutDialog.LogoutDialogListener {
                    override fun onLogout() {
                        model.logout()
                    }
                })
            }

            btnIntercom -> {
                if (NetworkingUtils.isNetworkConnected) {
//                    Intercom.client().displayMessenger()
                    startSupportChat(this)
                } else
                    startActivity(Intent(this, NoInternetConnection::class.java))
            }
            btnTwokolna -> {
                when {
                    NetworkingUtils.isNetworkConnected -> openWebViewActivity(
                        APPLY_TAWAKKALNA_URL,
                        getString(R.string.apply_tawakkalna),
                        this
                    )
                    else -> Toast.makeText(
                        this,
                        getString(R.string.no_internet),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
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
                    } else if (isSuspended) {
                        tvWaiting.text = getString(R.string.account_is_suspended)
                    }
                } else {
                    startActivity(Intent(this, SplashActivity::class.java))
                    finish()
                }
            }
        })
    }

    private fun observeProfileInfo() {
        mainActivityViewModel.profileInfoLiveData.observe(this, {
            if (it != null) {
                it.data?.let { it1 -> saveLocale(it1) }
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
                val restartApp = Intent(this, CourierLoginWithPhoneActivity::class.java)
                restartApp.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                restartApp.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                restartApp.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK
                finish()
                startActivity(restartApp)
            }
            } else {
                doToast(this, getString(R.string.failed_to_logout))
            }
    }

    private fun saveLocale(it: ProfileResponse) {
        profilePref.setUserInfo(profilePref.getUserInfo().apply {
            name = it.fullName
            email = it.email
            gender = it.gender
            profilePictureUrl = it.profilePictureUrl
            nationalId = it.nationalId
        })
    }

    override fun onBackPressed() {
        val intent = Intent(this, CourierLoginWithPhoneActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
