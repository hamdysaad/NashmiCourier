package com.mnasat.nashmi.courier.revamp.base_integration.data



class AppErrorBaseResponse : AppBaseResponse() {


    var Data : DataError? = null

    override fun getError(): String? {
        return Data?.message ?: message
    }

    override fun getSuccess(): Any? {return false}
}


data class DataError(
    val message : String ? = null,
    val Reason : String ? = null
)