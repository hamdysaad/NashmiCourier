package com.mnasat.nashmi.courier.data


class Message private constructor() {

    var type: Int = 0
        private set
    var message: String? = null
        private set


    class Builder(private val mType: Int) {
        private var mMessage: String? = null


        fun message(message: String): Builder {
            mMessage = message
            return this
        }

        fun build(): Message {
            val message = Message()
            message.type = mType
            message.message = mMessage
            return message
        }
    }

    companion object {

        val TYPE_MESSAGE_SENT = 0
        val TYPE_MESSAGE_RECEIVED = 1
        val TYPE_LOG = 2
        val TYPE_ACTION = 3
    }
}
