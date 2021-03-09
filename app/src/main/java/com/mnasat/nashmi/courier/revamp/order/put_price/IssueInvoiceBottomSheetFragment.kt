package com.mnasat.nashmi.courier.revamp.order.put_price

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.core.text.isDigitsOnly
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Observer
import base.shgardi.basestructure.App_base.AppBaseActivity
import base.shgardi.basestructure.data_layer.Status
import com.esafirm.imagepicker.features.ImagePicker
import com.esafirm.imagepicker.features.ReturnMode
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.jakewharton.rxbinding.widget.RxTextView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.LayoutPutPriceBinding
import com.mnasat.nashmi.courier.model.issue_invoice.IssueInvoiceModel
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivityViewModel
import com.mnasat.nashmi.courier.utilis.*
import kotlinx.android.synthetic.main.layout_put_price.*
import org.koin.androidx.viewmodel.ext.android.viewModel
import pl.tajchert.nammu.Nammu

class IssueInvoiceBottomSheetFragment() : BottomSheetDialogFragment(), View.OnClickListener {


    private var imageHandler: ImageHandlerSelection? = null
    private lateinit var binding: LayoutPutPriceBinding

    private var baseActivity: AppBaseActivity<*>? = null

    private var orderId: String? = null
    internal var context: Context? = null
    private val model: IssueInvoiceViewModel by viewModel()
    var issueInvoiceModel = IssueInvoiceModel()
    var base64Image: String = ""
    val mainActivityViewModel: MainActivityViewModel by viewModel()
    var v: View? = null


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return LayoutPutPriceBinding.inflate(inflater).let {


            binding = it

            Nammu.init(activity)
            askForWriteToExternalStoragePermission(requireActivity())

            orderId = arguments?.getString(ORDER_ID)

            if (orderId.isNullOrEmpty()) {
                showOrderNotFoundError()
                goBack()
            } else
                mainActivityViewModel.getDriverStates(orderId!!)


            initImageHandler()


            observeOrderState()


            it.root
        }
    }

    private fun initImageHandler() {
        imageHandler = ImageHandlerSelection(this, binding.ivImage, onImageSelectedCallback = {
            base64Image = imageHandler?.getSelectedImageBase64()!!

        })

    }

    private fun showOrderNotFoundError() {
        doToast(requireActivity(), getString(R.string.orderNotFound))
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dialog?.setCancelable(false)

        btnSend?.setOnClickListener(this)
        uploadPhoto?.setOnClickListener(this)
        ivClose?.setOnClickListener(this)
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
    }

    private fun showDialogLoading() {
        baseActivity?.showDialogLoading()
    }

    private fun hideDialogLoading() {
        baseActivity?.hideDialogLoading()
    }

    private fun refreshRunningOrders() {
        MainActivity.sendRefreshCurrentOrdersBoradCast(context)
    }


    override fun onClick(v: View?) {

        ClickUtills.canClick {
            when (v) {
                btnSend -> {

                    if (base64Image.isEmpty()) {
                        Toast.makeText(activity, getString(R.string.please_upload_invoice_image), Toast.LENGTH_SHORT).show()
                        return@canClick
                    }

                    sendIssueInvoice()

                }
                uploadPhoto -> {

                    imageHandler?.openPickupImageDialog()
                }
                ivClose -> {
                    goBack()
                }
            }
        }


    }

    private fun goBack() {
        activity?.onBackPressed()
    }

    private fun sendIssueInvoice() {
        try {
            if (etPrice.text.isNullOrEmpty()  ||  !etPrice.text.toString().isDigitsOnly()) {
                doToast(requireContext(), getString(R.string.wrong_invoice_value))
                return
            }
            if (etPrice.text.toString().toFloat() < 0.0) {
                doToast(requireContext(), getString(R.string.wrong_invoice_value))
                return
            }
            issueInvoiceModel.invoicePrice = if (etPrice.text.isNotEmpty()) etPrice.text.toString().toFloat() else 0.0f
            issueInvoiceModel.invoicePicture = base64Image
            issueInvoiceModel.orderId = orderId

            model.sendIssueInvoice(issueInvoiceModel).observe(viewLifecycleOwner, Observer {

                hideDialogLoading()

                when (it.status) {

                    Status.LOADING -> showDialogLoading()

                    Status.SUCCESS -> {
                        refreshRunningOrders()
                        goBack()
                    }

                    else -> requireActivity().let { it1 ->
                        doToast(it1, it.message ?: getString(R.string.anErrorOccured))
                        goBack()
                    }
                }

            })

        } catch (ex: NumberFormatException) {
            ex.printStackTrace()
            doToast(requireContext(), getString(R.string.wrong_invoice_value))
        }
    }


    override fun onAttach(context: Context) {
        super.onAttach(context)

        if (context is AppBaseActivity<*>)
            this.baseActivity = context
    }

    companion object {


        fun openIssueInvoiceBottomSheet(fragmentManager: FragmentManager, orderId: String?) {

            val bottomSheetDialogFragment = IssueInvoiceBottomSheetFragment()

            bottomSheetDialogFragment.arguments = bundleOf(ORDER_ID to orderId)
            bottomSheetDialogFragment.show(fragmentManager, IssueInvoiceBottomSheetFragment.javaClass.simpleName)
        }
    }
}