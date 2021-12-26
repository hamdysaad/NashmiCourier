package com.mnasat.nashmi.courier.data.remote.configrations

import base.shgardi.basestructure.data_layer.BaseResponseModel
import org.json.JSONObject

abstract class AppBaseResponse : BaseResponseModel() {


    var status: String? = null
    var message: String? = null

    override fun getError(): String? {
        return if (status?.equals("Failure") == true) message else null
    }

    override fun getMessageError(): String? {
        return message
    }

    override fun getSuccess(): Any? {
        return status?.equals("Success")
    }

    override fun isEmpty(): Boolean? {
        return false
    }

    override fun isError(): Boolean {
        return status?.equals("Failure") == true
    }


}