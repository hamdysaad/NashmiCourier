package base.shgardi.basestructure.data.identity.models.responses

import base.shgardi.basestructure.app_base.data.AppBaseResponse

class UserProfileResponse : AppBaseResponse() {

    var response: Response? = null

    inner class Response {
        var id: String = ""
        var profilePictureUrl: String = ""
        var fullName: String = ""
        var gender: String? = null
        var genderKey: String? = null
        var email: String? = null
        var phoneNumber: String = ""

        var nationalIdImageUrl: String? = null
        var nationalId: String? = null
        var licenseNumber: String? = null
        var licenseNumberPicture: String? = null
        var photoWithIdImageURL: String? = null
        var vehicleRegistrationImageURL: String? = null

        var emailConfirmed: Boolean = false
        var showConfimation: Boolean = false
    }

}