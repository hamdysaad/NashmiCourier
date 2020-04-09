package com.mnasat.nashmi.courier.ui.activity.splash

import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.view.View
import androidx.lifecycle.MutableLiveData
import com.appizona.yehiahd.fastsave.FastSave
import com.crashlytics.android.Crashlytics
import com.google.firebase.analytics.FirebaseAnalytics
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.activity.PendingActivity
import com.mnasat.nashmi.courier.ui.activity.completeprofile.CompleteProfileActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.utilis.*
import com.mnasat.nashmi.courier.utilis.NetworkingUtils
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import com.mnasat.nashmi.courier.ui.activity.login.LoginActivity
import com.google.firebase.perf.FirebasePerformance
import com.mnasat.nashmi.courier.repo.local.NotificationPrefs
import com.mnasat.nashmi.courier.repo.local.SupportChatPrefs
import com.mnasat.nashmi.courier.ui.activity.nointernetconnection.NoInternetConnection
import com.mnasat.nashmi.courier.utilis.USER_ACCESS_TOKEN
import com.mnasat.nashmi.courier.utilis.logEvent
import com.mnasat.nashmi.courier.utilis.logView
import com.mnasat.nashmi.courier.utilis.showErrorToast
import com.mnasat.nashmi.courier.utilis.restartApp
import com.mnasat.nashmi.courier.ui.activity.forceUpdate.ForceUpdateActivity
import com.mnasat.nashmi.courier.ui.activity.login.LoginActivity2
import com.mnasat.nashmi.courier.ui.activity.tutorial.TutorialActivity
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
    private var SPLASH_DISPLAY_LENGTH = 1500
    //    private var mTask: ForceUpdateAsync? = null
    private lateinit var currentVersion: String
    private lateinit var viewModel: SplashActivityViewModel
    private var mFirebaseAnalytics: FirebaseAnalytics? = null
    private var lastAppVersion = ""
    //    private var lastAppVersionLiveData = MutableLiveData<String>()
    private var lastAppVersionLiveData = MutableLiveData<Boolean>()
    private var response: Response<CheckSessionResponse>? = null


    public override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Fabric.with(this, Crashlytics())
        enableFullScreen(this)
        setContentView(R.layout.activity_splash)

        val myTrace = FirebasePerformance.getInstance().newTrace("test_trace")
        myTrace.start()

        // Obtain the FirebaseAnalytics instance.
        mFirebaseAnalytics = FirebaseAnalytics.getInstance(this)
        logEvent(mFirebaseAnalytics!!, this, "Analytic events", Bundle())
        logView(mFirebaseAnalytics!!, this)

        viewModel = ViewModelProviders.of(this).get(SplashActivityViewModel::class.java)
        lastAppVersionLiveData.observe(this, Observer {
            if (it == null) {
                return@Observer
            }
            if (it) {
                GlobalScope.launch(Dispatchers.Main) {
                    if (!isSessionValidate())
                        return@launch
                    Handler().postDelayed({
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

    private fun observeDriverActivationState() {
        if (NetworkingUtils.isNetworkConnected) {
            viewModel.getDriverActivationState().observe(this, Observer { driverStatusResponse ->
                if (driverStatusResponse != null) {
                    val isCompleted: Boolean = driverStatusResponse!!.response.isCompleted
                    val isActivated = driverStatusResponse!!.response.isActivated
                    val isSuspended = driverStatusResponse!!.response.isSuspended
                    val userAccessToken = FastSave.getInstance().getString(USER_ACCESS_TOKEN, "")

                    if (userAccessToken.isNotEmpty()) {

                        /*if (FastSave.getInstance().getString(IS_MOBILE_VERIFIED, "") != "true") {
                            Handler().postDelayed({
                                startActivity(Intent(this@SplashActivity, VerificationActivity::class.java))
                                finish()
                            }, 3000)
                        } else {*/
//                            isCompleted = FastSave.getInstance().getBoolean(IS_PROFILE_COMPLETED, false)

                        when {
                            !isCompleted -> Handler().postDelayed({
                                startActivity(Intent(this@SplashActivity, CompleteProfileActivity::class.java))
                                finish()
                            }, 3000)
                            isActivated && !isSuspended -> launchActivity()
                            !isActivated -> {
                                startActivity(Intent(this@SplashActivity, PendingActivity::class.java))
                                finish()
                            }
                            isSuspended -> Handler().postDelayed({
                                startActivity(Intent(this@SplashActivity, PendingActivity::class.java)
                                        .putExtra(IS_SUSPENDED, "1"))
                                finish()
                            }, 3000)
                        }
//                        }
                    } else {
                        Handler().postDelayed({
                            restartApp(application)
                            finish()
                        }, SPLASH_DISPLAY_LENGTH.toLong())

                    }
                } else {
                    Handler().postDelayed({
                        restartApp(application)
                        finish()
                    }, SPLASH_DISPLAY_LENGTH.toLong())
                }
            })
            viewModel.statusCode.observe(this, Observer { integer ->
                if (integer != null && (integer == 401 || integer == 500)) {
                    Handler().postDelayed({
                        startActivity(Intent(this@SplashActivity, LoginActivity2::class.java))
                        finish()
                    }, SPLASH_DISPLAY_LENGTH.toLong())
                }
            })
        } else {
            /*showErrorToast(this, getString(R.string.no_internet_connection))
            ivSplashImage?.visibility = View.GONE
            noInternetLayoutContainer?.visibility = View.VISIBLE*/
            startActivity(Intent(this, NoInternetConnection::class.java))
        }
    }

    //customize this intent
    private fun launchActivity() {
        Handler().postDelayed({
            if (FastSave.getInstance().getString(USER_ACCESS_TOKEN, "") != null && FastSave.getInstance().getString(USER_ACCESS_TOKEN, "").isNotEmpty())
                mainIntent = Intent(this@SplashActivity, MainActivity::class.java)
            else {
                mainIntent = Intent(this@SplashActivity, LoginActivity2::class.java)
            }

            startActivity(mainIntent)
            finish()
        }, SPLASH_DISPLAY_LENGTH.toLong())
    }


    private suspend fun isLatestVersion() {
        try {
            val currentVersion = applicationContext.getVersionName()
            val storeVersion = viewModel.getStoreVersion()
            val minimumVersion = viewModel.getMinimumVersion()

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


    /*  private fun getCurrentVersion() {
          val pm = this.packageManager
          var pInfo: PackageInfo? = null
          try {
              pInfo = pm.getPackageInfo(this.packageName, 0)
          } catch (e1: PackageManager.NameNotFoundException) {
              e1.printStackTrace()
          }

          if (pInfo != null) {
              currentVersion = pInfo.versionName
          }
          mTask = ForceUpdateAsync(*//*currentVersion,*//* this).execute() as ForceUpdateAsync
        try {
            lastAppVersion = mTask!!.get()
            lastAppVersionLiveData.postValue(lastAppVersion)
        }catch (e:InterruptedException){

        }catch (e: ExecutionException){

        }


    }*/

    /*inner class ForceUpdateAsync(*//*private val currentVersion: String,*//* private val context: Context) : AsyncTask<String, String, String>() {
        private var latestVersion = ""

        override fun doInBackground(vararg params: String): String {
            try {
                latestVersion = Jsoup.connect("https://play.google.com/store/apps/details?id=" + context.packageName + "&hl=en")
                        .timeout(30000)
                        .userAgent("Mozilla/5.0 (Windows; U; WindowsNT 5.1; en-US; rv1.8.1.6) Gecko/20070725 Firefox/2.0.0.6")
                        .referrer("http://www.google.com")
                        .get()
                        .select("div.hAyfc:nth-child(4) > span:nth-child(2) > div:nth-child(1) > span:nth-child(1)")
                        .first()
                        .ownText()
            } catch (e: IOException) {
                e.printStackTrace()
            } catch (e: NullPointerException) {
                e.printStackTrace()
            }
            return latestVersion
        }


    }*/

    private fun checkValidation() {
        val userAccessToken = FastSave.getInstance().getString(USER_ACCESS_TOKEN, "")
        val isFirstLogin = FastSave.getInstance().getString(TUTORIAL_STATE, "")

        if (userAccessToken.isNotEmpty())
            observeDriverActivationState()
        else if (userAccessToken.isEmpty() && isFirstLogin.isEmpty()) {
            startActivity(Intent(this, TutorialActivity::class.java))
            finish()
        } else {
            startActivity(Intent(this@SplashActivity, LoginActivity2::class.java))
            finish()
        }
    }
}
