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
import androidx.lifecycle.Observer
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.data_layer.Status
import com.appizona.yehiahd.fastsave.FastSave
import com.bumptech.glide.Glide
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.OrderCancelReason
import com.mnasat.nashmi.courier.model.cancel_order.CancelOrderModel
import com.mnasat.nashmi.courier.revamp.home.main.MainFragmentViewModel
import com.mnasat.nashmi.courier.revamp.order.OrderModel
import com.mnasat.nashmi.courier.revamp.order.OrderStateEnum
import com.mnasat.nashmi.courier.revamp.order.order_details.OrderDetailsViewModel
import com.mnasat.nashmi.courier.revamp.order.order_process.OrderProcessViewModel
import com.mnasat.nashmi.courier.service.GeneralConnectivityReceiver
import com.mnasat.nashmi.courier.service.signalr.SignalRService
import com.mnasat.nashmi.courier.socket.MessageRequest
import com.mnasat.nashmi.courier.socket.MessageResponse
import com.mnasat.nashmi.courier.ui.activity.base.BaseFragment
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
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
import org.koin.android.ext.android.inject
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel
import pl.aprilapps.easyphotopicker.DefaultCallback
import pl.aprilapps.easyphotopicker.EasyImage
import java.io.File


class ChatFragment : BaseFragment(), MessageAdapter.ChatImageClickListener {


    val chatUnreadMessagesEventSingle by inject<ChatUnreadMessagesEventSingle>()


    private var orderDetails: OrderModel? = null
    private lateinit var recyclerView: androidx.recyclerview.widget.RecyclerView
    private var mAdapter: androidx.recyclerview.widget.RecyclerView.Adapter<*>? = null
    private lateinit var mMessages: MutableList<Message>

    val model by viewModel<ChatViewModel>()
    val orderProcessViewModel by viewModel<OrderProcessViewModel>()

    private val mainFragmentViewModel by viewModel<MainFragmentViewModel>()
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
    private var mListener: ChatFragment.OnChatFragmentInteract? = null
    val orderDetailsViewModel by viewModel<OrderDetailsViewModel>()

    var alreadyShown: Boolean? = null
    var refreshList = false
    val profilePref by inject<ProfilePref>()


    override fun onCreateView(
            inflater: LayoutInflater, container: ViewGroup?,
            savedInstanceState: Bundle?
    ): View? {
        Log.d("TestingCycle ", "onCreateView")
        //init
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

        alreadyShown = false


        val orderID = arguments?.getString(ORDER_ID)

        if (orderID.isNullOrEmpty()) {
            showOrderNotFoundError()
            activity?.onBackPressed()
            return
        }

        model.orderId = orderID

        orderDetailsViewModel.fetchOrder(orderID)

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        getOrderDetails()
        assignOnClicks()
        registerBroadcastReceiver()
        compositeDisposable = CompositeDisposable()

        initVoiceFooter()
        RecordHelper.init(requireActivity())

//        if (Locale.getDefault().language == "ar") {
//            gif_voice_note.rotationY = 180f
//            btn_send_message.rotationY = 180f
//            linear_voice_note.setBackgroundResource(R.drawable.voice_record_gradient_bg_ar)
//        }


        /*requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            goBack()
        })*/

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
                        mainFragmentViewModel.listenSocketMethods()
                    }
                })

        model.receivedMessage.observe(
                viewLifecycleOwner,
                androidx.lifecycle.Observer { receivedMessage ->

                    receivedMessage ?: return@Observer

                    mMessages.add(receivedMessage)
                    mAdapter?.notifyItemInserted(mMessages.size - 1)

                    recyclerView.smoothScrollToPosition(recyclerView.adapter!!.itemCount - 1)

                })


        model.getAllMesseges.observe(viewLifecycleOwner, androidx.lifecycle.Observer { messages ->
            //            mMessages = messages
            //          mAdapter!!.notifyDataSetChanged()

            if (refreshList)
                refreshList = false

            Log.d("TestingMessage ", "size " + messages.size.toString())
            for (message in messages!!) {
                Log.d("TestingMessage", "message senderType " + message.senderType.toString())

                mMessages.add(message)
                mAdapter!!.notifyItemInserted(mMessages.size - 1)
                recyclerView.smoothScrollToPosition(recyclerView.adapter!!.itemCount - 1)
                alreadyShown = true

            }


        })



        model.getChatErrorMessage.observe(viewLifecycleOwner, androidx.lifecycle.Observer {
            doToast(requireContext(), it!!)
        })

        mainFragmentViewModel.orderStatusResponse.observe(viewLifecycleOwner, Observer {
            requireActivity().onBackPressed()
        })

        mainFragmentViewModel.isOrderCanceled.observe(viewLifecycleOwner, Observer {

            if (it == true) OrderCanceled()
        })

        orderProcessViewModel.cancelOrderBySocket.observe(viewLifecycleOwner, Observer {

            hideDialogLoading()

            when (it.status) {

                Status.LOADING -> showDialogLoading()

                Status.SUCCESS -> {
                    OrderCanceled()
                }

                else -> showErrorMsgDialog(it.message
                        ?: getString(R.string.poorConnectionPleaseTryAgain))
            }
        })


        model.sendChatMessageSocketResult.observe(viewLifecycleOwner, Observer {

            hideDialogLoading()

            when (it.status) {

                Status.LOADING -> showDialogLoading()

                Status.ERROR -> {

                    checkInternetConnection {
                        showErrorMsgDialog(it.message ?: getString(R.string.anErrorOccured))
                    }
                }

                else -> hideDialogLoading()
            }

        })

    }

    private fun OrderCanceled() {

        val activity = activity
        if (activity is MainActivity)
            activity.mainFragmentModel?.refresh()

        requireActivity().onBackPressed()
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun assignOnClicks() {
        btn_call_driver_chat_screen.setOnClickListener {

            if (orderDetails?.buyerInfo?.phoneNumber.isNullOrEmpty()) {
                doToast(requireContext(), getString(R.string.no_phone_number))
                return@setOnClickListener
            }


            orderDetails?.buyerInfo?.phoneNumber?.let { it1 -> makeCallInFragment(requireActivity(), it1, this@ChatFragment) }

        }

        iv_bill_headr_chat.setOnClickListener {
            try {
                val activity = activity
                if (activity is MainActivity) {
                    orderDetails?.id?.let { it1 -> activity.navigateToOrderDetailsActivity(it1, true) }
                }

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        btnLocation.setOnClickListener {
            if (arguments?.getSerializable(NOTIFICATION_TYPE) != null) {
                mListener?.onChatPinIconClick(model.orderId, PUSH_NOTIFICATION_BACK)
            } else {
                mListener?.onChatPinIconClick(model.orderId, BACK)
            }
        }

        cl_main_frame_chat_screen.setOnClickListener {
            return@setOnClickListener
        }

        btnChatActions.setOnClickListener {
            if (!checkInternet(requireContext()))
                return@setOnClickListener

            showOrHideCancelOrder(orderDetails ?: return@setOnClickListener)

            if (include_order_chat_actions.visibility == View.VISIBLE)
                include_order_chat_actions.visibility = View.GONE
            else
                include_order_chat_actions.visibility = View.VISIBLE
        }

        ib_image_chat_horizontal.setOnClickListener {
            openPickupImageDialog(this, requireActivity())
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
                    val request = MessageRequest()
                    request.orderId = orderDetails?.id!!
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
            messageRequest.orderId = orderDetails?.id!!
            messageRequest.type = MessageResponse.TEXT
            messageRequest.message = rootView.et_write_message_chat_screen.text.toString().trim()
            model.sendMessage(messageRequest)
            rootView.et_write_message_chat_screen.setText("")
        }


    }

    private fun showOrHideCancelOrder(order: OrderModel) {
        view__cancel_order_chat.visibility = if (shouldHideCancel(order)) View.GONE else View.VISIBLE

    }

    private fun shouldHideCancel(order: OrderModel): Boolean {
        if (order.orderStatus ?: 0 > OrderStateEnum.PICKUP.status)
            return true

        if (order.price != -1.0)
            return true

        return false
    }

    @SuppressLint("SetTextI18n")
    private fun assignViews() {
        tvOwnerName.text = orderDetails?.buyerInfo?.fullName
        tv_order_id_header_chat.text = orderDetails?.orderNumber
        tvRate.text = round(orderDetails?.buyerInfo?.rate ?: 0f, 1).toString()
        if (!orderDetails?.buyerInfo?.profilePictureUrl.isNullOrEmpty())
            Glide.with(requireContext()).load(identityURL.plus(orderDetails?.buyerInfo?.profilePictureUrl)).into(iv_search_driver_loading)

        tvCost.text = orderDetails?.finalTotalR?.toString() + " " + getString(R.string.SAR)
    }

    private fun stopRecorder() {
        try {
            include_order_chat_voice_record.visibility = View.GONE
            normal_footer_chat_screen.visibility = View.VISIBLE
            cTimer!!.cancel()
            RecordHelper.stopRecording()
        } catch (e: Exception) {
        }
    }

    private fun listenChatActions() {


        view__select_image_chat?.setOnClickListener {
            openPickupImageDialog(this, requireActivity())
            include_order_chat_actions.visibility = View.GONE
        }



        view__cancel_order_chat?.setOnClickListener {
            val cancelOrderDialog = CancelOrderDialog()
            cancelOrderDialog.showDialog(
                    requireActivity(),
                    object : CancelOrderDialog.ConfirmOrderCanclationListener {
                        override fun onConfirm(reason: OrderCancelReason, extra: String?) {
                            val cancelOrder = CancelOrderModel()
                            cancelOrder.orderId = orderDetails?.id
                            cancelOrder.cancellationReasonId = "" + reason.id
                            if (!extra.isNullOrEmpty()) {
                                cancelOrder.CancellationReasonDesc = extra
                            }
                            orderProcessViewModel.sendCancelReason(cancelOrder)

                            FastSave.getInstance().deleteValue(ORDER_ID)
                            include_order_chat_actions.visibility = View.GONE
                            mListener?.onChatPinIconClick(model.orderId, CANCEL_ORDER)
//                        (activity as MainActivity).navigateTo(R.id.mainFragment, null)
                        }
                    },
                    orderDetails?.orderType!!.toInt(),
                    orderDetails?.orderStatus!!
            )
        }

        view__share_location_chat?.setOnClickListener {
            sendLocation()
        }

        view__make_complain_chat?.setOnClickListener {
            navigateToComplain()
        }
    }

    private fun navigateToComplain() {
        val activity = activity
        if (activity is MainActivity)
            activity.navigateToComplainCurrentOrder(orderDetails?.orderNumber, orderDetails?.id, orderDetails?.orderType)
    }

    private fun sendLocation() {
        try {
            getCurrentLocation {
                it ?: return@getCurrentLocation
                val messageRequest = MessageRequest()
                messageRequest.orderId = orderDetails?.id
                messageRequest.type = MessageResponse.LOCATION
                messageRequest.location?.latitude = it.latitude
                messageRequest.location?.longitude = it.longitude
                model.sendMessage(messageRequest)
                include_order_chat_actions.visibility = View.GONE
            }

        } catch (e: Exception) {
        }


    }


    override fun onResume() {
        super.onResume()
        (activity as MainActivity).showOrHideToolbar(false)
        (activity as MainActivity).showOrHideNotificationButton(false)
        compositeDisposable.add(keyBoardDisposable)
        if (refreshList) {
            mMessages.clear()
            mAdapter!!.notifyDataSetChanged()
            model.getChat(orderDetails?.id)
        }

        Log.d("TestingCycle ", "onResume")
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, intent: Intent?) {
        if (resultCode != Activity.RESULT_OK) {
            return
        }

        super.onActivityResult(requestCode, resultCode, intent)

        if (requestCode == 9068) {
            EasyImage.handleActivityResult(
                    requestCode,
                    resultCode,
                    intent,
                    activity,
                    object : DefaultCallback() {
                        override fun onImagePickerError(
                                e: Exception?,
                                source: EasyImage.ImageSource?,
                                type: Int
                        ) {
                            e!!.printStackTrace()
                        }

                        override fun onImagesPicked(
                                imageFiles: List<File>,
                                source: EasyImage.ImageSource,
                                easyImageType: Int
                        ) {
                            val imagePath = imageFiles[0].absoluteFile.toString()
                            val base64Image = encodeToBase64(imagePath)

                            val req = MessageRequest()
                            req.orderId = orderDetails?.id
                            req.imageBase64 = base64Image!!
                            req.type = MessageResponse.IMAGE
                            model.sendMessage(req)
                        }
                    })

        }

        if (requestCode == RC_OPEN_GALLERY) {
            val bitmap: Bitmap? = getSelectedImageFromGallery(this.requireActivity(), intent)
            if (bitmap == null) {
                Toast.makeText(context, "invalid image", Toast.LENGTH_SHORT).show()
                return
            }

            if (NetworkingUtils.isNetworkConnected) {
                val req = MessageRequest()
                if (orderDetails != null)
                    req.orderId = orderDetails?.id
                else
                    req.orderId = FastSave.getInstance().getString(ORDER_ID, "")
                req.imageBase64 = encodeBitmapToBase64(bitmap)!!
                req.type = MessageResponse.IMAGE
                model.sendMessage(req)
            } else {
                Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
            }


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
                    (activity as MainActivity).navController!!.navigate(R.id.chatFragment)
                    SnackbarUtils.dismissNoInternet()
                }
            }
        })
    }

    override fun onStart() {
        super.onStart()

        chatUnreadMessagesEventSingle.onStart(getOrderId())
    }

    private fun getOrderId(): String {
        return  model.orderId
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


    override fun onDestroyView() {
        super.onDestroyView()

        chatUnreadMessagesEventSingle.onDestory()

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

        orderDetailsViewModel.orderDetailsRes.observe(viewLifecycleOwner, Observer {
            hideDialogLoading()

            when (it.status) {

                Status.LOADING -> showDialogLoading()

                Status.SUCCESS -> {

                    if (it.data == null) {
                        showOrderNotFoundError()
                        activity?.onBackPressed()
                        return@Observer
                    }

                    orderDetails = it.data
                    assignViews()

                    if (alreadyShown != null && alreadyShown == false)
                        model.getChat(it.data?.id)
                }

                else -> {
                    doToast(requireContext(), getString(R.string.anErrorOccured))
                    activity?.onBackPressed()
                    return@Observer
                }

            }

        })

    }

    /*private fun goBack() {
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
    }*/

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        orderDetailsViewModel.getOrderModel()

        when (requestCode) {
            REQUEST_CALL_PERMISSIONS -> orderDetailsViewModel.getOrderModel()?.buyerInfo?.phoneNumber?.let { call(requireActivity(), it) }
            REQUEST_EXTERNAL_STORE -> askForCameraPermissionInFragment(requireActivity(), this@ChatFragment)
            REQUEST_CAMERA_PERMISSION -> EasyImage.openCameraForImage(this@ChatFragment, 0)
            REQUEST_RECORD_AUDIO_PERMISSION -> RecordHelper.permissionToRecordAccepted = grantResults[0] == PackageManager.PERMISSION_GRANTED
        }

    }

    interface OnChatFragmentInteract {
        fun onChatFragmentInteract()
        fun onChatPinIconClick(orderId: String?, type: Int)
        fun onChatFragmentInteract(type: Int, imgPath: String)
        fun onChatFragmentInteract(orderNumber: String, orderId: String, orderType: Int)
    }
}
