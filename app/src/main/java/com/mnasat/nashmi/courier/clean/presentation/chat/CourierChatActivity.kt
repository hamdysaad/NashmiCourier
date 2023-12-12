package com.mnasat.nashmi.courier.clean.presentation.chat

import android.content.Context
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import dagger.hilt.android.AndroidEntryPoint
import shgardi.order.chat.group.data.responses.ChatMessage
import shgardi.order.chat.group.presentation.ChatActivity
import shgardi.order.chat.group.presentation.ChatInfo

@AndroidEntryPoint
class CourierChatActivity : ChatActivity() {

    override fun onItemClick(position: Int, chatMessage: ChatMessage) {
        if (chatMessage.type == ChatMessage.TYPE_IMAGE) {
            photoViewerNavigation.start(this, chatMessage.message as String)
            return
        }
        super.onItemClick(position, chatMessage)
    }

    companion object {
        fun startWithActivityLauncherResult(
            context: Context,
            launcher: ActivityResultLauncher<Intent>?,
            orderId: String,
            orderType: Int,
            chatInfo: ChatInfo,
        ) {
            val intent = getCourierChatIntent(context, orderId, orderType, chatInfo)
            launcher?.launch(intent)
        }

        fun start(
            context: Context,
            orderId: String,
            orderType: Int = -1,
            chatInfo: ChatInfo,
        ) {
            val intent = getCourierChatIntent(context, orderId, orderType, chatInfo)
            context.startActivity(intent)
        }

        private fun getCourierChatIntent(
            context: Context,
            orderId: String,
            orderType: Int = -1,
            chatInfo: ChatInfo,
        ) = getChatActivityIntent(
            context,
            orderId,
            orderType,
            chatInfo,
            CourierChatActivity::class.java
        )

        fun sendNewMessagesFromNotificationBroadcast(context: Context, body: String) {
            sendNewMessageFromNotification(context, body)
        }
    }
}