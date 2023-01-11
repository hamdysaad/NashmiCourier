package base.shgardi.basestructure

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Configuration
import androidx.multidex.MultiDexApplication
import base.shgardi.basestructure.app_base.data.LogoutCallback
import base.shgardi.basestructure.base.FlavorType
import base.shgardi.basestructure.base.authentication.config.DebugEnvPrefs
import base.shgardi.basestructure.localization.LocaleHelper
import base.shgardi.basestructure.socket.BaseSocket
import timber.log.Timber
import timber.log.Timber.DebugTree
import javax.inject.Inject


abstract class App : MultiDexApplication() {

    @Inject
    lateinit var debugEnvPrefs: DebugEnvPrefs

    abstract fun generateFcmToken(
        context: Context = applicationContext,
        callback: (String?) -> Unit
    )

    fun generateFcmTokenHandlingException(
        context: Context = applicationContext,
        callback: (String?) -> Unit
    ) {
        try {
            generateFcmToken(context, callback)
        } catch (ex: Exception) {
            ex.printStackTrace()
            callback("")
        }
    }

    override fun onCreate() {
        super.onCreate()
        appInstance = this


        if (BuildConfig.DEBUG) {
            Timber.plant(DebugTree())
        }

        context = applicationContext


    }

    abstract fun getAndroidContext(): Context?

    override fun onConfigurationChanged(newConfig: Configuration) {
        onConfig(newConfig)
        super.onConfigurationChanged(newConfig)
    }

    open fun onConfig(newConfig: Configuration) {
        LocaleHelper.onAttach(this)
    }

    override fun attachBaseContext(base: Context?) {
        super.attachBaseContext(attachBase(base))
    }

    open fun attachBase(base: Context?): Context? {
        return LocaleHelper.onAttach(base)
    }

    abstract fun getLogoutCallback(): LogoutCallback

    abstract fun getBuildType(): FlavorType


    fun getFlavorType() = debugEnvPrefs.getFlavorEnv()

    open fun getBaseUrl(): String {
        return when (getFlavorType()) {
            FlavorType.DEV.value -> "https://api-dev.shgardi.app/"
            FlavorType.STAGING.value -> "https://api-stage.shgardi.app/"
            FlavorType.PROD.value -> "https://api.shgardi.app/"
            else -> "https://api.shgardi.app/"
        }
    }

    open fun getImageBaseUrl(): String {
        return when (getFlavorType()) {
            FlavorType.DEV.value -> "https://dev.cdn.shgardi.app/"
            FlavorType.STAGING.value -> "https://stage.cdn.shgardi.app/"
            FlavorType.PROD.value -> "https://%s.cdn.shgardi.app/"
            else -> "https://api.shgardi.app/"
        }
    }

    abstract fun getIsDebugBuild(): Boolean

    open fun getSocketUrl(): String {
        return getBaseUrl() + "socket"
    }

    abstract fun getChargeWalletSchema(): String

    companion object {
        @SuppressLint("StaticFieldLeak")
        var appInstance: App? = null

        var baseURL: String = ""

        @SuppressLint("StaticFieldLeak")
        lateinit var context: Context

    }
}