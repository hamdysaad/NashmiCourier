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
import android.util.Base64
import android.util.Log
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.addCallback
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.appizona.yehiahd.fastsave.FastSave
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.jakewharton.rxbinding.widget.RxTextView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.OrderCancelReason
import com.mnasat.nashmi.courier.model.cancel_order.CancelOrderModel
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Item
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.User
import com.mnasat.nashmi.courier.recievers.ConnectivityReceiver
import com.mnasat.nashmi.courier.repo.repo.NetworkConstants
import com.mnasat.nashmi.courier.socket.MessageRequest
import com.mnasat.nashmi.courier.socket.MessageResponse
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivityViewModel
import com.mnasat.nashmi.courier.ui.activity.order_details.OrderDetailsActivity
import com.mnasat.nashmi.courier.ui.dialogs.ChatActionsDialog
import com.mnasat.nashmi.courier.ui.dialogs.cancel_order.CancelOrderDialog
import com.mnasat.nashmi.courier.ui.dialogs.order_details.OrderDetailsDialog
import com.mnasat.nashmi.courier.ui.fragment.orderprocess.OrderProcessViewModel
import com.mnasat.nashmi.courier.ui.fragment.put_price.PutPriceFragment
import com.mnasat.nashmi.courier.ui.supportChat.ui.chatFragment.isSwipingLeftOrRight
import com.mnasat.nashmi.courier.ui.supportChat.ui.utils.RecordHelper
import com.mnasat.nashmi.courier.ui.supportChat.ui.utils.RecordHelper.REQUEST_RECORD_AUDIO_PERMISSION
import com.mnasat.nashmi.courier.utilis.*
import com.mnasat.nashmi.courier.utilis.DateUtils.toTimer
import kotlinx.android.synthetic.main.fragment_chat.*
import kotlinx.android.synthetic.main.layout_chat_voice_record.*
import pl.aprilapps.easyphotopicker.DefaultCallback
import pl.aprilapps.easyphotopicker.EasyImage
import rx.android.schedulers.AndroidSchedulers
import java.io.File
import java.net.ConnectException
import java.net.UnknownHostException
import java.util.*
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLException
import javax.net.ssl.SSLHandshakeException
import kotlin.collections.ArrayList

const val NORMAL_ORDER = "1"

class ChatFragment : androidx.fragment.app.Fragment(),
        ChatActionsDialog.ChatActionsListener, View.OnClickListener, MessageAdapter.ChatImageClickListener {

    interface OnChatFragmentInteract {
        fun onChatFragmentInteract()
        fun onChatFragmentInteract(type: Int)
        fun onChatFragmentInteract(type: Int, imgPath: String)
        fun onChatFragmentInteract(orderNumber: String, orderId: String, orderType: Int)
    }

    private var mAdapter: RecyclerView.Adapter<*>? = null
    private val mMessages = ArrayList<Message>()
    private val model by viewModels<ChatViewModel>()
    private var user: Response? = null
    private var userData: User? = null
    lateinit var dialog: BottomSheetDialog
    lateinit var msgHandler: MessageHandler
    lateinit var rootView: View
    private val TAG = ChatFragment::class.java.simpleName
    private var mListener: OnChatFragmentInteract? = null
    private lateinit var connectivityReceiver: ConnectivityReceiver
    val imageBaseUrl = NetworkConstants.getBaseUrl() + "identity/"
    private lateinit var orderProcessViewModel: OrderProcessViewModel
    private var mainActivityViewModel: MainActivityViewModel? = null
    private var stepNumber = 0
    var orderType = NORMAL_ORDER
    var orderId = ""
    var orderNumber = ""
    private var cTimer: CountDownTimer? = null
    private var voiceDuration: Int = 0
    var x1Coordinate: Float = 0.0f
    var x2Coordinate: Float = 0.0f
    var y1Coordinate: Float = 0.0f
    var y2Coordinate: Float = 0.0f


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        rootView = inflater.inflate(R.layout.fragment_chat, container, false)
//        Nammu.init(activity)
//        askForWriteToExternalStoragePermission(activity!!)

        mListener?.onChatFragmentInteract()
        mainActivityViewModel = ViewModelProviders.of(this).get(MainActivityViewModel::class.java)


        connectivityReceiver = ConnectivityReceiver()


        return rootView
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        model.getChat()

        mAdapter = MessageAdapter(this, this.context!!, mMessages)
        recyclerChat.adapter = mAdapter
        recyclerChat.layoutManager = LinearLayoutManager(activity, RecyclerView.VERTICAL, false)

        initVoiceFooter()
        RecordHelper.init(activity!!)

        if (Locale.getDefault().language == "ar") {
            gif_voice_note.rotationY = 180f
            btn_send_message.rotationY = 180f
            linear_voice_note.setBackgroundResource(R.drawable.voice_record_gradient_bg_ar)
        }


        if (arguments?.getSerializable(NOTIFICATION_TYPE) != null) {
            if (NetworkingUtils.isNetworkConnected) {
                mainActivityViewModel?.getDriverStates(FastSave.getInstance().getString(ORDER_ID, ""))
                FastSave.getInstance().deleteValue(NOTIFICATION_TYPE)
                MainActivity.isNotificationChat = false
            } else
                Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
        }

        RxTextView.textChanges(et_write_message_chat_screen!!).debounce(0, TimeUnit.SECONDS)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe {
                    try {
                        if (et_write_message_chat_screen.text.toString().trim().isEmpty()) {
                            btn_send_message.visibility = View.GONE
                            cl_chat_buttons_footer.visibility = View.VISIBLE
                        } else {
                            btn_send_message.visibility = View.VISIBLE
                            cl_chat_buttons_footer.visibility = View.GONE
                        }

                    } catch (e: java.lang.Exception) {
                    }
                }



        ib_voice_chat.setOnTouchListener { v, event ->
            if (!PermissionsUtils.hasRecordPermission(requireActivity())) {
                PermissionsUtils.requestRecordPermission(requireActivity())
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
                    if (isSwipingLeftOrRight(x1Coordinate, x2Coordinate, y1Coordinate, y2Coordinate)) {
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
                    request.orderId = orderId
                    request.type = MessageResponse.VOICE
                    val bytes = File(RecordHelper.fileName).readBytes()
                    request.voiceNoteBase64 = Base64.encodeToString(bytes, Base64.DEFAULT)
                    model.sendMessage(request)

                }
            }
            return@setOnTouchListener false
        }


        msgHandler = MessageHandler(mAdapter as MessageAdapter, recyclerChat)
        btn_call_driver_chat_screen.setOnClickListener(this)
        btnChatActions.setOnClickListener(this)
        btn_send_message.setOnClickListener(this)
        iv_bill_headr_chat.setOnClickListener(this)
        btnLocation.setOnClickListener(this)
        ib_image_chat_horizontal.setOnClickListener(this)
        ib_location_chat_horizontal.setOnClickListener(this)
    }

    private fun setUserData() {
        if (userData != null) {
            tvOwnerName.text = userData!!.fullName
            tvRate.text = round(userData!!.rate.toFloat(), 1).toString()
            if (userData!!.profilePictureUrl != null && userData!!.profilePictureUrl.isNotEmpty()) {

                val options = RequestOptions()
                        .centerCrop()
                        .override(100, 100)
                        .placeholder(R.drawable.ic_logo)
                Glide
                        .with(activity!!)
                        .load(imageBaseUrl + userData!!.profilePictureUrl)
                        .apply(options)
                        .into(iv_search_driver_loading)
            }

        }
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        orderProcessViewModel = ViewModelProviders.of(this).get(OrderProcessViewModel::class.java)
        if (NetworkingUtils.isNetworkConnected) {
            orderProcessViewModel.listenToOrderCanceled()
            mainActivityViewModel?.getDriverStates(FastSave.getInstance().getString(ORDER_ID, ""))
        }

        model.listenReceiveMessage()

        if (NetworkingUtils.isNetworkConnected) {
            try {
            } catch (e: SSLHandshakeException) {
                e.printStackTrace()
            } catch (e: UnknownHostException) {
                e.printStackTrace()
            } catch (e: SSLException) {
                e.printStackTrace()
            } catch (e: ConnectException) {
                e.printStackTrace()
            }
        } else {
            Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
        }
        model.receivedMessage.observe(viewLifecycleOwner, androidx.lifecycle.Observer { receivedMessage ->
            Log.d(TAG, "" + receivedMessage)
            mMessages.add(receivedMessage!!)
            mAdapter!!.notifyItemInserted(mMessages.size - 1)
            Log.d("ChatFragment", "Message sent")

            recyclerChat.smoothScrollToPosition(recyclerChat.adapter!!.itemCount - 1)
        })



        model.getAllMesseges.observe(viewLifecycleOwner, androidx.lifecycle.Observer { messages ->
            for (message in messages!!) {
                mMessages.add(message)
                mAdapter!!.notifyItemInserted(mMessages.size - 1)
                recyclerChat.smoothScrollToPosition(recyclerChat.adapter!!.itemCount - 1)
            }
        })

        model.getChatErrorMessage.observe(viewLifecycleOwner, androidx.lifecycle.Observer {
            doToast(context!!, it!!)
        })



        mainActivityViewModel?.mLDDriverStateResponse?.observe(this, Observer {
            if (it == null || it.response == null) return@Observer
            if (it.response != null) {
                if (it.response.order != null) {
                    if (it.response.order.deliveryFee != null)
                        tvCost.text = it.response.order.deliveryFee.toString()
                    user?.stepNumber = it.response.order.orderStatus - 2
                    stepNumber = it.response.order.orderStatus - 2

                    tv_order_id_header_chat.text = it.response.order.orderNumber

                    orderId = it.response.order.id
                    orderNumber = it.response.order.orderNumber
                    orderType = it.response.order.orderType
                }

                user = it.response
                userData = it.response.order.buyerInfo

                if (userData != null) {
                    setUserData()
                }
            }
        })


        orderProcessViewModel.isOrderCanceled.observe(viewLifecycleOwner, Observer {
            if (!it.isNullOrEmpty()) {
                if (it == orderId)
                    mListener?.onChatFragmentInteract(ORDER_CANCELLED)
            }
        })


        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            if (NetworkingUtils.isNetworkConnected) {
                if (arguments?.getSerializable(NOTIFICATION_TYPE) != null) {
                    mListener?.onChatFragmentInteract(PUSH_NOTIFICATION_BACK)
                } else {
                    mListener?.onChatFragmentInteract(BACK)
                }
            } else {
                Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
            }
        })


    }

    override fun onClick(v: View?) {
        when (v) {
            btn_call_driver_chat_screen -> {
                if (NetworkingUtils.isNetworkConnected) {
                    if (userData != null)
                        makeCallInFragment(requireActivity(), userData!!.phoneNumber, this@ChatFragment)
                    else
                        Log.d("TEstingCall ", "userData null")
                } else {
                    Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
                }
            }
            btnChatActions -> {
                if (activity != null) {
                    if (NetworkingUtils.isNetworkConnected) {
                        val openChatActions = ChatActionsDialog()
                        if (user != null)
                            openChatActions.showDialog(activity!!, this,
                                    user!!.isDisableCancelOrder, stepNumber)
                    } else {
                        Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()

                    }
                }
            }
            btn_send_message -> {
                if (NetworkingUtils.isNetworkConnected) {
                    if (et_write_message_chat_screen.text.trim().toString().isNotEmpty()) {
                        val messageRequest = MessageRequest()
                        if (user?.order != null && user!!.order.id != null)
                            messageRequest.orderId = user!!.order.id
                        else
                            messageRequest.orderId = FastSave.getInstance().getString(ORDER_ID, "")
                        messageRequest.type = MessageResponse.TEXT
                        messageRequest.message = et_write_message_chat_screen.text.toString()
                        model.sendMessage(messageRequest)
                        et_write_message_chat_screen.setText("")
                    }
                } else {
                    Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
                }
            }
            iv_bill_headr_chat -> {
                if (NetworkingUtils.isNetworkConnected) {
                    try {
                        startActivity(Intent(activity, OrderDetailsActivity::class.java)
                                .putExtra(ORDER_ID, user?.order?.id))
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                } else {
                    Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
                }

            }
            btnLocation -> {
                if (NetworkingUtils.isNetworkConnected) {
                    if (arguments?.getSerializable(NOTIFICATION_TYPE) != null) {
                        mListener?.onChatFragmentInteract(PUSH_NOTIFICATION_BACK)
                    } else {
                        mListener?.onChatFragmentInteract(BACK)
                    }
                } else {
                    Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
                }
            }
            ib_location_chat_horizontal -> {
                shareLocation()
            }


            ib_image_chat_horizontal -> {
//                openPickupImageDialog(this, requireActivity())
                selectImage()
            }

        }
    }

    private fun shareLocation() {
        val locationUtils = LocationUtils()
        locationUtils.getCurrentLatLng(activity!!)
        locationUtils.currentLatLng.observe(this, androidx.lifecycle.Observer {
            val messageRequest = MessageRequest()
            if (user?.order != null)
                messageRequest.orderId = user!!.order.id
            else
                messageRequest.orderId = FastSave.getInstance().getString(ORDER_ID, "")
            messageRequest.type = MessageResponse.LOCATION
            messageRequest.location!!.latitude = it!!.latitude
            messageRequest.location!!.longitude = it.longitude
            model.sendMessage(messageRequest)
        })
    }

    private fun selectImage() {
        if (NetworkingUtils.isNetworkConnected)
            try {
                finalOpenPickupImageDialog(this@ChatFragment, activity!!)
            } catch (e: SecurityException) {
                Toast.makeText(activity, "Permission denied", Toast.LENGTH_SHORT).show()
            }
        else
            Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
    }

    override fun onAttach(activity: Context) {
        super.onAttach(activity)
        try {
            mListener = activity as OnChatFragmentInteract?
        } catch (e: ClassCastException) {
            throw ClassCastException("$activity must implement OnHeadlineSelectedListener")
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
//        Nammu.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            REQUEST_CALL_PERMISSIONS -> makeCallInFragment(this.activity!!, userData!!.phoneNumber, this@ChatFragment)
            REQUEST_EXTERNAL_STORE -> askForCameraPermissionInFragment(requireActivity(), this@ChatFragment)
            REQUEST_CAMERA_PERMISSION -> EasyImage.openCameraForImage(this@ChatFragment, 0)
            REQUEST_RECORD_AUDIO_PERMISSION -> RecordHelper.permissionToRecordAccepted = grantResults[0] == PackageManager.PERMISSION_GRANTED
        }
//        RecordHelper.permissionToRecordAccepted = if (requestCode == REQUEST_RECORD_AUDIO_PERMISSION) {
//            grantResults[0] == PackageManager.PERMISSION_GRANTED
//        } else {
//            false
//        }
        // if (!RecordHelper.permissionToRecordAccepted) activity!!.finish()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, intent: Intent?) {
        if (resultCode != Activity.RESULT_OK) {
            return
        }
        super.onActivityResult(requestCode, resultCode, intent)

        when (requestCode) {
            RC_OPEN_GALLERY -> {

                val mimeType = getMimeType(activity!!.baseContext, intent)
                if (mimeType!!.contains("image")) {

                    var bitmap: Bitmap? = null
                    bitmap = getImageFromGallery(activity!!, intent)

                    if (bitmap == null) {
                        Toast.makeText(context, "invalid image", Toast.LENGTH_SHORT).show()
                        return
                    }

                    if (NetworkingUtils.isNetworkConnected) {
                        val req = MessageRequest()
                        if (user?.order != null)
                            req.orderId = user!!.order.id
                        else
                            req.orderId = FastSave.getInstance().getString(ORDER_ID, "")
                        req.imageBase64 = encodeBitmapToBase64(bitmap)!!
                        req.type = MessageResponse.IMAGE
                        model.sendMessage(req)
                    } else {
                        Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(activity, "Invalid format", Toast.LENGTH_SHORT).show()
                }
            }
            else -> EasyImage.handleActivityResult(requestCode, resultCode, intent, activity, object : DefaultCallback() {
                override fun onImagePickerError(e: Exception?, source: EasyImage.ImageSource?, type: Int) {
                    Log.d("TestingImage ", "failed " + e!!.localizedMessage)
                    e!!.printStackTrace()
                }

                override fun onImagesPicked(imageFiles: List<File>, source: EasyImage.ImageSource, easyImageType: Int) {
                    Log.d("TestingImage ", "image Picked ")

                    val imagePath = imageFiles[0].absoluteFile.toString()
                    Log.d("TestingImage ", "encodingtobase64")

                    val base64Image = encodeToBase64(imagePath)

                    if (NetworkingUtils.isNetworkConnected) {
                        val req = MessageRequest()
                        req.orderId = user?.order?.id
                        req.imageBase64 = base64Image!!
                        req.type = MessageResponse.IMAGE
                        Log.d("TestingImage ", "sendingMessage")

                        model.sendMessage(req)
                    } else {
                        Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
                    }
                }
            })
        }
    }

    override fun onResume() {
        super.onResume()
        keyboardAdjustResize(activity!!)
        (activity as MainActivity).showOrHideToolbar(false)
        (activity as MainActivity).removeMarginBetweenToolbarAndFrag()
        mainActivityViewModel?.getDriverStates(FastSave.getInstance().getString(ORDER_ID, ""))
//        model.getChat()


    }

    override fun onStop() {
        super.onStop()
        (activity as MainActivity).showOrHideToolbar(true)
    }

    override fun onDestroyView() {
        super.onDestroyView()

        if (activity != null) {
            try {
                if (connectivityReceiver.isOrderedBroadcast)
                    activity!!.unregisterReceiver(connectivityReceiver)
                hideKeyboardFromFragment(activity!!, rootView)
            } catch (e: IllegalArgumentException) {
                e.printStackTrace()
            } catch (e: KotlinNullPointerException) {
                e.printStackTrace()
            }

        }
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

    private fun initVoiceFooter() {


        cTimer = object : CountDownTimer(60000, 1000) {

            @SuppressLint("SetTextI18n")
            override fun onTick(millisUntilFinished: Long) {
                try {
                    voiceDuration = (60 - (millisUntilFinished / 1000)).toInt()
                    tvTimer_voice_chat.text = voiceDuration.toString().toTimer()
                    YoYo.with(Techniques.Pulse).duration(1000).playOn(tvTimer_voice_chat)
                } catch (e: java.lang.Exception) {
                }


            }

            override fun onFinish() {
            }

        }
    }

    override fun onChatActionsInteraction(type: Int) {

        when (type) {
            SELECT_IMAGE -> {
                selectImage()
            }
            ISSUING_INVOICE -> {
                when {
                    FastSave.getInstance().getInt(IS_ISSUE_INVOICED, 0) != TRUE && (stepNumber == 2 || stepNumber == 3)

                    -> {
                        (activity as MainActivity).addFragment(PutPriceFragment.newInstance())
                    }
                    FastSave.getInstance().getInt(IS_ISSUE_INVOICED, 0) == TRUE ->
                        Toast.makeText(activity, getString(R.string.invoice_is_issued), Toast.LENGTH_SHORT).show()

                    else -> Toast.makeText(activity, getString(R.string.cant_issue_invoice), Toast.LENGTH_SHORT).show()
                }
            }
            SHARE_LOCATION -> {

                shareLocation()

            }
            CANCEL_ORDER -> {
                if (NetworkingUtils.isNetworkConnected) {
                    val cancelOrderDialog = CancelOrderDialog()
                    cancelOrderDialog.showDialog(activity!!, object : CancelOrderDialog.ConfirmOrderCanclationListener {
                        override fun onConfirm(reason: OrderCancelReason, extra: String?) {
                            val cancelOrder = CancelOrderModel()
                            cancelOrder.orderId = user?.order?.id
                            cancelOrder.cancellationReasonId = "" + reason.id
                            if (!extra.isNullOrEmpty()) {
                                cancelOrder.CancellationReasonDesc = extra
                            }
                            model.sendCancelReason(cancelOrder)
                            FastSave.getInstance().deleteValue(ORDER_ID)
                            mListener?.onChatFragmentInteract(CANCEL_ORDER)
                        }
                    }, orderType.toInt(), stepNumber)
                } else
                    Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
            }
            MAKE_COMPLAINT -> {
                mListener?.onChatFragmentInteract(orderNumber, orderId, orderType.toInt())
            }
            CURRENT_ORDER_DETAILS -> {
                val orderDetailsDialog = OrderDetailsDialog()
                if (user?.items != null) {
                    orderDetailsDialog.showDialog(activity!!, user?.items as ArrayList<Item>, object : OrderDetailsDialog.OrderDetailsListener {

                        override fun onOrderDetailsInteraction(reasonId: Int) {

                        }

                    })
                } else {
                    orderDetailsDialog.showDialog(activity!!, user?.order?.items as ArrayList<Item>, object : OrderDetailsDialog.OrderDetailsListener {

                        override fun onOrderDetailsInteraction(reasonId: Int) {

                        }

                    })
                }
            }
        }
    }

    override fun onImageItemClick(position: Int, imgPath: String, viewHolder: MessageAdapter.ViewHolder) {
        mListener?.onChatFragmentInteract(PHOTO_VIEW, imgPath)
    }

    fun reListenOnReceiveMessage() {
        //listen on internet connectivity
        val filter = IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
        activity!!.registerReceiver(connectivityReceiver, filter)
        connectivityReceiver.isConnect.observe(this, androidx.lifecycle.Observer {
            if (!it!!) {
                model.listenReceiveMessage()
            }
        })

    }
}
