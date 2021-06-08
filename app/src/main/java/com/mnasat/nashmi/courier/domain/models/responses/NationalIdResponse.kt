package com.mnasat.nashmi.courier.domain.models.responses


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