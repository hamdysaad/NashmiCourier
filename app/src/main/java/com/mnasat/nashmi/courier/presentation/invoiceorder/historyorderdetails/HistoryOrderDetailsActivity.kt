package com.mnasat.nashmi.courier.presentation.invoiceorder.historyorderdetails

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DividerItemDecoration
import base.shgardi.basestructure.presentation.rate.RateOrderBottomSheetFragment
import base.shgardi.basestructure.presentation.rate.RateOrderListener
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityHistoryOrderDetailsBinding
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseActivity
import com.mnasat.nashmi.courier.presentation.photoviewer.PhotoViewActivity
import com.mnasat.nashmi.courier.presentation.utiles.PHOTO_URL
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

@AndroidEntryPoint
class HistoryOrderDetailsActivity : CourierAppBaseActivity<ActivityHistoryOrderDetailsBinding>() {

    private val viewModel: HistoryOrderDetailsViewModel by viewModels()
    private val productsAdapter = ProductsAdapter()

    override val layoutRes: Int
        get() = R.layout.activity_history_order_details

    override fun initUI(savedInstanceState: Bundle?) {

        val orderId = intent.getStringExtra(ORDER_ID_TAG)
        if (orderId == null) {
            toast(getString(R.string.anErrorOccured))
            finish()
            return
        }


        val itemDecoration = DividerItemDecoration(
            this,
            DividerItemDecoration.VERTICAL
        )
        binding.listProducts.apply {
            adapter = productsAdapter
            addItemDecoration(itemDecoration)
        }

        viewModel.getOrderDetails(orderId)
        observeOrder()
        handleClicks()
    }


    private fun observeOrder() {


        //Observe loading state
        lifecycleScope.launchWhenResumed {
            viewModel.state.map { it.isLoading }.distinctUntilChanged().collect {
                if (it)
                    showDialogLoading()
                else hideDialogLoading()
            }
        }

        //Observe error or data state
        lifecycleScope.launchWhenResumed {
            viewModel.state.collect {
                if (it.isError) {
                    toast(it.errorMessage)
                } else if (it.order != null) {
                    binding.order = it.order
                    binding.orderDetails = it.order.invoice
                    productsAdapter.submitList(it.order.products)
                }
            }
        }
    }


    //TODO pass listener to xml as discussed
    private fun handleClicks() {
        binding.toolbar.ivBackBlack.setOnClickListener {
            finish()
        }

        binding.viewScannedInvoice.setOnClickListener {
            startActivity(Intent(this, PhotoViewActivity::class.java).apply {
                putExtra(PHOTO_URL, binding.order?.invoice?.invoiceImage)
            })
        }


        val onRateUserClicked = View.OnClickListener {
            val unratedOrderModel = viewModel.prepareUnRatedOrderModel()
            if (unratedOrderModel != null) {
                RateOrderBottomSheetFragment.show(
                    supportFragmentManager,
                    true,
                    unratedOrderModel,
                    object : RateOrderListener {
                        override fun onOrderRated() {
                            super.onOrderRated()
                            viewModel.getOrderDetails(unratedOrderModel.orderId)
                        }
                    })
            } else toast(R.string.anErrorOccured.toString())
        }

        binding.btnRateUser.setOnClickListener(onRateUserClicked)
        binding.btnRateUser2.setOnClickListener(onRateUserClicked)
        binding.norating.setOnClickListener(onRateUserClicked)
    }

    companion object {

        private const val ORDER_ID_TAG = "orderId"

        fun start(context: Context, orderId: String) {
            context.startActivity(
                Intent(context, HistoryOrderDetailsActivity::class.java).apply {
                    putExtra(ORDER_ID_TAG, orderId)
                }
            )
        }

    }

}

