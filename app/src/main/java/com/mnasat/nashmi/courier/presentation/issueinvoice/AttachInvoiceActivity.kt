package com.mnasat.nashmi.courier.presentation.issueinvoice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.result.ActivityResultLauncher
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityAttachInvoiceBinding
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseActivity
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.orders.orderprocess.OrderProcessViewModel
import com.mnasat.nashmi.courier.presentation.utiles.ORDER_DETAILS
import org.koin.androidx.viewmodel.ext.android.viewModel

class AttachInvoiceActivity : CourierAppBaseActivity<ActivityAttachInvoiceBinding>() {


    val viewModel by viewModel<OrderProcessViewModel>()

    override val layoutRes: Int
        get() = R.layout.activity_attach_invoice

    override fun initUI(savedInstanceState: Bundle?) {}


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