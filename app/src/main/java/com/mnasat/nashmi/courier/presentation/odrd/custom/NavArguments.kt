package com.mnasat.nashmi.courier.presentation.odrd.custom

import android.os.Parcelable
import com.google.android.gms.maps.model.LatLng
import com.shgardi.shgardimap.ShgardiMapLatLng
import kotlinx.android.parcel.Parcelize

@Parcelize
class NavArguments(
    val latLng: ShgardiMapLatLng? = null
) : Parcelable {
    companion object {
        const val key: String = "OdrdNavFragmentArguments"
    }

}
