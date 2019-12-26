package com.mnasat.nashmi.courier.ui.supportChat.ui.chatFragment

import android.annotation.SuppressLint
import android.content.Context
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
import com.mnasat.nashmi.courier.socket.MessageResponse
import com.mnasat.nashmi.courier.ui.fragment.chat.Message
import com.mnasat.nashmi.courier.ui.supportChat.ui.utils.RecordHelper
import com.mnasat.nashmi.courier.utilis.MapUtils
import com.mnasat.nashmi.courier.utilis.complaintURL
import com.mnasat.nashmi.courier.utilis.orderingURL
import com.mnasat.nashmi.courier.utilis.toTimer
import java.io.IOException


class MessageAdapter(private val listener: ChatImageClickListener, private val context: Context, private val mMessages: List<Message>) : androidx.recyclerview.widget.RecyclerView.Adapter<MessageAdapter.ViewHolder>() {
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
        val v = LayoutInflater
                .from(parent.context)
                .inflate(layout, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(viewHolder: ViewHolder, position: Int) {
        val message = mMessages[position]


        //message time
        if (message.time.isNullOrEmpty()) {
            viewHolder.mTimeView!!.visibility = View.GONE
        } else {
            viewHolder.mTimeView!!.visibility = View.VISIBLE
            viewHolder.mTimeView!!.text = message.time
        }


        when (message.type) {
            Message.TYPE_IMAGE_SEND -> {
                viewHolder.setImageMessage(message.message!!, message.chatType!!)
                viewHolder.itemView.setOnClickListener {
                    listener.onImageItemClick(position, message.message as String, viewHolder)
                }
            }
            Message.TYPE_IMAGE_RECEIVED -> {
                viewHolder.setImageMessage(message.message!!, message.chatType!!)
                viewHolder.itemView.setOnClickListener {
                    listener.onImageItemClick(position, message.message as String, viewHolder)
                }
            }
            Message.TYPE_TEXT_SENT -> {
                viewHolder.setTextMessage((message.message as String?)!!)
            }
            Message.TYPE_TEXT_RECEIVED -> viewHolder.setTextMessage((message.message as String?)!!)
            Message.TYPE_LOCATION_SEND, Message.TYPE_LOCATION_RECEIVED -> {
                viewHolder.itemView.setOnClickListener {
                    try {
                        val location = message.message as MessageResponse.Location
                        MapUtils.openGoogleMap(context, location.latitude, location.longitude!!)
                    } catch (e: Exception) {

                    }

                }
            }

            Message.TYPE_VOICE_RECEIVED, Message.TYPE_VOICE_SEND -> {
                disableSeekbarTouch(viewHolder)
                viewHolder.ivVoicePause!!.setOnClickListener {
                    if (!hasPlayingVoice) {
                        initPlayer(message)
                        initClockHandler(viewHolder)
                        initSeekBar(viewHolder)
                        hasPlayingVoice = true
                    }

                    when {
                        player!!.isPlaying -> pauseVoice(viewHolder)
                        else -> startVoice(viewHolder)
                    }

                }
            }
        }
    }

    private fun initSeekBar(viewHolder: ViewHolder) {
        viewHolder.seekBarVoice!!.max = player!!.duration / 1000
        viewHolder.seekBarVoice!!.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {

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
                val url = if (message.chatType == ChatTypes.SUPPORT_CHAT) complaintURL else orderingURL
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

    private fun startVoice(viewHolder: ViewHolder) {
        viewHolder.ivVoicePause!!.setImageResource(R.drawable.icon_awesome_pause_circle)
        player!!.start()
    }

    private fun initClockHandler(viewHolder: ViewHolder) {
        viewHolder.tvVoiceTimer!!.text = (player!!.duration / 1000).toString().toTimer()
        val mainHandler = Handler(Looper.getMainLooper())
        mainHandler.post(object : Runnable {
            override fun run() {
                try {
                    if (voiceCurrentPosition == (player!!.duration / 1000)) {
                        stopVoice(viewHolder)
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

    private fun pauseVoice(viewHolder: ViewHolder) {
        viewHolder.ivVoicePause!!.setImageResource(R.drawable.icon_awesome_play_circle)
        player!!.pause()
    }

    private fun stopVoice(viewHolder: ViewHolder) {
        voiceCurrentPosition = 0
        viewHolder.ivVoicePause!!.setImageResource(R.drawable.icon_awesome_play_circle)
        viewHolder.tvVoiceTimer!!.text = (player!!.duration / 1000).toString().toTimer()
        viewHolder.seekBarVoice!!.progress = voiceCurrentPosition
        player!!.stop()
        hasPlayingVoice = false
    }


    override fun getItemCount(): Int {
        return mMessages.size
    }

    override fun getItemViewType(position: Int): Int {
        messageType = mMessages[position].type
        return mMessages[position].type
    }

    inner class ViewHolder(itemView: View) : androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView) {
        private var mMessageView: TextView? = null
        private var mImageView: ImageView? = null
        var ivVoicePause: ImageView? = null
        var seekBarVoice: SeekBar? = null
        var tvVoiceTimer: TextView? = null
        private var mLocationView: ImageView? = null
        var mTimeView: TextView? = null


        init {
            mTimeView = itemView.findViewById(R.id.tv_time_item_chat) as TextView

            when (messageType) {
                Message.TYPE_TEXT_SENT -> {
                    mMessageView = itemView.findViewById(R.id.tv_chat_message_sent) as TextView
                }
                Message.TYPE_TEXT_RECEIVED -> {
                    mMessageView = itemView.findViewById(R.id.tv_chat_message_received) as TextView
                }
                Message.TYPE_IMAGE_SEND -> mImageView = itemView.findViewById(R.id.iv_chat_image_sent)
                Message.TYPE_IMAGE_RECEIVED -> mImageView = itemView.findViewById(R.id.iv_chat_image_received)
                Message.TYPE_LOCATION_SEND -> mLocationView = itemView.findViewById(R.id.iv_chat_location_sent) as ImageView
                Message.TYPE_LOCATION_RECEIVED -> mLocationView = itemView.findViewById(R.id.iv_chat_location_received) as ImageView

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
            // mImageView!!.rotation = -   90f

            //setImage(imgURL, mImageView!!, context)
        }
    }

    interface ChatImageClickListener {
        fun onImageItemClick(position: Int, imgPath: String, viewHolder: ViewHolder)
    }

}