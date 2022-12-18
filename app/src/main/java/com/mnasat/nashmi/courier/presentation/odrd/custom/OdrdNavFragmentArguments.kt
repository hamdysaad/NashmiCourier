package com.mnasat.nashmi.courier.presentation.odrd.custom

import android.os.Parcelable
import com.google.android.gms.maps.model.LatLng
import kotlinx.android.parcel.Parcelize

@Parcelize
class OdrdNavFragmentArguments(
    val latLng: LatLng? = null
) : Parcelable {
    companion object {
        const val key: String = "OdrdNavFragmentArguments"
    }

}
