package base.shgardi.basestructure.domain.entities

import android.os.Parcelable
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize

@Parcelize
class ChatOtherSideInfo(
    val name: String = "",
    val phone: String = "",
    val otherSideLocation: OtherSideLocation?=null,
    val userType: Int = 1
) : Parcelable

@Parcelize
class OtherSideLocation(
    @SerializedName("latitude")
    @Expose
    var latitude: Double = 0.0,

    @SerializedName("longitude")
    @Expose
    var longitude: Double? = 0.0
) : Parcelable

