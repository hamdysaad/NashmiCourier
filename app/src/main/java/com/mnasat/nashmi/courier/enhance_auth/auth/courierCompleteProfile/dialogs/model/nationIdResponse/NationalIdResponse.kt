package com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.dialogs.model.nationIdResponse


class NationalIdResponse(
        var message: String? = "",
        var response: Response = Response(),
        var status: String? = ""
)

class Response(
    var isAvailable: Boolean? = false,
    var phoneNumberEncrypted: String? = "",
    var phoneNumber: String? = ""
)