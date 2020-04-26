package com.mnasat.nashmi.courier.ui.activity.splash

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.View
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import com.appizona.yehiahd.fastsave.FastSave
import com.crashlytics.android.Crashlytics
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.perf.FirebasePerformance
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.User
import com.mnasat.nashmi.courier.repo.local.NotificationPrefs
import com.mnasat.nashmi.courier.repo.local.SupportChatPrefs
import com.mnasat.nashmi.courier.ui.activity.PendingActivity
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import com.mnasat.nashmi.courier.ui.activity.forceUpdate.ForceUpdateActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.newLogin.completeProfile.CompleteProfileActivity2
import com.mnasat.nashmi.courier.ui.activity.newLogin.createPassword.CreatePasswordActivity2
import com.mnasat.nashmi.courier.ui.activity.newLogin.login.LoginActivity2
import com.mnasat.nashmi.courier.ui.activity.newLogin.setUserPassword.SetPasswordActivity2
import com.mnasat.nashmi.courier.ui.activity.nointernetconnection.NoInternetConnection
import com.mnasat.nashmi.courier.ui.activity.tutorial.TutorialActivity
import com.mnasat.nashmi.courier.utilis.*
import com.mnasat.nashmi.repo.remote.retrofit.dto.checkSession.CheckSessionResponse
import io.fabric.sdk.android.Fabric
import kotlinx.android.synthetic.main.activity_no_internet_connection.*
import kotlinx.android.synthetic.main.force_update_view.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import retrofit2.Response
import java.net.ConnectException
import java.net.UnknownHostException
import javax.net.ssl.SSLException
import javax.net.ssl.SSLHandshakeException

class SplashActivity2 : BaseActivity(), View.OnClickListener {
    companion object {
    }

    private var mainIntent: Intent? = null
    private var SPLASH_DISPLAY_LENGTH = 1100
    private lateinit var viewModel: SplashActivityViewModel
    private var mFirebaseAnalytics: FirebaseAnalytics? = null
    private var lastAppVersionLiveData = MutableLiveData<Boolean>()
    private var response: Response<CheckSessionResponse>? = null

    lateinit var user: User

    public override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Fabric.with(this, Crashlytics())
        enableFullScreen(this)
        setContentView(R.layout.activity_splash)

        user = PrefsUtils.getUserInfo(this)
        val myTrace = FirebasePerformance.getInstance().newTrace("test_trace")
        myTrace.start()

        // Obtain the FirebaseAnalytics instance.
        mFirebaseAnalytics = FirebaseAnalytics.getInstance(this)
        logEvent(mFirebaseAnalytics!!, this, "Analytic events", Bundle())
        logView(mFirebaseAnalytics!!, this)

        viewModel = ViewModelProviders.of(this).get(SplashActivityViewModel::class.java)
        lastAppVersionLiveData.observe(this, Observer {
            if (it == null) return@Observer
            if (it) {
                GlobalScope.launch(Dispatchers.Main) {
                    if (!isSessionValidate())
                        return@launch
                    Handler().postDelayed({
                        Log.d("TestingSplash", "calling check validation from oncreate")
                        checkValidation()
                    }, SPLASH_DISPLAY_LENGTH.toLong())
                }
            }
        })

        btnUpdate?.setOnClickListener(this)
        btnRetry?.setOnClickListener(this)
    }


    private suspend fun isSessionValidate(): Boolean {
        if (FastSave.getInstance().getString(USER_ACCESS_TOKEN, "").isEmpty())
            return true

        try {
            response = viewModel.checkSession()
            if (!response!!.isSuccessful) {
                logOut()
                return false
            }

            if (!response!!.body()!!.response.refreshTokenIsValid) {
                doToast(this, getString(R.string.signed_in_from_another_device))
                logOut()
                return false
            }
        } catch (e: Exception) {
            Log.d("TestingSplash", "calling check validation from catch isSessionValidate")

            checkValidation()
        } catch (e: SSLHandshakeException) {
            e.printStackTrace()
        } catch (e: UnknownHostException) {
            e.printStackTrace()
        } catch (e: SSLException) {
            e.printStackTrace()
        } catch (e: ConnectException) {
            e.printStackTrace()
        }



        return true
    }


    override fun onResume() {
        super.onResume()
        checkNotificationAction()

        GlobalScope.launch(Dispatchers.Main) {
            isLatestVersion()
        }
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.btnRetry -> {
                if (NetworkingUtils.isNetworkConnected) {
                    startActivity(Intent(this@SplashActivity2, SplashActivity2::class.java))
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

    private fun observeDriverActivationState() {
        Log.d("TestingSplash", "calling observeActivationState")

        if (NetworkingUtils.isNetworkConnected) {
            viewModel.getDriverActivationState().observe(this, Observer { driverStatusResponse ->

                if (driverStatusResponse == null) {
                    Log.d("TestingSplash", "driverStatusResponseIsNull")
                    restartApp(application)
                    finish()
                    return@Observer

                }
                Log.d("TestingSplash", "driverStatusResponseIsNotNull")
                val isCompleted: Boolean = driverStatusResponse.response.isCompleted
                val isActivated = driverStatusResponse.response.isActivated
                val isSuspended = driverStatusResponse.response.isSuspended
                val hasPassword = user.hasPassword
                Log.d("TestingPass ", "Pass  "+user.hasPassword.toString())
                val userAccessToken = FastSave.getInstance().getString(USER_ACCESS_TOKEN, "")


                if (userAccessToken.isEmpty()) {
                    Log.d("TestingSplash", "accessToken is empty inside observeStatusResponse")
                    restartApp(application)
                    finish()
                    return@Observer
                }

                Log.d("TestingSplash", "accessToken is not empty inside observeStatusResponse")


                if (user.verified) {
                    Log.d("TestingSplash", "verified")

                    if (user.isForgetPassword) {
                        Log.d("TestingSplash", "forget pass")

                        startActivity(Intent(this@SplashActivity2, CreatePasswordActivity2::class.java))
                        finish()
                        return@Observer
                    }


                    if (!isCompleted) {
                        Log.d("TestingSplash", "not complete")

                        startActivity(Intent(this@SplashActivity2, CompleteProfileActivity2::class.java))
                        finish()
                        return@Observer
                    }

                    if (!hasPassword) {
                        Log.d("TestingSplash", "no pass")

                        startActivity(Intent(this@SplashActivity2, CreatePasswordActivity2::class.java))
                        finish()
                        return@Observer
                    }


                    if (isSuspended || !isActivated) {
//                        Log.d("TestingSplash", "not activated or suspended")

                        startActivity(Intent(this@SplashActivity2, PendingActivity::class.java))
                        finish()
                        return@Observer
                    }
                    Log.d("TestingSplash", "main")

                    launchActivity()

                } else {
                    Log.d("TestingSplash", "not verified")
                    if (!hasPassword) {
                        Log.d("TestingSplash", "no pass")

                        startActivity(Intent(this@SplashActivity2, CreatePasswordActivity2::class.java))
                        finish()
                        return@Observer
                    }
                    if (hasPassword && !user.enteredPassword) {
                        Log.d("TestingSplash", "has pass + not entered it")

                        startActivity(Intent(this@SplashActivity2, SetPasswordActivity2::class.java))
                        finish()
                        return@Observer
                    }
                    Log.d("TestingSplash", "else login")

                    startActivity(Intent(this@SplashActivity2, LoginActivity2::class.java))
                    finish()
                }


            })
            viewModel.statusCode.observe(this, Observer { integer ->
                if (integer != null && (integer == 401 || integer == 500)) {
                    startActivity(Intent(this@SplashActivity2, LoginActivity2::class.java))
                    finish()
                }
            })
        } else {
            startActivity(Intent(this, NoInternetConnection::class.java))
        }
    }

    //customize this intent
    private fun launchActivity() {
        if (FastSave.getInstance().getString(USER_ACCESS_TOKEN, "") != null && FastSave.getInstance().getString(USER_ACCESS_TOKEN, "").isNotEmpty())
            mainIntent = Intent(this@SplashActivity2, MainActivity::class.java)
        else {
            Log.d("TestingSplash", "go to login from launchActivity")

            mainIntent = Intent(this@SplashActivity2, LoginActivity2::class.java)
        }

        startActivity(mainIntent)
        finish()
    }


    private suspend fun isLatestVersion() {
        try {
            val response = viewModel.getVersion()
            val currentVersion = applicationContext.getVersionName()
            val storeVersion = response.lastVersion
            val minimumVersion = response.minimumSupportVersion

            if (currentVersion < storeVersion) {
                val intent = Intent(this, ForceUpdateActivity::class.java)
                intent.putExtra("storeVersion", storeVersion)
                intent.putExtra("minimumVersion", minimumVersion)
                startActivity(intent)
                finish()
                return
            }

            lastAppVersionLiveData.postValue(true)
        } catch (e: KotlinNullPointerException) {
            e.printStackTrace()
        } catch (e: SSLHandshakeException) {
            e.printStackTrace()
        } catch (e: UnknownHostException) {
            e.printStackTrace()
        } catch (e: SSLException) {
            e.printStackTrace()
        } catch (e: ConnectException) {
            e.printStackTrace()
        }

    }


    private fun checkValidation() {
        val userAccessToken = FastSave.getInstance().getString(USER_ACCESS_TOKEN, "")
        val isFirstLogin = FastSave.getInstance().getString(TUTORIAL_STATE, "")

        if (userAccessToken.isEmpty() && isFirstLogin.isEmpty()) {
            Log.d("TestingSplash", "go to tutorial from checkValidation token is empty + firstlogin")

            startActivity(Intent(this, TutorialActivity::class.java))
            finish()
            return
        }
        observeDriverActivationState()

    }

}
