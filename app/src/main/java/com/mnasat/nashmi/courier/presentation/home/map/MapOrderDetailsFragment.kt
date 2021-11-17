package com.mnasat.nashmi.courier.presentation.home.map

import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import androidx.lifecycle.Observer
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.orderdetails.OrderDetailsViewModel
import com.mnasat.nashmi.courier.presentation.utiles.*
import org.koin.androidx.viewmodel.ext.android.viewModel
import timber.log.Timber

class MapOrderDetailsFragment : MapHomeFragment() {

    var deliveryFeeFromOrderQueue: Double? = null
    val orderDetailsViewModel: OrderDetailsViewModel by viewModel()

    private var cTimer: CountDownTimer? = null

    override val layoutRes: Int
        get() = R.layout.fragment_home

    override fun initUI(savedInstanceState: Bundle?) {
        super.initUI(savedInstanceState)
        addObservers()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        checkOrderFromQueue()

        Timber.e("onViewCreated ")
        cTimer = object : CountDownTimer(15000, 1000) {

            override fun onTick(millisUntilFinished: Long) {

            }

            override fun onFinish() {
                try {
                    requireActivity().onBackPressed()
                } catch (ex: Exception) {
                    ex.printStackTrace()
                }

            }

        }.start()
    }

    override fun onDestroyView() {
        try {
            cTimer?.cancel()
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
        Timber.e("onDestroyView")
        super.onDestroyView()
    }

    override fun onResume() {
        super.onResume()
        (activity as MainActivity).setToolbarTitle(
                model.orderModel?.orderNumber ?: "",
                18f
        )
    }

    private fun checkOrderFromQueue() {

        val orderId = arguments?.getString(ORDER_ID_LIST_QUEUE)
        deliveryFeeFromOrderQueue = arguments?.getDouble(DELIVERY_FEE_ORDER_INTEGRATION)
        isFromQueue = arguments?.getBoolean(ORDER_IS_FROM_QUEUE) ?: false



        if (orderId == null) {
            showOrderNotFoundError()
            return
        }

        orderDetailsViewModel.fetchOrder(orderId)

    }

    fun addObservers() {


        orderDetailsViewModel.orderDetailsRes.observe(viewLifecycleOwner, Observer {

            it ?: return@Observer

            hideDialogLoading()

            when (it.status) {

                Status.LOADING -> {
                    showDialogLoading()
                }

                Status.SUCCESS -> {
                    model.orderModel = it.data
                    (activity as MainActivity).setToolbarTitle(
                            orderDetailsViewModel.getOrderModel()?.orderNumber ?: "",
                            18f
                    )
                    model.orderModel?.items?.forEach {
                        it.itemDetailsModel = Parser.parseItemDetails(
                                it.itemDetail
                                        ?: ""
                        )
                    }
                    if (it.data?.orderType == OrderType.INTEGRATION.type) {
                        model.orderModel?.deliveryFee = deliveryFeeFromOrderQueue
                        it.data?.deliveryFee = deliveryFeeFromOrderQueue
                    }
//                    showSuccessMsgDialog("success")
                    addOrderDetailsPandelView(it.data)
                }

                else -> {
                    showErrorMsgDialog(it.message)
                }
            }
        })
    }

    override fun observeOrderReceive() {}

    override fun navigateToOrderProcess(orderId: String?) {
        val activity = activity
        if (activity is MainActivity) {
            activity.navController?.popBackStack()
            activity.navigateToOrderProcessFragment(orderId)
            dismissWithoutNavigation()
        }
    }

    override fun navigateToOrderPanel() {

        super.navigateToOrderPanel()

        val activity = activity
        if (activity is MainActivity) {
            activity.onBackPressed()
        }

    }

}
