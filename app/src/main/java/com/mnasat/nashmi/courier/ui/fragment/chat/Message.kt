package com.mnasat.nashmi.courier.ui.fragment.chat


class Message private constructor() {

    var type: Int = 0
        private set
    var message: Any? = null
        private set
    var chatType: Int? = null
        private set
    var time: String? = null
        private set

    class Builder(private val mType: Int) {
        private var mMessage: Any? = null
        private var mChatType: Int? = null
        private var mTime: String? = null

        fun message(message: Any): Builder {
            mMessage = message
            return this
        }

        fun time(time: String): Builder {
            mTime = time
            return this
        }


        fun chatType(chatType: Int): Builder {
            mChatType = chatType
            return this
        }

        fun build(): Message {
            val message = Message()
            message.type = mType
            message.message = mMessage
            message.chatType = mChatType
            message.time = mTime
            return message
        }
    }

    companion object {
        val RECEIVER_CONST = 16

        val TYPE_TEXT_SENT = 1
        val TYPE_IMAGE_SEND = 2
        val TYPE_LOCATION_SEND = 3

        val TYPE_TEXT_RECEIVED = TYPE_TEXT_SENT * RECEIVER_CONST
        val TYPE_IMAGE_RECEIVED = TYPE_IMAGE_SEND * RECEIVER_CONST
        val TYPE_LOCATION_RECEIVED = TYPE_LOCATION_SEND * RECEIVER_CONST

        val TYPE_LOG = 7
        val TYPE_ACTION = 8



    }
}
