package com.mnasat.nashmi.courier.presentation.home.map

import com.shgardi.shgardimap.ShgardiMapLatLng

data class MapMarkersModel(
    var courierLocation : ShgardiMapLatLng? = null,
    var heatMaps : Map<String? , ShgardiMapLatLng>? =  emptyMap()
)
