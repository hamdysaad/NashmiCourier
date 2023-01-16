package com.mnasat.nashmi.courier.presentation.home.map

import base.shgardi.basestructure.gms_hms.ShgardiLatLng
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.Polygon
import com.shgardi.polygons.PolygonsLatLng
import com.shgardi.shgardimap.ShgardiMapLatLng

data class MapMarkersModel(
    var courierLocation : ShgardiLatLng? = null,
    var heatMaps : Map<String? , ShgardiMapLatLng>? =  emptyMap(),
    var polygons: Map<String, List<PolygonsLatLng>>? = emptyMap(),
    var  mPolygon: Polygon? = null,
    var isInPolygon: Boolean?= null
)
