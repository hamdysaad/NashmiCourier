package base.shgardi.basestructure.app_base

import android.widget.Toast
import androidx.databinding.ViewDataBinding
import base.shgardi.basestructure.R
import base.shgardi.basestructure.base.BaseFragment
import base.shgardi.basestructure.huawei.location_handler.LocationHandler

abstract class AppBaseFragment<D : ViewDataBinding> : BaseFragment<D>() {


    fun showDialogLoading(loadingTime: Long, onFinish: (() -> Unit)? = null) {
        val activity = activity
        if (activity is AppBaseActivity<*>)
            activity.showDialogLoading(loadingTime, onFinish)
    }


    open fun initLocation() {
        val activity = activity
        if (activity is AppBaseActivity<*>)
            activity.initLocation()
    }

    open fun getLocationBuilder(): LocationHandler.LocationHandlerBuilder? {
        val activity = activity
        if (activity is AppBaseActivity<*>)
            return activity.getLocationBuilder()
        return null
    }

    open fun stopLocationUpdates() {
        val activity = activity
        if (activity is AppBaseActivity<*>)
            activity.stopLocationUpdates()
    }

    open fun resumeLocationUpdates() {
        val activity = activity
        if (activity is AppBaseActivity<*>)
            activity.resumeLocationUpdates()
    }

    fun toast(message: String?) {
        Toast.makeText(
            requireContext(),
            message ?: getString(R.string.anErrorOccured),
            Toast.LENGTH_SHORT
        ).show()
    }

    val errMsg = "error"

}