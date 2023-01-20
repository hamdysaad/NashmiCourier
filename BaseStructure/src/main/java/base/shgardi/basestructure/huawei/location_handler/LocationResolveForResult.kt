package base.shgardi.basestructure.huawei.location_handler

import android.app.Activity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import base.shgardi.basestructure.base.BaseActivity
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import com.google.android.gms.common.api.ResolvableApiException
import timber.log.Timber

class LocationResolveForResult(val activity: BaseActivity<*>? , val listener : LocationResolverListener) {

    private var resource: Resource<Nothing>? = null
    private var resolutionForResult: ActivityResultLauncher<IntentSenderRequest>? = null

    init {

        resolutionForResult = activity?.registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { activityResult ->
            Timber.e("resolutionForResult ${activityResult.resultCode}")
            setSuccess()
            if (activityResult.resultCode == Activity.RESULT_OK || activityResult.resultCode == -10000)
            //startLocationUpdates() or do whatever you want
                listener.onResultOK()
            else {
                listener.onResultNo()
            }
        }
    }



    @Synchronized
    fun startResolveForResult(exception: ResolvableApiException) {
        activity?.lifecycleScope?.launchWhenResumed {
            if (isLoading()) return@launchWhenResumed
            setLoading()
            val intentSenderRequest = IntentSenderRequest.Builder(exception.resolution).build()
            resolutionForResult?.launch(intentSenderRequest)
        }
    }

    private fun setSuccess() {
        resource = Resource.success(null)
    }


    private fun setLoading() {
        resource = Resource.loading(null)
    }

    private fun isLoading(): Boolean {
        return resource?.status == Status.LOADING
    }


    /*Huaawei*/
    fun startResolveForResult(exception: com.huawei.hms.common.ResolvableApiException) {
        activity?.lifecycleScope?.launchWhenResumed {
            val intentSenderRequest = IntentSenderRequest.Builder(exception.resolution).build()
            resolutionForResult?.launch(intentSenderRequest)
        }
    }


}