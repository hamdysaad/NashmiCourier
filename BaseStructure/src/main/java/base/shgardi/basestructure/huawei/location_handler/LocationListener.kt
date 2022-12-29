package base.shgardi.basestructure.huawei.location_handler

import android.location.Location

interface LocationListener {
    fun onLoading()
    fun onPermissionDenied()
    fun onError()
    fun onSuccess(location: Location)
}