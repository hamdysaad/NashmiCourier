package com.mnasat.nashmi.courier.revamp.order.put_price

import android.app.Activity
import androidx.lifecycle.ViewModelProviders
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Log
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
import kotlinx.android.synthetic.main.layout_put_price.*
import rx.android.schedulers.AndroidSchedulers
import android.view.KeyEvent.KEYCODE_BACK
import android.view.KeyEvent
import android.widget.Toast
import androidx.core.text.isDigitsOnly
import androidx.fragment.app.Fragment
import com.mnasat.nashmi.courier.ui.activity.order_details.OrderDetailsActivity

import androidx.lifecycle.Observer
import base.shgardi.basestructure.data_layer.Status
import com.esafirm.imagepicker.features.ImagePicker
import com.esafirm.imagepicker.features.ReturnMode
import com.mnasat.nashmi.courier.data.multipleInvoices
import com.mnasat.nashmi.courier.ui.activity.base.BaseFragment
import com.mnasat.nashmi.courier.ui.activity.main.SharedViewModel
import com.mnasat.nashmi.courier.ui.activity.main.MainActivityViewModel
import io.sentry.core.Sentry
import org.koin.androidx.viewmodel.ext.android.viewModel
import pl.aprilapps.easyphotopicker.DefaultCallback
import pl.aprilapps.easyphotopicker.EasyImage
import pl.tajchert.nammu.Nammu
import java.io.File
import java.lang.NumberFormatException


private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

class PutPriceFragment : BaseFragment(), View.OnClickListener {

    private var param1: String? = null
    private var param2: String? = null

    internal var context: Context? = null
    private  val model: IssueInvoiceViewModel by viewModel()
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
        askForWriteToExternalStoragePermission(requireActivity())

        if (NetworkingUtils.isNetworkConnected) {
            mainActivityViewModel.getDriverStates(FastSave.getInstance().getString(ORDER_ID, ""))
        }

        observeOrderState()

        return v
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (isAdded) {

            keyboardAdjustResize(requireActivity())
            if (etPrice != null)
                RxTextView.textChanges(etPrice).observeOn(AndroidSchedulers.mainThread()).subscribe {
                    if (etPrice.text.toString().isNotEmpty()) {
                        btnSend.isEnabled = true
                        btnSend.background = ContextCompat.getDrawable(requireActivity(), R.drawable.active_btn_rounded_bg)
                    } else {
                        btnSend.isEnabled = false
                        btnSend.background = ContextCompat.getDrawable(requireActivity(), R.drawable.unactive_btn_rounded_bg)
                    }
                }
            btnSend.isEnabled = false
            btnSend?.setOnClickListener(this)
            uploadPhoto?.setOnClickListener(this)
            ivClose?.setOnClickListener(this)
        }
    }


    private fun observeOrderState() {
        mainActivityViewModel.mLDDriverStateResponse.observe(this, Observer { orderStateResponse ->
            if (orderStateResponse != null && orderStateResponse.response != null) {
                if (orderStateResponse.response.order.deliveryFeeAfterDiscount != orderStateResponse.response!!.order.deliveryFee) {
                    promoCodeContainer.visibility = View.VISIBLE
                }
            }
        })

        model.sendIssueInvoiceConfirm.observe(viewLifecycleOwner , Observer {

            hideDialogLoading()

            when(it.status){

                Status.LOADING -> showDialogLoading()

                Status.SUCCESS -> {goBack()}

                Status.ERROR -> showConfirmMessagDialog(getString(R.string.poorConnectionPleaseTryAgain)){
                    model.resendIssueInvoice()
                }
            }

        })
    }

    private fun goBack() {
        when (activity) {
            is MainActivity -> (activity as MainActivity).removeFragment(this)
            else -> (activity as OrderDetailsActivity).removeFragment(this)
        }
    }


    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)

        if (activity is MainActivity)
            sharedViewModel = ViewModelProviders.of(requireActivity()).get(SharedViewModel::class.java)

    }

    override fun onClick(v: View?) {
        when (v) {
            btnSend -> {
                if (base64Image.isEmpty()) {
                    Toast.makeText(activity, getString(R.string.please_upload_invoice_image), Toast.LENGTH_SHORT).show()
                    return
                }

                sendIssueInvoice()

                /*if (NetworkingUtils.isNetworkConnected) {
                    sendIssueInvoice()
                    when (activity) {
                        is MainActivity -> {
                            sharedViewModel.issueInvoicePrice(etPrice.text.toString())
                            (activity as MainActivity).removeFragment(this)
                        }
                        else -> (activity as OrderDetailsActivity).removeFragment(this)
                    }
                    isFragmentIsPopped = true
                } else {
                    Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
                }*/
            }
            uploadPhoto -> {
                try {
                    finalOpenPickupImageDialog(this@PutPriceFragment, requireActivity())
                } catch (e: SecurityException) {
                    Toast.makeText(activity, "Permission denied", Toast.LENGTH_SHORT).show()
                }

            }
            ivClose -> {
                when (activity) {
                    is MainActivity -> (activity as MainActivity).removeFragment(this)
                    else -> (activity as OrderDetailsActivity).removeFragment(this)
                }
            }
        }
    }

    private fun sendIssueInvoice() {
        try {
            if(!etPrice.text.toString().isDigitsOnly()){
                doToast(requireContext(),getString(R.string.wrong_invoice_value))
                return
            }
            if(etPrice.text.toString().toFloat() < 0.0){
                doToast(requireContext(),getString(R.string.wrong_invoice_value))
                return
            }
            issueInvoiceModel.invoicePrice = if(etPrice.text.isNotEmpty()) etPrice.text.toString().toFloat() else 0.0f
//            Log.e(TAG, "sendIssueInvoice: " + etPrice.text)
            issueInvoiceModel.invoicePicture = base64Image
            FastSave.getInstance().saveString(DELIVERY_FEE, etPrice.text.toString())
            model.sendIssueInvoice(issueInvoiceModel)
            FastSave.getInstance().saveInt(IS_ISSUE_INVOICED, TRUE)
            multipleInvoices.put(FastSave.getInstance().getString(ORDER_ID, ""), true)

        } catch (ex: NumberFormatException) {
            Sentry.captureException(ex)
        }
    }

    override fun onStop() {
        super.onStop()
        hideKeyboardFromFragment(requireActivity(), v!!)
        keyboardAdjustResize(requireActivity())
        if (activity is MainActivity)
            (activity as MainActivity).removeMarginBetweenToolbarAndFrag()

    }


    private fun initImageChooser() {

        ImagePicker.create(this)
                .returnMode(ReturnMode.ALL) // set whether pick action or camera action should return immediate result or not. Only works in single mode for image picker
                .folderMode(true) // set folder mode (false by default)
                .single()
                .toolbarFolderTitle("Choose Image") // folder selection title
                .toolbarImageTitle("Tap to select")
                .toolbarDoneButtonText("DONE") // done button text
                .start(0); // image selection title

    }


    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
//        Nammu.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            REQUEST_EXTERNAL_STORE -> askForCameraPermissionInFragment(requireActivity(), this@PutPriceFragment)
            REQUEST_CAMERA_PERMISSION -> EasyImage.openCameraForImage(this@PutPriceFragment, 0)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, intent: Intent?) {


        if (resultCode != Activity.RESULT_OK) {
            return
        }

        super.onActivityResult(requestCode, resultCode, intent)


        when (requestCode) {
            RC_OPEN_GALLERY -> {
                val bitmap: Bitmap? = getImageFromGallery(this.requireActivity(), intent)
                if (bitmap == null) {
                    Toast.makeText(context, "invalid image", Toast.LENGTH_SHORT).show()
                    return
                }
                ivImage.setImageBitmap(bitmap)
                base64Image = encodeBitmapToBase64(bitmap)!!
            }

            else -> EasyImage.handleActivityResult(requestCode, resultCode, intent, activity, object : DefaultCallback() {
                override fun onImagePickerError(e: Exception?, source: EasyImage.ImageSource?, type: Int) {
                    Log.d("TestingCamera ", "failed")
                    e!!.printStackTrace()
                }

                override fun onImagesPicked(imageFiles: List<File>, source: EasyImage.ImageSource, easyImageType: Int) {
                    Log.d("TestingCamera ", "success")

                    val imagePath = imageFiles[0].absoluteFile.toString()
                    var bitmap = BitmapFactory.decodeFile(imagePath)
                    bitmap = BitmapUtils.rotateBitmap(imagePath, bitmap)
                    ivImage.setImageBitmap(bitmap)
                    base64Image = encodeBitmapToBase64(bitmap)!!
                }
            })
        }

    }

    override fun onResume() {
        super.onResume()
        initOnBackPressed()
    }

    private fun initOnBackPressed() {
        view?.isFocusableInTouchMode = true
        view?.requestFocus()
        view?.setOnKeyListener { v, keyCode, event ->
            if (event.action == KeyEvent.ACTION_UP && keyCode == KEYCODE_BACK) {

                val backStackEntryCount = requireActivity().supportFragmentManager.backStackEntryCount
                if (backStackEntryCount > 0) {
                    when (activity) {
                        is MainActivity -> (activity as MainActivity).removeFragment(this)
                        else -> (activity as OrderDetailsActivity).removeFragment(this)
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
