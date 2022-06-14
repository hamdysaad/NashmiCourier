package com.mnasat.nashmi.courier.presentation.home.map

import base.shgardi.basestructure.huawei.map_handler.ShgardiLatLng

data class MapMarkersModel(
    var courierLocation : ShgardiLatLng? = null,
    var heatMaps : Map<String? , ShgardiLatLng>? =  emptyMap()
)
