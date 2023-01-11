package base.shgardi.basestructure.online_payment

import base.shgardi.basestructure.app_base.data.AppBaseResponse


class CheckPaymentResultRes : AppBaseResponse() {

    //{"status":"Success","message":"","response":{"paymentResult":false,"paymentMessage":"transaction declined (format error)"}}

    val response : Response? = null

    override fun getSuccess(): Any? {
       return if(response?.paymentResult == false) null else true
    }

    override fun getError(): String? {
        return if(response?.paymentResult == false) response.paymentMessage else null
    }

    inner class Response(
            val paymentResult : Boolean? = null,
            val paymentMessage : String? = null
    )
}