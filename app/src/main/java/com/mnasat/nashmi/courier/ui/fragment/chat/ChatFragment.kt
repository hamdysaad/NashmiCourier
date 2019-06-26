package com.mnasat.nashmi.courier.ui.fragment.chat


import android.app.Activity
import android.arch.lifecycle.ViewModelProviders
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.support.design.widget.BottomSheetDialog
import android.support.v4.app.Fragment
import android.support.v7.app.AppCompatActivity
import android.support.v7.widget.LinearLayoutManager
import android.support.v7.widget.RecyclerView
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.cancel_order.CancelOrderModel
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.User
import com.mnasat.nashmi.courier.socket.MessageRequest
import com.mnasat.nashmi.courier.socket.MessageResponse
import com.mnasat.nashmi.courier.ui.activity.CloseOrderActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.dialogs.ChatActionsDialog
import com.mnasat.nashmi.courier.ui.dialogs.PutPriceDialog
import com.mnasat.nashmi.courier.ui.dialogs.cancel_order.CancelOrderDialog
import com.mnasat.nashmi.courier.utilis.*

import kotlinx.android.synthetic.main.fragment_chat.*
import kotlinx.android.synthetic.main.fragment_chat.view.*
import pl.aprilapps.easyphotopicker.DefaultCallback
import pl.aprilapps.easyphotopicker.EasyImage
import pl.tajchert.nammu.Nammu
import java.io.File
import java.util.*


class ChatFragment : Fragment(), ChatActionsDialog.ChatActionsListener, View.OnClickListener{

    fun onPutPriceInteraction() {
        FROM_ISSUE_INVOICE = true
        openPickupImageDialog(this, activity!!)
    }

    override fun onChatActionsInteraction(type: Int) {

        when (type) {
            SELECT_IMAGE -> {
                openPickupImageDialog(this, activity!!)
            }
            ISSUING_INVOICE -> {
                val issueInvoiceDialog = PutPriceDialog()
                issueInvoiceDialog.showDialog(activity!!, object : PutPriceDialog.PutPriceListener {
                    override fun onPutPriceInteraction() {

                    }

                })
            }
            SHARE_LOCATION -> {
                val locationUtils = LocationUtils()
                locationUtils.getCurrentLatLng(activity!!)
                locationUtils.currentLatLng.observe(this, android.arch.lifecycle.Observer {
                    val messageRequest = MessageRequest()
                    messageRequest.orderId = user.order.id
                    messageRequest.type = MessageResponse.LOCATION
                    messageRequest.location!!.latitude = it!!.latitude
                    messageRequest.location!!.longitude = it.longitude
                    model.sendMessage(messageRequest)
                })
            }
            CANCEL_ORDER -> {
                val cancelOrderDialog = CancelOrderDialog()
                cancelOrderDialog.showDialog(activity!!, object : CancelOrderDialog.CancelOrderListener {
                    override fun cancelOrder(reasonId: Int) {
                        val cancelOrder = CancelOrderModel()
                        cancelOrder.orderId = user.order.id
                        cancelOrder.cancellationReasonId = "" + reasonId
                        model.sendCancelReason(cancelOrder)
                        restartApp(activity!!)
                    }
                })
            }
        }
    }


    private var mAdapter: RecyclerView.Adapter<*>? = null
    private val mMessages = ArrayList<Message>()
    private lateinit var model: ChatViewModel
    private lateinit var user: Response
    private lateinit var userData: User
    lateinit var dialog: BottomSheetDialog
    lateinit var msgHandler: MessageHandler
    lateinit var rootView: View
    var FROM_ISSUE_INVOICE = false
    var sendImageListener: SendImageToIssueInvoice? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //get order object from previous fragment
        if (arguments != null) {
            user = arguments!!.getSerializable(ARG_COURIER) as Response
            userData = user.user
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        rootView = inflater.inflate(R.layout.fragment_chat, container, false)
        model = ViewModelProviders.of(this).get(ChatViewModel::class.java)
        initImageChooser()
        sendImageListener = activity!! as SendImageToIssueInvoice
        return rootView
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mAdapter = MessageAdapter(this.context!!, mMessages)
        recyclerChat.adapter = mAdapter
        recyclerChat.layoutManager = LinearLayoutManager(activity, LinearLayoutManager.VERTICAL, false)
        tvOwnerName.text = userData.fullName
        tvRate.text = userData.rate.toString()
        msgHandler = MessageHandler(mAdapter as MessageAdapter, recyclerChat)
        btn_call_driver_chat_screen.setOnClickListener(this)
        btnChatActions.setOnClickListener(this)
        btn_send_message.setOnClickListener(this)
        iv_bill_headr_chat.setOnClickListener(this)

        model.listenReceiveMessage()
        model.receivedMessage.observe(this, android.arch.lifecycle.Observer { receivedMessage ->
            mMessages.add(receivedMessage!!)
            mAdapter!!.notifyItemInserted(mMessages.size - 1)
            Log.d("ChatFragment", "Message sent")

            recyclerChat.smoothScrollToPosition(recyclerChat.adapter!!.itemCount - 1)
        })
    }


    private fun initImageChooser() {
        Nammu.init(activity)
        askForWriteToExternalStoragePermission(activity!!)
        EasyImage.configuration(activity!!)
                .setImagesFolderName("Nashmi images")
                .setCopyTakenPhotosToPublicGalleryAppFolder(true)
                .setCopyPickedImagesToPublicGalleryAppFolder(true)
                .setAllowMultiplePickInGallery(true)

        EasyImage.openChooserWithGallery(activity, "Pick Image", 0)
    }


    override fun onClick(v: View?) {
        when (v) {
            btn_call_driver_chat_screen -> {
                makeCall(this.activity!!, userData.phoneNumber)
            }
            btnChatActions -> {
                if (activity != null) {
                    val openChatActions = ChatActionsDialog()
                    openChatActions.showDialog(activity!!, this, user.isDisableCancelOrder)
                }
            }
            btn_send_message -> {
                val messageRequest = MessageRequest()
                messageRequest.orderId = user.order.id
                messageRequest.type = MessageResponse.TEXT
                messageRequest.message = et_write_message_chat_screen.text.toString()
                model.sendMessage(messageRequest)
                et_write_message_chat_screen.setText("")
            }
            iv_bill_headr_chat ->{
                startActivity(Intent(context, CloseOrderActivity::class.java))
            }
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

        if (requestCode == RC_OPEN_CAMERA) {
            EasyImage.handleActivityResult(requestCode, resultCode, intent, activity, object : DefaultCallback() {
                override fun onImagePickerError(e: Exception?, source: EasyImage.ImageSource?, type: Int) {
                    e!!.printStackTrace()
                }

                override fun onImagesPicked(imageFiles: List<File>, source: EasyImage.ImageSource, easyImageType: Int) {
                    val imagePath = imageFiles[0].absoluteFile.toString()
                    val base64Image = encodeToBase64(imagePath)



                    when {
                        !FROM_ISSUE_INVOICE -> {
                            val req = MessageRequest()
                            req.orderId = user.order.id
                            req.imageBase64 = base64Image!!
                            req.type = MessageResponse.IMAGE
                            model.sendMessage(req)
                        }
                        else -> if (imageFiles[0].absoluteFile != null && imageFiles[0].absoluteFile.length() > 0) {
                            sendImageListener?.imageBitmapData(BitmapFactory.decodeFile(imageFiles[0].absolutePath))
                            FROM_ISSUE_INVOICE = false
                        }
                    }
                }
            })
        }

        if (requestCode == RC_OPEN_GALLERY) {
            var bitmap: Bitmap? = null
            bitmap = getSelectedImageFromGallery(this.activity!!, intent)
            if (bitmap == null) {
                Toast.makeText(context, "invalid image", Toast.LENGTH_SHORT).show()
                return
            }

            when {
                !FROM_ISSUE_INVOICE -> {
                    val req = MessageRequest()
                    req.orderId = user.order.id
                    req.imageBase64 = encodeBitmapToBase64(bitmap)!!
                    req.type = MessageResponse.IMAGE
                    model.sendMessage(req)
                }
                else -> {
                    sendImageListener?.imageBitmapData(bitmap)
                    FROM_ISSUE_INVOICE = false
                }
            }
        }

    }

    override fun onResume() {
        super.onResume()
        (activity as MainActivity).setMarginBetweenToolbarAndFrag()
    }


    override fun onDestroyView() {
        super.onDestroyView()
        if (activity != null)
            hideKeyboardFromFragment(activity!!, rootView)
    }

    interface SendImageToIssueInvoice {
        fun imageBitmapData(image: Bitmap)
    }

}
