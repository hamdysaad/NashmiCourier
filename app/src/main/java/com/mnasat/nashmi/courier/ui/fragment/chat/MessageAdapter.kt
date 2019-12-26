package com.mnasat.nashmi.courier.ui.fragment.chat

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.BitmapFactory
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import com.makeramen.roundedimageview.RoundedImageView
import com.mnasat.nashmi.courier.socket.MessageResponse
import com.squareup.picasso.Picasso
import java.io.IOException
import java.net.URL
import android.graphics.Bitmap
import android.graphics.Matrix
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.SeekBar
import androidx.constraintlayout.widget.ConstraintLayout
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.ChatTypes
import com.mnasat.nashmi.courier.repo.remote.retrofit.ApiUrls.BASE_URL
import com.mnasat.nashmi.courier.ui.supportChat.ui.utils.RecordHelper
import com.mnasat.nashmi.courier.utilis.*
import kotlinx.android.synthetic.main.fragment_order_process.*
import kotlinx.coroutines.*


class MessageAdapter(private val listener: ChatImageClickListener, private val context: Context, private val mMessages: List<Message>) : androidx.recyclerview.widget.RecyclerView.Adapter<MessageAdapter.ViewHolder>() {

    interface ChatImageClickListener {
        fun onImageItemClick(position: Int, imgPath: String, viewHolder: MessageAdapter.ViewHolder)
    }

    var messageType: Int = 0
    var chatImageURL = BASE_URL +"ordering/"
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
                viewHolder.setImageMessage(message.message!!)
                viewHolder.itemView.setOnClickListener {
                    listener.onImageItemClick(position, message.message as String, viewHolder)
                }

            }
            Message.TYPE_IMAGE_RECEIVED -> {
                viewHolder.setImageMessage(message.message!!)
                viewHolder.itemView.setOnClickListener {
                    listener.onImageItemClick(position, message.message as String, viewHolder)
                }
            }
            Message.TYPE_TEXT_SENT -> viewHolder.setTextMessage((message.message as String?)!!)
            Message.TYPE_TEXT_RECEIVED -> viewHolder.setTextMessage((message.message as String?)!!)
            Message.TYPE_LOCATION_SEND, Message.TYPE_LOCATION_RECEIVED -> {
                viewHolder.itemView.setOnClickListener {
                    try {
                        val location = message.message as MessageResponse.Location
                        openGoogleMap(context, location.latitude, location.longitude!!)
                    } catch (e: Exception) {

                    }
                }
            }

            Message.TYPE_VOICE_RECEIVED, Message.TYPE_VOICE_SEND -> {
                disableSeekbarTouch(viewHolder)
                viewHolder.ivVoicePause?.setOnClickListener {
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

    override fun getItemCount(): Int {
        return mMessages.size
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


    override fun getItemViewType(position: Int): Int {
        messageType = mMessages[position].type
        return mMessages[position].type
    }

    inner class ViewHolder(itemView: View) : androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView) {
        private var mMessageView: TextView? = null
        private var mImageView: RoundedImageView? = null
        private var mLocationView: ImageView? = null
        var ivVoicePause: ImageView? = null
        var seekBarVoice: SeekBar? = null
        var tvVoiceTimer: TextView? = null
        var mTimeView: TextView? = null

        init {
            mTimeView = itemView.findViewById(R.id.tv_time_item_chat) as TextView

            when (messageType) {
                Message.TYPE_TEXT_SENT ->{
                    mMessageView = itemView.findViewById(R.id.tv_chat_message_sent) as TextView
//                    itemView.findViewById<ConstraintLayout>(R.id.include_message_time).visibility = View.GONE
                }
                Message.TYPE_TEXT_RECEIVED -> {
                    mMessageView = itemView.findViewById(R.id.tv_chat_message_received) as TextView
//                    itemView.findViewById<ConstraintLayout>(R.id.include_message_time).visibility = View.GONE
                }
                Message.TYPE_IMAGE_SEND -> mImageView = itemView.findViewById(R.id.iv_chat_image_sent) as RoundedImageView
                Message.TYPE_IMAGE_RECEIVED -> mImageView = itemView.findViewById(R.id.iv_chat_image_received) as RoundedImageView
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

        fun setImageMessage(imgPath: Any) {
            if (null == mImageView) return
            val imgURL = chatImageURL + imgPath as String

            Picasso
                    .with(context)
                    .load(imgURL)
                    .resize(100, 100)
                    .onlyScaleDown()
                    .into(mImageView!!)
        }

        fun setImage(imgURL: String) = runBlocking {
            try {
                launch(Dispatchers.Main) {
                    val rotatedImage = async(Dispatchers.IO) {
                        rotateImage(imgURL)
                    }
                    val getRotatedImage = rotatedImage.await()
                    withContext(Dispatchers.Main) {
                        Picasso.with(context).load(getImageUri(context, getRotatedImage))
                                .resize(100, 100).onlyScaleDown().into(mImageView!!)
                    }
                }

            } catch (e: IOException) {
                System.out.println(e)
            }
        }
        fun rotateImage(imgURL: String): Bitmap {
            val url = URL(imgURL)
            val image = BitmapFactory.decodeStream(url.openConnection().getInputStream())
            val width = image.width;
            val height = image.height;

            return rotate(image, -90)
        }
        private fun rotate(bm: Bitmap, rotation: Int): Bitmap {
            if (rotation != 0) {
                val matrix = Matrix()
                matrix.postRotate(rotation.toFloat())
                return Bitmap.createBitmap(bm, 0, 0, bm.width, bm.height, matrix, true)
            }
            return bm
        }

    }


}