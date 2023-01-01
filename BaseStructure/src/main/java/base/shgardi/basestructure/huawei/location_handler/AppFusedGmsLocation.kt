package base.shgardi.basestructure.huawei.location_handler

import android.annotation.SuppressLint
import android.content.IntentSender
import android.os.Looper
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.*
import com.google.android.gms.tasks.CancellationToken
import com.google.android.gms.tasks.OnTokenCanceledListener
import timber.log.Timber
import java.lang.Exception

open class AppFusedGmsLocation(
    locationResolveForResult: LocationResolveForResult,
    locationPermissionHandler: LocationPermissionHandler,
) : AppFusedCurrentLocationGmsLocation(locationResolveForResult , locationPermissionHandler) {

    @SuppressLint("MissingPermission")
    override fun getLastLocationFromProvider() {
        requestUpdateLocation()
    }

}