package base.shgardi.basestructure.base.authentication


import base.shgardi.basestructure.app_base.data.AppBaseResponse
import base.shgardi.basestructure.data.identity.models.responses.SuspendResponseBody
import com.google.gson.annotations.SerializedName
///{"status":"Success","message":"","response":{"isActivated":false,"isSuspended":false,"isCompleted":true}}
class UserActivationResponse : AppBaseResponse() {

    val response: Response = Response()

    inner class Response {

        val isCompleted: Boolean = false

        val isActivated: Boolean = false

        val isSuspended: Boolean = false

        val hasPassword: Boolean = false

        val suspend: SuspendResponseBody? = null
    }


}