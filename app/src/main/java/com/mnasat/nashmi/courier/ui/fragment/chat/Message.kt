package com.mnasat.nashmi.courier.ui.fragment.chat

import com.mnasat.nashmi.courier.data.ChatTypes


class Message private constructor() {

    var type: Int = 0
        private set
    var message: Any? = null
        private set
    var chatType: Int? = null
        private set
    var time: String? = null
        private set
    var senderName: Any? = null
        private set
    var senderImageUrl: Any? = null
        private set
    var senderType: Int? = null
        private set
    var isMe: Boolean? = null
        private set

    class Builder(private val mType: Int) {
        private var mMessage: Any? = null
        private var mChatType: Int? = null
        private var mTime: String? = null
        private var senderImageUrl: String? = null
        private var senderName: String? = null
        private var mSenderType: Int? = null
        private var mIsMe: Boolean? = null


        fun message(message: Any): Builder {
            mMessage = message
            return this
        }

        fun chatType(chatType: Int): Builder {
            mChatType = chatType
            return this
        }

        fun senderName(name: String): Builder {
            senderName = name
            return this
        }
        fun senderImage(imageUrl: String?): Builder {
            senderImageUrl = imageUrl
            return this
        }
        fun time(time: String): Builder {
            mTime = time
            return this
        }

        fun senderType(senderType: Int): Builder {
            mSenderType = senderType
            return this
        }
        fun isMe(isMe: Boolean): Builder{
            mIsMe = isMe
            return this
        }

        fun build(): Message {
            val message = Message()
            message.type = mType
            message.message = mMessage
            message.chatType = mChatType
            message.time = mTime
            message.senderType = mSenderType
            message.senderName = senderName
            message.senderImageUrl = senderImageUrl
            message.isMe = mIsMe
            return message
        }
    }

    companion object {
        const val RECEIVER_CONST = 5

        const val TYPE_TEXT_SENT = 1
        const val TYPE_IMAGE_SEND = 2
        const val TYPE_LOCATION_SEND = 3
        const val TYPE_VOICE_SEND = 4

        const val TYPE_TEXT_RECEIVED = TYPE_TEXT_SENT * RECEIVER_CONST
        const val TYPE_IMAGE_RECEIVED = TYPE_IMAGE_SEND * RECEIVER_CONST
        const val TYPE_LOCATION_RECEIVED = TYPE_LOCATION_SEND * RECEIVER_CONST
        const val TYPE_VOICE_RECEIVED = TYPE_VOICE_SEND * RECEIVER_CONST

        const val TYPE_LOG = 70
        const val TYPE_ACTION = 80


    }
}
