package base.shgardi.basestructure.data.identity.models.requests

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize
import java.io.File

@Parcelize
data class CourierCompleteProfileRequest(
    var fullName: String? = "",
    var email: String? = "",
    var gender: String? = "",
    var profileImage: File? = null,
    var areaId: Int? = null,
    var cityId: Int? = null,
    var nationalId: String? = "",

    var vehicleRegistrationImage: File? = null,
    var drivingLicenceImage: File? = null,

    var nationalityIdImage: File? = null,
    var photoWithNationalIdImage: File? = null
) : Parcelable