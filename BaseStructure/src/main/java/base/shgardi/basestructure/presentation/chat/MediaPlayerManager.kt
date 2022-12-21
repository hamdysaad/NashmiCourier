package base.shgardi.basestructure.presentation.chat

import android.annotation.SuppressLint
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.CountDownTimer
import android.view.View
import base.shgardi.basestructure.R
import base.shgardi.basestructure.base.utiles.DateUtils.toTimer
import base.shgardi.basestructure.domain.entities.ChatMessage
import base.shgardi.basestructure.image_url.imageOrderingURL
import kotlinx.coroutines.*
import timber.log.Timber

class MediaPlayerManager {

    val milliSecondInSecond = 1000
    val maxSeekProgressValue = 100
    lateinit var chatMessage: ChatMessage
    var viewHolder: ChatMessageAdapter.ViewHolder? = null
    var mediaJob: Job? = null
    private val mediaScope = CoroutineScope(Dispatchers.IO)
    var timer: CountDownTimer? = null
    var mediaPlayer: MediaPlayer? = null
    var isVoiceClick : Boolean  = false
    //val playService : PlayAudioService
    fun initPlayerManager(chatViewHolder: ChatMessageAdapter.ViewHolder?, message: ChatMessage) {

        if (mediaPlayer?.isPlaying == true) {
            stopVoice()
            mediaJob?.cancel("", null)
            if (viewHolder == chatViewHolder)
                return
        }

        viewHolder = chatViewHolder
        chatMessage = message

        val url = imageOrderingURL.plus(chatMessage.message as String)

        viewHolder?.progress?.visibility = View.VISIBLE
        viewHolder?.itemView?.isEnabled = false
        mediaPlayer = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            setDataSource(url)
        }

        mediaPlayer?.prepareAsync()

        mediaPlayer?.setOnPreparedListener {
            runBlocking {
                val time = withContext(Dispatchers.Default) {
                    mediaPlayer?.duration!! / milliSecondInSecond
                }
                if (chatMessage.voiceTime == 0)
                    chatMessage.voiceTime = time
            }

            viewHolder?.progress?.visibility = View.GONE
            viewHolder?.itemView?.isEnabled = true

            initVoiceFooter()
            playAudio()
            Timber.d("voice is  ${chatMessage.voiceTime.toString()}")
        }
    }

    fun playAudio() {
        viewHolder?.ivVoicePlay?.setImageResource(R.drawable.ic_pause_audio)
        mediaJob = mediaScope.async {
            mediaPlayer?.start()
        }
    }

    private fun initVoiceFooter() {
        val voiceTime = chatMessage.voiceTime ?: return

        timer = object : CountDownTimer(
            (voiceTime * milliSecondInSecond).toLong(),
            milliSecondInSecond.toLong()
        ) {
            @SuppressLint("SetTextI18n")
            override fun onTick(millisUntilFinished: Long) {
                try {
                    val voiceDuration =
                        (voiceTime - (millisUntilFinished / milliSecondInSecond)).toInt()
                    Timber.d("Timer is $voiceDuration")
                    viewHolder?.seekBarVoice?.progress =
                        ((voiceDuration * maxSeekProgressValue) / voiceTime)
                    viewHolder?.tvVoiceTimer?.text = voiceDuration.toString().toTimer()
                    val progress = ((voiceDuration * maxSeekProgressValue) / voiceTime)
                    Timber.d("progress  is $progress")
                } catch (e: Exception) {
                }
            }

            override fun onFinish() {
                viewHolder?.ivVoicePlay?.setImageResource(R.drawable.icon_awesome_play_circle)
                viewHolder?.seekBarVoice?.progress = 0
                viewHolder?.tvVoiceTimer?.text = chatMessage.voiceTime.toString().toTimer()
            }
        }.start()
    }

    private fun stopVoice() {
        viewHolder?.ivVoicePlay?.setImageResource(R.drawable.icon_awesome_play_circle)
        viewHolder?.tvVoiceTimer!!.text = (chatMessage.voiceTime).toString().toTimer()
        viewHolder?.seekBarVoice!!.progress = 0
        mediaPlayer?.stop()
        timer?.cancel()
    }

    fun cancelRunningVoice()
    {
        mediaJob?.cancel("",null)
        mediaPlayer?.stop()
        timer?.cancel()
    }

}