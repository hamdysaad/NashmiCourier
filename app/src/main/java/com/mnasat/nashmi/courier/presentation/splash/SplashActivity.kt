package com.mnasat.nashmi.courier.presentation.splash

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import base.shgardi.basestructure.data_layer.BasePushNotificationType
import base.shgardi.basestructure.data_layer.BasePushNotificationType.CHAT_SUPPORT_MESSAGE
import base.shgardi.basestructure.presentation.dialogs.ForceUpdateDialog
import base.shgardi.basestructure.presentation.dialogs.SimpleErrorWithRetryDialog
import com.google.android.libraries.places.api.Places
import com.mnasat.nashmi.courier.CommonPrefs
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.clean.domain.useCases.base.NashmiApplication
import com.mnasat.nashmi.courier.databinding.ActivitySplashBinding
import com.mnasat.nashmi.courier.domain.CourierLogoutManger
import com.mnasat.nashmi.courier.presentation.authentication.loginandsignup.CourierLoginAndSignupActivity
import com.mnasat.nashmi.courier.presentation.authentication.suspension.CourierSuspensionActivity
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity
import com.mnasat.nashmi.courier.presentation.tutorial.TutorialActivity
import com.mnasat.nashmi.courier.presentation.utiles.FCM_NOTIFICATION_TYPE
import com.mnasat.nashmi.courier.presentation.utiles.isInternetConnected
import com.mnasat.nashmi.courier.push_notification.Suspend
import com.shgardi.authentication.presentation.AuthScreenName
import com.shgardi.authentication.presentation.AuthenticationActivity
import com.shgardi.basecore.App
import com.shgardi.basecore.pref.ProfilePref
import com.shgardi.basecore.presentation.bases.BaseActivity
import com.shgardi.basecore.presentation.utils.openExternalBrowser
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import shgardi.order.chat.support.presentation.chat_support.ChatSupportActivity
import timber.log.Timber
import javax.inject.Inject

@SuppressLint("CustomSplashScreen")
@AndroidEntryPoint
class SplashActivity : BaseActivity<ActivitySplashBinding>() {

    private var currentActivity: Activity? = null
    private val viewModel: SplashViewModel by viewModels()

    @Inject lateinit var profilePref: ProfilePref
    @Inject lateinit var logoutManger: CourierLogoutManger
    @Inject lateinit var app: App

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        val app = applicationContext as? NashmiApplication
        currentActivity = app?.currentActivityv2
        Timber.e("onCreate currentActivity $currentActivity")
        super.onCreate(savedInstanceState)
    }

    override val layoutRes: Int
        get() = R.layout.activity_splash

    override fun initUI(savedInstanceState: Bundle?) {
        val isDestroyed  =  currentActivity?.isDestroyed ?: true
        if(currentActivity != null && !isDestroyed && isLoggedIn()) {
            openHomeActivity()
            finish()
            return
        }
        binding.slogan = CommonPrefs.getSlogan()
        getConfigThenPrepareApp()
        observeUiState()
        observeEvents()
        initGooglePlaces()
    }

    private fun isLoggedIn(): Boolean {
       return viewModel.isLoggedIn()
    }

    private fun initGooglePlaces() {
        Places.initialize(applicationContext, getString(R.string.google_maps_key))
    }

    private fun observeUiState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state().collectLatest {
                    if (it.isError) {
                        showErrorRetryDialog(it.errorMessage ?: getString(it.errorResId),
                            onRetry = { checkShouldShowTutorial() })
                    }
                }
            }
        }
    }

    private fun checkShouldShowTutorial() {
        viewModel.checkShouldShowTutorials()
    }

    private fun observeEvents() {
        viewModel.event.observe(this) {
            it.getContentIfNotHandled()?.let { event ->
                when (event) {
                    is SplashEvents.ShowNewUpdateDialog -> showVersionUpdateDialog(event.isForceUpdate)
                    is SplashEvents.GoToLoginAndSignUpScreen -> logout()
                    is SplashEvents.GoToMainScreen -> openHomeActivity()
                    is SplashEvents.OpenTutorialScreen -> openTutorialScreen()
                    is SplashEvents.GoToCompleteProfileScreen -> openCompleteProfileActivity()
                    is SplashEvents.GoToCreatePasswordScreen -> openCreatePasswordActivity()
                    is SplashEvents.GoToUserSuspendedScreen -> openSuspendActivity(
                        event.reason, event.isTempSuspension, event.time
                    )
                }
            }
        }
    }

    private fun openTutorialScreen() {
        startActivity(Intent(this, TutorialActivity::class.java))
        finish()
    }

    private fun showVersionUpdateDialog(isForceUpdate: Boolean) {
        ForceUpdateDialog.showDialog(this,
            isForceUpdate,
            { updateNow() },
            { checkShouldShowTutorial() })
    }

    private fun updateNow() {
        try {
            startActivity(
                Intent(
                    Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")
                )
            )
        } catch (ex: Exception) {
            openExternalBrowser(
                this, "https://play.google.com/store/apps/details?id=$packageName"
            )
        }
    }

    private fun getConfigThenPrepareApp() {
        if (isInternetConnected(this).not()) {
            showErrorRetryDialog(getString(R.string.no_internet_connection)) {
                getConfigThenPrepareApp()
            }
            return
        }
        viewModel.getGeneralConfig()
        viewModel.start()
    }

    private fun showErrorRetryDialog(message: String, onRetry: () -> Unit) {
        SimpleErrorWithRetryDialog.show(
            context = this,
            message = message,
            onRetry = onRetry,
            onCanceled = {
                finish()
            })
    }

    private fun openSuspendActivity(reason: String, isTemp: Boolean, time: Long) {
        if (isTemp) {
            MainActivity.start(
                context = this, showTempSuspendDialog = true, tempSuspensionObject = Suspend(
                    isTempSuspenden = true, suspendedTill = time, reason = reason
                )
            )
        } else CourierSuspensionActivity.start(
            context = this, loggedIn = true
        )
        finish()
    }

    private fun logout() {
        logoutManger.logout(this)
        finish()
    }

    private fun openCreatePasswordActivity() {
        CourierLoginAndSignupActivity.start(this, AuthScreenName.CreatePassword)
        finish()
    }

    private fun openHomeActivity() {
        val mainActivityIntent = Intent(this, MainActivity::class.java)
        intent.extras?.let {
            Timber.e("intent.extras $it")
            mainActivityIntent.putExtras(it)
        }
        var otherActivityIntent: Intent? = null
        when (intent.getStringExtra(FCM_NOTIFICATION_TYPE)) {
            CHAT_SUPPORT_MESSAGE -> {
                val sessionId = intent.getStringExtra("chatSessionId")
                sessionId?.let { otherActivityIntent = ChatSupportActivity.getIntent(this, it) }
            }
            else -> {}
        }
        startActivity(mainActivityIntent)
        otherActivityIntent?.let { startActivity(it) }
        finish()
    }

    private fun openCompleteProfileActivity() {
        CourierLoginAndSignupActivity.start(this, AuthScreenName.CreateProfile)
        finish()
    }

    override fun shouldShowFloatingMessageViewForSupportChat(): Boolean {
        return false
    }

}
