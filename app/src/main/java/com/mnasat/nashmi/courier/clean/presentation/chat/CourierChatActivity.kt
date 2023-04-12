package com.mnasat.nashmi.courier.clean.presentation.chat

import android.content.Context
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import com.shgardi.basecore.data.utils.imageCatalogUrl
import com.shgardi.basecore.data.utils.imageOrderingURL
import shgardi.order.chat.group.data.responses.ChatMessage
import shgardi.order.chat.group.presentation.ChatActivity
import shgardi.order.chat.group.presentation.ChatOtherSideInfo
import shgardi.order.chat.group.presentation.OpenPhotoViewActivity.Companion.PHOTO_URL

class CourierChatActivity : ChatActivity() {

    override fun onItemClick(position: Int, chatMessage: ChatMessage) {
        if (chatMessage.type == ChatMessage.TYPE_IMAGE) {
            startActivity(
                Intent(this, CourierOpenPhotoViewActivity::class.java)
                    .putExtra(PHOTO_URL, imageOrderingURL + chatMessage.message as String)
            )
            return
        }
        super.onItemClick(position, chatMessage)
    }

    companion object {
        fun startWithActivityLauncherResult(
            context: Context,
            launcher: ActivityResultLauncher<Intent>,
            orderId: String,
            chatOtherSideInfo: ChatOtherSideInfo
        ) {
            launcher.launch(Intent(context, CourierChatActivity::class.java).apply {
                putExtra(ORDER_ID, orderId)
                putExtra(CHAT_OTHER_SIDE_INFO, chatOtherSideInfo)
            })
        }

        fun start(
            context: Context,
            orderId: String,
            chatOtherSideInfo: ChatOtherSideInfo
        ) {
            context.startActivity(
                Intent(
                    context,
                    CourierChatActivity::class.java
                ).apply {
                    putExtra(ORDER_ID, orderId)
                    putExtra(CHAT_OTHER_SIDE_INFO, chatOtherSideInfo)
                }
            )
        }

        fun sendNewMessagesFromNotificationBroadcast(context: Context, body: String) {
            sendNewMessageFromNotification(context, body)
        }

    }
}