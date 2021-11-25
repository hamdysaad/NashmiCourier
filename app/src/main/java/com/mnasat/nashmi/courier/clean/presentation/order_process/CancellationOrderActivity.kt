package com.mnasat.nashmi.courier.clean.presentation.order_process

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.huawei.map_handler.*
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityCancelOrderBinding
import com.mnasat.nashmi.courier.databinding.ActivityFinalOrderProcessBinding
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseActivity
import com.mnasat.nashmi.courier.presentation.cancelorder.CancellationReasonAdapter
import com.mnasat.nashmi.courier.presentation.models.*
import com.mnasat.nashmi.courier.presentation.utiles.*
import kotlinx.android.synthetic.main.activity_cancel_order.*
import kotlinx.android.synthetic.main.activity_cancel_order.btn_cancel_dialog_reasons
import kotlinx.android.synthetic.main.activity_cancel_order.rv_reasons_cancel_order
import kotlinx.android.synthetic.main.dialog_cancel_order.*
import kotlinx.coroutines.flow.collectLatest
import org.koin.androidx.viewmodel.ext.android.viewModel
import java.util.*

class CancellationOrderActivity : CourierAppBaseActivity<ActivityCancelOrderBinding>(),
    CancellationReasonAdapter.OrderCancelReasonClickListener {

    private val orderProcessViewModel by viewModel<NewOrderProcessViewModel>()
    private var reasons: MutableList<OrderCancelReason> = mutableListOf()
    private lateinit var selectedReason: OrderCancelReason
    private lateinit var mAdapter: CancellationReasonAdapter
    private lateinit var orderId: String


    @RequiresApi(Build.VERSION_CODES.M)
    override fun initUI(savedInstanceState: Bundle?) {
        orderId = intent.extras?.getString(EXTRA_ORDER_ID) ?: ""
        val orderType = intent.extras?.getInt(EXTRA_ORDER_TYPE)
        val orderStatues = intent.extras?.getInt(EXTRA_ORDER_STATUES)
        orderProcessViewModel.getOrderCancellationReasons(orderType ?: 0, orderStatues ?: 0)
        addObserve()
        collectChannelEvents()
        val window = this.window
        window.statusBarColor = ContextCompat.getColor(this, R.color.white_smoke2)
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR


        btn_cancel_dialog_reasons.setOnClickListener {
            finish()
        }

        btn_confirm_cancel_order.setOnClickListener {
            if (selectedReason.id == 3) {
                if (mAdapter.getExtra().isNullOrEmpty()) {
                    doToast(this, getString(R.string.please_add_extra_reason))
                    return@setOnClickListener
                }
                orderProcessViewModel.cancelOrderBySocket(
                    mAdapter.getExtra(),
                    selectedReason,
                    orderId
                )
            } else
                orderProcessViewModel.cancelOrderBySocket(null, selectedReason, orderId)
        }
    }


    private fun addObserve() {
        orderProcessViewModel.cancelOrderReasonLiveData.observe(this, {
            when (it.status) {
                Status.SUCCESS -> {
                    reasons = it.data!!
                    bindData(reasons)
                }
                Status.ERROR -> {
                }
            }
        })

    }

    private fun collectChannelEvents() {

        lifecycleScope.launchWhenStarted {

            orderProcessViewModel.channel.collectLatest { event ->
                when (event) {
                    NewOrderProcessViewModel.OrderProcessEvent.OrderFinished -> {
                        finish()
                    }

                    NewOrderProcessViewModel.OrderProcessEvent.OrderCanceled -> {
                        MainActivity.sendRefreshCurrentOrdersBoradCast(this@CancellationOrderActivity)
                        doToast(this@CancellationOrderActivity, getString(R.string.order_cancelled))
                        hideDialogLoading()
                        setResult(RESULT_OK)
                        finish()
                    }
                    is NewOrderProcessViewModel.OrderProcessEvent.HandleLoading -> {
                        if (event.isLoading) showDialogLoading() else hideDialogLoading()
                    }

                    is NewOrderProcessViewModel.OrderProcessEvent.SocketError->{
                        showErrorToast(this@CancellationOrderActivity,event.message,Toast.LENGTH_LONG)
                    }
                }
            }
        }
    }

    private fun bindData(data: MutableList<OrderCancelReason>) {
        rv_reasons_cancel_order.layoutManager =
            androidx.recyclerview.widget.LinearLayoutManager(this)
        mAdapter = CancellationReasonAdapter(this, data, this)
        rv_reasons_cancel_order.adapter = mAdapter
    }

    override val layoutRes: Int
        get() = R.layout.activity_cancel_order


    companion object {
        fun start(
            context: Context,
            activityResultLauncher: ActivityResultLauncher<Intent>,
            orderId: String?,
            orderType: Int,
            orderStatues: Int
        ) {
            activityResultLauncher.launch(
                Intent(context, CancellationOrderActivity::class.java).apply {
                    putExtra(EXTRA_ORDER_ID, orderId)
                    putExtra(EXTRA_ORDER_TYPE, orderType)
                    putExtra(EXTRA_ORDER_STATUES, orderStatues)
                }
            )
        }
    }

    override fun onReasonChecked(position: Int, isChecked: Boolean) {
        btn_confirm_cancel_order.isEnabled = true
        for (i in 0 until reasons.size) {
            reasons[i].isChecked = (i == position)
            selectedReason = reasons[position]
        }

        rv_reasons_cancel_order.post {
            mAdapter.notifyDataSetChanged()
        }
    }
}