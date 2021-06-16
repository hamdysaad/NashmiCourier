package com.mnasat.nashmi.courier.presentation.supportchatlist

import android.view.View
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.ChatSessionsResponse
import com.mnasat.nashmi.courier.presentation.models.SessionStatus
import com.xwray.groupie.Item
import com.xwray.groupie.ViewHolder
import kotlinx.android.synthetic.main.item_chat_session.view.*


class ChatSessionsAdapter(private val sessionItem: ChatSessionsResponse, var mListener: OnChatSessionItemClickListener) : Item<ViewHolder>() {

    override fun bind(viewHolder: ViewHolder, position: Int) {
        viewHolder.itemView.tvCounter.text = sessionItem.messageCount.toString()
        viewHolder.itemView.tvName.text = sessionItem.sessionNumber
        viewHolder.itemView.tvMsg.text = sessionItem.lastMessage
        if (!sessionItem.sender.isNullOrEmpty()) {
            viewHolder.itemView.tvMsg.text = sessionItem.sender
        }

        when (sessionItem.status!!) {
            SessionStatus.NEW_MESSAGE -> {
                viewHolder.itemView.mask.visibility = View.GONE
//                if (sessionItem.messageCount!! > 0)
//                    viewHolder.itemView.msgCounterContainer.visibility = View.VISIBLE
            }

            SessionStatus.CLOSED -> {
               // viewHolder.itemView.msgCounterContainer.visibility = View.GONE
                viewHolder.itemView.mask.visibility = View.VISIBLE
            }

            SessionStatus.SEEN -> {
               // viewHolder.itemView.msgCounterContainer.visibility = View.GONE
                viewHolder.itemView.mask.visibility = View.GONE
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