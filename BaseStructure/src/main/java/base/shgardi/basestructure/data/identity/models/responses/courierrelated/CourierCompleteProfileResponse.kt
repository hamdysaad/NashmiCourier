package base.shgardi.basestructure.data.identity.models.responses.courierrelated

import base.shgardi.basestructure.app_base.data.AppBaseResponse
import com.google.gson.annotations.SerializedName

class CourierCompleteProfileResponse : AppBaseResponse() {

    @SerializedName("response")
    val response: Response = Response()

    inner class Response {
        @SerializedName("access_token")
        var accessToken: String = ""
        var refreshToken: String = ""

        var isActivated: Boolean = false
        var isSuspended: Boolean = false

        var email: String = ""
        var fullName: String = ""
        var nationalId: String = ""
        var gender: String = ""

        var photoWithIdImageURL: String? = null
        var profileImageURL: String? = null
        var nationalIdImageURL: String? = null
        var licenseNumberImageURL: String? = null
        var vehicleRegistrationImageURL: String? = null
    }

}