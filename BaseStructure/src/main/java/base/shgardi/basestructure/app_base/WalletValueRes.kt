package base.shgardi.basestructure.app_base

import base.shgardi.basestructure.app_base.data.AppBaseResponse
import base.shgardi.basestructure.utils.toFloat2DigitString


class WalletValueRes : AppBaseResponse() {

    //{"status":"Success","message":"Success","response":{"balance":0.0,"updatedAt":null}}


    var response: Response? = null

    override fun getSuccess(): Any? {
        return status?.equals("Success")
    }

    inner class Response {
        var balance: String? = null
            get() = field?.toDouble()?.toFloat2DigitString() ?: "0.0"

        val updatedAt: String? = null
    }
}