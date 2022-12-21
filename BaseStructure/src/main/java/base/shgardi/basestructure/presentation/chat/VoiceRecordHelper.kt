package base.shgardi.basestructure.presentation.chat

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.media.MediaRecorder
import android.os.CountDownTimer
import android.util.Base64
import android.view.MotionEvent
import android.view.View
import androidx.core.app.ActivityCompat
import base.shgardi.basestructure.base.utiles.DateUtils.toTimer
import base.shgardi.basestructure.data_layer.MessageResponse
import base.shgardi.basestructure.databinding.ActivityChatBinding
import base.shgardi.basestructure.domain.entities.SendChatMessageRequest
import base.shgardi.basestructure.presentation.utiles.isSwipingLeftOrRight
import base.shgardi.basestructure.utils.PermissionsUtils
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import timber.log.Timber
import java.io.File

class VoiceRecordHelper(val activity: Activity, orderId:String, chatActivityViewModel: ChatActivityViewModel, val viewBinding:ActivityChatBinding?) {

    private  val requestRecordPermission = 200
    val maxRecordedLength = 30 //second

    var fileName: String = ""
    private var recorder: MediaRecorder? = null
    var permissionToRecordAccepted = false
    var permissions: Array<String> = arrayOf(Manifest.permission.RECORD_AUDIO)

    private var x1Coordinate: Float = 0.0f
    private var x2Coordinate: Float = 0.0f
    private var cTimer: CountDownTimer? = null
    private var voiceDuration: Int = 0

    init {
        fileName = "${activity.externalCacheDir!!.absolutePath}/chatAudioRecord.mp3"
        initVoiceFooter()
        ActivityCompat.requestPermissions(activity, permissions, requestRecordPermission)
    }

    private fun startRecording() {
        recorder = MediaRecorder().apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.DEFAULT)
            setOutputFile(fileName)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)

            try {
                prepare()
                start()
            } catch (e: Exception) {
                Timber.e("prepare() failed")
            }

        }
    }

    fun stopRecording() {
        recorder?.apply {
            try {
                stop()
                release()
            } catch (e: Exception) {
            }

        }
        recorder = null
    }

    private fun stopRecorder() {
        try {
            viewBinding?.includeChatVoiceRecord?.root?.visibility = View.GONE
            viewBinding?.chatSendContainer?.visibility = View.VISIBLE
            cTimer!!.cancel()
            this.stopRecording()
        } catch (e: Exception) {
        }
    }


    private fun initVoiceFooter() {

        cTimer = object : CountDownTimer((maxRecordedLength * 1000).toLong(), 1000) {
            @SuppressLint("SetTextI18n")
            override fun onTick(millisUntilFinished: Long) {
                try {
                    voiceDuration = (maxRecordedLength - (millisUntilFinished / 1000)).toInt()
                    Timber.d("recorded Time $voiceDuration")
                    viewBinding?.includeChatVoiceRecord?.tvTimerVoiceChat?.text = voiceDuration.toString().toTimer()
                    YoYo.with(Techniques.Pulse).duration(1000).playOn(viewBinding?.includeChatVoiceRecord?.tvTimerVoiceChat)
                } catch (e: Exception) {

                }
            }

            override fun onFinish() {
                cTimer!!.cancel()
                stopRecording()
            }

        }
    }


    @SuppressLint("ClickableViewAccessibility")
    val onTouchListener = View.OnTouchListener{ v, event ->

        if (!PermissionsUtils.hasRecordPermission(activity)) {
            PermissionsUtils.requestRecordPermission(activity)
            return@OnTouchListener false
        }

        when (event.action) {

            //start recording
            MotionEvent.ACTION_DOWN -> {
                x1Coordinate = event.x
                viewBinding?.includeChatVoiceRecord?.root?.visibility = View.VISIBLE
                viewBinding?.chatSendContainer?.visibility = View.GONE
                this.startRecording()
                cTimer!!.start()
            }

            MotionEvent.ACTION_UP -> {
                x2Coordinate = event.x
                //delete recorded
                if (isSwipingLeftOrRight(
                        x1Coordinate,
                        x2Coordinate
                    )
                ) {
                    YoYo.with(Techniques.Wobble).duration(500).onEnd {
                        stopRecorder()
                    }.playOn(viewBinding?.includeChatVoiceRecord?.ivDeleteBasket)
                    return@OnTouchListener false
                }

                stopRecorder()

                //ignore record less than 3 second
                if (voiceDuration < 3) {
                    //doToast(ac, getString(R.string.hold_to_record))
                    voiceDuration = 0
                    return@OnTouchListener false
                }

                //send voice
                val request = SendChatMessageRequest()
                request.orderId = orderId
                request.type = MessageResponse.VOICE
                val bytes = File(fileName).readBytes()
                request.voiceLength = voiceDuration.toString()
                request.voiceNoteBase64 = Base64.encodeToString(bytes, Base64.DEFAULT)
                chatActivityViewModel.sendChatMessage(request)
                voiceDuration = 0
            }
        }
        return@OnTouchListener false
    }



}