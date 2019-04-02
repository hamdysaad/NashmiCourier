package com.mnasat.nashmi.courier.ui.fragment.chat

import android.content.Context
import android.support.v7.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.socket.MessageResponse
import com.mnasat.nashmi.courier.utilis.openGoogleMap
import com.mnasat.nashmi.courier.utilis.setImage

class MessageAdapter(private val context: Context, private val mMessages: List<Message>) : RecyclerView.Adapter<MessageAdapter.ViewHolder>() {
    var messageType: Int = 0
    var chatImageURL = "http://stage.nashmi.co/ordering/"

    override
    fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        var layout = -1
        when (viewType) {
            Message.TYPE_TEXT_SENT -> layout = R.layout.item_message_sent
            Message.TYPE_TEXT_RECEIVED -> layout = R.layout.item_message_received
            Message.TYPE_LOG -> layout = R.layout.item_log
            Message.TYPE_ACTION -> layout = R.layout.item_action
            Message.TYPE_IMAGE_RECEIVED -> layout = R.layout.item_chat_image_received
            Message.TYPE_IMAGE_SEND -> layout = R.layout.item_chat_image_sent
            Message.TYPE_LOCATION_SEND -> layout = R.layout.item_chat_location_sent
            Message.TYPE_LOCATION_RECEIVED -> layout = R.layout.item_chat_location_received
        }
        val v = LayoutInflater
                .from(parent.context)
                .inflate(layout, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(viewHolder: ViewHolder, position: Int) {
        val message = mMessages[position]


        when (message.type) {
            Message.TYPE_IMAGE_SEND -> viewHolder.setImageMessage(message.message!!)
            Message.TYPE_IMAGE_RECEIVED -> viewHolder.setImageMessage(message.message!!)
            Message.TYPE_TEXT_SENT -> viewHolder.setTextMessage((message.message as String?)!!)
            Message.TYPE_TEXT_RECEIVED -> viewHolder.setTextMessage((message.message as String?)!!)
            Message.TYPE_LOCATION_SEND, Message.TYPE_LOCATION_RECEIVED -> {
                viewHolder.itemView.setOnClickListener {
                    val location = message.message as MessageResponse.Location
                    openGoogleMap(context, location.latitude, location.longitude!!)
                }
            }
        }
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
        private var mImageView: ImageView? = null
        private var mLocationView: ImageView? = null

        init {

            when (messageType) {
                Message.TYPE_TEXT_SENT -> mMessageView = itemView.findViewById(R.id.tv_chat_message_sent) as TextView
                Message.TYPE_TEXT_RECEIVED -> mMessageView = itemView.findViewById(R.id.tv_chat_message_received) as TextView
                Message.TYPE_IMAGE_SEND -> mImageView = itemView.findViewById(R.id.iv_chat_image_sent) as ImageView
                Message.TYPE_IMAGE_RECEIVED -> mImageView = itemView.findViewById(R.id.iv_chat_image_received) as ImageView
                Message.TYPE_LOCATION_SEND -> mLocationView = itemView.findViewById(R.id.iv_chat_location_sent) as ImageView
                Message.TYPE_LOCATION_RECEIVED -> mLocationView = itemView.findViewById(R.id.iv_chat_location_received) as ImageView
            }

        }


        fun setTextMessage(message: String) {
            if (null == mMessageView) return
            mMessageView!!.text = message
        }

        fun setImageMessage(imgPath: Any) {
            if (null == mImageView) return
            val imgURL = chatImageURL + imgPath as String
            setImage(imgURL, mImageView!!, context)
        }
    }

}