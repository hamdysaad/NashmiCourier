package base.shgardi.basestructure.app_base

import android.annotation.SuppressLint
import android.content.pm.ActivityInfo
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.databinding.ViewDataBinding
import androidx.lifecycle.lifecycleScope
import base.shgardi.basestructure.R
import base.shgardi.basestructure.base.BaseActivity
import base.shgardi.basestructure.huawei.location_handler.*
import base.shgardi.basestructure.utils.isTab
import kotlinx.coroutines.*


abstract class AppBaseActivity<T : ViewDataBinding> : BaseActivity<T>() {

    protected open var ignoreAccessBackgroundPermission : Boolean = true
    private var locationHandler: LocationHandler? = null
    open var loginWithoutUser = false

    private var loadingJob: Job? = null
    open var loadingTime: Long = 60 * 2 * 1000L

    override val yesString: Int?
        get() = R.string.yes

    override val noString: Int?
        get() = R.string.no


    override val okString: Int?
        get() = R.string.ok

    override fun onCreate(savedInstanceState: Bundle?) {
        initOrientation()
        initLocation()
        super.onCreate(savedInstanceState)
    }

    @SuppressLint("SourceLockedOrientationActivity")
    protected open fun initOrientation() {
        try {
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }catch (ex : Exception){
            ex.printStackTrace()
        }
    }

    override fun init() {
        super.init()
        isTab = !resources.getBoolean(R.bool.portrait_only)

    }



    @Synchronized
    open fun initLocation() {
        if (locationHandler == null)
            locationHandler = LocationHandler(this , ignoreAccessBackgroundPermission)
    }

    @Synchronized
    fun getLocationBuilder(): LocationHandler.LocationHandlerBuilder? {
        return locationHandler?.builder()
    }

    @Synchronized
    open fun stopLocationUpdates() {
        locationHandler?.stopLocationUpdates()
    }

    @Synchronized
    open fun resumeLocationUpdates() {
        locationHandler?.resumeLocationUpdates()
    }

    override fun showDialogLoading() {
        showDialogLoading(loadingTime)
    }


    fun showDialogLoading(
        loadingTime: Long = this.loadingTime,
        onFinish: (() -> Unit)? = null
    ) {

        loadingJob?.cancel()
        loadingJob = lifecycleScope.launch {
            delay(loadingTime)
            onFinish?.invoke()
            hideDialogLoading()
        }
        super.showDialogLoading()
    }

    override fun hideDialogLoading() {
        super.hideDialogLoading()
        loadingJob?.cancel()
    }


    override fun onDestroy() {
        super.onDestroy()
        stopLocationUpdates()
    }

    fun toast(message: String?) {
        Toast.makeText(
            this,
            message ?: getString(R.string.anErrorOccured),
            Toast.LENGTH_SHORT
        ).show()
    }
}