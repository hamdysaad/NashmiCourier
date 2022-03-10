package com.mnasat.nashmi.courier.presentation.invoiceorder.historyorderdetails

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DividerItemDecoration
import base.shgardi.basestructure.app_base.AppBaseActivity
import base.shgardi.basestructure.base.authentication.login.UserType
import base.shgardi.basestructure.presentation.rate.RateOrderBottomSheetFragment
import base.shgardi.basestructure.presentation.rate.UnratedOrderModel
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityHistoryOrderDetailsBinding
import com.mnasat.nashmi.courier.presentation.photoviewer.PhotoViewActivity
import com.mnasat.nashmi.courier.presentation.utiles.PHOTO_URL
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.koin.androidx.viewmodel.ext.android.viewModel
import timber.log.Timber


class HistoryOrderDetailsActivity : AppBaseActivity<ActivityHistoryOrderDetailsBinding>() {

    private val viewModel: HistoryOrderDetailsViewModel by viewModel()
    private val productsAdapter = ProductsAdapter()

    override val layoutRes: Int
        get() = R.layout.activity_history_order_details

    override fun initUI(savedInstanceState: Bundle?) {

        val orderId = intent.getStringExtra(ORDER_ID_TAG)
        if (orderId == null) {
            toast(getString(R.string.anErrorOccured))
            finish()
        }


        val itemDecoration = DividerItemDecoration(
            this,
            DividerItemDecoration.VERTICAL
        )
        binding?.listProducts?.apply {
            adapter = productsAdapter
            addItemDecoration(itemDecoration)
        }

        viewModel.getOrderDetails(orderId!!)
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
                    binding?.order = it.order
                    productsAdapter.submitList(it.order.products)
                }
            }
        }
    }


    //TODO pass listener to xml as discussed
    private fun handleClicks() {
        binding?.toolbar?.ivBackBlack?.setOnClickListener {
            finish()
        }

        binding?.viewScannedInvoice?.setOnClickListener {
            startActivity(Intent(this, PhotoViewActivity::class.java).apply {
                putExtra(PHOTO_URL, binding?.order?.invoice?.invoiceImage)
            })
        }

        //TODO this mapping should occur in VM
        val onRateUserClicked = View.OnClickListener {
            val orderState = viewModel.state.value
            val unratedOrderModel = UnratedOrderModel(
                orderId = orderState.order!!.orderId,
                orderNumber = orderState.order.orderNumber,
                orderType = orderState.order.orderType,
                raterUserType = UserType.DRIVER,
                user = UnratedOrderModel.User(
                    id = orderState.order.user.id,
                    userType = UserType.USER,
                    raterUserType = UserType.DRIVER,
                    name = orderState.order.user.name ?: "",
                    image = orderState.order.user.image
                )
            )


            val fragment =
                RateOrderBottomSheetFragment.show(supportFragmentManager, true, unratedOrderModel)

            Handler(Looper.getMainLooper()).postDelayed({
                Timber.i("handleClicks: setListener")
                fragment.dismissListener = {
                    viewModel.getOrderDetails(orderState.order.orderId) }
            }, 1000)
        }

        binding?.btnRateUser?.setOnClickListener(onRateUserClicked)
        binding?.btnRateUser2?.setOnClickListener(onRateUserClicked)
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