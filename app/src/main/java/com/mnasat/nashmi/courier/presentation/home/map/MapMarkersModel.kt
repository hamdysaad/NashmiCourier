package com.mnasat.nashmi.courier.presentation.home.map

import base.shgardi.basestructure.gms_hms.ShgardiLatLng

data class MapMarkersModel(
    var courierLocation : ShgardiLatLng? = null,
    var heatMaps : Map<String? , ShgardiLatLng>? =  emptyMap()
)
