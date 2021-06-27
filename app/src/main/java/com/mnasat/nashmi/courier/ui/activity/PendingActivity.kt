package com.mnasat.nashmi.courier.ui.activity

/*import io.intercom.android.sdk.Intercom
import io.intercom.android.sdk.UserAttributes*/
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import base.shgardi.basestructure.App_base.auth.Auth
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.base.authentication.completeProfile.User
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.utils.ToastUtils
import com.appizona.yehiahd.fastsave.FastSave
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.enhance_auth.auth.courierLogin.CourierLoginActivity
import com.mnasat.nashmi.courier.enhance_auth.splash.SplashActivity
import com.mnasat.nashmi.courier.fcm.FCMManager
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.ProfileResponse
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import com.mnasat.nashmi.courier.ui.activity.main.APPLY_TAWAKKALNA_URL
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivityViewModel
import com.mnasat.nashmi.courier.ui.activity.nointernetconnection.NoInternetConnection
import com.mnasat.nashmi.courier.ui.activity.splash.SplashActivityViewModel
import com.mnasat.nashmi.courier.ui.dialogs.LogoutDialog
import com.mnasat.nashmi.courier.ui.fragment.settings.SettingViewModel
import com.mnasat.nashmi.courier.ui.supportChat.ui.activity.startSupportChat
import com.mnasat.nashmi.courier.utilis.*
import kotlinx.android.synthetic.main.activity_pending.*
import kotlinx.android.synthetic.main.custom_toolbar.view.*
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class PendingActivity : BaseActivity(), View.OnClickListener {

    val auth by inject<Auth>()
    val profilePref by inject<ProfilePref>()

    var isSuspended: String? = ""
    private lateinit var model: SettingViewModel
    val mainActivityViewModel: MainActivityViewModel by viewModel()
    private lateinit var viewModel: SplashActivityViewModel
    var user: User = User()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pending)
        model = ViewModelProviders.of(this).get(SettingViewModel::class.java)
        viewModel = ViewModelProviders.of(this).get(SplashActivityViewModel::class.java)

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

        model.logout().observe(this, androidx.lifecycle.Observer {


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
        viewModel.getDriverActivationState().observe(this, Observer { driverStatusResponse ->
            if (driverStatusResponse != null) {
                val isActivated = driverStatusResponse.response.isActivated
                val isSuspended = driverStatusResponse.response.isSuspended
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
        mainActivityViewModel.profileInfo.observe(this, Observer {
            if (it != null) {
                FastSave.getInstance().saveString(USER_NAME, it.fullName)
                FastSave.getInstance().saveString(USER_EMAIL, it.email)
                FastSave.getInstance().saveString(DRIVER_PHONE_NUMBER, it.phoneNumber)
//                initIntercomUserData()
                saveLocale(it)
            }
        })
    }

/*
    private fun initIntercomUserData() {
        val userAttributes = UserAttributes.Builder()
                .withName(FastSave.getInstance().getString(USER_NAME, ""))
                .withEmail(FastSave.getInstance().getString(USER_EMAIL, ""))
                .withPhone(FastSave.getInstance().getString(USER_PHONE_NUMBER, ""))
                .withCustomAttribute(INTERCOM_ORDER_ID, FastSave.getInstance().getString(ORDER_ID, ""))
                .withCustomAttribute(INTERCOM_USER_TYPE, USER_TYPE)
                .build()
        Intercom.client().updateUser(userAttributes)
        Intercom.client().handlePushMessage()
    }
*/

    private fun doLogout(isLoggedOut: Boolean) {
        if (isLoggedOut) {
            try {
                FastSave.getInstance().clearSession()
                if (FirebaseAuth.getInstance().currentUser != null) {
                    FirebaseAuth.getInstance().signOut()
                    FirebaseApp.getInstance().delete()
                }
                FastSave.getInstance().saveString(IS_FIRST_LOGIN, FALSE)
                FCMManager.deleteFCMToken()
                val restartApp = Intent(this, CourierLoginActivity::class.java)
                restartApp.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                restartApp.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                restartApp.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK
                finish()
                startActivity(restartApp)
            } catch (e: Exception) {

            }
        } else {
            doToast(this, getString(R.string.failed_to_logout))
        }
    }

    private fun saveLocale(it: ProfileResponse.ProfileInfo?) {
        profilePref.setUserInfo(profilePref.getUserInfo().apply {
            name = it?.fullName
            email = it?.email
            gender = it?.gender
            profilePictureUrl = it?.profilePictureUrl
            nationalId = it?.nationalId
        })
    }

    override fun onBackPressed() {
        val intent = Intent(this, CourierLoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
