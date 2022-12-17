package com.mnasat.nashmi.courier.domain.usecases.orders

import android.location.Location
import base.shgardi.basestructure.gms_hms.ShgardiLatLng
import dagger.Reusable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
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

        distance[0] <= distanceRestriction //* 100
    }
}