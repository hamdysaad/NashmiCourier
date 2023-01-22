package com.mnasat.nashmi.courier.domain.usecases.orders

import android.location.Location
import base.shgardi.basestructure.gms_hms.ShgardiLatLng
import dagger.Reusable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject
import kotlin.coroutines.CoroutineContext

@Reusable
class CheckLocationInRangeUseCase @Inject constructor() {


    suspend operator fun invoke(
        location1: ShgardiLatLng,
        location2: ShgardiLatLng,
        distanceRestriction: Int,
        coroutineContext: CoroutineContext = Dispatchers.Default
    ) = withContext(coroutineContext) {
        val startLat = location1.latitude
        val startLnt = location1.longitude
        val endLat = location2.latitude
        val endLnt = location2.longitude

        val distance = FloatArray(2)
        Location.distanceBetween(startLat, startLnt, endLat, endLnt, distance)

        Timber.d("CheckLocationInRangeUseCase : distance is ${distance[0]}")
        Timber.d("CheckLocationInRangeUseCase : location1 is $location1")
        Timber.d("CheckLocationInRangeUseCase : location2 is $location2")
        distance[0] <= distanceRestriction //* 100
    }
}