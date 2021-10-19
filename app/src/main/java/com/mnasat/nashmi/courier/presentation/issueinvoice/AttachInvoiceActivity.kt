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
import com.mnasat.nashmi.courier.presentation.utiles.ARG_ISSUE_INVOICE
import com.mnasat.nashmi.courier.presentation.utiles.ORDER_DETAILS
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import org.koin.androidx.viewmodel.ext.android.viewModel

class AttachInvoiceActivity : CourierAppBaseActivity<ActivityAttachInvoiceBinding>() {

    var issueInvoiceModel: AttachInvoiceModel? = null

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
        issueInvoiceModel = AttachInvoiceModel.toModel(intent.getStringExtra(ORDER_DETAILS))
    }

    private fun invokeIssueInvoice() {
        issueInvoiceModel?.let {

            viewModel.sendIssueInvoice(it).observe(this, {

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
                putExtra(ARG_ISSUE_INVOICE, model.toString())
            })
        }

        fun startTest(context: Context?) {
            context?.startActivity(Intent(context, AttachInvoiceActivity::class.java))
        }
    }
}