//package com.mnasat.nashmi.courier.ui.activity.splash
//
//import android.content.Intent
//import android.net.Uri
//import android.os.Bundle
//import android.os.Handler
//import android.os.Looper
//import android.view.View
//import androidx.activity.viewModels
//import androidx.lifecycle.MutableLiveData
//import androidx.lifecycle.Observer
//import androidx.lifecycle.ViewModelProviders
//import base.shgardi.basestructure.App_base.auth.Auth
//import base.shgardi.basestructure.base.authentication.ProfilePref
//import com.appizona.yehiahd.fastsave.FastSave
//import com.crashlytics.android.Crashlytics
//import com.google.firebase.analytics.FirebaseAnalytics
//import com.google.firebase.perf.FirebasePerformance
//import com.mnasat.nashmi.courier.BuildConfig
//import com.mnasat.nashmi.courier.R
//import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.NewestCourierCompleteProfileActivity
//import com.mnasat.nashmi.courier.enhance_auth.auth.courierLogin.CourierLoginActivity
//import com.mnasat.nashmi.courier.enhance_auth.auth.create_password.CourierCreatePasswordActivity
//import com.mnasat.nashmi.courier.repo.local.NotificationPrefs
//import com.mnasat.nashmi.courier.repo.local.SupportChatPrefs
//import com.mnasat.nashmi.courier.ui.activity.PendingActivity
//import com.mnasat.nashmi.courier.ui.activity.auth.AuthViewModel
//import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
//import com.mnasat.nashmi.courier.ui.activity.forceUpdate.ForceUpdateActivity
//import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
//import com.mnasat.nashmi.courier.utilis.*
//import com.mnasat.nashmi.repo.remote.retrofit.dto.checkSession.CheckSessionResponse
//import io.fabric.sdk.android.Fabric
//import kotlinx.android.synthetic.main.activity_no_internet_connection.*
//import kotlinx.android.synthetic.main.activity_splash_new.*
//import kotlinx.android.synthetic.main.force_update_view.*
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.GlobalScope
//import kotlinx.coroutines.launch
//import org.koin.android.ext.android.inject
//import retrofit2.Response
//import timber.log.Timber
//import java.net.ConnectException
//import java.net.UnknownHostException
//import javax.net.ssl.SSLException
//import javax.net.ssl.SSLHandshakeException
//
//class SplashActivity : BaseActivity(), View.OnClickListener {
//    companion object {
//    }
//
//    val auth by inject<Auth>()
//    val profilePref by inject<ProfilePref>()
//    val logoutUtils by inject<LogoutUtils>()
//
//    private var mainIntent: Intent? = null
//    private var SPLASH_DISPLAY_LENGTH = 1100
//    private lateinit var viewModel: SplashActivityViewModel
//    private var mFirebaseAnalytics: FirebaseAnalytics? = null
//    private var lastAppVersionLiveData = MutableLiveData<Boolean>()
//    private var response: Response<CheckSessionResponse>? = null
//
//    val authViewModel by viewModels<AuthViewModel>()
//
//    public override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_splash_new)
//        Fabric.with(this, Crashlytics())
//        enableFullScreen(this)
//        handleLocale()
//    }
//
//    private fun handleLocale() {
//        if (getAppLanguage() == "ar-SA") {
//            tv_splash_shgardi.text = getString(R.string.courier)
//            tv_splash_courier.text = getString(R.string.shgardi)
//        }
//
//    }
//
//
//    override fun onPostCreate(savedInstanceState: Bundle?) {
//        super.onPostCreate(savedInstanceState)
//
//        val myTrace = FirebasePerformance.getInstance().newTrace("test_trace")
//        myTrace.start()
//
//        // Obtain the FirebaseAnalytics instance.
//        mFirebaseAnalytics = FirebaseAnalytics.getInstance(this)
//        logEvent(mFirebaseAnalytics!!, this, "Analytic events", Bundle())
//        logView(mFirebaseAnalytics!!, this)
//
//        viewModel = ViewModelProviders.of(this).get(SplashActivityViewModel::class.java)
//        lastAppVersionLiveData.observe(this, Observer {
//            if (it == null) return@Observer
//            if (it) {
//                GlobalScope.launch(Dispatchers.Main) {
//                    if (!isSessionValidate())
//                        return@launch
//                    Handler(Looper.getMainLooper()).postDelayed({
//                        Timber.d("calling check validation from oncreate")
//                        finalCheck()
//                    }, SPLASH_DISPLAY_LENGTH.toLong())
//                }
//            }
//        })
//
//        btnUpdate?.setOnClickListener(this)
//        btnRetry?.setOnClickListener(this)
//    }
//
//
//    private suspend fun isSessionValidate(): Boolean {
//        if (auth.getAccessToken().isNullOrEmpty())
//            return true
//
//        try {
//            response = viewModel.checkSession()
//            if (response?.isSuccessful == false) {
//                logoutUtils.logOut()
//                return false
//            }
//
//            if (response?.body()?.response?.refreshTokenIsValid == false) {
//                //doToast(this, getString(R.string.signed_in_from_another_device))
//                logoutUtils.logOut()
//                return false
//            }
//        } catch (e: Exception) {
//            Timber.d("calling check validation from catch isSessionValidate")
//
//            finalCheck()
//        } catch (e: SSLHandshakeException) {
//            e.printStackTrace()
//        } catch (e: UnknownHostException) {
//            e.printStackTrace()
//        } catch (e: SSLException) {
//            e.printStackTrace()
//        } catch (e: ConnectException) {
//            e.printStackTrace()
//        }
//
//        return true
//    }
//
//
//    override fun onResume() {
//        super.onResume()
//        checkNotificationAction()
//
//        if (BuildConfig.DEBUG) {
//            lastAppVersionLiveData.postValue(true)
//            return
//        }
//
//        GlobalScope.launch(Dispatchers.Main) {
//            isLatestVersion()
//        }
//    }
//
//    override fun onClick(v: View?) {
//        when (v?.id) {
//            R.id.btnRetry -> {
//                if (NetworkingUtils.isNetworkConnected) {
//                    startActivity(Intent(this@SplashActivity, SplashActivity::class.java))
//                    finish()
//                } else {
//                    showErrorToast(this, getString(R.string.no_internet_connection))
//                }
//            }
//            R.id.btnUpdate -> {
//                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")))
//            }
//        }
//    }
//
//
//    private fun checkNotificationAction() {
//        try {
//            val bundle = intent.extras
//            val notificationType = bundle!!.getString("notificationType")
//            FastSave.getInstance().saveString(NOTIFICATION_TYPE, notificationType)
//            NotificationPrefs.setNotificationType(notificationType!!)
//
//
//            when (notificationType) {
//                NotificationType.CHAT_SUPPORT_MESSAGE -> {
//                    SupportChatPrefs.setSessionId(bundle.getString("chatSessionId")!!)
//                    SupportChatPrefs.setLaunchFromNotification(true)
//                }
//
//                NotificationType.COMPENSATION_REQUEST -> {
//                    val compensationId = bundle.getString(NOTIFICATION_COMPENSATION_ID_KEY)
//                    NotificationPrefs.setParameter(NOTIFICATION_COMPENSATION_ID, compensationId)
//                }
//            }
//        } catch (e: Exception) {
//        }
//
//    }
//
//
//    override fun onDestroy() {
//        /*  if (mTask != null && mTask!!.status != AsyncTask.Status.FINISHED)
//              mTask!!.cancel(true)*/
//        super.onDestroy()
//        disableFullScreen(this)
//    }
//
//    private suspend fun isLatestVersion() {
//        try {
//
//            val response = viewModel.getVersion()
//
//            response ?: return
//
//            val currentVersion = applicationContext.getVersionName()
//            val storeVersion = response.lastVersion
//            val minimumVersion = response.minimumSupportVersion
//
//            if (currentVersion < storeVersion) {
//                val intent = Intent(this, ForceUpdateActivity::class.java)
//                intent.putExtra("storeVersion", storeVersion)
//                intent.putExtra("minimumVersion", minimumVersion)
//                startActivity(intent)
//                finish()
//                return
//            }
//
//            lastAppVersionLiveData.postValue(true)
//        } catch (e: KotlinNullPointerException) {
//            e.printStackTrace()
//        } catch (e: SSLHandshakeException) {
//            e.printStackTrace()
//        } catch (e: UnknownHostException) {
//            e.printStackTrace()
//        } catch (e: SSLException) {
//            e.printStackTrace()
//        } catch (e: ConnectException) {
//            e.printStackTrace()
//        }
//
//    }
//
//    private fun finalCheck() {
//        val user = profilePref.getUserInfo()
//        if (auth.getAccessToken().isNullOrEmpty() || !auth.isLoggedIn()) {
////            if (FastSave.getInstance().getString(TUTORIAL_STATE, "").isEmpty()) {
////                startActivity(Intent(this, TutorialActivity::class.java))
////                finish()
////                return
////            }
//            startActivity(Intent(this, CourierLoginActivity::class.java))
//            finish()
//            return
//        }
//        //todo library add verified and entered pass
//
//        if (user.isForgetPassword == true/* && user.verified*/) {
//            startActivity(Intent(this, CourierCreatePasswordActivity::class.java))
//            finish()
//            return
//        }
//
//        viewModel.getDriverActivationState().observe(this, Observer {
//            profilePref.setUserInfo(profilePref.getUserInfo().apply {
//                isActivated = it.response.isActivated
//                isComplete = it.response.isComplete
//                isSuspended = it.response.isSuspended
//            })
//
//            if (!it.response.isComplete && profilePref.oldUserNeedUpdate == false) {
//                startActivity(Intent(this, NewestCourierCompleteProfileActivity::class.java))
//                finish()
//                return@Observer
//            }
//
//            if (it.response.isSuspended/* || !it.response.isActivated*/) {
//                startActivity(
//                        Intent(
//                                this,
//                                PendingActivity::class.java
//                        )
//                )
//                finish()
//                return@Observer
//
//
//            }
//
//            authViewModel.checkHasPassword()
//            authViewModel.checkHasPasswordLiveData.observe(this, Observer {
//                if (it?.response == null) return@Observer
//
//                if (!it.response!!.hasPassword!!) {
//                    startActivity(Intent(this, CourierCreatePasswordActivity::class.java))
//                    finish()
//                    return@Observer
//                }
//
//                if (it.response?.hasPassword!! /*&& user.enteredPassword*/) {
//
//                    startActivity(Intent(this, MainActivity::class.java).apply {
//                        putExtra(ORDER_ID, intent.getStringExtra("orderId"))
//                    })
//                    finish()
//                    return@Observer
//                }
//
//                startActivity(Intent(this, CourierCreatePasswordActivity::class.java))
//                finish()
//                return@Observer
//
//            })
//        })
//
//
//    }
//
//
//}
