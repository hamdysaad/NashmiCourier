package com.mnasat.nashmi.courier.revamp.base_integration.data

import base.shgardi.basestructure.data_layer.BaseResponseModel
import timber.log.Timber


abstract class AppBaseResponse : BaseResponseModel() {


    var status : String ? = null
    var message : String ? = null

    override fun getError(): String? {
       return if(status?.equals("Failure") == true) message  else null
    }

    override fun getSuccess(): Any? {
        return status?.equals("Success")
    }

    override fun isEmpty(): Boolean? {
        return false
    }



}