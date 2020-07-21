package base.shgardi.basestructure

import android.content.Context
import android.content.res.Configuration
import androidx.multidex.MultiDexApplication
import base.shgardi.basestructure.localization.LocaleHelper
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import timber.log.Timber
import timber.log.Timber.DebugTree


abstract class App : MultiDexApplication() {

    override fun onCreate() {
        super.onCreate()

        if (BuildConfig.DEBUG) {
            Timber.plant(DebugTree())
        }

        startKoin {
            androidLogger()
            modules(getModules())
            androidContext(getAndroidContext())
        }

        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
        appInstance = this
    }

    abstract fun getAndroidContext(): Context

    private fun getModules(): List<Module> {

        return ArrayList<Module>().also {
            it.addAll(getModulesList())
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        LocaleHelper.onAttach(this)
        super.onConfigurationChanged(newConfig)

    }

    override fun attachBaseContext(base: Context?) {
        super.attachBaseContext( LocaleHelper.onAttach(base))
    }

    abstract fun getModulesList(): List<Module>

    companion object{
        lateinit var appInstance: App

    }


}