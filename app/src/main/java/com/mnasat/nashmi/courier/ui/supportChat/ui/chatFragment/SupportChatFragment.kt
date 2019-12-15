package com.mnasat.nashmi.courier.ui.supportChat.ui.chatFragment


import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.os.Handler
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.addCallback
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModelProviders
import androidx.recyclerview.widget.RecyclerView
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
import com.mnasat.nashmi.courier.ui.supportChat.ui.activity.SupportChatActivity
import com.mnasat.nashmi.courier.ui.supportChat.ui.activity.SupportSocketViewModel
import com.mnasat.nashmi.courier.utilis.*
import com.mnasat.nashmi.model.chat_support.chat_sessions.Response
import kotlinx.android.synthetic.main.fragment_chat.*
import kotlinx.android.synthetic.main.fragment_support_chat.*
import kotlinx.android.synthetic.main.fragment_support_chat.btnChatActions
import kotlinx.android.synthetic.main.fragment_support_chat.btn_send_message
import kotlinx.android.synthetic.main.fragment_support_chat.view.*
import kotlinx.coroutines.*
import pl.aprilapps.easyphotopicker.DefaultCallback
import pl.aprilapps.easyphotopicker.EasyImage
import java.io.File
import java.util.*
import kotlin.coroutines.CoroutineContext


class SupportChatFragment : BaseFragment(), CoroutineScope, MessageAdapter.ChatImageClickListener {


    private val TAG = SupportChatFragment::class.java.simpleName
    private lateinit var sessionInfo: Response
    private lateinit var recyclerView: RecyclerView
    private var mAdapter: RecyclerView.Adapter<*>? = null
    private lateinit var mMessages: MutableList<Message>
    val model by viewModels<SupportChatFragmentViewModel>()
    lateinit var socketViewModel: SupportSocketViewModel
    lateinit var dialog: com.google.android.material.bottomsheet.BottomSheetDialog
    private lateinit var orderState: OrderState
    private var isNeedRefresh: Boolean = false
    lateinit var rootView: View
    private lateinit var mJob: Job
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
        }
        sessionInfo = getSessionInfo()

        model.getChat(sessionInfo)

        SupportChatPrefs.setOpenedSessionId(sessionInfo.id)

        model.markAsRead(sessionInfo.id)

        Handler().postDelayed({
            listenReceiveMessage()
            listenCloseSession()
        }, 400)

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
            }catch (e: NumberFormatException){

            }

        }
    }

    private fun listenReceiveMessage() {
        socketViewModel.listenReceiveMessage()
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
        try {
            socketViewModel.listenCloseSession()
            socketViewModel.closedSession.observe(this, androidx.lifecycle.Observer { sessionId ->
                if (sessionId == sessionInfo.id) {
                    doToast(context!!, "session closed")
                    closeSession()
                }
            })
        }catch (e: KotlinNullPointerException){

        }

    }

    private fun addReceivedMessageToList(msgResponse: ReceiveMessageResponse) {
        //TODO shehab
        //replace SenderType.USER with SenderType.DRIVER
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

        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, intent: Intent?) {
        if (resultCode != Activity.RESULT_OK) {
            return
        }

        super.onActivityResult(requestCode, resultCode, intent)


        if (requestCode == RC_OPEN_GALLERY) {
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


        }else

       /* if (requestCode == RC_OPEN_CAMERA)*/ {
            EasyImage.handleActivityResult(requestCode, resultCode, intent, activity, object : DefaultCallback() {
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
            model.markAsRead(sessionInfo.id)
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
