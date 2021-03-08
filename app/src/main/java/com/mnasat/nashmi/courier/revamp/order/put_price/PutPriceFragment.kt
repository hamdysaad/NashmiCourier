package com.mnasat.nashmi.courier.revamp.order.put_price

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Log
import android.view.KeyEvent
import android.view.KeyEvent.KEYCODE_BACK
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.text.isDigitsOnly
import androidx.lifecycle.Observer
import base.shgardi.basestructure.data_layer.Status
import com.esafirm.imagepicker.features.ImagePicker
import com.esafirm.imagepicker.features.ReturnMode
import com.jakewharton.rxbinding.widget.RxTextView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.issue_invoice.IssueInvoiceModel
import com.mnasat.nashmi.courier.ui.activity.base.BaseFragment
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivityViewModel
import com.mnasat.nashmi.courier.utilis.*
import kotlinx.android.synthetic.main.layout_put_price.*
import org.koin.androidx.viewmodel.ext.android.viewModel
import pl.aprilapps.easyphotopicker.DefaultCallback
import pl.aprilapps.easyphotopicker.EasyImage
import pl.tajchert.nammu.Nammu
import rx.android.schedulers.AndroidSchedulers
import java.io.File


class PutPriceFragment : BaseFragment(), View.OnClickListener {


    private var orderId: String? = null
    internal var context: Context? = null
    private val model: IssueInvoiceViewModel by viewModel()
    var issueInvoiceModel = IssueInvoiceModel()
    var base64Image: String = ""
    val mainActivityViewModel: MainActivityViewModel by viewModel()
    var v: View? = null


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        v = inflater.inflate(R.layout.layout_put_price, container, false)

        Nammu.init(activity)
        askForWriteToExternalStoragePermission(requireActivity())

        checkInternetConnection {

            orderId = arguments?.getString(ORDER_ID)

            if (orderId.isNullOrEmpty()) {
                showOrderNotFoundError()
                goBack()
            } else
                mainActivityViewModel.getDriverStates(orderId!!)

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
        mainActivityViewModel.mLDDriverStateResponse.observe(viewLifecycleOwner, Observer { orderStateResponse ->

            if (orderStateResponse != null && orderStateResponse.response != null) {

                model.orderModelResponse = orderStateResponse.response

                if (orderStateResponse.response?.order?.deliveryFeeAfterDiscount != orderStateResponse.response?.order?.deliveryFee) {
                    promoCodeContainer.visibility = View.VISIBLE
                }
            }
        })

        model.sendIssueInvoiceConfirm.observe(viewLifecycleOwner, Observer {

            hideDialogLoading()

            when (it.status) {

                Status.LOADING -> showDialogLoading()

                Status.SUCCESS -> {
                    refreshRunningOrders()

                    goBack()
                }

                Status.ERROR -> showConfirmMessagDialog(it.message
                        ?: getString(R.string.poorConnectionPleaseTryAgain)) {
                    model.resendIssueInvoice()
                }
            }

        })
    }

    private fun refreshRunningOrders() {
        MainActivity.sendRefreshCurrentOrdersBoradCast(context)
    }


    override fun onClick(v: View?) {
        when (v) {
            btnSend -> {
                if (base64Image.isEmpty()) {
                    Toast.makeText(activity, getString(R.string.please_upload_invoice_image), Toast.LENGTH_SHORT).show()
                    return
                }

                sendIssueInvoice()
            }
            uploadPhoto -> {
                try {
                    finalOpenPickupImageDialog(this@PutPriceFragment, requireActivity())
                } catch (e: SecurityException) {
                    Toast.makeText(activity, "Permission denied", Toast.LENGTH_SHORT).show()
                }

            }
            ivClose -> {
                goBack()
            }
        }
    }

    private fun goBack() {
        when (activity) {


            is MainActivity -> {
                (activity as MainActivity).removeFragment(this)
                refreshRunningOrders()
            }
            else -> {

                /*val activity = activity
                if (activity is OrderDetailsActivity) {
                    activity.refreshOrder()
                    activity.removeFragment(this)
                }*/
            }
        }
    }

    private fun sendIssueInvoice() {
        try {
            if (!etPrice.text.toString().isDigitsOnly()) {
                doToast(requireContext(), getString(R.string.wrong_invoice_value))
                return
            }
            if (etPrice.text.toString().toFloat() < 0.0) {
                doToast(requireContext(), getString(R.string.wrong_invoice_value))
                return
            }
            if(etPrice.text.toString().toFloat()> 5000f){
                doToast(requireContext(), getString(R.string.order_price_exceed))
                return
            }
            issueInvoiceModel.invoicePrice = if (etPrice.text.isNotEmpty()) etPrice.text.toString().toFloat() else 0.0f
            issueInvoiceModel.invoicePicture = base64Image
            issueInvoiceModel.orderId = orderId
            model.sendIssueInvoice(issueInvoiceModel)

        } catch (ex: NumberFormatException) {
            ex.printStackTrace()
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
            REQUEST_EXTERNAL_STORE -> {
                if (grantResults.isNotEmpty()
                        && grantResults[0] == PackageManager.PERMISSION_GRANTED)
                    askForCameraPermissionInFragment(requireActivity(), this@PutPriceFragment)
            }
            REQUEST_CAMERA_PERMISSION -> {
                if (grantResults.isNotEmpty()
                        && grantResults[0] == PackageManager.PERMISSION_GRANTED)
                    EasyImage.openCameraForImage(this@PutPriceFragment, 0)
            }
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
                        else -> {
                        }/*(activity as OrderDetailsActivity).removeFragment(this)*/
                    }
                }
                true
            } else false
        }
    }

    companion object {
        @JvmStatic
        fun newInstance(orderId: String) =
                PutPriceFragment().apply {
                    arguments = Bundle().apply {
                        putString(ORDER_ID, orderId)
                    }
                }
    }


}
