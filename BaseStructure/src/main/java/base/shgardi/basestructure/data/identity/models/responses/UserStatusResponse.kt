package base.shgardi.basestructure.data.identity.models.responses

import base.shgardi.basestructure.app_base.data.AppBaseResponse


class UserStatusResponse : AppBaseResponse() {

    val response: Response = Response()

    inner class Response {

        val isCompleted: Boolean = false

        val isActivated: Boolean = false

        val isSuspended: Boolean = false

        val hasPassword: Boolean = false

        val isDedicatedCourier: Boolean = false

        val suspend: SuspendResponseBody? = null
    }


}