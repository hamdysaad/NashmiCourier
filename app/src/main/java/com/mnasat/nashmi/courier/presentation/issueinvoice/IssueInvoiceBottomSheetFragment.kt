package com.mnasat.nashmi.courier.presentation.issueinvoice

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Observer
import base.shgardi.basestructure.App_base.AppBaseActivity
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.utils.ImageHandlerSelection
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.LayoutPutPriceBinding
import com.mnasat.nashmi.courier.domain.models.requests.IssueInvoiceModel
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.MainActivityViewModel
import com.mnasat.nashmi.courier.presentation.models.OrderType
import com.mnasat.nashmi.courier.presentation.utiles.ClickUtills
import com.mnasat.nashmi.courier.presentation.utiles.ORDER_ID
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import kotlinx.android.synthetic.main.layout_put_price.*
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.ext.isFloat
import timber.log.Timber

//import pl.tajchert.nammu.Nammu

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
    var invoiceValue = 0.0f

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return LayoutPutPriceBinding.inflate(inflater).let {

            binding = it

            initImageHandler()


            orderId = arguments?.getString(ORDER_ID)

            if (orderId.isNullOrEmpty()) {
                showOrderNotFoundError()
                goBack()
            } else
                mainActivityViewModel.getDriverStates(orderId!!)


            observeOrderState()

            it.root
        }
    }

    private fun initImageHandler() {
        imageHandler = ImageHandlerSelection(this, binding.ivImage, onImageSelectedCallback = {
            base64Image = imageHandler?.getSelectedImageBase64() ?: ""
        })

    }

    private fun showOrderNotFoundError() {
        doToast(requireActivity(), getString(R.string.orderNotFound))
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dialog?.setCancelable(false)

        observePriceValue()

        btnSend?.setOnClickListener(this)
        uploadPhoto?.setOnClickListener(this)
        ivClose?.setOnClickListener(this)
    }

    private fun observePriceValue() {
        binding.etPrice.addTextChangedListener {
            try {
                if ((binding.etPrice.text?.toString()?.toFloat() ?: 0.0f) > 2000) {
                    binding.etPrice.error = getString(R.string.order_price_exceed)
                }
            } catch (e: Exception) {

            }
        }
    }


    private fun observeOrderState() {
        mainActivityViewModel.mLDDriverStateResponse.observe(
            viewLifecycleOwner,
            { orderStateResponse ->

                if (orderStateResponse?.driverOrderResponse != null) {

                    model.orderModelDriverOrderResponse = orderStateResponse.driverOrderResponse

                    if (orderStateResponse.driverOrderResponse?.driverStatuesOrder?.deliveryFeeAfterDiscount != orderStateResponse.driverOrderResponse?.driverStatuesOrder?.deliveryFee) {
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

                    if (base64Image.isEmpty() && !isOrderPackage()) {
                        Toast.makeText(
                            activity,
                            getString(R.string.please_upload_invoice_image),
                            Toast.LENGTH_SHORT
                        ).show()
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

    override fun onStop() {
        invoiceValue = if (etPrice.text.isNotEmpty()) etPrice.text.toString().toFloat() else 0.0f
        super.onStop()
    }

    override fun onDestroy() {
        Timber.e("TestingPrice ${ model.orderModelDriverOrderResponse?.driverStatuesOrder?.price}")
        if (isOrderPackage() && model.orderModelDriverOrderResponse?.driverStatuesOrder?.price == -1.0) {
            issueInvoiceModel.invoicePrice = invoiceValue
            issueInvoiceModel.invoicePicture = base64Image
            issueInvoiceModel.orderId = orderId
            invokeIssueInvoice(false)
        }
        super.onDestroy()
    }

    private fun isOrderPackage() =
        model.orderModelDriverOrderResponse?.driverStatuesOrder?.orderType == OrderType.PACKAGE.toString()

    private fun goBack() {
        activity?.onBackPressed()
    }

    private fun sendIssueInvoice() {
        try {
            if (!isOrderPackage()) {
                if (etPrice.text.isNullOrEmpty() || !etPrice.text.toString().isFloat()) {
                    doToast(requireContext(), getString(R.string.wrong_invoice_value))
                    return
                }
                if (etPrice.text.toString().toFloat() < 0.0) {
                    doToast(requireContext(), getString(R.string.wrong_invoice_value))
                    return
                }

                if (etPrice.text.toString().toFloat() > 2000f) {
                    doToast(requireContext(), getString(R.string.order_price_exceed))
                    return
                }
                issueInvoiceModel.invoicePrice =
                    if (etPrice.text.isNotEmpty()) etPrice.text.toString().toFloat() else 0.0f


            }
            issueInvoiceModel.invoicePicture = base64Image
            issueInvoiceModel.orderId = orderId

            invokeIssueInvoice(true)

        } catch (ex: NumberFormatException) {
            ex.printStackTrace()
            doToast(requireContext(), getString(R.string.wrong_invoice_value))
        }
    }

    private fun invokeIssueInvoice(shouldBackAfter: Boolean) {
        model.sendIssueInvoice(issueInvoiceModel).observe(requireActivity(), Observer {

            hideDialogLoading()

            when (it.status) {

                Status.LOADING -> showDialogLoading()

                Status.SUCCESS -> {
                    model.orderModelDriverOrderResponse?.driverStatuesOrder?.price =
                        invoiceValue.toDouble()
                    refreshRunningOrders()
                    if (shouldBackAfter)
                        goBack()
                }

                else -> requireActivity().let { it1 ->
                    doToast(it1, it.message ?: getString(R.string.anErrorOccured))
                    goBack()
                }
            }

        })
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
            bottomSheetDialogFragment.show(
                fragmentManager,
                IssueInvoiceBottomSheetFragment.javaClass.simpleName
            )
        }
    }
}