package com.mnasat.nashmi.courier.ui.fragment.chat


class Message private constructor() {

    var type: Int = 0
        private set
    var message: Any? = null
        private set


    class Builder(private val mType: Int) {
        private var mMessage: Any? = null


        fun message(message: Any): Builder {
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

        val TYPE_TEXT_SENT = 0
        val TYPE_TEXT_RECEIVED = 1
        val TYPE_LOG = 2
        val TYPE_ACTION = 3
        val TYPE_IMAGE_RECEIVED = 4
        val TYPE_IMAGE_SEND = 5
        val TYPE_LOCATION_SEND = 6
        val TYPE_LOCATION_RECEIVED = 7
    }
}
