package com.mnasat.nashmi.courier.ui.fragment.chat


import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.util.Base64
import android.util.Log
import android.view.*
import android.widget.Toast
import androidx.activity.addCallback
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import com.appizona.yehiahd.fastsave.FastSave
import com.bumptech.glide.Glide
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.OrderCancelReason
import com.mnasat.nashmi.courier.model.cancel_order.CancelOrderModel
import com.mnasat.nashmi.courier.service.GeneralConnectivityReceiver
import com.mnasat.nashmi.courier.service.signalr.SignalRService
import com.mnasat.nashmi.courier.socket.MessageRequest
import com.mnasat.nashmi.courier.socket.MessageResponse
import com.mnasat.nashmi.courier.ui.SocketViewModel
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivityViewModel
import com.mnasat.nashmi.courier.ui.activity.order_details.OrderDetailsActivity
import com.mnasat.nashmi.courier.ui.activity.photoviewer.PhotoViewActivity
import com.mnasat.nashmi.courier.ui.dialogs.cancel_order.CancelOrderDialog
import com.mnasat.nashmi.courier.ui.supportChat.ui.chatFragment.isSwipingLeftOrRight
import com.mnasat.nashmi.courier.ui.supportChat.ui.utils.RecordHelper
import com.mnasat.nashmi.courier.ui.supportChat.ui.utils.RecordHelper.REQUEST_RECORD_AUDIO_PERMISSION
import com.mnasat.nashmi.courier.utilis.*
import com.mnasat.nashmi.courier.utilis.Config.MAX_VOICE_NOTE
import com.mnasat.nashmi.courier.utilis.DateUtils.toTimer
import com.mnasat.nashmi.courier.utilis.PermissionsUtils.hasRecordPermission
import com.mnasat.nashmi.courier.utilis.PermissionsUtils.requestRecordPermission
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable
import kotlinx.android.synthetic.main.fragment_chat.*
import kotlinx.android.synthetic.main.fragment_chat.view.*
import kotlinx.android.synthetic.main.layout_chat_actions.*
import kotlinx.android.synthetic.main.layout_chat_voice_record.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import pl.aprilapps.easyphotopicker.DefaultCallback
import pl.aprilapps.easyphotopicker.EasyImage
import java.io.File
import java.util.*


class ChatFragment : androidx.fragment.app.Fragment(), MessageAdapter.ChatImageClickListener {


    private lateinit var recyclerView: androidx.recyclerview.widget.RecyclerView
    private var mAdapter: androidx.recyclerview.widget.RecyclerView.Adapter<*>? = null
    private lateinit var mMessages: MutableList<Message>
    val model by viewModels<ChatViewModel>()

    private val socketViewModel by viewModels<SocketViewModel>()
    lateinit var dialog: com.google.android.material.bottomsheet.BottomSheetDialog
    private var isNeedRefresh: Boolean = false
    private lateinit var connectivityReceiver: GeneralConnectivityReceiver
    private lateinit var compositeDisposable: CompositeDisposable
    private lateinit var keyBoardDisposable: Disposable
    lateinit var rootView: View
    private var cTimer: CountDownTimer? = null
    private var voiceDuration: Int = 0
    var x1Coordinate: Float = 0.0f
    var x2Coordinate: Float = 0.0f
    var y1Coordinate: Float = 0.0f
    var y2Coordinate: Float = 0.0f
    var orderDetails: com.mnasat.nashmi.courier.model.newDriverStateResponse.Response? = null
    private var mListener: ChatFragment.OnChatFragmentInteract? = null
    val mainActivityViewModel by viewModels<MainActivityViewModel>()

    var alreadyShown: Boolean? = null
    var refreshList = false

    lateinit var user: com.mnasat.nashmi.courier.data.User
    override fun onCreateView(
            inflater: LayoutInflater, container: ViewGroup?,
            savedInstanceState: Bundle?
    ): View? {
        Log.d("TestingCycle ", "onCreateView")
        //init
        user = PrefsUtils.getUserInfo(requireContext())
        mMessages = mutableListOf()
        rootView = inflater.inflate(R.layout.fragment_chat, container, false)
        recyclerView =
                rootView.findViewById(R.id.recyclerChat) as androidx.recyclerview.widget.RecyclerView
        recyclerView.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(activity)
        mAdapter = MessageAdapter(this, requireContext(), mMessages)
        recyclerView.adapter = mAdapter
        enableChatNotification = false
        (activity as MainActivity).showOrHideToolbar(false)
        (activity as MainActivity).showOrHideNotificationButton(false)
        return rootView

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("TestingCycle ", "onCreate")
        alreadyShown = false

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        getOrderDetails()
        assignOnClicks()
        registerBroadcastReceiver()
        compositeDisposable = CompositeDisposable()

        initVoiceFooter()
        RecordHelper.init(requireActivity())

        if (alreadyShown != null && alreadyShown == false)
            model.getChat()


        if (Locale.getDefault().language == "ar") {
            gif_voice_note.rotationY = 180f
            btn_send_message.rotationY = 180f
            linear_voice_note.setBackgroundResource(R.drawable.voice_record_gradient_bg_ar)
        }


        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            goBack()
        })

        observeResponses()

        listenChatActions()



        et_write_message_chat_screen.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(text: Editable?) {
            }

            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                try {
                    if (s.toString().trim().isEmpty()) {
                        btn_send_message.visibility = View.GONE
                        cl_chat_buttons_footer.visibility = View.VISIBLE
                    } else {
                        btn_send_message.visibility = View.VISIBLE
                        cl_chat_buttons_footer.visibility = View.GONE
                    }
                } catch (e: java.lang.Exception) {
                }
            }
        })





        keyBoardDisposable = KeyboardDetector(requireActivity()).observe().subscribe { status ->
            when (status) {
                KeyboardStatus.OPEN -> {
                    try {
                        requireActivity().window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
                        include_order_chat_actions.visibility = View.GONE
                        recyclerView.smoothScrollToPosition(recyclerView.adapter!!.itemCount - 1)

                    } catch (e: Exception) {
                    }
                }
                KeyboardStatus.CLOSED -> {
                    try {
                        include_order_chat_actions.visibility = View.GONE
                    } catch (e: Exception) {
                    }
                }

            }
        }


        if (!isInternetConnected(requireContext())) {
            include_no_internet_chat_fragment.visibility = View.VISIBLE
            recyclerChat.visibility = View.GONE
            return
        }


    }

    private fun observeResponses() {
        SignalRService.connected.observe(
                viewLifecycleOwner,
                androidx.lifecycle.Observer { connected ->
                    if (connected) {
                        model.listenReceiveMessage()
                        socketViewModel.listenSocketMethods()
                    }
                })

        model.receivedMessage.observe(
                viewLifecycleOwner,
                androidx.lifecycle.Observer { receivedMessage ->
                    mMessages.add(receivedMessage)
                    mAdapter?.notifyItemInserted(mMessages.size - 1)

                    //   recyclerView.postDelayed({
                    recyclerView.smoothScrollToPosition(recyclerView.adapter!!.itemCount - 1)
                    // }, 100)
                })


        model.getAllMesseges.observe(viewLifecycleOwner, androidx.lifecycle.Observer { messages ->
            //            mMessages = messages
            //          mAdapter!!.notifyDataSetChanged()


            if (refreshList)
                refreshList = false

            Log.d("TestingMessage ", "size " + messages.size.toString())
            for (message in messages) {
                Log.d("TestingMessage", "message senderType " + message.senderType.toString())

                mMessages.add(message)
                mAdapter?.notifyItemInserted(mMessages.size - 1)
                recyclerView.smoothScrollToPosition(recyclerView.adapter!!.itemCount - 1)
                alreadyShown = true

            }
        })



        model.getChatErrorMessage.observe(viewLifecycleOwner, androidx.lifecycle.Observer {
            doToast(requireContext(), it)
        })

        socketViewModel.orderStatusResponse.observe(viewLifecycleOwner, Observer {
            requireActivity().onBackPressed()
        })

        socketViewModel.isOrderCanceled.observe(viewLifecycleOwner, Observer {
            requireActivity().onBackPressed()
        })
    }

    private fun assignOnClicks() {
        btn_call_driver_chat_screen.setOnClickListener {
            makeCallInFragment(requireActivity(), orderDetails?.order?.buyerInfo?.phoneNumber, this@ChatFragment)

        }

        iv_bill_headr_chat.setOnClickListener {
            try {
                startActivity(Intent(activity, OrderDetailsActivity::class.java)
                        .putExtra(ORDER_ID, orderDetails?.order?.id))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        btnLocation.setOnClickListener {
            if (arguments?.getSerializable(NOTIFICATION_TYPE) != null) {
                mListener?.onChatFragmentInteract(PUSH_NOTIFICATION_BACK)
            } else {
                mListener?.onChatFragmentInteract(BACK)
            }
        }

        cl_main_frame_chat_screen.setOnClickListener {
            return@setOnClickListener
        }

        btnChatActions.setOnClickListener {
            if (!checkInternet(requireContext()))
                return@setOnClickListener

            if (include_order_chat_actions.visibility == View.VISIBLE)
                include_order_chat_actions.visibility = View.GONE
            else
                include_order_chat_actions.visibility = View.VISIBLE
        }

        ib_image_chat_horizontal.setOnClickListener {
            try {
                finalOpenPickupImageDialog(this@ChatFragment, requireActivity())
            } catch (e: SecurityException) {
                Toast.makeText(activity, "Permission denied", Toast.LENGTH_SHORT).show()
            }

        }

        ib_location_chat_horizontal.setOnClickListener {
            sendLocation()
        }

        ib_voice_chat.setOnTouchListener { v, event ->
            if (!hasRecordPermission(requireActivity())) {
                requestRecordPermission(requireActivity())
                return@setOnTouchListener false
            }

            when (event.action) {

                //start recording
                MotionEvent.ACTION_DOWN -> {
                    x1Coordinate = event.x
                    y1Coordinate = event.y
                    include_order_chat_voice_record.visibility = View.VISIBLE
                    normal_footer_chat_screen.visibility = View.GONE
                    RecordHelper.startRecording()
                    cTimer?.start()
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
                    val request = MessageRequest()
                    request.orderId = orderDetails?.order?.id
                    request.type = MessageResponse.VOICE
                    val bytes = File(RecordHelper.fileName).readBytes()
                    request.voiceNoteBase64 = Base64.encodeToString(bytes, Base64.DEFAULT)
                    model.sendMessage(request)

                }
            }
            return@setOnTouchListener false
        }


        rootView.btn_send_message.setOnClickListener {
            if (!checkInternet(requireContext())) {
                return@setOnClickListener
            }

            val messageRequest = MessageRequest()
            messageRequest.orderId = orderDetails?.order?.id
            messageRequest.type = MessageResponse.TEXT
            messageRequest.message = rootView.et_write_message_chat_screen.text.toString().trim()
            model.sendMessage(messageRequest)
            rootView.et_write_message_chat_screen.setText("")
        }


    }

    private fun assignViews() {
        tvOwnerName.text = orderDetails?.order?.buyerInfo?.fullName
        tvRate.text = round(orderDetails?.order?.buyerInfo?.rate?.toFloat()!!, 1).toString()
        if (!orderDetails?.order?.buyerInfo?.profilePictureUrl.isNullOrEmpty())
            Glide.with(requireContext()).load(identityURL.plus(orderDetails?.order?.buyerInfo?.profilePictureUrl)).into(iv_search_driver_loading)
        tvCost.text = orderDetails?.order?.finalTotal?.toString() + " " + getString(R.string.SAR)
    }

    private fun stopRecorder() {
        try {
            include_order_chat_voice_record.visibility = View.GONE
            normal_footer_chat_screen.visibility = View.VISIBLE
            cTimer?.cancel()
            RecordHelper.stopRecording()
        } catch (e: Exception) {
        }
    }

    private fun listenChatActions() {


        view__select_image_chat.setOnClickListener {
            try {
                finalOpenPickupImageDialog(this@ChatFragment, requireActivity())
            } catch (e: SecurityException) {
                Toast.makeText(activity, "Permission denied", Toast.LENGTH_SHORT).show()
            }
            include_order_chat_actions.visibility = View.GONE
        }



        view__cancel_order_chat.setOnClickListener {
            val cancelOrderDialog = CancelOrderDialog()
            cancelOrderDialog.showDialog(
                    requireActivity(),
                    object : CancelOrderDialog.ConfirmOrderCanclationListener {
                        override fun onConfirm(reason: OrderCancelReason, extra: String?) {
                            val cancelOrder = CancelOrderModel()
                            cancelOrder.orderId = orderDetails?.order?.id
                            cancelOrder.cancellationReasonId = "" + reason.id
                            if (!extra.isNullOrEmpty()) {
                                cancelOrder.CancellationReasonDesc = extra
                            }
                            model.sendCancelReason(cancelOrder)
                            FastSave.getInstance().deleteValue(ORDER_ID)
                            include_order_chat_actions.visibility = View.GONE
                            mListener?.onChatFragmentInteract(CANCEL_ORDER)
//                        (activity as MainActivity).navigateTo(R.id.mainFragment, null)
                        }
                    },
                    orderDetails?.order?.orderType?.toInt(),
                    orderDetails?.order?.orderStatus
            )
        }

        view__share_location_chat.setOnClickListener {
            sendLocation()
        }

        view__make_complain_chat.setOnClickListener {
            try {
                mListener?.onChatFragmentInteract(orderDetails?.order?.orderNumber, orderDetails?.order?.id, orderDetails?.order?.orderType?.toInt())
            } catch (ex: KotlinNullPointerException) {
//                    Sentry.captureException(ex)
            }
        }
    }

    private fun sendLocation() {
        GlobalScope.launch(Dispatchers.Main) {
            try {
                val lastLocationStr = getLastLocation(requireActivity()) ?: return@launch
                val lastLat = lastLocationStr.split(",")[0].toDouble()
                val lastLng = lastLocationStr.split(",")[1].toDouble()
                val messageRequest = MessageRequest()
                messageRequest.orderId = orderDetails?.order?.id
                messageRequest.type = MessageResponse.LOCATION
                messageRequest.location?.latitude = lastLat
                messageRequest.location?.longitude = lastLng
                model.sendMessage(messageRequest)
                include_order_chat_actions.visibility = View.GONE
            } catch (e: Exception) {
            }

        }
    }


    override fun onResume() {
        super.onResume()
        (activity as MainActivity).showOrHideToolbar(false)
        (activity as MainActivity).showOrHideNotificationButton(false)
        compositeDisposable.add(keyBoardDisposable)
        if (refreshList) {
            mMessages.clear()
            mAdapter?.notifyDataSetChanged()
            model.getChat()
        }

        Log.d("TestingCycle ", "onResume")
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, intent: Intent?) {


        if (resultCode != Activity.RESULT_OK) {
            return
        }

        super.onActivityResult(requestCode, resultCode, intent)


        when (requestCode) {
            RC_OPEN_GALLERY -> {
                val bitmap: Bitmap? = getSelectedImageFromGallery(this.requireActivity(), intent)
                if (bitmap == null) {
                    Toast.makeText(context, "invalid image", Toast.LENGTH_SHORT).show()
                    return
                }

                if (NetworkingUtils.isNetworkConnected) {
                    val req = MessageRequest()
                    if (orderDetails?.order != null)
                        req.orderId = orderDetails?.order?.id
                    else
                        req.orderId = FastSave.getInstance().getString(ORDER_ID, "")
                    req.imageBase64 = encodeBitmapToBase64(bitmap)
                    req.type = MessageResponse.IMAGE
                    model.sendMessage(req)
                } else {
                    Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
                }

            }

            else -> EasyImage.handleActivityResult(requestCode, resultCode, intent, activity, object : DefaultCallback() {
                override fun onImagePickerError(e: Exception?, source: EasyImage.ImageSource?, type: Int) {
                    Log.d("TestingCamera ", "failed")
                    e!!.printStackTrace()
                }

                override fun onImagesPicked(imageFiles: List<File>, source: EasyImage.ImageSource, easyImageType: Int) {
                    Log.d("TestingCamera ", "success")

                    val imagePath = imageFiles[0].absoluteFile.toString()
                    val base64Image = encodeToBase64(imagePath)

                    val req = MessageRequest()
                    req.orderId = orderDetails?.order?.id
                    req.imageBase64 = base64Image
                    req.type = MessageResponse.IMAGE
                    model.sendMessage(req)
                }
            })
        }

    }


    override fun onAttach(activity: Context) {
        super.onAttach(activity)
        try {
            mListener = activity as ChatFragment.OnChatFragmentInteract?
        } catch (e: ClassCastException) {
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("TestingCycle ", "onDestroy")

        try {
            requireActivity().window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);

            enableChatNotification = true
            compositeDisposable.dispose()
            hideKeyboardFromFragment(requireContext(), rootView)
            requireActivity().unregisterReceiver(connectivityReceiver)

        } catch (e: java.lang.Exception) {
        }
    }

    override fun onPause() {
        super.onPause()
        Log.d("TestingCycle ", "onPause")

    }

    private fun initVoiceFooter() {


        cTimer = object : CountDownTimer((MAX_VOICE_NOTE * 1000).toLong(), 1000) {

            @SuppressLint("SetTextI18n")
            override fun onTick(millisUntilFinished: Long) {
                try {
                    voiceDuration = (MAX_VOICE_NOTE - (millisUntilFinished / 1000)).toInt()
                    tvTimer_voice_chat.text = voiceDuration.toString().toTimer()
                    YoYo.with(Techniques.Pulse).duration(1000).playOn(tvTimer_voice_chat)
                } catch (e: Exception) {
                }
            }

            override fun onFinish() {
                cTimer!!.cancel()
                RecordHelper.stopRecording()
            }

        }
    }

    private fun registerBroadcastReceiver() {
        connectivityReceiver = GeneralConnectivityReceiver()
        val filter = IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
        requireActivity().registerReceiver(connectivityReceiver, filter)
        connectivityReceiver.isConnect.observe(viewLifecycleOwner, Observer { isConnect ->

            if (isConnect) {
                isNeedRefresh = isConnect
                SnackbarUtils.showNoInternet(requireContext(), rootView)
                hideKeyboardFromFragment(requireContext(), rootView)
            }

            if (!isConnect!!) {
                if (isNeedRefresh) {
                    (activity as MainActivity).navController?.navigate(R.id.chatFragment)
                    SnackbarUtils.dismissNoInternet()
                }
            }
        })
    }

    override fun onDetach() {
        super.onDetach()
        Log.d("TestingCycle ", "onDetach")

    }

    override fun onStop() {
        super.onStop()
        Log.d("TestingCycle ", "onStop")
        refreshList = true
        (activity as MainActivity).showOrHideToolbar(true)
        (activity as MainActivity).showOrHideNotificationButton(true)
    }


    override fun onImageItemClick(
            position: Int,
            imgPath: String,
            viewHolder: MessageAdapter.ViewHolder
    ) {

        startActivity(
                Intent(requireContext(), PhotoViewActivity::class.java)
                        .putExtra(PHOTO_URL, orderingURL + imgPath)
        )
    }

    companion object {
        var enableChatNotification = true
    }

    private fun getOrderDetails() {
        mainActivityViewModel.getNewDriverState(FastSave.getInstance().getString(ORDER_ID, ""))
        mainActivityViewModel.newDriverStateLiveData.observe(viewLifecycleOwner, Observer {
            if (it?.order == null)
                return@Observer
            orderDetails = it
            assignViews()
        })
        mainActivityViewModel.newDriverStateError.observe(viewLifecycleOwner, Observer {
            doToast(requireContext(), it!!)
            goBack()
        })
    }

    private fun goBack() {
        try {
            if (NetworkingUtils.isNetworkConnected) {
                if (arguments?.getSerializable(NOTIFICATION_TYPE) != null) {
                    mListener?.onChatFragmentInteract(PUSH_NOTIFICATION_BACK)
                } else {
                    mListener?.onChatFragmentInteract(BACK)
                }
            } else {
                Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {

        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            REQUEST_CALL_PERMISSIONS -> makeCallInFragment(requireActivity(), orderDetails?.order?.buyerInfo?.phoneNumber, this@ChatFragment)
            REQUEST_EXTERNAL_STORE -> askForCameraPermissionInFragment(requireActivity(), this@ChatFragment)
            REQUEST_CAMERA_PERMISSION -> EasyImage.openCameraForImage(this@ChatFragment, 0)
            REQUEST_RECORD_AUDIO_PERMISSION -> RecordHelper.permissionToRecordAccepted = grantResults[0] == PackageManager.PERMISSION_GRANTED
        }

    }

    interface OnChatFragmentInteract {
        fun onChatFragmentInteract()
        fun onChatFragmentInteract(type: Int)
        fun onChatFragmentInteract(type: Int, imgPath: String)
        fun onChatFragmentInteract(orderNumber: String?, orderId: String?, orderType: Int?)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        try {
            removeObservers()
        } catch (e: Exception) {

        }
    }


    private fun removeObservers() {
        socketViewModel.isOrderCanceled.removeObservers(viewLifecycleOwner)
        socketViewModel.orderStatusResponse.removeObservers(viewLifecycleOwner)
    }
}
