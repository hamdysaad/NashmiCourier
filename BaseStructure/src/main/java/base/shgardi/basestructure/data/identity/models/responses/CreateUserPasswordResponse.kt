package base.shgardi.basestructure.data.identity.models.responses

import base.shgardi.basestructure.app_base.data.AppBaseResponse
import base.shgardi.basestructure.base.authentication.verificationActivity.model.set_user_password.Response

data class CreateUserPasswordResponse(
    var response: Response? = null
) :AppBaseResponse()