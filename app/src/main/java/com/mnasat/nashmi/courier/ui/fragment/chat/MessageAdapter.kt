package com.mnasat.nashmi.courier.ui.fragment.chat

import android.content.Context
import android.support.v7.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.Message


class MessageAdapter(context: Context, private val mMessages: List<Message>) : RecyclerView.Adapter<MessageAdapter.ViewHolder>() {
    var messageType: Int = 0

    override
    fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        var layout = -1
        when (viewType) {
            Message.TYPE_MESSAGE_SENT -> layout = R.layout.item_message_sent
            Message.TYPE_MESSAGE_RECEIVED -> layout = R.layout.item_message_received
            Message.TYPE_LOG -> layout = R.layout.item_log
            Message.TYPE_ACTION -> layout = R.layout.item_action
        }
        val v = LayoutInflater
                .from(parent.context)
                .inflate(layout, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(viewHolder: ViewHolder, position: Int) {
        val message = mMessages[position]
        viewHolder.setMessage(message.message!!)
    }

    override fun getItemCount(): Int {
        return mMessages.size
    }

    override fun getItemViewType(position: Int): Int {
        messageType = mMessages[position].type
        return mMessages[position].type
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private var mMessageView: TextView? = null

        init {

            when (messageType) {
                Message.TYPE_MESSAGE_SENT -> mMessageView = itemView.findViewById(R.id.tv_chat_message_sent) as TextView
                Message.TYPE_MESSAGE_RECEIVED -> mMessageView = itemView.findViewById(R.id.tv_chat_message_received) as TextView
            }

        }

        fun setMessage(message: String) {
            if (null == mMessageView) return
            mMessageView!!.text = message
        }


    }

}