package base.shgardi.basestructure.data.identity.models.responses

import base.shgardi.basestructure.app_base.data.AppBaseResponse

data class ChangePhoneNumberResponse(
    var response: ChangePhoneNumberBody = ChangePhoneNumberBody()
) : AppBaseResponse()