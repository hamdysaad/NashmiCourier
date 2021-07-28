package com.mnasat.nashmi.courier.data.remote.configrations

class AppErrorBaseResponse : AppBaseResponse() {

    override fun getSuccess(): Any {return false}
}