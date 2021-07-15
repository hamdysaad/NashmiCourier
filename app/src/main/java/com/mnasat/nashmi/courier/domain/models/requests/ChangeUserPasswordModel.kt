package com.mnasat.nashmi.courier.domain.models.requests

import android.os.Parcelable
import java.io.Serializable
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize

@Parcelize
class ChangeUserPasswordModel(

    @SerializedName("currentPassword")
    @Expose
    var currentPassword: String? = null,
    @SerializedName("newPassword")
    @Expose
    var newPassword: String? = null,
    @SerializedName("confirmPassword")
    @Expose
    var confirmPassword: String? = null,
    @SerializedName("fcmToken")
    @Expose
    var fcmToken: String? = null

) : Parcelable
