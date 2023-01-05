package com.mnasat.nashmi.courier.domain.models.requests

import com.shgardi.shgardimap.ShgardiMapLatLng

class OrderQueueRequest(var shgardiLatLng: ShgardiMapLatLng?, val filter: Int) {
}