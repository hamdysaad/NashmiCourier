package com.mnasat.nashmi.courier.domain.models.requests

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize
import java.io.File

@Parcelize
class CourierCompleteProfileRequest(
    var fullName: String? = "",
    var email: String? = "",
    var gender: String? = "",
    var profileImage: File? = null,
    var nationalityImage: File? = null,
    var licenceImage: File? = null,
    var licenseNumber: String? = "",
    var areaId: Int? = null,
    var cityId: Int? = null,
    var nationalId: String? = "",
    var natilonalityWithProfileImage: File? = null,
    var VehicleRegistration: File? = null
) : Parcelable