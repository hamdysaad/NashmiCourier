package com.mnasat.nashmi.courier.ui.fragment.chat

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.ColorStateList
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import com.bumptech.glide.Glide
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.ChatTypes
import com.mnasat.nashmi.courier.data.ShgardiUserType
import com.mnasat.nashmi.courier.ui.fragment.chat.Message.Companion.TYPE_TEXT_SENT
import com.mnasat.nashmi.courier.ui.fragment.chat.Message.Companion.TYPE_VOICE_SEND
import com.mnasat.nashmi.courier.ui.supportChat.ui.utils.RecordHelper
import com.mnasat.nashmi.courier.utilis.*
import de.hdodenhof.circleimageview.CircleImageView
import java.io.IOException
import java.util.*


class MessageAdapter(
        private val listener: ChatImageClickListener,
        private val context: Context,
        private val mMessages: List<Message>

) : androidx.recyclerview.widget.RecyclerView.Adapter<MessageAdapter.ViewHolder>() {
    var messageType: Int = 0
    var player: MediaPlayer? = null
    var hasPlayingVoice: Boolean = false
    var voiceCurrentPosition: Int = 0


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
            Message.TYPE_VOICE_SEND -> layout = R.layout.item_chat_voice_sent
            Message.TYPE_VOICE_RECEIVED -> layout = R.layout.item_chat_voice_received
        }


        return ViewHolder(LayoutInflater.from(parent.context).inflate(layout, parent, false))
    }

    override fun onBindViewHolder(viewHolder: ViewHolder, position: Int) {
        val message = mMessages[position]


        Log.d("TestingChat ", "onBindViewHolder")
        //message time
        if (message.time.isNullOrEmpty()) {
            viewHolder.mTimeView!!.visibility = View.GONE
        } else {
            viewHolder.mTimeView!!.visibility = View.VISIBLE
            viewHolder.mTimeView!!.text = message.time
        }


        //message sender Name & text background
        when (message.senderType) {

            ShgardiUserType.DRIVER -> {

                viewHolder.mSenderName?.text =
                        if (message.isMe!!) context.getString(R.string.you) else message.senderName.toString()
                viewHolder.mMessageView?.setTextColor(context.resources.getColor(R.color.saintpatrickblue))
                viewHolder.mMessageView?.background =
                        context.getDrawable(R.drawable.chat_text_bg_driver)


            }

            ShgardiUserType.STORE -> {
                viewHolder.mSenderName?.text =
                        if (message.isMe!!) context.getString(R.string.you) else message.senderName.toString()
                viewHolder.mMessageView?.setTextColor(context.resources.getColor(R.color.white))
                viewHolder.mMessageView?.background =
                        context.getDrawable(R.drawable.chat_text_bg_merchant)

            }

            ShgardiUserType.USER -> {
                viewHolder.mSenderName?.text =
                        if (message.isMe!!) context.getString(R.string.you) else message.senderName.toString()
                viewHolder.mMessageView?.setTextColor(context.resources.getColor(R.color.white))
                viewHolder.mMessageView?.background =
                        context.getDrawable(R.drawable.chat_text_bg_user)

            }

        }

        // sender profile picture & logo
        when (message.senderType) {
            ShgardiUserType.USER -> {
                val profilePicURL =
                        identityURL.plus(message.senderImageUrl)
                Glide.with(context).load(profilePicURL).into(viewHolder.ivMessageChatPP!!)
                viewHolder.ivMessageChatPP?.background =
                        context.getDrawable(R.drawable.bg_border_user)
                if (message.isMe!!) viewHolder.ivMessageChatLogo?.visibility = View.GONE
                else {
                    viewHolder.ivMessageChatLogo?.visibility = View.VISIBLE
                    viewHolder.ivMessageChatLogo?.setImageResource(R.drawable.ic_mini_user)
                }
            }

            ShgardiUserType.DRIVER -> {
                val profilePicURL =
                        identityURL.plus(message.senderImageUrl)
                Glide.with(context).load(profilePicURL).into(viewHolder.ivMessageChatPP!!)
                viewHolder.ivMessageChatPP?.background =
                        context.getDrawable(R.drawable.bg_border_courier)
                if (message.isMe!!) viewHolder.ivMessageChatLogo?.visibility = View.GONE
                else {
                    viewHolder.ivMessageChatLogo?.visibility = View.VISIBLE
                    viewHolder.ivMessageChatLogo?.setImageResource(R.drawable.ic_mini_courier)

                }
            }

            ShgardiUserType.STORE -> {
                val profilePicURL =
                        identityURL.plus(message.senderImageUrl)
                Glide.with(context).load(profilePicURL).into(viewHolder.ivMessageChatPP!!)
                viewHolder.ivMessageChatPP?.background =
                        context.getDrawable(R.drawable.bg_border_merchant)
                if (message.isMe!!) viewHolder.ivMessageChatLogo?.visibility = View.GONE
                else {
                    viewHolder.ivMessageChatLogo?.visibility = View.VISIBLE
                    viewHolder.ivMessageChatLogo?.setImageResource(R.drawable.ic_mini_merchant)
                }
            }
        }



        when (message.type) {
            Message.TYPE_IMAGE_SEND, Message.TYPE_IMAGE_RECEIVED -> {
                viewHolder.setImageMessage(message.message!!, message.chatType!!)
                viewHolder.itemView.setOnClickListener {
                    listener.onImageItemClick(position, message.message as String, viewHolder)
                }
            }

            Message.TYPE_TEXT_SENT, Message.TYPE_TEXT_RECEIVED -> {
                viewHolder.setTextMessage((message.message as String?)!!)
                viewHolder.mMessageBg?.setBackgroundResource(getCellColor(message.senderType))
            }

            Message.TYPE_LOCATION_SEND, Message.TYPE_LOCATION_RECEIVED -> {
                viewHolder.itemView.setOnClickListener {
                    MapUtils.openGoogleMap(context, message.message!!)
                }
            }

            Message.TYPE_VOICE_RECEIVED, Message.TYPE_VOICE_SEND -> {
                adjustVoicePlayerBasedOnType(viewHolder, message)
                if (Locale.getDefault().language == "ar")
                    viewHolder.ivVoicePause!!.rotationY = 180f

                disableSeekbarTouch(viewHolder)
                viewHolder.ivVoicePause!!.setOnClickListener {
                    if (!hasPlayingVoice) {
                        initPlayer(message)
                        initClockHandler(viewHolder, message)
                        initSeekBar(viewHolder)
                        hasPlayingVoice = true
                    }

                    when {
                        player!!.isPlaying -> pauseVoice(viewHolder, message)
                        else -> startVoice(viewHolder, message)
                    }

                }
            }


        }

        //support chat
        if (message.chatType == ChatTypes.SUPPORT_CHAT) {
            viewHolder.ivMessageChatLogo?.visibility = View.GONE
            if (message.type in TYPE_TEXT_SENT..TYPE_VOICE_SEND) {
                val profilePicURL = PrefsUtils.getUserInfo(context).profilePicturePath
                Glide.with(context).load(profilePicURL).into(viewHolder.ivMessageChatPP!!)
            } else {
                viewHolder.ivMessageChatPP?.setBackgroundResource(R.drawable.ic_chat_session)
                viewHolder.mSenderName?.text = context.getString(R.string.support)

            }

        }

    }


    private fun getCellColor(senderType: Int?): Int {
        return when (senderType) {
            ShgardiUserType.USER -> {
                R.drawable.chat_text_bg_user
            }

            ShgardiUserType.DRIVER -> {
                R.drawable.chat_text_bg_driver
            }

            ShgardiUserType.STORE -> {
                R.drawable.chat_text_bg_merchant

            }

            else -> {
                R.drawable.chat_text_bg_user

            }
        }
    }

    private fun initSeekBar(viewHolder: ViewHolder) {
        viewHolder.seekBarVoice!!.max = player!!.duration / 1000
        viewHolder.seekBarVoice!!.setOnSeekBarChangeListener(object :
                SeekBar.OnSeekBarChangeListener {

            override fun onStopTrackingTouch(seekBar: SeekBar) {
            }

            override fun onStartTrackingTouch(seekBar: SeekBar) {
            }

            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                player!!.seekTo(progress * 1000)
            }
        })
    }

    @SuppressLint("ClickableViewAccessibility")
    fun disableSeekbarTouch(viewHolder: ViewHolder) {
        viewHolder.seekBarVoice?.setOnTouchListener { v, event ->
            return@setOnTouchListener true
        }
    }

    private fun initPlayer(message: Message) {
        player = MediaPlayer().apply {
            try {
                setAudioStreamType(AudioManager.STREAM_MUSIC)
                val url =
                        if (message.chatType == ChatTypes.SUPPORT_CHAT) complaintURL else orderingURL
                setDataSource(url + message.message as String)
                prepare()
                hasPlayingVoice = true
            } catch (e: IOException) {
                Log.e(RecordHelper.LOG_TAG, "prepare() failed")
            }
        }

        player!!.setOnCompletionListener {
        }

    }

    private fun startVoice(viewHolder: ViewHolder, message: Message) {
        when (message.senderType) {
            ShgardiUserType.STORE -> {
                viewHolder.ivVoicePause?.setImageDrawable(context.getDrawable(R.drawable.ic_pause_voice_merchant))
                viewHolder.seekBarVoice!!.thumb =
                        context.getDrawable(R.drawable.thumb_merchant)
            }

            ShgardiUserType.USER -> {
                viewHolder.ivVoicePause?.setImageDrawable(
                        context.getDrawable(
                                R.drawable.ic_pause_voice_user
                        )
                )
                viewHolder.seekBarVoice!!.thumb =
                        context.getDrawable(R.drawable.thumb_user)
            }

            ShgardiUserType.DRIVER -> {
                viewHolder.ivVoicePause?.setImageDrawable(
                        context.getDrawable(
                                R.drawable.ic_pause_voice_courier
                        )
                )
                viewHolder.seekBarVoice!!.thumb =
                        context.getDrawable(R.drawable.thumb_courier)
            }

        }
        player!!.start()
    }

    private fun initClockHandler(viewHolder: ViewHolder, message: Message) {
        viewHolder.tvVoiceTimer!!.text = (player!!.duration / 1000).toString().toTimer()
        val mainHandler = Handler(Looper.getMainLooper())
        mainHandler.post(object : Runnable {
            override fun run() {
                try {
                    if (voiceCurrentPosition == (player!!.duration / 1000)) {
                        stopVoice(viewHolder, message)
                        return
                    }

                    if (!player!!.isPlaying) {
                        mainHandler.postDelayed(this, 1000)
                        return
                    }

                    voiceCurrentPosition += 1
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                        viewHolder.seekBarVoice!!.setProgress(voiceCurrentPosition, true)
                    } else {
                        viewHolder.seekBarVoice!!.progress = voiceCurrentPosition

                    }
                    viewHolder.tvVoiceTimer!!.text = voiceCurrentPosition.toString().toTimer()
                    mainHandler.postDelayed(this, 1000)
                } catch (e: java.lang.Exception) {
                }


            }
        })
    }

    private fun pauseVoice(viewHolder: ViewHolder, message: Message) {
        adjustVoicePlayerBasedOnType(viewHolder, message)
        player!!.pause()
    }

    private fun stopVoice(viewHolder: ViewHolder, message: Message) {
        adjustVoicePlayerBasedOnType(viewHolder, message)
        voiceCurrentPosition = 0
        viewHolder.tvVoiceTimer!!.text = (player!!.duration / 1000).toString().toTimer()
        viewHolder.seekBarVoice!!.progress = voiceCurrentPosition
        player!!.stop()
        hasPlayingVoice = false
    }

    private fun adjustSeekbarThumbOnly(viewHolder: ViewHolder, message: Message) {
        when (message.senderType) {
            ShgardiUserType.STORE -> viewHolder.seekBarVoice!!.thumb =
                    context.getDrawable(R.drawable.thumb_merchant)
            ShgardiUserType.USER -> viewHolder.seekBarVoice!!.thumb =
                    context.getDrawable(R.drawable.thumb_user)
            ShgardiUserType.DRIVER ->
                viewHolder.seekBarVoice!!.thumb =
                        context.getDrawable(R.drawable.thumb_courier)


        }

    }

    private fun adjustVoicePlayerBasedOnType(viewHolder: ViewHolder, message: Message) {
        when (message.senderType) {
            ShgardiUserType.STORE -> {
                viewHolder.ivVoicePause?.setImageDrawable(context.getDrawable(R.drawable.ic_play_voice_merchant))
                viewHolder.seekBarVoice!!.thumb =
                        context.getDrawable(R.drawable.thumb_merchant)
                viewHolder.seekBarVoice!!.progressTintList =
                        ColorStateList.valueOf(R.color.brightmaroon)
            }

            ShgardiUserType.USER -> {
                viewHolder.ivVoicePause?.setImageDrawable(
                        context.getDrawable(
                                R.drawable.ic_play_voice_user
                        )
                )
                viewHolder.seekBarVoice!!.thumb =
                        context.getDrawable(R.drawable.thumb_user)

                viewHolder.seekBarVoice!!.progressTintList =
                        ColorStateList.valueOf(R.color.yellow_orange)

            }

            ShgardiUserType.DRIVER -> {
                viewHolder.ivVoicePause?.setImageDrawable(
                        context.getDrawable(
                                R.drawable.ic_play_voice_courier
                        )
                )
                viewHolder.seekBarVoice!!.thumb =
                        context.getDrawable(R.drawable.thumb_courier)
                viewHolder.seekBarVoice!!.progressTintList =
                        ColorStateList.valueOf(R.color.saintpatrickblue)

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

    inner class ViewHolder(itemView: View) :
            androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView) {
        var mMessageView: TextView? = null
        var mMessageBg: ImageView? = null
        var mImageView: ImageView? = null
        var ivVoicePause: ImageView? = null
        var seekBarVoice: SeekBar? = null
        var tvVoiceTimer: TextView? = null
        var mLocationView: ImageView? = null
        var mTimeView: TextView? = null
        var mSenderName: TextView? = null
        var ivMessageChatPP: CircleImageView? = null
        var ivMessageChatLogo: CircleImageView? = null


        init {
            mTimeView = itemView.findViewById(R.id.tv_time_item_chat) as TextView
            mSenderName = itemView.findViewById(R.id.tv_sender_name) as TextView
            ivMessageChatPP = itemView.findViewById(R.id.ivMessageChatPP) as CircleImageView
            ivMessageChatLogo = itemView.findViewById(R.id.ivMessageIcon) as CircleImageView

            when (messageType) {
                Message.TYPE_TEXT_SENT -> {
                    mMessageView = itemView.findViewById(R.id.tv_chat_message_sent) as TextView
                    mMessageBg = itemView.findViewById(R.id.ivChatTextBgSent) as ImageView
                }
                Message.TYPE_TEXT_RECEIVED -> {
                    mMessageView = itemView.findViewById(R.id.tv_chat_message_received) as TextView
                    mMessageBg = itemView.findViewById(R.id.ivChatTextBgReceived) as ImageView
                }
                Message.TYPE_IMAGE_SEND -> mImageView =
                        itemView.findViewById(R.id.iv_chat_image_sent)
                Message.TYPE_IMAGE_RECEIVED -> mImageView =
                        itemView.findViewById(R.id.iv_chat_image_received)
                Message.TYPE_LOCATION_SEND -> mLocationView =
                        itemView.findViewById(R.id.iv_chat_location_sent) as ImageView
                Message.TYPE_LOCATION_RECEIVED -> mLocationView =
                        itemView.findViewById(R.id.iv_chat_location_received) as ImageView
                Message.TYPE_VOICE_SEND, Message.TYPE_VOICE_RECEIVED -> {
                    ivVoicePause = itemView.findViewById(R.id.iv_chat_voice)
                    seekBarVoice = itemView.findViewById(R.id.seekBar_chat_voice)
                    tvVoiceTimer = itemView.findViewById(R.id.tv_timer_chat_voice)
                }
            }

        }


        fun setTextMessage(message: String) {
            if (null == mMessageView) return
            mMessageView!!.text = message
        }

        fun setImageMessage(imgPath: Any, chatType: Int) {
            if (null == mImageView) return
            val url = if (chatType == ChatTypes.SUPPORT_CHAT) complaintURL else orderingURL
            val imgURL = url + imgPath as String
            Glide.with(context).load(imgURL).into(mImageView!!)
        }
    }

    interface ChatImageClickListener {
        fun onImageItemClick(position: Int, imgPath: String, viewHolder: ViewHolder)
    }

}