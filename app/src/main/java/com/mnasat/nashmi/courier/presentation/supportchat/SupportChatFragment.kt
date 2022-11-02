package com.mnasat.nashmi.courier.presentation.supportchat


import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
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
import androidx.recyclerview.widget.RecyclerView
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.image_url.imageComplaintUrl
import base.shgardi.basestructure.utils.ImageHandlerSelection
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.local.prefrences.SupportChatPrefs
import com.mnasat.nashmi.courier.domain.models.requests.SendMessageRequest
import com.mnasat.nashmi.courier.domain.models.responses.ChatSessionsResponse
import com.mnasat.nashmi.courier.domain.models.responses.MessageResponse
import com.mnasat.nashmi.courier.domain.models.responses.ReceiveMessageResponse
import com.mnasat.nashmi.courier.presentation.base.BaseFragment
import com.mnasat.nashmi.courier.presentation.chat.MessageAdapter
import com.mnasat.nashmi.courier.presentation.models.ChatTypes
import com.mnasat.nashmi.courier.presentation.models.Message
import com.mnasat.nashmi.courier.presentation.models.SenderType
import com.mnasat.nashmi.courier.presentation.models.SessionStatus
import com.mnasat.nashmi.courier.presentation.photoviewer.PhotoViewActivity
import com.mnasat.nashmi.courier.presentation.utiles.*
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils.toTime
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils.toTimer
import com.mnasat.nashmi.courier.presentation.utiles.PermissionsUtils.hasRecordPermission
import com.mnasat.nashmi.courier.presentation.utiles.PermissionsUtils.requestRecordPermission
import com.mnasat.nashmi.courier.presentation.utiles.RecordHelper.REQUEST_RECORD_AUDIO_PERMISSION
import com.mnasat.nashmi.courier.presentation.utiles.RecordHelper.permissionToRecordAccepted
import com.mnasat.nashmi.courier.presentation.utiles.RecordHelper.player
import com.mnasat.nashmi.courier.presentation.utiles.RecordHelper.recorder
import com.mnasat.nashmi.courier.ui.supportChat.ui.chatFragment.isSwipingLeftOrRight
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.android.synthetic.main.fragment_chat.*
import kotlinx.android.synthetic.main.fragment_support_chat.*
import kotlinx.android.synthetic.main.fragment_support_chat.btnChatActions
import kotlinx.android.synthetic.main.fragment_support_chat.btn_send_message
import kotlinx.android.synthetic.main.fragment_support_chat.view.*
import kotlinx.android.synthetic.main.layout_chat_record_voice_note.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import java.io.File
import java.util.*
import javax.inject.Inject
import kotlin.coroutines.CoroutineContext

@AndroidEntryPoint
class SupportChatFragment : BaseFragment(), CoroutineScope, MessageAdapter.ChatImageClickListener {

    @Inject
    lateinit var profilePref: ProfilePref
    private lateinit var sessionInfo: ChatSessionsResponse
    private lateinit var recyclerView: RecyclerView
    private var mAdapter: MessageAdapter? = null
    private lateinit var mMessages: MutableList<Message>
    val model by viewModels<SupportChatFragmentViewModel>()
    val socketViewModel: SupportSocketViewModel by viewModels()
    lateinit var dialog: com.google.android.material.bottomsheet.BottomSheetDialog
    lateinit var rootView: View
    private lateinit var mJob: Job
    private var cTimer: CountDownTimer? = null
    private var voiceDuration: Int = 0

    var x1Coordinate: Float = 0.0f
    var x2Coordinate: Float = 0.0f
    var y1Coordinate: Float = 0.0f
    var y2Coordinate: Float = 0.0f

    private var chatImageHandlerSelection: ImageHandlerSelection? = null

    override val coroutineContext: CoroutineContext
        get() = mJob + Dispatchers.Main

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
//        orderState = OrderStatePrefs.getOrderState()

        initLocation()

        mMessages = mutableListOf()
        mJob = Job()
        rootView = inflater.inflate(R.layout.fragment_support_chat, container, false)
        recyclerView = rootView.findViewById(R.id.recyclerSupportChat) as RecyclerView
        recyclerView.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(activity)
        mAdapter = MessageAdapter(
            this,
            requireContext(),
            mMessages,
            profilePref.getUserInfo().profilePictureUrl
        )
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

        initImageHandler()
        sessionInfo = getSessionInfo()

        model.getChat(sessionInfo)
        initVoiceFooter()
        RecordHelper.init(requireActivity())

        SupportChatPrefs.setOpenedSessionId(sessionInfo.id)

        socketViewModel.listenReceiveMessage()
        socketViewModel.listenCloseSession()


        listenReceiveMessage()
        listenCloseSession()


        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            if (!NetworkingUtils.isNetworkConnected)
                return@addCallback

            SupportChatPrefs.setOpenedSessionId("")
            (activity as SupportChatActivity).navController!!.popBackStack()
            (activity as SupportChatActivity).navController!!.navigate(R.id.support_chat_graph)
        })

        tv_session_id_header_support_chat.text = sessionInfo.sessionNumber


        if (sessionInfo.status == SessionStatus.CLOSED) {
            closeSession()
        }

        cl_main_frame_support_chat_screen.setOnClickListener {
            return@setOnClickListener
        }

        iv_back_headr_support_chat.setOnClickListener {
            requireActivity().onBackPressed()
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
            if (!hasRecordPermission(requireActivity())) {
                requestRecordPermission(requireActivity())
                return@setOnTouchListener false
            }

            when (event.action) {

                //start recording
                MotionEvent.ACTION_DOWN -> {
                    x1Coordinate = event.x
                    y1Coordinate = event.y
                    include__chat_voice_record.visibility = View.VISIBLE
                    cl_normal_footer_chat_support.visibility = View.GONE
                    RecordHelper.startRecording()
                    cTimer!!.start()
                }

                MotionEvent.ACTION_UP -> {
                    x2Coordinate = event.x
                    y2Coordinate = event.y

                    //delete recorded
                    if (isSwipingLeftOrRight(
                            x1Coordinate,
                            x2Coordinate,
                            y1Coordinate,
                            y2Coordinate
                        )
                    ) {
                        YoYo.with(Techniques.Wobble).duration(500).onEnd {
                            stopRecorder()
                        }.playOn(iv_delete_basket)
                        return@setOnTouchListener false
                    }

                    stopRecorder()


                    //ignore record less than 2 second
                    if (voiceDuration < 2) {
                        doToast(requireContext(), getString(R.string.hold_to_record))
                        voiceDuration = 0
                        return@setOnTouchListener false
                    }

                    voiceDuration = 0
                    //send voice
                    val request = SendMessageRequest()
                    request.chatSessionId = sessionInfo.id
                    request.type = MessageResponse.VOICE
                    val bytes = File(RecordHelper.fileName).readBytes()
                    request.voiceNoteBase64 = Base64.encodeToString(bytes, Base64.DEFAULT)
                    showDialogLoading()
                    socketViewModel.sendMessage(request)

                }
            }
            return@setOnTouchListener false
        }


        ib_image_support_chat_horizontal.setOnClickListener {
            chatImageHandlerSelection?.openPickupImageDialog()

        }

        ib_location_support_chat_horizontal.setOnClickListener {
            sendCurrentLocation()
        }

        ib_image_support_chat_vertical.setOnClickListener {
            chatImageHandlerSelection?.openPickupImageDialog()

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
            showDialogLoading()
            socketViewModel.sendMessage(request)
            rootView.et_write_message_support_chat_screen.setText("")

        }



        model.getAllMessages.observe(viewLifecycleOwner, androidx.lifecycle.Observer { messages ->
            for (message in messages!!) {
                mMessages.add(message)
                mAdapter!!.notifyItemInserted(mMessages.size - 1)
                recyclerView.smoothScrollToPosition(recyclerView.adapter!!.itemCount - 1)

            }

            if (sessionInfo.id.isNotEmpty())
                model.markAsRead(sessionInfo.id)
        })
        model.markAsRead.observe(viewLifecycleOwner, androidx.lifecycle.Observer { messages ->

        })




        model.errorMessage.observe(viewLifecycleOwner, androidx.lifecycle.Observer {
            doToast(requireContext(), it!!)
        })

        if (!isInternetConnected(requireContext())) {
            include_no_internet_support_chat_fragment?.visibility = View.VISIBLE
            recyclerChat?.visibility = View.GONE
            return
        }


    }


    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        permissionToRecordAccepted = if (requestCode == REQUEST_RECORD_AUDIO_PERMISSION) {
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        } else {
            false
        }
        if (!permissionToRecordAccepted) requireActivity().finish()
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

    private fun initImageHandler() {
        chatImageHandlerSelection = ImageHandlerSelection(
            fragment = this@SupportChatFragment,
            imageView = null,
            onImageSelectedCallback = {
                if (NetworkingUtils.isNetworkConnected) {
                    val req = SendMessageRequest()
                    req.chatSessionId = sessionInfo.id
                    req.imageBase64 = it?.toBase64() ?: ""
                    req.type = MessageResponse.IMAGE
                    showDialogLoading()
                    socketViewModel.sendMessage(req)

                } else {
                    Toast.makeText(
                        activity,
                        getString(R.string.no_internet_connection),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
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
        try {
            getLocationBuilder()?.addOnSuccess {
                it ?: return@addOnSuccess
                val request = SendMessageRequest()
                request.chatSessionId = sessionInfo.id
                request.type = MessageResponse.LOCATION
                request.location!!.latitude = it.latitude
                request.location!!.longitude = it.longitude
                showDialogLoading()
                socketViewModel.sendMessage(request)
            }?.getCurrentLocation()
        } catch (e: Exception) {

        }
    }


    private fun listenReceiveMessage() {
        socketViewModel.receivedMessage.observe(
            viewLifecycleOwner,
            androidx.lifecycle.Observer { responseObject ->
                hideDialogLoading()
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
        try {
            recyclerView.adapter?.itemCount?.let {
                mAdapter?.notifyItemInserted(mMessages.size - 1)
                recyclerView.smoothScrollToPosition(it - 1)
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    private fun listenCloseSession() {
        socketViewModel.closedSession.observe(viewLifecycleOwner) { sessionId ->
            if (sessionId == sessionInfo.id) {
                doToast(requireContext(), "session closed")
                closeSession()
            }
        }


    }

    private fun addReceivedMessageToList(msgResponse: ReceiveMessageResponse) {
        when (msgResponse.meesageType) {
            MessageResponse.TEXT -> {
                val senderType =
                    if (msgResponse.senderType == SenderType.DRIVER) Message.TYPE_TEXT_SENT else Message.TYPE_TEXT_RECEIVED
                mMessages.add(
                    Message
                        .Builder(senderType)
                        .message(msgResponse.message)
                        .time(msgResponse.messageDate.toTime())
                        .build()
                )
            }

            MessageResponse.IMAGE -> {
                val senderType =
                    if (msgResponse.senderType == SenderType.DRIVER) Message.TYPE_IMAGE_SEND else Message.TYPE_IMAGE_RECEIVED
                mMessages.add(
                    Message.Builder(senderType).message(msgResponse.imageUrl)
                        .time(msgResponse.messageDate.toTime()).chatType(ChatTypes.SUPPORT_CHAT)
                        .build()
                )

            }
            MessageResponse.LOCATION -> {
                val senderType =
                    if (msgResponse.senderType == SenderType.DRIVER) Message.TYPE_LOCATION_SEND else Message.TYPE_LOCATION_RECEIVED
                mMessages.add(
                    Message.Builder(senderType).message(msgResponse.locationUrl!!)
                        .chatType(ChatTypes.SUPPORT_CHAT)
                        .time(msgResponse.messageDate.toTime()).build()
                )
            }

            MessageResponse.VOICE -> {
                val senderType =
                    if (msgResponse.senderType == SenderType.DRIVER) Message.TYPE_VOICE_SEND else Message.TYPE_VOICE_RECEIVED
                mMessages.add(
                    Message.Builder(senderType).message(msgResponse.voiceNoteUrl).chatType(
                        ChatTypes.SUPPORT_CHAT
                    )
                        .time(msgResponse.messageDate.toTime()).build()
                )
            }

        }
    }


    private fun stopRecorder() {
        try {
            include__chat_voice_record.visibility = View.GONE
            cl_normal_footer_chat_support.visibility = View.VISIBLE
            cTimer!!.cancel()
            RecordHelper.stopRecording()
        } catch (e: Exception) {
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            mJob.cancel()
            hideKeyboardFromFragment(requireContext(), rootView)
            //model.markAsRead(sessionInfo.id)
        } catch (e: java.lang.Exception) {
        }
    }


    override fun onImageItemClick(
        position: Int,
        imgPath: String,
        viewHolder: MessageAdapter.ViewHolder
    ) {
        startActivity(
            Intent(requireContext(), PhotoViewActivity::class.java)
                .putExtra(PHOTO_URL, imageComplaintUrl.plus(imgPath))
        )
    }


    private fun getSessionInfo(): ChatSessionsResponse {
        return try {
            requireArguments().getSerializable(CHAT_SESSION_DATA) as ChatSessionsResponse
        } catch (e: Exception) {
            ChatSessionsResponse()
        }
    }
}
