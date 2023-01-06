package base.shgardi.basestructure.online_payment

import base.shgardi.basestructure.app_base.data.AppBaseResponse


class CheckoutIdRes : AppBaseResponse() {

    //{"status":"Success","message":"","response":{"merchantCheckoutId":"0e0597d3-f57d-4308-85bd-22d33f4a79a1","providerCheckoutId":"C58755E0C718A88BC41592651F08131B.uat01-vm-tx03"}}

    val response : Response? = null

    override fun getSuccess(): Any? {
       return status?.equals("Success")
    }

    inner class Response(
            val merchantCheckoutId : String? = null,
            val providerCheckoutId : String? = null
    )
}