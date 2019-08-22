package com.mnasat.nashmi.courier.ui.fragment.chat


import android.app.Activity
import androidx.lifecycle.ViewModelProviders
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.os.Bundle
import com.google.android.material.bottomsheet.BottomSheetDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.util.Log
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.addCallback
import androidx.lifecycle.Observer
import com.appizona.yehiahd.fastsave.FastSave
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.cancel_order.CancelOrderModel
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Item
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.User
import com.mnasat.nashmi.courier.recievers.SocketConnectivityReceiver
import com.mnasat.nashmi.courier.repo.remote.retrofit.ApiUrls
import com.mnasat.nashmi.courier.socket.MessageRequest
import com.mnasat.nashmi.courier.socket.MessageResponse
import com.mnasat.nashmi.courier.ui.activity.order_details.CloseOrderActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivityViewModel
import com.mnasat.nashmi.courier.ui.dialogs.ChatActionsDialog
import com.mnasat.nashmi.courier.ui.dialogs.cancel_order.CancelOrderDialog
import com.mnasat.nashmi.courier.ui.dialogs.order_details.OrderDetailsDialog
import com.mnasat.nashmi.courier.ui.fragment.orderprocess.OrderProcessViewModel
import com.mnasat.nashmi.courier.ui.fragment.put_price.PutPriceFragment
import com.mnasat.nashmi.courier.utilis.*
import kotlinx.android.synthetic.main.fragment_chat.*
import kotlinx.android.synthetic.main.fragment_chat.iv_search_driver_loading
import kotlinx.android.synthetic.main.fragment_order_process.*
import pl.aprilapps.easyphotopicker.DefaultCallback
import pl.aprilapps.easyphotopicker.EasyImage
import pl.tajchert.nammu.Nammu
import java.io.File
import kotlin.collections.ArrayList


class ChatFragment : androidx.fragment.app.Fragment(), ChatActionsDialog.ChatActionsListener, View.OnClickListener, MessageAdapter.ChatImageClickListener {

    override fun onImageItemClick(position: Int, imgPath: String, viewHolder: MessageAdapter.ViewHolder) {
        mListener?.onChatFragmentInteract(PHOTO_VIEW, imgPath)
    }

    interface OnChatFragmentInteract {
        fun onChatFragmentInteract(type: Int)
        fun onChatFragmentInteract(type: Int, imgPath: String)
    }

    override fun onChatActionsInteraction(type: Int) {

        when (type) {
            SELECT_IMAGE -> {
                if (NetworkingUtils.isNetworkConnected)
                    openPickupImageDialog(this, activity!!)
                else
                    Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()

            }
            ISSUING_INVOICE -> {
                when {
                    FastSave.getInstance().getInt(IS_ISSUE_INVOICED, 0) != TRUE && (user?.stepNumber == 2 || user?.stepNumber == 3)

                    -> {
                        (activity as MainActivity).addFragment(PutPriceFragment.newInstance())
                    }
                    FastSave.getInstance().getInt(IS_ISSUE_INVOICED, 0) == TRUE ->
                        Toast.makeText(activity, getString(R.string.invoice_is_issued), Toast.LENGTH_SHORT).show()

                    else -> Toast.makeText(activity, getString(R.string.cant_issue_invoice), Toast.LENGTH_SHORT).show()
                }
            }
            SHARE_LOCATION -> {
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
            CANCEL_ORDER -> {
                if (NetworkingUtils.isNetworkConnected) {
                    val cancelOrderDialog = CancelOrderDialog()
                    cancelOrderDialog.showDialog(activity!!, object : CancelOrderDialog.CancelOrderListener {
                        override fun cancelOrder(reasonId: Int) {
                            val cancelOrder = CancelOrderModel()
                            cancelOrder.orderId = user?.order?.id
                            cancelOrder.cancellationReasonId = "" + reasonId
                            model.sendCancelReason(cancelOrder)
                            FastSave.getInstance().deleteValue(ORDER_ID)
                            mListener?.onChatFragmentInteract(CANCEL_ORDER)
                        }
                    })
                } else
                    Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
            }
            MAKE_COMPLAINT -> {
                mListener?.onChatFragmentInteract(MAKE_COMPLAINT)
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


    private var mAdapter: RecyclerView.Adapter<*>? = null
    private val mMessages = ArrayList<Message>()
    private lateinit var model: ChatViewModel
    private var user: Response? = null
    private var userData: User? = null
    lateinit var dialog: BottomSheetDialog
    lateinit var msgHandler: MessageHandler
    lateinit var rootView: View
    private val TAG = ChatFragment::class.java.simpleName
    private var mListener: OnChatFragmentInteract? = null
    private lateinit var connectivityReceiver: SocketConnectivityReceiver
    val imageBaseUrl = ApiUrls.BASE_URL + "identity/"
    private lateinit var orderProcessViewModel: OrderProcessViewModel
    private var mainActivityViewModel: MainActivityViewModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //get order object from previous fragment
        if (arguments != null) {
            if (arguments!!.getSerializable(ARG_COURIER) != null) {
                user = arguments!!.getSerializable(ARG_COURIER) as Response
                if (user?.user != null)
                    userData = user?.user
            }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        rootView = inflater.inflate(R.layout.fragment_chat, container, false)
        Nammu.init(activity)
        askForWriteToExternalStoragePermission(activity!!)

        model = ViewModelProviders.of(this).get(ChatViewModel::class.java)
        //  disableBackButton(rootView, true, activity!!)
        connectivityReceiver = SocketConnectivityReceiver()


        if (arguments?.getSerializable(NOTIFICATION_TYPE) != null) {
            orderProcessViewModel = ViewModelProviders.of(this).get(OrderProcessViewModel::class.java)
            mainActivityViewModel = ViewModelProviders.of(this).get(MainActivityViewModel::class.java)
        }

        return rootView
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mAdapter = MessageAdapter(this, this.context!!, mMessages)
        recyclerChat.adapter = mAdapter
        recyclerChat.layoutManager = LinearLayoutManager(activity, RecyclerView.VERTICAL, false)
        if (user != null && user!!.order != null){
            tvCost.text = user!!.order.deliveryFee.toString().plus(" ").plus(getString(R.string.sar))
        }
        if (userData != null) {
            setUserData()
        }

        if (arguments?.getSerializable(NOTIFICATION_TYPE) != null) {
            if (NetworkingUtils.isNetworkConnected) {
                mainActivityViewModel?.getDriverStates()
                FastSave.getInstance().deleteValue(NOTIFICATION_TYPE)
                MainActivity.isNotificationChat = false
            } else
                Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()

        }


        msgHandler = MessageHandler(mAdapter as MessageAdapter, recyclerChat)
        btn_call_driver_chat_screen.setOnClickListener(this)
        btnChatActions.setOnClickListener(this)
        btn_send_message.setOnClickListener(this)
        iv_bill_headr_chat.setOnClickListener(this)
        btnLocation.setOnClickListener(this)
    }

    private fun setUserData() {
        if (userData != null) {
            tv_order_id_header_chat.text = FastSave.getInstance().getString(ORDER_NUMBER, "")
            tvOwnerName.text = userData!!.fullName
            tvRate.text = userData!!.rate?.toString()
            if (userData!!.profilePictureUrl != null && userData!!.profilePictureUrl.isNotEmpty()) {

                val options = RequestOptions()
                        .centerCrop()
                        .override(100, 100)
                        .placeholder(R.drawable.ic_logo)
                Glide
                        .with(activity)
                        .load(imageBaseUrl + userData!!.profilePictureUrl)
                        .apply(options)
                        .into(iv_search_driver_loading)
            }

        }
    }


    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)

        if (NetworkingUtils.isNetworkConnected) {
            reListenOnReceiveMessage()
            model.getChat()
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
                    user?.stepNumber = it.response.order.orderStatus -2
                }

                user = it.response
                userData = it.response.user

                if (userData != null) {
                    setUserData()
                }
            }
        })


        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            if (NetworkingUtils.isNetworkConnected) {
                if (arguments?.getSerializable(NOTIFICATION_TYPE) != null) {
                    mListener?.onChatFragmentInteract(PUSH_NOTIFICATION_BACK)
                } else {
                    mListener?.onChatFragmentInteract(BACK)
                }
            }else{
                Toast.makeText(activity,getString(R.string.no_internet_connection),Toast.LENGTH_SHORT).show()
            }
        })


    }

    override fun onClick(v: View?) {
        when (v) {
            btn_call_driver_chat_screen -> {
                if (NetworkingUtils.isNetworkConnected) {
                    if (userData != null)
                        makeCall(this.activity!!, userData!!.phoneNumber)
                }else{
                    Toast.makeText(activity,getString(R.string.no_internet_connection),Toast.LENGTH_SHORT).show()

                }
            }
            btnChatActions -> {
                if (activity != null) {
                    if (NetworkingUtils.isNetworkConnected) {
                        val openChatActions = ChatActionsDialog()
                        if (user != null)
                            openChatActions.showDialog(activity!!, this, user!!.isDisableCancelOrder, user!!.stepNumber)
                    }else{
                        Toast.makeText(activity,getString(R.string.no_internet_connection),Toast.LENGTH_SHORT).show()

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
                        startActivity(Intent(context, CloseOrderActivity::class.java)
                                .putExtra(ARG_COURIER, user))
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }else {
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
                }else {
                    Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
                }
            }
        }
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
        Nammu.onRequestPermissionsResult(requestCode, permissions, grantResults)
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, intent: Intent?) {
        if (resultCode != Activity.RESULT_OK) {
            return
        }
        super.onActivityResult(requestCode, resultCode, intent)

        if (requestCode == RC_OPEN_GALLERY) {

            val mimeType = getMimeType(activity!!.baseContext, intent)
            if (mimeType!!.contains("image")) {

                var bitmap: Bitmap? = null
                bitmap = getImageFromGallery(this.activity!!, intent)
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
        } else {
            EasyImage.handleActivityResult(requestCode, resultCode, intent, activity, object : DefaultCallback() {
                override fun onImagePickerError(e: Exception?, source: EasyImage.ImageSource?, type: Int) {
                    e!!.printStackTrace()
                }

                override fun onImagesPicked(imageFiles: List<File>, source: EasyImage.ImageSource, easyImageType: Int) {
                    val imagePath = imageFiles[0].absoluteFile.toString()
                    val base64Image = encodeToBase64(imagePath)

                    if (NetworkingUtils.isNetworkConnected) {
                        val req = MessageRequest()
                        req.orderId = user?.order?.id
                        req.imageBase64 = base64Image!!
                        req.type = MessageResponse.IMAGE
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
//        initOnBackPressed()
        (activity as MainActivity).showOrHideToolbar(false)
        (activity as MainActivity).removeMarginBetweenToolbarAndFrag()
    }

    override fun onStop() {
        super.onStop()
        (activity as MainActivity).showOrHideToolbar(true)
//        (activity as MainActivity).setMarginBetweenToolbarAndFrag()
    }

    override fun onDestroyView() {
        super.onDestroyView()

        if (activity != null) {
            try {
                activity!!.unregisterReceiver(connectivityReceiver)
                hideKeyboardFromFragment(activity!!, rootView)
            }catch (e: IllegalArgumentException){
                e.printStackTrace()
            }catch (e :KotlinNullPointerException){
                e.printStackTrace()
            }

        }
    }


    private fun initOnBackPressed() {
        view!!.isFocusableInTouchMode = true
        view!!.requestFocus()
        view!!.setOnKeyListener { v, keyCode, event ->
            if (event.action == KeyEvent.ACTION_UP && keyCode == KeyEvent.KEYCODE_BACK) {
                mListener?.onChatFragmentInteract(BACK)
                true
            } else false
        }
    }

    interface SendImageToIssueInvoice {
        fun imageBitmapData(image: Bitmap)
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
