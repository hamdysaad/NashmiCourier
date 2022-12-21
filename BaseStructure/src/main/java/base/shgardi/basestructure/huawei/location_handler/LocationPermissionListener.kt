package base.shgardi.basestructure.huawei.location_handler

interface LocationPermissionListener {
    fun onPermissionDenied()
    fun onPermissionGranted()
}