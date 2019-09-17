package com.mnasat.nashmi.courier.ui.fragment.put_price

import androidx.lifecycle.ViewModelProviders
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.core.content.ContextCompat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.appizona.yehiahd.fastsave.FastSave
import com.jakewharton.rxbinding.widget.RxTextView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.issue_invoice.IssueInvoiceModel
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.utilis.*
import com.squareup.picasso.Picasso
import kotlinx.android.synthetic.main.layout_put_price.*
import pl.aprilapps.easyphotopicker.DefaultCallback
import pl.aprilapps.easyphotopicker.EasyImage
import rx.android.schedulers.AndroidSchedulers
import java.io.File
import android.view.KeyEvent.KEYCODE_BACK
import android.view.KeyEvent
import android.widget.Toast
import com.mnasat.nashmi.courier.ui.activity.order_details.CloseOrderActivity
import com.mnasat.nashmi.courier.ui.fragment.orderprocess.OrderProcessFragment
import android.app.Activity
import androidx.lifecycle.Observer
import com.mnasat.nashmi.courier.ui.SharedViewModel
import com.mnasat.nashmi.courier.ui.activity.main.MainActivityViewModel
import com.mnasat.nashmi.courier.ui.fragment.orderprocess.OrderProcessViewModel
import pl.tajchert.nammu.Nammu


private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

class PutPriceFragment : androidx.fragment.app.Fragment(), View.OnClickListener {

    private var param1: String? = null
    private var param2: String? = null

    internal var context: Context? = null
    private lateinit var model: IssueInvoiceViewModel
    var issueInvoiceModel = IssueInvoiceModel()
    var base64Image: String = ""
    private lateinit var sharedViewModel: SharedViewModel
    lateinit var mainActivityViewModel: MainActivityViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    var v: View? = null
    var isFragmentIsPopped = false
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        v = inflater.inflate(R.layout.layout_put_price, container, false)
        mainActivityViewModel = ViewModelProviders.of(this).get(MainActivityViewModel::class.java)

        Nammu.init(activity)
        askForWriteToExternalStoragePermission(activity!!)

        if (NetworkingUtils.isNetworkConnected){
            mainActivityViewModel.getDriverStates()
        }

        observeOrderState()

        return v
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (isAdded) {
            keyboardAdjustResize(activity!!)
            RxTextView.textChanges(etPrice).observeOn(AndroidSchedulers.mainThread()).subscribe {
                if (etPrice.text.toString().isNotEmpty()) {
                    btnSend.isEnabled = true
                    btnSend.background = ContextCompat.getDrawable(activity!!, R.drawable.active_btn_rounded_bg)
                } else {
                    btnSend.isEnabled = false
                    btnSend.background = ContextCompat.getDrawable(activity!!, R.drawable.unactive_btn_rounded_bg)
                }
            }

            btnSend.isEnabled = false
            btnSend?.setOnClickListener(this)
            uploadPhoto?.setOnClickListener(this)
            ivClose?.setOnClickListener(this)
        }
    }


    private fun observeOrderState(){
        mainActivityViewModel.mLDDriverStateResponse.observe(this, Observer { orderStateResponse ->
            if (orderStateResponse != null && orderStateResponse.response != null) {
                if (orderStateResponse.response.order.deliveryFeeAfterDiscount != orderStateResponse.response!!.order.deliveryFee){
                    promoCodeContainer.visibility = View.VISIBLE
                }
            }
        })
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        model = ViewModelProviders.of(this).get(IssueInvoiceViewModel::class.java)
        if (activity is MainActivity)
            sharedViewModel = ViewModelProviders.of(activity!!).get(SharedViewModel::class.java)
    }

    override fun onClick(v: View?) {
        when (v) {
            btnSend -> {
                if (base64Image.isEmpty()) {
                    Toast.makeText(activity, getString(R.string.please_upload_invoice_image), Toast.LENGTH_SHORT).show()
                    return
                }

                if (NetworkingUtils.isNetworkConnected) {
                    sendIssueInvoice()
                    when (activity) {
                        is MainActivity -> {
//                            mListener?.onIssueInvoiceFragmentInteraction(etPrice.text.toString())
                            sharedViewModel.issueInvoicePrice(etPrice.text.toString())
                            (activity as MainActivity).removeFragment(this)
                        }
                        else -> (activity as CloseOrderActivity).removeFragment(this)
                    }
                    isFragmentIsPopped = true
                } else {
                    Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
                }
            }
            uploadPhoto -> {
                initImageChooser()
            }
            ivClose -> {
                when (activity) {
                    is MainActivity -> (activity as MainActivity).removeFragment(this)
                    else -> (activity as CloseOrderActivity).removeFragment(this)
                }
            }
        }
    }

    private fun sendIssueInvoice() {
        issueInvoiceModel.invoicePrice = etPrice.text.toString().toInt()
        issueInvoiceModel.invoicePicture = base64Image
        issueInvoiceModel.orderId = FastSave.getInstance().getString(ORDER_ID, "")
        FastSave.getInstance().saveString(DELIVERY_FEE, etPrice.text.toString())
        model.sendIssueInvoice(ISSUE_INVOICE, issueInvoiceModel)
        FastSave.getInstance().saveInt(IS_ISSUE_INVOICED, TRUE)
    }

    override fun onStop() {
        super.onStop()
        hideKeyboardFromFragment(activity!!, v!!)
        keyboardAdjustResize(activity!!)
        if (activity is MainActivity)
            (activity as MainActivity).removeMarginBetweenToolbarAndFrag()

    }


    private fun initImageChooser() {
        EasyImage.configuration(activity!!)
                .setImagesFolderName("Nashmi images")
                .setCopyTakenPhotosToPublicGalleryAppFolder(true)
                .setCopyPickedImagesToPublicGalleryAppFolder(true)
                .setAllowMultiplePickInGallery(false)

        EasyImage.openChooserWithGallery(this, "Pick Image", 0)
    }


    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        Nammu.onRequestPermissionsResult(requestCode, permissions, grantResults)
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        handleEasyImageResult(requestCode, resultCode, data)
    }


    private fun handleEasyImageResult(requestCode: Int, resultCode: Int, intent: Intent?) {
        EasyImage.handleActivityResult(requestCode, resultCode, intent, activity, object : DefaultCallback() {
            override fun onImagePickerError(e: Exception?, source: EasyImage.ImageSource?, type: Int) {
                e!!.printStackTrace()
            }

            override fun onImagesPicked(imageFiles: List<File>, source: EasyImage.ImageSource, easyImageType: Int) {
                val imagePath = imageFiles[0].absoluteFile.toString()
                base64Image = encodeToBase64(imagePath)!!


                if (imageFiles[0].absoluteFile != null && imageFiles[0].absoluteFile.length() > 0) {
//                    imageBitmapData(BitmapFactory.decodeFile(imageFiles[0].absolutePath))
                    Picasso.with(activity).load(imageFiles[0].absoluteFile).into(ivImage)
                }

            }
        })
    }

    override fun onResume() {
        super.onResume()
        initOnBackPressed()
    }

    private fun initOnBackPressed() {
        view!!.isFocusableInTouchMode = true
        view!!.requestFocus()
        view!!.setOnKeyListener { v, keyCode, event ->
            if (event.action == KeyEvent.ACTION_UP && keyCode == KEYCODE_BACK) {

                val backStackEntryCount = activity!!.supportFragmentManager.backStackEntryCount
                if (backStackEntryCount > 0) {
                    when (activity) {
                        is MainActivity -> (activity as MainActivity).removeFragment(this)
                        else -> (activity as CloseOrderActivity).removeFragment(this)
                    }
                }
                true
            } else false
        }
    }

    companion object {
        @JvmStatic
        fun newInstance() =
                PutPriceFragment().apply {
                }
    }


}
