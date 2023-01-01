package base.shgardi.basestructure.huawei.map_handler

import android.os.Parcelable
import com.google.gson.Gson
import kotlinx.parcelize.Parcelize
import com.huawei.hms.maps.model.LatLng as HmsLatLng

import com.google.android.gms.maps.model.LatLng as GmsLatLng


@Parcelize
class ShgardiLatLng(val latitude : Double=0.0, val longitude : Double=0.0) : Parcelable {


    constructor(latitude: Double?, longitude: Double?) : this(latitude ?: 0.0, longitude ?: 0.0)


    fun toHmsLatLng(): HmsLatLng {
        return  HmsLatLng(latitude , longitude)
    }


    fun toGmsLatLng(): GmsLatLng {
        return  GmsLatLng(latitude , longitude)
    }

    override fun toString(): String {
        return Gson().toJson(this)
    }

    companion object {
        fun toModel(string: String): ShgardiLatLng? {
            return Gson().fromJson(string, ShgardiLatLng::class.java)
        }
    }
}