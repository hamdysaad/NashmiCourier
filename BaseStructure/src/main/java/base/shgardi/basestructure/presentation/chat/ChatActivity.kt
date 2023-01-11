package base.shgardi.basestructure.presentation.chat

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.location.Location
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.AppBaseActivity
import base.shgardi.basestructure.app_base.CHAT_OTHER_SIDE_INFO
import base.shgardi.basestructure.app_base.ORDER_ID
import base.shgardi.basestructure.app_base.PHOTO_URL
import base.shgardi.basestructure.base.utiles.networkconnection.ConnectivityLiveData
import base.shgardi.basestructure.data.identity.UserType
import base.shgardi.basestructure.data_layer.MessageResponse
import base.shgardi.basestructure.data_layer.Status.*
import base.shgardi.basestructure.databinding.ActivityChatBinding
import base.shgardi.basestructure.domain.entities.ChatMessage
import base.shgardi.basestructure.domain.entities.ChatMessage.Companion.TYPE_IMAGE
import base.shgardi.basestructure.domain.entities.ChatMessage.Companion.TYPE_LOCATION
import base.shgardi.basestructure.domain.entities.ChatOtherSideInfo
import base.shgardi.basestructure.domain.entities.SendChatMessageRequest
import base.shgardi.basestructure.image_url.imageOrderingURL
import base.shgardi.basestructure.presentation.nointernetconnection.NoInternetConnectionActivity
import base.shgardi.basestructure.presentation.utiles.Utils
import base.shgardi.basestructure.utils.*
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable
import timber.log.Timber
import kotlin.math.absoluteValue


@AndroidEntryPoint
open class ChatActivity : AppBaseActivity<ActivityChatBinding>(), ChatClicksListener {

    private val chatViewModel by viewModels<ChatActivityViewModel>()
    private var chatImageHandlerSelection: ImageHandlerSelection? = null
    private var chatOtherSideInfo: ChatOtherSideInfo? = null
    private lateinit var mLayoutManager: LinearLayoutManager
    lateinit var voiceRecordHelper: VoiceRecordHelper
    private val compositeDisposable: CompositeDisposable = CompositeDisposable()
    lateinit var chatOrderId: String

    private lateinit var keyBoardDisposable: Disposable
    private val mediaPlayerManager: MediaPlayerManager by lazy {
        MediaPlayerManager()
    }

    private val chatMessagesAdapterChat: ChatMessageAdapter by lazy {
        ChatMessageAdapter(this, this , requestPermissionLauncher)
    }

    override val layoutRes: Int
        get() = R.layout.activity_chat


    override fun initUI(savedInstanceState: Bundle?) {

        val orderId = intent.getStringExtra(ORDER_ID)
        chatOtherSideInfo = intent?.getParcelableExtra(CHAT_OTHER_SIDE_INFO) as ChatOtherSideInfo?

        if(orderId.isNullOrEmpty()){
            ToastUtils.showErrorToast(this , getString(R.string.order_not_found))
            return
        }

        chatOrderId = orderId
        binding.tvOrderIdHeaderChat.text = chatOtherSideInfo?.name
        if (chatOtherSideInfo?.userType == UserType.STORE.typeId)
            binding.communicationsViews.visibility = View.GONE

        chatViewModel.initOrderId(orderId)
        chatViewModel.getChatList(orderId, chatOtherSideInfo?.userType?.absoluteValue)
        binding.rvChatMessages.adapter = chatMessagesAdapterChat
        mLayoutManager = binding.rvChatMessages.layoutManager as LinearLayoutManager
        voiceRecordHelper = VoiceRecordHelper(this, orderId, chatViewModel, this.binding)

        handleUserActions()
        onUserWriteMessage()
        initImageHandler()
        connectToSocket()
        listenObservers()
        registerReceiver(newMessageFromNotification, IntentFilter(NEW_MESSAGE_FROM_NOTIFICATION))
        compositeDisposable.add(keyBoardDisposable)
        initErrorMessage()
    }

    private fun initErrorMessage() {
        chatViewModel.initSocketError()
        lifecycleScope.launchWhenResumed {
            chatViewModel.socketErrorStateFlow?.collect{
                hideDialogLoading()
                showErrorMsgDialog(it)
            }
        }
    }

    private fun listenObservers() {
        chatViewModel.chatMessagesListLiveData.observe(this) {
            Timber.d("messages $it.toString()")
            when (it.status) {
                SUCCESS -> {
                    hideDialogLoading()
                    binding.rvChatMessages.visibility = View.VISIBLE
                    chatMessagesAdapterChat.setData(it.data)
                    binding.rvChatMessages.scrollToPosition(it.data?.size!! - 1)
                }
                LOADING -> showDialogLoading()
                ERROR -> {
                    hideDialogLoading()
                    if (it.strRes != null)
                        Snackbar.make(
                            binding.rvChatMessages,
                            getText(it.strRes!!).toString(),
                            Snackbar.LENGTH_SHORT
                        ).show()
                }
                else -> {}
            }
        }

        chatViewModel.newMessageReceivedLiveData.observe(this) {
            it ?: return@observe

            when (it.status) {
                SUCCESS -> {
                    hideDialogLoading()
                    addMessageToList(it.data)
                    it.data?.messageId?.let { messageId -> chatViewModel.setMessageRead(messageId) }
                }
                ERROR ->
                    hideDialogLoading()

                LOADING -> showDialogLoading()
                EMPTY -> TODO()
            }
        }

        chatViewModel.newMessageReceivedFromApiLiveData.observe(this) {
            it ?: return@observe

            when (it.status) {
                SUCCESS -> {
                    hideDialogLoading()
                    addMessageToList(it.data)
                }
                ERROR ->
                    hideDialogLoading()

                LOADING -> showDialogLoading()
                EMPTY -> { }
            }
        }

        chatViewModel.sendNewMessageLiveData.observe(this) {
            when (it?.status) {
                LOADING -> showDialogLoading()
                SUCCESS -> hideDialogLoading()
                ERROR -> {
                    hideDialogLoading()
                    hideKeyboard()
                    showErrorMsgDialog(it.dataLayerError?.getMessage(this) ?: getString(R.string.error_while_send_message))
                }
                EMPTY -> {}
                null -> {}
            }
        }

        keyBoardDisposable = KeyboardDetector(this).observe().subscribe { status ->
            when (status) {
                KeyboardStatus.OPEN -> {
                    try {
                        this.window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_MODE_CHANGED)
                        binding.rvChatMessages.smoothScrollToPosition(binding?.rvChatMessages?.adapter!!.itemCount - 1)
                    } catch (e: Exception) {
                    }
                }
                KeyboardStatus.CLOSED -> {

                }
            }
        }
    }

    private fun addMessageToList(message: ChatMessage?) {
        message ?: return
        val allMessages =
            chatMessagesAdapterChat.mMessages.takeLast(10).toMutableList() as ArrayList<ChatMessage>
        val isExists = allMessages.any { chatMessage -> chatMessage.messageId == message.messageId }
        if (!isExists) {  /// in case of notification
            message.let { it1 -> it1.let { chatMessagesAdapterChat.mMessages.add(it) } }
            chatMessagesAdapterChat.notifyItemInserted(chatMessagesAdapterChat.mMessages.size - 1)
            binding.rvChatMessages?.smoothScrollToPosition(chatMessagesAdapterChat.itemCount - 1)
        }
    }

    private fun connectToSocket() {
        ConnectivityLiveData(this).observe(this) {
            if (!it.isConnected) {
                startActivity(Intent(this, NoInternetConnectionActivity::class.java))
            }
        }
    }

    private fun onUserWriteMessage() {
        binding.messageText.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(text: Editable?) {
            }

            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                try {
                    if (s.toString().trim().isEmpty()) {
                        binding.btnSendMessage.visibility = View.INVISIBLE
                        binding.btnSendVoice.visibility = View.VISIBLE
                    } else {
                        binding.btnSendVoice.visibility = View.INVISIBLE
                        binding.btnSendMessage.visibility = View.VISIBLE
                    }
                } catch (e: java.lang.Exception) {
                }
            }
        })
    }

    private fun initImageHandler() {
        chatImageHandlerSelection = ImageHandlerSelection(
            activity = this,
            imageView = null,
            onImageSelectedCallback = {
                val req = SendChatMessageRequest()
                req.imageBase64 = it?.toBase64()
                req.type = MessageResponse.IMAGE
                chatViewModel.sendChatMessage(req)
            }
        )
    }

    private fun sendLocation(it: Location?) {
        try {
            it ?: return
            val messageRequest = SendChatMessageRequest()
            messageRequest.type = MessageResponse.LOCATION
            messageRequest.location?.latitude = it.latitude
            messageRequest.location?.longitude = it.longitude
            chatViewModel.sendChatMessage(messageRequest)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun handleUserActions() {

        binding.btnSendMessage.setOnClickListener {
            val messageRequest = SendChatMessageRequest()
            messageRequest.type = MessageResponse.TEXT
            messageRequest.message = binding.messageText.text.toString().trim()
            chatViewModel.sendChatMessage(messageRequest)
            binding.messageText.setText("")
        }

        binding.btnSendGalleryImage.setOnClickListener {
            chatImageHandlerSelection?.openPickupImageFromGallery()
        }

        binding.btnSendLocation.setOnClickListener {
            onSendLocationClick()
        }

        binding.openCamera.setOnClickListener {
            chatImageHandlerSelection?.openPickupImageFromCamera()
        }

        binding.ivHeaderLocation.setOnClickListener {
            chatOtherSideInfo?.otherSideLocation?.let { it1 -> Utils.openGoogleMap(this, it1) }
        }

        binding.ibBackHeaderChat.setOnClickListener {
            finish()
        }

        binding.ivChatCall.setOnClickListener {
            chatOtherSideInfo?.phone?.let { it1 ->
                Utils.makeCall(
                    this,
                    it1,
                    requestPermissionLauncher
                )
            }
        }

        binding.btnSendVoice.setOnTouchListener(voiceRecordHelper.onTouchListener)
    }

    private fun onSendLocationClick() {

        getLocationBuilder()
            ?.addOnSuccess {
                sendLocation(it)
            }?.getLocation()
    }


    val requestPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted: Boolean ->
            if (isGranted) {
                chatOtherSideInfo?.phone?.let { it1 -> Utils.makeCall(this, it1) }
            } else {
                doToast(
                    this,
                    getText(R.string.should_give_permission).toString(),
                    Toast.LENGTH_SHORT
                )
            }
        }


    override fun onItemClick(position: Int, chatMessage: ChatMessage) {
        when (chatMessage.type) {
            TYPE_IMAGE -> {
                startActivity(
                    Intent(this, OpenPhotoViewActivity::class.java)
                        .putExtra(PHOTO_URL, imageOrderingURL + chatMessage.message as String)
                )
            }
            TYPE_LOCATION -> {
                chatMessage.message?.let { MapUtils.openGoogleMap(this, it) }
            }
        }
    }

    override fun onAudioItemClick(
        position: Int,
        chatMessage: ChatMessage,
        chatViewHolder: ChatMessageAdapter.ViewHolder
    ) {
        mediaPlayerManager.initPlayerManager(chatViewHolder, chatMessage)
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            mediaPlayerManager.cancelRunningVoice()
            unregisterReceiver(newMessageFromNotification)
            compositeDisposable.clear()
            removeObservers()
        }catch (ex : Exception){
            ex.printStackTrace()
        }
    }


    private fun removeObservers() {
        chatViewModel.newMessageReceivedFromApiLiveData.removeObservers(this)
        chatViewModel.newMessageReceivedLiveData.removeObservers(this)
    }

    fun getOrderId(): String?{
        return if (this::chatOrderId.isInitialized)
            chatOrderId
        else null
    }

    companion object {
        const val NEW_MESSAGE_FROM_NOTIFICATION: String = "NEW_MESSAGE_FROM_NOTIFICATION"
        const val ARG_CHAT_MESSAGE_BODY: String = "argChatMessageBody"

        fun start(
            context: Context,
            orderId: String,
            chatOtherSideInfo: ChatOtherSideInfo
        ) {

            val intent = Intent(context, ChatActivity::class.java)
            intent.putExtra(ORDER_ID, orderId)
            intent.putExtra(CHAT_OTHER_SIDE_INFO, chatOtherSideInfo)
            context.startActivity(intent)
        }

        fun sendNewMessageFromNotification(
            context: Context?,
            messageBody: String
        ) {
            context?.sendBroadcast(Intent(NEW_MESSAGE_FROM_NOTIFICATION).apply {
                putExtra(ARG_CHAT_MESSAGE_BODY, messageBody)
            })
        }
    }

    protected fun sendMessageViaBroadCast(context: Context?, messageBody: String) {
        context?.sendBroadcast(Intent(NEW_MESSAGE_FROM_NOTIFICATION).apply {
            putExtra(ARG_CHAT_MESSAGE_BODY, messageBody)
        })
    }

    private val newMessageFromNotification = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            intent.getStringExtra(ARG_CHAT_MESSAGE_BODY)?.let {
                chatViewModel.receiveMessageFromNotification(it)
            }
        }
    }


}