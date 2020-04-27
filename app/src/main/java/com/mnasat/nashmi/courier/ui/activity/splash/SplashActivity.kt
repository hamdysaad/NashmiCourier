package com.mnasat.nashmi.courier.ui.activity.splash

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.View
import androidx.activity.viewModels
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
import com.mnasat.nashmi.courier.ui.activity.auth.AuthViewModel
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication.Companion.context
import com.mnasat.nashmi.courier.ui.activity.forceUpdate.ForceUpdateActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.completeprofile.CompleteProfileActivity
import com.mnasat.nashmi.courier.ui.activity.auth.create_password.CreatePasswordActivity
import com.mnasat.nashmi.courier.ui.activity.login.LoginActivity
import com.mnasat.nashmi.courier.ui.activity.auth.set_user_password.SetPasswordActivity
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

class SplashActivity : BaseActivity(), View.OnClickListener {
    companion object {
    }

    private var mainIntent: Intent? = null
    private var SPLASH_DISPLAY_LENGTH = 1100
    private lateinit var viewModel: SplashActivityViewModel
    private var mFirebaseAnalytics: FirebaseAnalytics? = null
    private var lastAppVersionLiveData = MutableLiveData<Boolean>()
    private var response: Response<CheckSessionResponse>? = null

    lateinit var user: User
    val authViewModel by viewModels<AuthViewModel>()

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
                        finalCheck()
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

            finalCheck()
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

    private fun finalCheck() {
        val user = PrefsUtils.getUserInfo(this@SplashActivity)
        if (FastSave.getInstance().getString(USER_ACCESS_TOKEN, "").isEmpty()) {
            if (FastSave.getInstance().getString(TUTORIAL_STATE, "").isEmpty()) {
                doToast(context, "no access token and not viewed tutorial - splash")
                startActivity(Intent(this, TutorialActivity::class.java))
                finish()
                return
            }
            doToast(context, "no access token and view tutorial - splash")
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        if (user.isForgetPassword && user.verified) {
            doToast(context, "forget password - splash")
            startActivity(Intent(this, CreatePasswordActivity::class.java))
            finish()
            return
        }

        viewModel.getDriverActivationState().observe(this, Observer {
            if (!it.response.isComplete) {
                doToast(context, "profile not complete - splash")
                startActivity(Intent(this, CompleteProfileActivity::class.java))
                finish()
                return@Observer
            }

            authViewModel.checkHasPassword()
            authViewModel.checkHasPasswordLiveData.observe(this, Observer {
                if (it?.response == null) return@Observer

                if (!it.response!!.hasPassword!!) {
                    doToast(context, "has no password - splash")
                    startActivity(Intent(this, CreatePasswordActivity::class.java))
                    finish()
                    return@Observer
                }

                if (it.response?.hasPassword!! && user.enteredPassword) {
                    doToast(context, "has password and entered it - splash")

                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                    return@Observer
                }
                doToast(context, "has password and not entered it - splash")
                startActivity(Intent(this, SetPasswordActivity::class.java))
                finish()
                return@Observer

            })
        })


    }

    private fun checkPreLoading() {
        val user = PrefsUtils.getUserInfo(this@SplashActivity)
//        doToast(BaseApplication.context, "enteredPassword = " + user.enteredPassword.toString())

        if (FastSave.getInstance().getString(USER_ACCESS_TOKEN, "").isEmpty() && FastSave.getInstance().getString(TUTORIAL_STATE, "").isEmpty()) {
            startActivity(Intent(this, TutorialActivity::class.java))
            finish()
            return
        }

        viewModel.getDriverActivationState().observe(this, Observer { it ->
            if (user.verified) {
                if (!it.response.hasPassword) {
                    doToast(context, "has no password - splash")
                    startActivity(Intent(this, CreatePasswordActivity::class.java))
                    finish()
                    return@Observer
                } else if (it.response.hasPassword && !user.enteredPassword) {
                    doToast(context, "has password not entered - splash")
                    startActivity(
                            Intent(
                                    this,
                                    SetPasswordActivity::class.java
                            )
                    )
                    finish()


                } else if (it.response.hasPassword && user.enteredPassword && user.isComplete) {
                    doToast(context, "has password and entered it - splash")
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                } else {
                    doToast(context, "profile not complete - splash")

                    startActivity(Intent(this, CompleteProfileActivity::class.java))
                    finish()
                }

            } else if (!user.verified && it.response.hasPassword) {
                doToast(context, "not verified - splash")
                startActivity(Intent(this, SetPasswordActivity::class.java))
                finish()
            } else {
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            }

        })

    }


}
