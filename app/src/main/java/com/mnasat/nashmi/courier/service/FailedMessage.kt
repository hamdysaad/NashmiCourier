package com.mnasat.nashmi.courier.service



//class hold failed message when socket failed to invoke it
object FailedMessage {
    var event: String = ""
    lateinit var parameters: Any

    fun clear() {
        event = ""
    }
}