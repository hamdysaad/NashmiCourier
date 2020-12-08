package com.mnasat.nashmi.courier.newInvoice

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.utilis.IS_RUNNING
import com.mnasat.nashmi.courier.utilis.ORDER_ID
import org.koin.androidx.viewmodel.ext.android.viewModel
import timber.log.Timber

class NewInvoiceActivity : AppCompatActivity() {

    val viewModel: NewInvoiceViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_new_invoice)

        val orderId = intent?.getStringExtra(ORDER_ID)
        val isRunning = intent?.getBooleanExtra(IS_RUNNING, false)

        viewModel.getOrderDetails.value = Pair(orderId ?: "", isRunning ?: false)

        viewModel.orderDetails.observe(this@NewInvoiceActivity, Observer {
            when (it.status) {
                Status.SUCCESS -> {
                    Timber.e("orderDetails status SUCCESSSSSSS ${it.data?.response?.order?.orderNumber}")

                }
                else -> {
                    Timber.e("orderDetails status ${it.status}")
                }
            }
        })

    }
}