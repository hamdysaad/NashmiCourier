package com.mnasat.nashmi.courier.ui.activity.splash

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.lifecycle.Observer
import base.shgardi.basestructure.App_base.auth.Auth
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.base.authentication.completeProfile.userCompleteProfile.UserCompleteProfileActivity
import base.shgardi.basestructure.base.authentication.login.base.BaseLoginViewModel
import base.shgardi.basestructure.base.authentication.loginWithPassword.LoginWithPasswordActivity
import base.shgardi.basestructure.data_layer.Status
import com.appizona.yehiahd.fastsave.FastSave
import com.crashlytics.android.Crashlytics
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.perf.FirebasePerformance
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.newLibraryAuth.NewLibraryLoginActivity
import com.mnasat.nashmi.courier.repo.local.NotificationPrefs
import com.mnasat.nashmi.courier.repo.local.SupportChatPrefs
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication.Companion.context
import com.mnasat.nashmi.courier.ui.activity.forceUpdate.ForceUpdateActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.utilis.*
import io.fabric.sdk.android.Fabric
import kotlinx.android.synthetic.main.activity_no_internet_connection.*
import kotlinx.android.synthetic.main.force_update_view.*
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class SplashActivity : BaseActivity(), View.OnClickListener {

    val profilePref by inject<ProfilePref>()
    val loginViewModel by viewModel<BaseLoginViewModel>()

    val auth by inject<Auth>()
    val logoutUtils by inject<LogoutUtils>()
    val newModel by viewModel<NewSplashViewModel>()

    private var mFirebaseAnalytics: FirebaseAnalytics? = null


    public override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)
        Fabric.with(this, Crashlytics())
        enableFullScreen(this)
    }


    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)

        val myTrace = FirebasePerformance.getInstance().newTrace("test_trace")
        myTrace.start()

        // Obtain the FirebaseAnalytics instance.
        mFirebaseAnalytics = FirebaseAnalytics.getInstance(this)
        logEvent(mFirebaseAnalytics!!, this, "Analytic events", Bundle())
        logView(mFirebaseAnalytics!!, this)

        finalCheck()



        btnUpdate?.setOnClickListener(this)
        btnRetry?.setOnClickListener(this)
    }


    override fun onResume() {
        super.onResume()
        checkNotificationAction()

    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.btnRetry -> {
                if (NetworkingUtils.isNetworkConnected) {
                    startActivity(Intent(this@SplashActivity, SplashActivity::class.java))
                    finish()
                } else {
                    showErrorToast(this, getString(R.string.no_internet_connection))
                }
            }
            R.id.btnUpdate -> {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")))
            }
        }
    }


    private fun checkNotificationAction() {
        try {
            val bundle = intent.extras
            val notificationType = bundle!!.getString("notificationType")
            FastSave.getInstance().saveString(NOTIFICATION_TYPE, notificationType)
            NotificationPrefs.setNotificationType(notificationType!!)


            when (notificationType) {
                NotificationType.CHAT_SUPPORT_MESSAGE -> {
                    SupportChatPrefs.setSessionId(bundle.getString("chatSessionId")!!)
                    SupportChatPrefs.setLaunchFromNotification(true)
                }

                NotificationType.COMPENSATION_REQUEST -> {
                    val compensationId = bundle.getString(NOTIFICATION_COMPENSATION_ID_KEY)
                    NotificationPrefs.setParameter(NOTIFICATION_COMPENSATION_ID, compensationId)
                }
            }
        } catch (e: Exception) {
        }

    }


    override fun onDestroy() {
        /*  if (mTask != null && mTask!!.status != AsyncTask.Status.FINISHED)
              mTask!!.cancel(true)*/
        super.onDestroy()
        disableFullScreen(this)
    }


    private fun finalCheck() {

        newModel.getAppVersion().observe(this@SplashActivity, Observer {
            when (it.status) {
                Status.LOADING -> {
                }
                Status.SUCCESS -> {

                    if (context.getVersionName().toDoubleOrNull() ?: 0.0 < it.data?.response?.lastVersion?.toDoubleOrNull() ?: 0.0) {
                        val intent = Intent(this, ForceUpdateActivity::class.java)
                        intent.putExtra("storeVersion", it.data?.response?.lastVersion)
                        intent.putExtra("minimumVersion", it.data?.response?.minimumSupportVersion)
                        startActivity(intent)
                        finish()
                        return@Observer
                    }

                    if (profilePref.getUserInfo().isForgetPassword == true) {
                        startActivity(Intent(this@SplashActivity, base.shgardi.basestructure.base.authentication.createPassword.base.CreatePasswordActivity::class.java))
                        finish()
                        return@Observer
                    }
                    if (newModel.auth.getAccessToken().isNullOrEmpty()) {
                        logoutUtils.logOut()
                        return@Observer
                    }
                    newModel.checkSession().observe(this@SplashActivity, Observer {
                        when (it.status) {
                            Status.LOADING -> {
                            }
                            Status.SUCCESS -> {

                                if (it.data?.response?.refreshTokenIsValid == false) {
                                    doToast(this@SplashActivity, getString(R.string.signed_in_from_another_device))
                                    logoutUtils.logOut()
                                    return@Observer
                                }
                                loginViewModel.isUserExist(profilePref.getUserInfo().phoneNumber
                                        ?: "", "").observe(this, Observer {

                                    when (it.status) {
                                        Status.LOADING -> {
                                        }
                                        Status.SUCCESS -> {
                                            if (it.data?.response?.exists == false) {
                                                startActivity(Intent(this@SplashActivity, NewLibraryLoginActivity::class.java))
                                                finish()
                                                return@Observer
                                            }
                                            if (profilePref.getUserInfo().isComplete == false) {
                                                startActivity(Intent(this@SplashActivity, UserCompleteProfileActivity::class.java))
                                                finish()
                                                return@Observer
                                            }

                                            if (it.data?.response?.hasPassword == false) {
                                                startActivity(Intent(this@SplashActivity, base.shgardi.basestructure.base.authentication.createPassword.base.CreatePasswordActivity::class.java))
                                                finish()
                                                return@Observer
                                            }
                                            if (profilePref.getUserInfo().hasEnteredPassword == false) {
                                                profilePref.getUserInfo().phoneNumber?.let { it1 -> LoginWithPasswordActivity.start(this, it1) }
                                                finish()
                                                return@Observer
                                            }
                                            navigateToMainScreen()
                                        }
                                        else -> {
                                            showErrorMsgDialog(it.message ?: getAnErrorOccuredMsg())
                                            startActivity(Intent(this@SplashActivity, NewLibraryLoginActivity::class.java))
                                            finish()
                                            return@Observer
                                        }
                                    }
                                })


                            }
                            else -> {
                                showErrorMsgDialog(it.message ?: getAnErrorOccuredMsg())
                                startActivity(Intent(this@SplashActivity, NewLibraryLoginActivity::class.java))
                                finish()
                                return@Observer
                            }
                        }
                    })

                }
                else -> {
                    doToast(this, it.message ?: getAnErrorOccuredMsg())
                    startActivity(Intent(this@SplashActivity, NewLibraryLoginActivity::class.java))
                    finish()
                    return@Observer
                }
            }
        })


    }

    private fun getAnErrorOccuredMsg(): String {
        return "Error"
    }

    private fun navigateToMainScreen() {
        val int = Intent(this@SplashActivity, MainActivity::class.java)
        int.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

        if (intent.data != null) {
            int.data = intent.data
        }
        startActivity(int)
        finish()
    }

}
