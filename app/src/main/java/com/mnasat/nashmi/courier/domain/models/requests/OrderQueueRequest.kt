package com.mnasat.nashmi.courier.domain.models.requests

import base.shgardi.basestructure.huawei.map_handler.ShgardiLatLng

class OrderQueueRequest(var shgardiLatLng: ShgardiLatLng?, val filter: Int) {
}