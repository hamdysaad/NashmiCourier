package base.shgardi.basestructure.wallet

import base.shgardi.basestructure.app_base.data.AppBaseResponse

class WalletValueDto : AppBaseResponse() {
    var response: Response? = null

    override fun getSuccess(): Any? {
        return status?.equals("Success")
    }

    inner class Response {
        var balance: String? = null
            //get() = field?.toDouble()?.toFloat2DigitString() ?: "0.0"
    }
}