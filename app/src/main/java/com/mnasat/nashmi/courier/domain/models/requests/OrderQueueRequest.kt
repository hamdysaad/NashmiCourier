package com.mnasat.nashmi.courier.domain.models.requests

import base.shgardi.basestructure.gms_hms.ShgardiLatLng

class OrderQueueRequest(var shgardiLatLng: ShgardiLatLng?, val filter: Int) {
}