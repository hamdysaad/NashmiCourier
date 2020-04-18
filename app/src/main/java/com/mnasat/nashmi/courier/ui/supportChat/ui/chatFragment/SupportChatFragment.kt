package com.mnasat.nashmi.courier.ui.supportChat.ui.chatFragment


import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.util.Base64
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.addCallback
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModelProviders
import androidx.recyclerview.widget.RecyclerView
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.ChatTypes
import com.mnasat.nashmi.courier.data.OrderState
import com.mnasat.nashmi.courier.repo.local.SupportChatPrefs
import com.mnasat.nashmi.courier.socket.MessageResponse
import com.mnasat.nashmi.courier.ui.activity.photoviewer.PhotoViewActivity
import com.mnasat.nashmi.courier.ui.fragment.BaseFragment
import com.mnasat.nashmi.courier.ui.fragment.chat.Message
import com.mnasat.nashmi.courier.ui.supportChat.model.ReceiveMessageResponse
import com.mnasat.nashmi.courier.ui.supportChat.model.SendMessageRequest
import com.mnasat.nashmi.courier.ui.supportChat.model.SenderType
import com.mnasat.nashmi.courier.ui.supportChat.model.SessionStatus
import com.mnasat.nashmi.courier.ui.supportChat.socket.SupportChatSocketService
import com.mnasat.nashmi.courier.ui.supportChat.ui.activity.SupportChatActivity
import com.mnasat.nashmi.courier.ui.supportChat.ui.activity.SupportSocketViewModel
import com.mnasat.nashmi.courier.ui.supportChat.ui.utils.RecordHelper
import com.mnasat.nashmi.courier.ui.supportChat.ui.utils.RecordHelper.REQUEST_RECORD_AUDIO_PERMISSION
import com.mnasat.nashmi.courier.ui.supportChat.ui.utils.RecordHelper.fileName
import com.mnasat.nashmi.courier.ui.supportChat.ui.utils.RecordHelper.permissionToRecordAccepted
import com.mnasat.nashmi.courier.ui.supportChat.ui.utils.RecordHelper.player
import com.mnasat.nashmi.courier.ui.supportChat.ui.utils.RecordHelper.recorder
import com.mnasat.nashmi.courier.utilis.*
import com.mnasat.nashmi.model.chat_support.chat_sessions.Response
import kotlinx.android.synthetic.main.fragment_chat.*
import kotlinx.android.synthetic.main.fragment_support_chat.*
import kotlinx.android.synthetic.main.fragment_support_chat.btnChatActions
import kotlinx.android.synthetic.main.fragment_support_chat.btn_send_message
import kotlinx.android.synthetic.main.fragment_support_chat.view.*
import kotlinx.android.synthetic.main.layout_chat_voice_record.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import pl.aprilapps.easyphotopicker.DefaultCallback
import pl.aprilapps.easyphotopicker.EasyImage
import java.io.File
import java.util.*
import kotlin.coroutines.CoroutineContext


class SupportChatFragment : BaseFragment(), CoroutineScope, MessageAdapter.ChatImageClickListener {


    private val TAG = SupportChatFragment::class.java.simpleName
    private lateinit var sessionInfo: Response
    private lateinit var recyclerView: RecyclerView
    private var mAdapter: MessageAdapter? = null
    private lateinit var mMessages: MutableList<Message>
    val model by viewModels<SupportChatFragmentViewModel>()
    lateinit var socketViewModel: SupportSocketViewModel
    lateinit var dialog: com.google.android.material.bottomsheet.BottomSheetDialog
    private lateinit var orderState: OrderState
    private var isNeedRefresh: Boolean = false
    lateinit var rootView: View
    private lateinit var mJob: Job
    private var cTimer: CountDownTimer? = null
    private var voiceDuration: Int = 0

    var x1Coordinate: Float = 0.0f
    var x2Coordinate: Float = 0.0f
    var y1Coordinate: Float = 0.0f
    var y2Coordinate: Float = 0.0f

    override val coroutineContext: CoroutineContext
        get() = mJob + Dispatchers.Main

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
//        orderState = OrderStatePrefs.getOrderState()

        mMessages = mutableListOf()
        mJob = Job()
        socketViewModel = ViewModelProviders.of(this).get(SupportSocketViewModel::class.java)
        rootView = inflater.inflate(R.layout.fragment_support_chat, container, false)
        recyclerView = rootView.findViewById(R.id.recyclerSupportChat) as RecyclerView
        recyclerView.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(activity)
        mAdapter = MessageAdapter(this, context!!, mMessages)
        recyclerView.adapter = mAdapter

        return rootView

    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (Locale.getDefault().language == "ar") {
            iv_back_headr_support_chat.rotationY = 180f
            btn_send_message.rotationY = 180f
            gif_voice_note.rotationY = 180f
            linear_voice_note.setBackgroundResource(R.drawable.voice_record_gradient_bg_ar)
        }


        sessionInfo = getSessionInfo()

        model.getChat(sessionInfo)
        initVoiceFooter()
        RecordHelper.init(activity!!)

        SupportChatPrefs.setOpenedSessionId(sessionInfo.id)

        SupportChatSocketService.connected.observe(this, androidx.lifecycle.Observer { connected ->
            if (connected) {
                socketViewModel.listenReceiveMessage()
                socketViewModel.listenCloseSession()
            }
        })

        listenReceiveMessage()
        listenCloseSession()


        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            if (!NetworkingUtils.isNetworkConnected)
                return@addCallback

            SupportChatPrefs.setOpenedSessionId("")
            (activity as SupportChatActivity).navController!!.popBackStack()
            (activity as SupportChatActivity).navController!!.navigate(R.id.supportChatSessionsFragment)
        })

        tv_session_id_header_support_chat.text = sessionInfo.sessionNumber


        if (sessionInfo.status == SessionStatus.CLOSED) {
            closeSession()
        }

        cl_main_frame_support_chat_screen.setOnClickListener {
            return@setOnClickListener
        }

        iv_back_headr_support_chat.setOnClickListener {
            activity!!.onBackPressed()
        }

        btnChatActions.setOnClickListener {
            if (!NetworkingUtils.isNetworkConnected)
                return@setOnClickListener

            if (linear_vertical_chat_actions_support.isVisible)
                linear_vertical_chat_actions_support.visibility = View.GONE
            else
                linear_vertical_chat_actions_support.visibility = View.VISIBLE

        }

        ib_voice_support_chat_horizontal.setOnTouchListener { v, event ->

            if (!hasRecordPermission(activity!!)) {
                requestRecordPermission(activity!!)
                return@setOnTouchListener false
            }


            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    x1Coordinate = event.x
                    y1Coordinate = event.y
                    include__chat_voice_record.visibility = View.VISIBLE
                    cl_normal_footer_chat_support.visibility = View.GONE
                    try {

                        RecordHelper.startRecording()
                        cTimer!!.start()

                    } catch (e: Exception) {

                    }
                }

                MotionEvent.ACTION_UP -> {
                    x2Coordinate = event.x
                    y2Coordinate = event.y

                    //detect swipe
                    if (isSwipingLeftOrRight(x1Coordinate, x2Coordinate, y1Coordinate, y2Coordinate)) {
                        cl_normal_footer_chat_support.visibility = View.VISIBLE
                        include__chat_voice_record.visibility = View.GONE
                        return@setOnTouchListener false
                    }

                    include__chat_voice_record.visibility = View.GONE
                    cl_normal_footer_chat_support.visibility = View.VISIBLE
                    cTimer!!.cancel()
                    RecordHelper.stopRecording()

                    if (voiceDuration < 2) {
                        doToast(context!!, getString(R.string.hold_to_record))
                        voiceDuration = 0
                        return@setOnTouchListener false
                    }


                    voiceDuration = 0
                    //send voice
                    val request = SendMessageRequest()
                    request.chatSessionId = sessionInfo.id
                    request.type = MessageResponse.VOICE
                    /*  fileConverter(activity!!, object : VoiceRecorderDelegate {
                          override fun onFileConverted(convertedFile: File) {
                              val bytes = convertedFile.readBytes()
                              request.voiceNoteBase64 = Base64.encodeToString(bytes, Base64.DEFAULT)
                              socketViewModel.sendMessage(request)
                              Log.d(TAG, "voice is sent " + request.voiceNoteBase64)
                          }
                      })*/
                    val bytes = File(fileName).readBytes()
                    request.voiceNoteBase64 = Base64.encodeToString(bytes, Base64.DEFAULT)
                    socketViewModel.sendMessage(request)

                }
            }
            return@setOnTouchListener false
        }


        ib_image_support_chat_horizontal.setOnClickListener {
            openPickupImageDialog(this, activity!!)
        }

        ib_location_support_chat_horizontal.setOnClickListener {
            sendCurrentLocation()
        }

        ib_image_support_chat_vertical.setOnClickListener {
            openPickupImageDialog(this, activity!!)
        }

        ib_location_support_chat_vertical.setOnClickListener {
            sendCurrentLocation()
        }

        et_write_message_support_chat_screen.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(text: Editable?) {
            }

            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                try {
                    if (s.toString().trim().isEmpty()) {
                        btn_send_message.visibility = View.GONE
                        linear_horizontal_chat_actions_support.visibility = View.VISIBLE
                    } else {
                        btn_send_message.visibility = View.VISIBLE
                        linear_horizontal_chat_actions_support.visibility = View.GONE
                    }

                    if (linear_vertical_chat_actions_support.isVisible) {
                        linear_vertical_chat_actions_support.visibility = View.GONE
                    }
                } catch (e: java.lang.Exception) {
                }
            }
        })

        rootView.btn_send_message.setOnClickListener {
            if (!NetworkingUtils.isNetworkConnected) {
                return@setOnClickListener
            }

            val request = SendMessageRequest()
            request.chatSessionId = sessionInfo.id
            request.type = MessageResponse.TEXT
            request.message = rootView.et_write_message_support_chat_screen.text.toString().trim()
            socketViewModel.sendMessage(request)
            rootView.et_write_message_support_chat_screen.setText("")

        }



        model.getAllMessages.observe(this, androidx.lifecycle.Observer { messages ->
            for (message in messages!!) {
                mMessages.add(message)
                mAdapter!!.notifyItemInserted(mMessages.size - 1)
                recyclerView.smoothScrollToPosition(recyclerView.adapter!!.itemCount - 1)

            }

            if (sessionInfo.id.isNotEmpty())
                model.markAsRead(sessionInfo.id)
        })
        model.markAsRead.observe(this, androidx.lifecycle.Observer { messages ->

        })




        model.errorMessage.observe(this, androidx.lifecycle.Observer {
            doToast(context!!, it!!)
        })

        if (!isInternetConnected(context!!)) {
            include_no_internet_support_chat_fragment?.visibility = View.VISIBLE
            recyclerChat?.visibility = View.GONE
            return
        }


    }


    override fun onRequestPermissionsResult(
            requestCode: Int,
            permissions: Array<String>,
            grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        permissionToRecordAccepted = if (requestCode == REQUEST_RECORD_AUDIO_PERMISSION) {
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        } else {
            false
        }
        if (!permissionToRecordAccepted) activity!!.finish()
    }


    override fun onStop() {
        super.onStop()
        recorder?.release()
        recorder = null
        player?.release()
        player = null
        try {
            mAdapter?.player!!.pause()
        } catch (e: Exception) {
        }
    }

    private fun initVoiceFooter() {


        cTimer = object : CountDownTimer(60000, 1000) {

            @SuppressLint("SetTextI18n")
            override fun onTick(millisUntilFinished: Long) {
                try {
                    voiceDuration = (60 - (millisUntilFinished / 1000)).toInt()
                    tvTimer_voice_chat.text = voiceDuration.toString().toTimer()
                    YoYo.with(Techniques.Pulse).duration(1000).playOn(tvTimer_voice_chat)
                } catch (e: Exception) {
                }


            }

            override fun onFinish() {
            }

        }
    }


    private fun sendCurrentLocation() {

        launch {
            val lastLocationStr = getLastLocation(activity!!) ?: return@launch
            try {
                val lastLat = lastLocationStr.split(",")[0].toDouble()
                val lastLng = lastLocationStr.split(",")[1].toDouble()
                val request = SendMessageRequest()
                request.chatSessionId = sessionInfo.id
                request.type = MessageResponse.LOCATION
                request.location!!.latitude = lastLat
                request.location!!.longitude = lastLng
                socketViewModel.sendMessage(request)
            } catch (e: NumberFormatException) {

            }

        }
    }


    private fun listenReceiveMessage() {
        socketViewModel.receivedMessage.observe(this, androidx.lifecycle.Observer { responseObject ->
            val msgResponse = Parser.getSupportChatMessageFromJson(responseObject!!)

            if (sessionInfo.id.isEmpty()) {
                sessionInfo.id = msgResponse.chatSessionId
            }

            if (sessionInfo.sessionNumber.isEmpty()) {
                sessionInfo.sessionNumber = msgResponse.chatSessionNumber
                tv_session_id_header_support_chat.text = sessionInfo.sessionNumber
            }

            if (msgResponse.chatSessionId != sessionInfo.id)
                return@Observer
            addReceivedMessageToList(msgResponse)
            refresh()
        })
    }

    private fun closeSession() {
        et_write_message_support_chat_screen.isEnabled = false
        ib_location_support_chat_horizontal.isEnabled = false
        ib_image_support_chat_horizontal.isEnabled = false
        ib_location_support_chat_vertical.isEnabled = false
        ib_image_support_chat_vertical.isEnabled = false
        btn_send_message.isEnabled = false
        btnChatActions.isEnabled = false

        view_mask_chat_support.visibility = View.VISIBLE
        linear_vertical_chat_actions_support.visibility = View.GONE
    }

    private fun refresh() {
        mAdapter!!.notifyItemInserted(mMessages.size - 1)
        recyclerView.smoothScrollToPosition(recyclerView.adapter!!.itemCount - 1)
    }

    private fun listenCloseSession() {
        socketViewModel.closedSession.observe(this, androidx.lifecycle.Observer { sessionId ->
            if (sessionId == sessionInfo.id) {
                doToast(context!!, "session closed")
                closeSession()
            }
        })


    }

    private fun addReceivedMessageToList(msgResponse: ReceiveMessageResponse) {
        when (msgResponse.meesageType) {
            MessageResponse.TEXT -> {
                val senderType = if (msgResponse.senderType == SenderType.DRIVER) Message.TYPE_TEXT_SENT else Message.TYPE_TEXT_RECEIVED
                mMessages.add(Message
                        .Builder(senderType)
                        .message(msgResponse.message)
                        .time(msgResponse.messageDate.toTimeDate())
                        .build())
            }

            MessageResponse.IMAGE -> {
                val senderType = if (msgResponse.senderType == SenderType.DRIVER) Message.TYPE_IMAGE_SEND else Message.TYPE_IMAGE_RECEIVED
                mMessages.add(Message.Builder(senderType).message(msgResponse.imageUrl)
                        .time(msgResponse.messageDate.toTimeDate()).chatType(ChatTypes.SUPPORT_CHAT).build())

            }
            MessageResponse.LOCATION -> {
                val senderType = if (msgResponse.senderType == SenderType.DRIVER) Message.TYPE_LOCATION_SEND else Message.TYPE_LOCATION_RECEIVED
                mMessages.add(Message.Builder(senderType).message(msgResponse.locationUrl!!)
                        .time(msgResponse.messageDate.toTimeDate()).build())
            }

            MessageResponse.VOICE -> {
                val senderType = if (msgResponse.senderType == SenderType.DRIVER) Message.TYPE_VOICE_SEND else Message.TYPE_VOICE_RECEIVED
                mMessages.add(Message.Builder(senderType).message(msgResponse.voiceNoteUrl).chatType(ChatTypes.SUPPORT_CHAT)
                        .time(msgResponse.messageDate.toTimeDate()).build())
            }

        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, intent: Intent?) {
        if (resultCode != Activity.RESULT_OK) {
            return
        }

        super.onActivityResult(requestCode, resultCode, intent)


        when (requestCode) {
            RC_OPEN_GALLERY -> {
                val bitmap: Bitmap? = getImageFromGallery(this.activity!!, intent)
                if (bitmap == null) {
                    Toast.makeText(context, "invalid image", Toast.LENGTH_SHORT).show()
                    return
                }

                val req = SendMessageRequest()
                req.chatSessionId = sessionInfo.id
                req.imageBase64 = encodeBitmapToBase64(bitmap)!!
                req.type = MessageResponse.IMAGE
                socketViewModel.sendMessage(req)


            }
            else -> EasyImage.handleActivityResult(requestCode, resultCode, intent, activity, object : DefaultCallback() {
                override fun onImagePickerError(e: Exception?, source: EasyImage.ImageSource?, type: Int) {
                    e!!.printStackTrace()
                }

                override fun onImagesPicked(imageFiles: List<File>, source: EasyImage.ImageSource, easyImageType: Int) {
                    val imagePath = imageFiles[0].absoluteFile.toString()
                    val base64Image = encodeToBase64(imagePath)

                    val req = SendMessageRequest()
                    req.chatSessionId = sessionInfo.id
                    req.imageBase64 = base64Image!!
                    req.type = MessageResponse.IMAGE
                    socketViewModel.sendMessage(req)
                }
            })
        }

    }


    override fun onDestroy() {
        super.onDestroy()
        try {
            mJob.cancel()
            hideKeyboardFromFragment(context!!, rootView)
            //model.markAsRead(sessionInfo.id)
        } catch (e: java.lang.Exception) {
        }
    }


    override fun onImageItemClick(position: Int, imgPath: String, viewHolder: MessageAdapter.ViewHolder) {
        startActivity(Intent(context!!, PhotoViewActivity::class.java)
                .putExtra("photoURL", complaintURL.plus(imgPath)))
    }


    private fun getSessionInfo(): Response {
        return try {
            arguments!!.getSerializable(CHAT_SESSION_DATA) as Response
        } catch (e: Exception) {
            Response()
        }
    }
}
