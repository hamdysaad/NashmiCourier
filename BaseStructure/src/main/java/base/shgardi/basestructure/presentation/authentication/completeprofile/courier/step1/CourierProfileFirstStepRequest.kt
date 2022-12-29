package base.shgardi.basestructure.presentation.authentication.completeprofile.courier.step1

import android.os.Parcelable
import base.shgardi.basestructure.data.identity.models.responses.courierrelated.City
import base.shgardi.basestructure.data.identity.models.responses.courierrelated.Region
import kotlinx.parcelize.Parcelize
import java.io.File

@Parcelize
data class CourierProfileFirstStepRequest(
    var fullName: String = "",
    var email: String = "",
    var nationalId: String = "",

    var profilePicture: File? = null,
    var gender: String? = null,
    var area: Region? = null,
    var city: City? = null,
): Parcelable