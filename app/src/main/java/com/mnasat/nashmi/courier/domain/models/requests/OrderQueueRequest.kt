package com.mnasat.nashmi.courier.domain.models.requests

import com.google.android.gms.maps.model.LatLng

class OrderQueueRequest(var latLng: LatLng?, val filter: Int) {
}