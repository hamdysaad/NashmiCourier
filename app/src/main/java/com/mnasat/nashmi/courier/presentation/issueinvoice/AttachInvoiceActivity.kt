package com.mnasat.nashmi.courier.presentation.issueinvoice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.viewModels
import androidx.core.graphics.drawable.toBitmap
import androidx.core.widget.doOnTextChanged
import androidx.lifecycle.lifecycleScope
import base.shgardi.basestructure.utils.ToastUtils
import com.bumptech.glide.Glide
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityAttachInvoiceBinding
import com.mnasat.nashmi.courier.domain.models.requests.IssueInvoiceModel
import com.mnasat.nashmi.courier.domain.usecases.orders.order_cancellation.OrderCancellationStatus
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseActivity
import com.mnasat.nashmi.courier.presentation.order_cancellation.OrderCancellationMessage
import com.mnasat.nashmi.courier.presentation.utiles.ARG_ISSUE_INVOICE
import com.mnasat.nashmi.courier.presentation.utiles.ARG_ORDER_ID
import com.mnasat.nashmi.courier.presentation.utiles.ClickUtills
import com.mnasat.nashmi.courier.presentation.utiles.OrderType
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import com.mnasat.nashmi.courier.presentation.utiles.encodeBitmapToBase64
import com.shgardi.imageselector.ImageHandlerSelection
import com.shgardi.network.Status
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class AttachInvoiceActivity : CourierAppBaseActivity<ActivityAttachInvoiceBinding>() {

    var issueInvoiceModel: AttachInvoiceModel? = null


    val viewModel by viewModels<IssueInvoiceViewModel>()

    private var imageHandler: ImageHandlerSelection? = null

    private var finalPicEncoded: String? = ""

    override val layoutRes: Int
        get() = R.layout.activity_attach_invoice

    var orderId: String? = null

    override fun initUI(savedInstanceState: Bundle?) {

        getPassedArgs()

        initImageHandler()

        addListeners()

        addObservers()

        updateUI()

        setIssuedInvoicePhoto()

        observeSocket()
        initOrderCancellationState()
    }

    private fun initOrderCancellationState() {
        lifecycleScope.launchWhenResumed {
            viewModel.orderCancellationState.collectLatest {
                if (it != null)
                    onOrderCancelled(it)
            }
        }
    }

    private fun onOrderCancelled(it: OrderCancellationStatus?) {
        showInfoMsgDialog(OrderCancellationMessage().getCancelMessage(it))
        finish()
    }

    private fun initImageHandler() {
        imageHandler =
            ImageHandlerSelection(this, binding.body.ivInvoicePhoto, onImageSelectedCallback = {
                issueInvoiceModel?.invoicePictureUrl = null
                issueInvoiceModel?.invoicePicture = it?.toBase64(quality = 3)
                    ?: ""
                prepareInvoiceModel()
                updateUI()
            })
    }

    private fun updateUI() {
        binding.model = issueInvoiceModel
    }

    private fun setIssuedInvoicePhoto() {
        issueInvoiceModel?.apply {
            if (!isInvoiceIssued)
                return

            if (invoicePictureUrl.isNullOrEmpty())
                return

            invoicePictureUrl?.let { url ->
                binding.body.ivInvoicePhoto.let { iv ->
                    Glide.with(this@AttachInvoiceActivity)
                        .load(getInvoicePictureFullUrl())
                        .into(iv)
                }
            }
        }
    }

    private fun addObservers() {
        viewModel.mLDDriverStateResponse.observe(this) { response ->
            when (response.status) {
                Status.LOADING -> showDialogLoading()
                Status.SUCCESS -> {
                    hideDialogLoading()
                    response?.data?.let { order ->
                        issueInvoiceModel = AttachInvoiceModel().apply {
                            orderType = order.orderType ?: OrderType.PACKAGE.type
                            orderId = order.id
                            orderNumber = order.orderNumber

                            isInvoiceIssued = order.price != -1.0

                            if (isInvoiceIssued) {
                                invoicePrice = order.price?.toFloat()
                                invoicePictureUrl = order.invoiceImageUrl
                            }

                        }
                        updateUI()
                        setIssuedInvoicePhoto()
                    }
                }
                else -> {
                    hideDialogLoading()
                    toast(response.getErrorMessage(this) ?: getString(R.string.anErrorOccured))
                    finish()
                }
            }
        }

    }

    private fun observeSocket() {
        viewModel.isPaidConfirmation.observe(this@AttachInvoiceActivity) {
            if (isSameOrder(it))
                finish()
        }
    }

    private fun addListeners() {

        binding.btnSend.setOnClickListener {
            ClickUtills.canClick {
                if (!validateData())
                    return@canClick

                prepareInvoiceModel()

                invokeIssueInvoice()
            }
        }


        binding.body?.etPrice?.apply {
            binding.btnSend?.apply {
                isEnabled = false
                alpha = 0.5f
            }

            this.doOnTextChanged { text, start, before, count ->
                binding.btnSend?.apply {
                    if (text.isNullOrEmpty()) {
                        isEnabled = false
                        alpha = 0.5f
                    } else {
                        isEnabled = true
                        alpha = 1f
                    }
                }
            }

        }

        binding.cancel.setOnClickListener {
            finish()
        }

        binding.body.ibUpload.setOnClickListener {
            imageHandler?.openPickupImageDialog()
        }
    }

    private fun validateData(): Boolean {
        issueInvoiceModel?.let {

            if (binding.body.etPrice.text.isNullOrEmpty()) {
                YoYo.with(Techniques.Shake).duration(500).playOn(binding.body.linearPrice)
                doToast(this, getString(R.string.enter_invoice_price))
                return false
            }

            if ((binding.body.etPrice.text.toString().toFloatOrNull() ?: 0f) > 2000f) {
                YoYo.with(Techniques.Shake).duration(500).playOn(binding.body.linearPrice)
                doToast(this, getString(R.string.order_price_exceed))
                return false
            }

            if (binding.body.etPrice.text.toString() == ".") {
                doToast(this, getString(R.string.invalid_value))
                return false
            }

            if (!it.hasUploadedPhoto()) {
                YoYo.with(Techniques.Shake).duration(500).playOn(binding.body.cardPhoto)
                doToast(this, getString(R.string.please_upload_invoice_image))
                return false
            }
        }

        return true
    }

    private fun prepareInvoiceModel() {
        issueInvoiceModel?.apply {
            binding.apply {
                invoicePrice = body.etPrice.text.toString().toFloatOrNull()
                if (isInvoiceIssued && invoicePicture == null) {
                    invoicePicture = binding.body.ivInvoicePhoto?.drawable?.toBitmap()?.let {
                        encodeBitmapToBase64(
                            it
                        )
                    }
                }
            }
        }
    }

    private fun getPassedArgs() {
        intent.getStringExtra(ARG_ISSUE_INVOICE)?.let {
            issueInvoiceModel = AttachInvoiceModel.toModel(it)
            orderId = issueInvoiceModel?.orderId
            return
        }

        intent.getStringExtra(ARG_ORDER_ID)?.let { orderId ->
            viewModel.getRunningOrderDetails(orderId)
            this.orderId = orderId
            showDialogLoading()
        }
    }

    private fun invokeIssueInvoice() {
        showDialogLoading()
        binding.body.ivInvoicePhoto.drawable?.toBitmap()?.let {
            finalPicEncoded = encodeBitmapToBase64(
                it
            )
        }
        issueInvoiceModel?.let {

            viewModel.sendIssueInvoice(IssueInvoiceModel().apply {
                orderId = it.orderId
                invoicePrice = it.invoicePrice
                invoicePicture = finalPicEncoded
            }).observe(this) {

                hideDialogLoading()

                when (it.status) {

                    Status.LOADING -> showDialogLoading()

                    Status.SUCCESS -> {
                        lifecycleScope.launch {
                            ToastUtils.showSuccessToast(
                                this@AttachInvoiceActivity,
                                getString(R.string.invoice_issued_successfully)
                            )
                            delay(1000)
                            confirmAndBack()
                        }

                    }

                    else -> {
                        ToastUtils.showErrorToast(
                            this,
                            it.message ?: getString(R.string.anErrorOccured)
                        )
                    }
                }

            }
        }
    }

    private fun confirmAndBack() {
        setResult(RESULT_OK, intent)
        finish()
    }

    companion object {


        fun startForResult(
            startForResult: ActivityResultLauncher<Intent>?,
            context: Context?,
            model: AttachInvoiceModel?
        ) {
            startForResult?.launch(Intent(context, AttachInvoiceActivity::class.java).apply {
                putExtra(ARG_ISSUE_INVOICE, model?.toString())
            })
        }

        fun startForResult(
            startForResult: ActivityResultLauncher<Intent>?,
            context: Context?,
            orderId: String?
        ) {
            startForResult?.launch(Intent(context, AttachInvoiceActivity::class.java).apply {
                putExtra(ARG_ORDER_ID, orderId)
            })
        }

        fun startTest(context: Context?) {
            context?.startActivity(Intent(context, AttachInvoiceActivity::class.java))
        }
    }

    fun isSameOrder(id: String?) = id == orderId
}