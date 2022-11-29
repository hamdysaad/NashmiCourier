package com.mnasat.nashmi.courier.presentation.supportchatlist

import android.view.View
import android.widget.TextView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.ChatSessionsResponse
import com.mnasat.nashmi.courier.presentation.models.SessionStatus
import com.xwray.groupie.Item
import com.xwray.groupie.ViewHolder


class ChatSessionsAdapter(
    private val sessionItem: ChatSessionsResponse, var mListener: OnChatSessionItemClickListener
) : Item<ViewHolder>() {

    override fun bind(viewHolder: ViewHolder, position: Int) {
        viewHolder.itemView.findViewById<TextView>(R.id.tvCounter).text =
            sessionItem.messageCount.toString()
        viewHolder.itemView.findViewById<TextView>(R.id.tvName).text = sessionItem.sessionNumber
        viewHolder.itemView.findViewById<TextView>(R.id.tvMsg).apply {
            text = sessionItem.lastMessage
            if (!sessionItem.sender.isNullOrEmpty()) {
                text = sessionItem.sender
            }
        }
        viewHolder.itemView.findViewById<View>(R.id.mask).apply {
            when (sessionItem.status!!) {

                SessionStatus.NEW_MESSAGE -> {
                    visibility = View.GONE
                }

                SessionStatus.CLOSED -> {
                    visibility = View.VISIBLE
                }

                SessionStatus.SEEN -> {
                    visibility = View.GONE
                }
            }
        }

        viewHolder.itemView.setOnClickListener {
            mListener.onChatSessionItemClick(position)
        }
    }

    override fun getLayout(): Int = R.layout.item_chat_session


    interface OnChatSessionItemClickListener {
        fun onChatSessionItemClick(position: Int)
    }
}