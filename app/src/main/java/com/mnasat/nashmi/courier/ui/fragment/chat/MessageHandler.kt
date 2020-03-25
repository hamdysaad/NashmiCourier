package com.mnasat.nashmi.courier.ui.fragment.chat

import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.socket.MessageResponse

import java.util.*

/*
* class MessageHandler
* Purpose to display message in recyclerView
*
* */
class MessageHandler(val adapter: MessageAdapter, val recyclerView: androidx.recyclerview.widget.RecyclerView) {
    val msgResponse: MessageResponse? = null
    val mMessages = ArrayList<Message>()


    fun displayReceivedMessage(messageResponse: MessageResponse) {
        when (messageResponse.type) {
            MessageResponse.TEXT -> addTextMessage(messageResponse, Message.TYPE_TEXT_RECEIVED)
            MessageResponse.IMAGE -> addImageMessage(messageResponse, Message.TYPE_IMAGE_RECEIVED)
        }
    }

    fun addTextMessage(msg: Any, msgType: Int) {
        if (msg == "")
            return

        mMessages.add(Message.Builder(msgType).message(msg).build())
        adapter.notifyItemInserted(mMessages.size - 1)

        //   recyclerView.postDelayed({
        //recyclerView.smoothScrollToPosition(recyclerView.adapter!!.getItemCount() - 1)
        // }, 100)

    }

    fun addImageMessage(msg: Any, msgType: Int) {
        if (msg == "")
            return

        mMessages.add(Message.Builder(msgType).message(msg).build())
        adapter.notifyItemInserted(mMessages.size - 1)

        //   recyclerView.postDelayed({
        recyclerView.smoothScrollToPosition(recyclerView.adapter!!.getItemCount() - 1)
        // }, 100)

    }
}