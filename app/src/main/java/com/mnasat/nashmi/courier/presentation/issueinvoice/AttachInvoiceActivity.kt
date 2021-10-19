package com.mnasat.nashmi.courier.presentation.issueinvoice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.result.ActivityResultLauncher
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityAttachInvoiceBinding
import com.mnasat.nashmi.courier.domain.models.requests.IssueInvoiceModel
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseActivity
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.utiles.ORDER_DETAILS
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import org.koin.androidx.viewmodel.ext.android.viewModel

class AttachInvoiceActivity : CourierAppBaseActivity<ActivityAttachInvoiceBinding>() {

    var orderModel: OrderModel? = null

    var issueInvoiceModel = IssueInvoiceModel()

    val viewModel by viewModel<IssueInvoiceViewModel>()

    override val layoutRes: Int
        get() = R.layout.activity_attach_invoice

    override fun initUI(savedInstanceState: Bundle?) {

        getPassedArgs()

        addListeners()

        addObservers()
    }

    private fun addObservers() {

    }

    private fun addListeners() {

        binding?.btnSend?.setOnClickListener {

            prepareInvoiceModel()

            invokeIssueInvoice()
        }

        binding?.cancel?.setOnClickListener {
            finish()
        }
    }

    private fun prepareInvoiceModel() {

    }

    private fun getPassedArgs() {
        orderModel = OrderModel.toOrderModel(intent.getStringExtra(ORDER_DETAILS))
    }

    private fun invokeIssueInvoice() {

        viewModel.sendIssueInvoice(issueInvoiceModel).observe(this, {

            hideDialogLoading()

            when (it.status) {

                Status.LOADING -> showDialogLoading()

                Status.SUCCESS -> {
                    confirmAndBack()
                }

                else -> {
                    doToast(this, it.message ?: getString(R.string.anErrorOccured))
                    finish()
                }
            }

        })
    }

    private fun confirmAndBack() {
        setResult(RESULT_OK, intent)
        finish()
    }

    companion object {


        fun startForResult(
            startForResult: ActivityResultLauncher<Intent>?,
            context: Context?,
            orderModel: OrderModel?
        ) {
            startForResult?.launch(Intent(context, AttachInvoiceActivity::class.java).apply {
                putExtra(ORDER_DETAILS, orderModel.toString())
            })
        }

        fun startTest(
            context: Context?,
        ) {
            context?.startActivity(Intent(context, AttachInvoiceActivity::class.java))
        }
    }
}