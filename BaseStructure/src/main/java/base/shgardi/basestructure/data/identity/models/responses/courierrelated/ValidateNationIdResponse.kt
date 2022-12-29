package base.shgardi.basestructure.data.identity.models.responses.courierrelated

import base.shgardi.basestructure.app_base.data.AppBaseResponse
import com.google.gson.annotations.SerializedName


class ValidateNationIdResponse(
    var response: Response = Response(),
): AppBaseResponse(){

    class Response(
        @SerializedName("isAvailable")
        var isUsed: Boolean? = false,
        var phoneNumberEncrypted: String? = "",
        var phoneNumber: String? = ""
    )
}

