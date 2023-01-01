package base.shgardi.basestructure.app_base

import base.shgardi.basestructure.app_base.data.AppBaseResponse


class PaymentMethodRes : AppBaseResponse() {

    //{"status":"Success","message":"Success","response":{"balance":0.0,"updatedAt":null}}


    var response : Response? = null

    override fun getSuccess(): Any? {
       return status?.equals("Success")
    }

    inner class Response(
            val balance : String? = null,
            val updatedAt : String? = null
    )
}