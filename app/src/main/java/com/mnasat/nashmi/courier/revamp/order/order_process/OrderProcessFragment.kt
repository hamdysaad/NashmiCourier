package com.mnasat.nashmi.courier.revamp.order.order_process


import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.ColorRes
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.navigation.Navigation
import androidx.recyclerview.widget.LinearLayoutManager
import base.shgardi.basestructure.data_layer.Status
import com.appizona.yehiahd.fastsave.FastSave
import com.bumptech.glide.Glide
import com.example.easywaylocation.EasyWayLocation
import com.example.easywaylocation.EasyWayLocation.LOCATION_SETTING_REQUEST_CODE
import com.example.easywaylocation.Listener
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.PaymentType
import com.mnasat.nashmi.courier.data.multipleInvoices
import com.mnasat.nashmi.courier.databinding.FragmentOrderProcessBinding
import com.mnasat.nashmi.courier.model.OrderCancelReason
import com.mnasat.nashmi.courier.model.cancel_order.CancelOrderModel
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Item
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.User
import com.mnasat.nashmi.courier.model.rate.RateInfo
import com.mnasat.nashmi.courier.model.rate.RateUserModel
import com.mnasat.nashmi.courier.model.send_driver_location.Location
import com.mnasat.nashmi.courier.model.send_driver_location.SendDriverLocationModel
import com.mnasat.nashmi.courier.model.update_order_status.UpdateOrderStatusModel
import com.mnasat.nashmi.courier.repo.repo.NetworkConstants
import com.mnasat.nashmi.courier.revamp.base_integration.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.revamp.order.*
import com.mnasat.nashmi.courier.revamp.order.order_step_view.StepViewHandler
import com.mnasat.nashmi.courier.revamp.order.order_type.IOrderTypeView
import com.mnasat.nashmi.courier.service.signalr.SignalRService
import com.mnasat.nashmi.courier.socket.UPDATE_DRIVER_LOCATION
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.order_details.OrderDetailsActivity
import com.mnasat.nashmi.courier.ui.dialogs.ChangeDriverStatusCustomDialog
import com.mnasat.nashmi.courier.ui.dialogs.ClientWalletInfoDialog
import com.mnasat.nashmi.courier.ui.dialogs.InfoDialog
import com.mnasat.nashmi.courier.ui.dialogs.OrderAlertConfirmOrderDialog
import com.mnasat.nashmi.courier.ui.dialogs.cancel_order.CancelOrderDialog
import com.mnasat.nashmi.courier.ui.dialogs.rate.RateDialog
import com.mnasat.nashmi.courier.revamp.order.put_price.PutPriceFragment
import com.mnasat.nashmi.courier.utilis.*
import com.mnasat.nashmi.courier.utilis.PermissionsUtils.hasLocationPermissions
import io.sentry.core.Sentry
import kotlinx.android.synthetic.main.fragment_order_process.*
import kotlinx.android.synthetic.main.layout_order_is_ready.*
import kotlinx.android.synthetic.main.layout_order_paid_wallet_process_status.*
import kotlinx.android.synthetic.main.layout_order_paid_wallet_process_status.view.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import org.koin.androidx.viewmodel.ext.android.viewModel
import timber.log.Timber
import kotlin.coroutines.CoroutineContext

const val ORDER_PRICE = "-1.0"
const val DELIVERY_FEE = "0.0"
const val NO_EXTRA_PRODUCT_ON_ROAD = "0.0"
const val DRAW_DIRECTION_DELAY_TIME = 1000L
const val CURRENT_LOCATION_MARKER = 1
const val PICKUP_LOCATION_MARKER = 2
const val DROP_OFF_LOCATION_MARKER = 3
const val EXTRA_FEES = "3"
const val ORDER_PACKAGE = "2"
const val NORMAL_ORDER = "1"
const val SPECIAL_ORDER = "4"
const val COMPLETE_ORDER = 6
const val FINISH = 4

class OrderProcessFragment : CourierAppBaseAFragment<FragmentOrderProcessBinding>()
        , OnMapReadyCallback
        , Listener
        , ChangeDriverStatusCustomDialog.ChangeStatusListener
        , CoroutineScope
        , View.OnClickListener
        , GoogleMap.OnInfoWindowClickListener
        , OrderDetailsAdapter.OnItemClickListener {


    /*------START ORDER STATE OBJECTS */

    /*Order Acceptance*/
    val orderAcceptanceViewHandler = object : StepViewHandler {
        override fun update(order: OrderModel?) {
            Timber.e("orderstatus ${order?.orderStatus}")
            doToast(requireContext(), "order accepted status")



            changeStatusBtnBahavoir = object : IChangeStatusBtnBahavoir {
                override fun onClick() {
                    orderProcessViewModel.changeState()
                }
            }
        }
    }


    /*Order Pickup 4*/
    val orderPickupViewHandler = object : StepViewHandler {
        override fun update(order: OrderModel?) {
            Timber.e("orderstatus ${order?.orderStatus}")
            doToast(requireContext(), "order picked up status")

            showIssueInvoiceBtn(order)
            if (order?.isDelivered == true) {
                OrderAlertConfirmOrderDialog(requireContext()).showDialog()
            } else if (order?.isPaid == true) {
                when (order.paymentType) {
                    PaymentType.NWallet -> includeOrderPayWalletStatus.tvPaymentType.text = getString(R.string.client_pay_online_with_wallet)
                    else -> includeOrderPayWalletStatus.tvPaymentType.text = getString(R.string.client_pay_online_with_bank)
                }
                ClientWalletInfoDialog(requireContext()).showDialog()
            }

            changeStatusBtnBahavoir = object : IChangeStatusBtnBahavoir {
                override fun onClick() {

                    when (order?.orderType) {
                        OrderType.NORMAL.type, OrderType.GROCERY.type, OrderType.PHARMACY.type -> {
                            // todo check if invoice is needed and already issued or not and do toast
                            if ((order.price?: 0.0) >  0.0)
                                defaultChangeStatusBtnBahavoir?.onClick()
                            else
                                (activity as MainActivity).addFragmentWithMargin(PutPriceFragment.newInstance())
                        }
                    }
                }

            }
        }
    }

    /*Order Delivering 5*/
    val orderDeliveringViewHandler = object : StepViewHandler {
        override fun update(order: OrderModel?) {
            Timber.e("orderstatus ${order?.orderStatus}")

            doToast(requireContext(), "order on delivering status")

            changeStatusBtnBahavoir = object : IChangeStatusBtnBahavoir {
                override fun onClick() {

                    val  isCash = when (orderPaymentType) {
                        PaymentType.Cash -> true
                        else -> false
                    }

                    if ( order?.isPaid == false) {
                        doToast(requireContext() , "Ask user to pay invoice")
//                        OrderAlertConfirmOrderDialog(requireContext()).showDialog()
                        return
                    }

                    if ( order?.isDelivered == false) {
                        OrderAlertConfirmOrderDialog(requireContext()).showDialog()
                        return
                    }

                    getCurrentLocation {

                        if (isLatLngEmptyOrNull(LatLng(order?.dropOffLocation?.latitude
                                        ?: 0.0, order?.dropOffLocation?.longitude ?: 0.0))
                                || isLatLngEmptyOrNull(LatLng(order?.dropOffLocation?.latitude
                                        ?: 0.0, order?.dropOffLocation?.longitude ?: 0.0))
                                || isLatLngEmptyOrNull(LatLng(it.latitude, it.longitude)))
                            return@getCurrentLocation


                        if (!isDriverInRange(it.latitude, it.longitude, order?.dropOffLocation?.latitude, order?.dropOffLocation?.longitude)) {
                            doToast(requireActivity(), getString(R.string.change_status_customer))
                        } else
                            defaultChangeStatusBtnBahavoir?.onClick()
                    }
                }
            }
        }
    }

    /*Order Delivering*/
    val orderDeliveredViewHandler = object : StepViewHandler {
        override fun update(order: OrderModel?) {


            Timber.e("orderstatus ${order?.orderStatus}")

            doToast(requireContext(), "order finished status")

            orderProcessViewModel.finishOrder()

            showDialogRating(order)
        }
    }

    private fun showDialogRating(order: OrderModel?) {
        checkInternetConnection {

            val rateDialog = RateDialog()

            val username = order?.buyerInfo?.fullName

            val userProfileImage = order?.buyerInfo?.profilePictureUrl

            username?.let {
                userProfileImage?.let { it1 ->
                    rateDialog.showDialog(requireActivity(), it, it1, object : RateDialog.RateDialogListener {
                        override fun onSendRate(rateInfo: RateInfo) {
                            callRateUser(rateInfo)
                        }
                    })
                }
            }

        }
    }

    /*----------END ORDER STATE OBJECTS*/

    /*ORDER TYPES */


    /*NORMAL*/
    val orderNormalViewHandler = object : IOrderTypeView {
        override fun update(order: OrderModel?) {
            Timber.e("ordersType ${order?.orderType}")
        }

    }

    /*PACKAGE*/
    val orderPackageViewHandler = object : IOrderTypeView {
        override fun update(order: OrderModel?) {
            Timber.e("ordersType ${order?.orderType}")
            selectColorsBasedOnOrderType(R.drawable.order_process_international_orange_header, R.drawable.cornered__international_yellow)
            setStepsColors(R.color.international_orange)
        }

    }

    /*SERVE*/
    val orderServeViewHandler = object : IOrderTypeView {
        override fun update(order: OrderModel?) {
            Timber.e("ordersType ${order?.orderType}")
            setStepsColors(R.color.dark_pink)
            selectColorsBasedOnOrderType(R.drawable.order_process_dark_pink_header, R.drawable.cornered_darkpink)

            orderItemsContainer.background = ContextCompat.getDrawable(requireActivity(), R.drawable.order_process_dark_pink_header)
            btnOrderDetails.background = ContextCompat.getDrawable(requireActivity(), R.drawable.cornered_darkpink)
            setStepsColors(R.color.dark_pink)

            tv_on_way_to_client.text = requireContext().resources.getStringArray(R.array.arr_order_service_steps)[(order?.orderStatus
                    ?: OrderStateEnum.DriverAssigned.status) - 2].toString()
            btnChangeStatus.text = requireContext().resources.getStringArray(R.array.btn_arr_order_service_steps)[(order?.orderStatus
                    ?: OrderStateEnum.DriverAssigned.status) - 2].toString()
        }
    }

    /*SEARCH*/
    val orderSearchiewHandler = object : IOrderTypeView {
        override fun update(order: OrderModel?) {
            Timber.e("ordersType ${order?.orderType}")

            selectColorsBasedOnOrderType(R.drawable.order_process_selective_yellow_header, R.drawable.cornered_selective_yellow)
            setStepsColors(R.color.selective_yellow)
            step_view_order_process.state.stepsNumber(2).commit()
            ibIssueInvoice.visibility = View.INVISIBLE


            //change btn text
            tv_on_way_to_client.text = requireContext().resources.getStringArray(R.array.special_order_arr_order_steps)[(order?.orderStatus
                    ?: OrderStateEnum.DriverAssigned.status) - 2].toString()
            btnChangeStatus.text = requireContext().resources.getStringArray(R.array.special_btn_arr_order_steps)[(order?.orderStatus
                    ?: OrderStateEnum.DriverAssigned.status) - 2].toString()
        }

    }


    /*MERCHANT*/
    val orderMerchantViewHandler = object : IOrderTypeView {
        override fun update(order: OrderModel?) {
            Timber.e("ordersType ${order?.orderType}")
            includeOrderReady.visibility = View.VISIBLE
            setStepsColors(R.color.brightMaroon)
            selectColorsBasedOnOrderType(R.drawable.order_process_merchant_header, R.drawable.cornered_merchant)
            tvStoreReceivableOrderReady.text = if ((response?.order?.storeReceivables
                            ?: 0.0) > 0.0) response?.order?.storeReceivables?.toString() else "0"
            FastSave.getInstance().saveInt(IS_ISSUE_INVOICED, TRUE)

            //Set change btn text
            setChangeBtnTextBasedOnStatus(order)
        }

    }


    /*GROCERY*/
    val orderGroceryViewHandler = object : IOrderTypeView {
        override fun update(order: OrderModel?) {
            Timber.e("ordersType ${order?.orderType}")
            cv_info_process_order.visibility = View.VISIBLE
            cv_info_process_order.visibility = View.VISIBLE
            tv_info_process_order.text = getString(R.string.order_from_nearest_gorcery)
            selectColorsBasedOnOrderType(R.drawable.order_process_grocery_header, R.drawable.cornered_gorcery)
            setStepsColors(R.color.dark_slate_blue)

            //Set change btn text
            setChangeBtnTextBasedOnStatus(order)
        }

    }


    /*PHARMACY*/
    val orderPharamacyViewHandler = object : IOrderTypeView {
        override fun update(order: OrderModel?) {
            Timber.e("ordersType ${order?.orderType}")
            tv_info_process_order.text = getString(R.string.order_from_nearest_pharmacy)
            selectColorsBasedOnOrderType(R.drawable.order_process_pharmacy_header, R.drawable.cornered_pharmacy)
            setStepsColors(R.color.mountain_meadow)

            //Set change btn text
            setChangeBtnTextBasedOnStatus(order)
        }

    }


    val orderStepsMap = HashMap<OrderStateEnum, StepViewHandler>().apply {
        put(OrderStateEnum.DriverAssigned, orderAcceptanceViewHandler)
        put(OrderStateEnum.PICKUP, orderPickupViewHandler)
        put(OrderStateEnum.DELIVERING, orderDeliveringViewHandler)
        put(OrderStateEnum.DELIVERED, orderDeliveredViewHandler)
    }

    val orderTypesMap = HashMap<OrderType, IOrderTypeView>().apply {
        put(OrderType.NORMAL, orderNormalViewHandler)
        put(OrderType.PACKAGE, orderPackageViewHandler)
        put(OrderType.SERVE, orderServeViewHandler)
        put(OrderType.SEARCH, orderSearchiewHandler)
        put(OrderType.MERCHANT, orderMerchantViewHandler)
        put(OrderType.GROCERY, orderGroceryViewHandler)
        put(OrderType.PHARMACY, orderPharamacyViewHandler)
    }


    private fun selectColorsBasedOnOrderType(containerBgColor: Int, btnBgColor: Int) {
        orderItemsContainer.background = ContextCompat.getDrawable(requireActivity(), containerBgColor)
        btnOrderDetails.background = ContextCompat.getDrawable(requireActivity(), btnBgColor)
    }

    private fun setChangeBtnTextBasedOnStatus(order: OrderModel?) {
        tv_on_way_to_client.text = requireContext().resources.getStringArray(R.array.arr_order_steps)[(order?.orderStatus
                ?: OrderStateEnum.DriverAssigned.status) - 3].toString()
        btnChangeStatus.text = requireContext().resources.getStringArray(R.array.btn_arr_order_steps)[(order?.orderStatus
                ?: OrderStateEnum.DriverAssigned.status) - 3].toString()
    }


    var defaultChangeStatusBtnBahavoir: IChangeStatusBtnBahavoir? = object : IChangeStatusBtnBahavoir {
        override fun onClick() {

            val changeDriverStatusCustomDialog = ChangeDriverStatusCustomDialog()

            changeDriverStatusCustomDialog.showDialog(requireActivity(), object : ChangeDriverStatusCustomDialog.ChangeStatusListener {
                override fun changeStatus(id: Int) {
                    orderProcessViewModel.changeState()
                }

                override fun onUpdateOrderCanceled() {}
            })

        }
    }

    /*Change status btn behavoir*/
    var changeStatusBtnBahavoir: IChangeStatusBtnBahavoir? = defaultChangeStatusBtnBahavoir


    private fun callRateUser(rateInfo: RateInfo) {
        val rateUserModel = RateUserModel()
        rateUserModel.let {
            it.value = rateInfo.rate
            it.comment = rateInfo.notes
            it.orderId = orderId
            it.userId = userId

        }.apply {
            orderProcessViewModel.rateUser(rateUserModel)
        }

    }

    private fun initializeOrderProcessView(data: AbstractOrderStep?) {

        data?.orderModel?.let { initOrderItems(it) }

        data?.orderModel?.let { assignViews(it) }

        moveToNextStep(data)

    }

    private fun assignViews(order: OrderModel) {
        (activity as MainActivity).setFloatingButtonVisibility(false)
        (activity as MainActivity).showOrHideNotificationButton(true)
        (activity as MainActivity).setToolbarTitle(getString(R.string.app_name) + "#" + order?.orderNumber)
        binding.tvOrderCostDriverProcess.text = order?.finalTotal.toString().plus(" ").plus(getString(R.string.sar))

        (order.price
                ?: 0.0) + (order.deliveryFee ?: 0.0) + (response?.order?.extraFee
                ?: 0.0) + (order.extraStoreFee ?: 0.0)

        binding.tvLocationName.text = order.pickupLocationDetails
        binding.tvOrderNumberOrderProcess.text = "${getString(R.string.order_number)} ${order?.orderNumber}"
        binding.tvDriverNameProcessOrder.text = order.buyerInfo?.fullName

        if (!order.buyerInfo?.profilePictureUrl.isNullOrEmpty())
            Glide.with(requireContext()).load(identityURL.plus(order?.buyerInfo?.profilePictureUrl)).into(binding.ivSearchDriverLoading)

        if (order.isDelivered)
            showClientConfirmed()
        if (order.isPaid)
            showClientPaid()
    }

    private fun showClientConfirmed() {
        includeOrderPayWalletStatus.visibility = View.GONE
        tvClientConfirmOrder.visibility = View.VISIBLE
        cv_info_process_order.visibility = View.GONE
    }

    private fun showClientPaid() {
        if (cv_info_process_order.visibility == View.VISIBLE)
            cv_info_process_order.visibility = View.GONE

        includeOrderPayWalletStatus.visibility = View.VISIBLE
        cv_info_process_order.visibility = View.GONE
    }

    private fun initOrderItems(orderModel: OrderModel) {
        if (orderModel.items.isNullOrEmpty())
            return

        val orderItems: ArrayList<OrderItemModel> = ArrayList()
        val extraStoresItems: ArrayList<OrderItemModel> = ArrayList()

        for (i in 0 until (orderModel.items.size ?: 0)) {
            if (orderModel.items[i].isExtra == true)
                extraStoresItems.add(orderModel.items.get(i))
            else
                orderItems.add(orderModel.items[i])
        }
        initOrderDetailsList(orderItems, orderModel.orderType ?: OrderType.NORMAL.type)
        initExtraStoreOrderDetailsList(extraStoresItems)

    }

    private fun updateOrderStateView(it: AbstractOrderStep?) {
        Timber.e(it.toString())
        step_view_order_process.go((it?.getOrderStateEnum()?.status
                ?: OrderStateEnum.DriverAssigned.status) - 2, true)
        it?.updateView(orderStepsMap.get(it.getOrderStateEnum()), orderTypesMap[it.orderType])
    }

    private fun observeDriverStateLiveData() {

        orderProcessViewModel.initializeOrderRes.observe(viewLifecycleOwner, Observer {

            hideDialogLoading()

            when (it.status) {
                Status.LOADING -> showDialogLoading()
                Status.SUCCESS -> {
                    step_view_order_process.go((it.data?.getOrderStateEnum()?.status
                            ?: OrderStateEnum.DriverAssigned.status) - 2, true)
                    initializeOrderProcessView(it.data)
                    updateOrderStateView(it.data)
                }
                Status.ERROR -> showErrorMsgDialog(it.message)
            }
        })



        orderProcessViewModel.orderStateChanged.observe(viewLifecycleOwner, Observer {

            hideDialogLoading()

            when (it.status) {

                Status.LOADING -> showDialogLoading()

                Status.SUCCESS -> updateOrderStateView(it.data)

                else -> showConfirmMessagDialog(it.message
                        ?: getString(R.string.poorConnectionPleaseTryAgain)) {
                    orderProcessViewModel.resubmitChangeOrderStatus()
                }
            }
        })

        orderProcessViewModel.invoiceIssued.observe(viewLifecycleOwner, Observer {

            when (it.status) {
                Status.SUCCESS -> changeStatusBtnBahavoir = defaultChangeStatusBtnBahavoir
                else -> {}
            }

        })

        orderProcessViewModel.userOrderPaidConfirmation.observe(viewLifecycleOwner, Observer {
            try {

                if (it == true){
                    ClientWalletInfoDialog(requireContext()).showDialog()
                }
            } catch (e: Exception) {

            }
        })

        orderProcessViewModel.orderDeliveredConfirmation.observe(viewLifecycleOwner, Observer {
            try {
                if (it == true){
                    OrderAlertConfirmOrderDialog(requireContext()).showDialog()
                }
            } catch (e: Exception) { }
        })


        /* model.mLDDriverStateResponse.observe(viewLifecycleOwner, Observer {

             if (it == null) {
                 return@Observer
             }

             if (it.response == null) {
                 Toast.makeText(activity, getString(R.string.order_assigned_to_another_driver), Toast.LENGTH_SHORT).show()
                 FastSave.getInstance().deleteValue(ORDER_ID)
                 mListener?.onOrderProcessFragmentInteract()
                 return@Observer;
             }
             if (it.response != null) {

                 response = it.response
                 userData = it.response

                 if(it.response.order != null){
                     isDeliveredToCustomer = it.response.order.isDelivered
                     isPaid = it.response.order.isPaid
                     orderPaymentType = it.response.order.paymentType
                     isCash = when (orderPaymentType) {
                         PaymentType.Cash -> true
                         else -> false
                     }
                 }
                 orderItems.clear()
                 if (it.response.order != null && it.response.order.items != null) {
                     for (i in 0 until it.response.order.items.size) {
                         if (it.response.order.items[i].extra) {

                             extraStoresItems.add(it.response.order.items[i])
                         } else {

                             orderItems.add(it.response.order.items[i])
                         }
                     }
                     initOrderDetailsList(orderItems)
                     initExtraStoreOrderDetailsList(extraStoresItems)


                     if (it.response.user != null) {
                         if (it.response.user.fullName != null)
                             userName = it.response.user.fullName

                         if (it.response.user.profilePictureUrl != null)
                             userImage = it.response.user.profilePictureUrl

                     } else {
                         if (it.response.order.buyerInfo.fullName != null)
                             userName = it.response.order.buyerInfo.fullName

                         if (it.response.order.buyerInfo.profilePictureUrl != null)
                             userImage = it.response.order.buyerInfo.profilePictureUrl
                     }

                     if (response.order != null) {
                         cv_info_process_order.visibility = View.GONE
                         pickupItemLocation = LatLng(response.order.pickupLocation.latitude, response.order.pickupLocation.longitude)
                         dropOffItemLocation = LatLng(response.order.dropOffLocation.latitude, response.order.dropOffLocation.longitude)
                         extraStoreFee = response.order.extraStoreFee


                         if (response.order.buyerId != null)
                             userId = it.response.order.buyerId

                         if (response.order.orderType != null) {
                             orderType = response.order.orderType
                             when {
                                 response.order.orderType == EXTRA_FEES -> {
                                     orderItemsContainer.background = ContextCompat.getDrawable(requireActivity(), R.drawable.order_process_dark_pink_header)
                                     btnOrderDetails.background = ContextCompat.getDrawable(requireActivity(), R.drawable.cornered_darkpink)
                                     setStepsColors(R.color.dark_pink)
                                 }
                                 response.order.orderType == ORDER_PACKAGE -> {
                                     orderItemsContainer.background = ContextCompat.getDrawable(requireActivity(), R.drawable.order_process_international_orange_header)
                                     btnOrderDetails.background = ContextCompat.getDrawable(requireActivity(), R.drawable.cornered__international_yellow)
                                     setStepsColors(R.color.international_orange)
                                 }
                                 response.order.orderType == SPECIAL_ORDER -> {
                                     orderItemsContainer.background = ContextCompat.getDrawable(requireActivity(), R.drawable.order_process_selective_yellow_header)
                                     btnOrderDetails.background = ContextCompat.getDrawable(requireActivity(), R.drawable.cornered_selective_yellow)
                                     setSpecialOrderStepsColors(R.color.selective_yellow)
                                     ibIssueInvoice.visibility = View.INVISIBLE
                                 }
                                 response.order.orderType == OrderType.MERCHANT.toString() -> {
                                     orderItemsContainer.background = ContextCompat.getDrawable(requireActivity(), R.drawable.order_process_merchant_header)
                                     btnOrderDetails.background = ContextCompat.getDrawable(requireActivity(), R.drawable.cornered_merchant)
                                     setStepsColors(R.color.brightMaroon)
                                     includeOrderReady.visibility = View.VISIBLE
                                     tvStoreReceivableOrderReady.text = if (response.order.storeReceivables > 0) response.order.storeReceivables.toString() else "0"
                                     FastSave.getInstance().saveInt(IS_ISSUE_INVOICED, TRUE)
                                 }

                                 response.order.orderType == OrderType.GROCERY.toString() -> {
                                     cv_info_process_order.visibility = View.VISIBLE
                                     tv_info_process_order.text = getString(R.string.order_from_nearest_gorcery)
                                     orderItemsContainer.background = ContextCompat.getDrawable(requireActivity(), R.drawable.order_process_grocery_header)
                                     btnOrderDetails.background = ContextCompat.getDrawable(requireActivity(), R.drawable.cornered_gorcery)
                                     setStepsColors(R.color.dark_slate_blue)
                                 }
                                 response.order.orderType == OrderType.PHARMACY.toString() -> {
                                     cv_info_process_order.visibility = View.VISIBLE
                                     tv_info_process_order.text = getString(R.string.order_from_nearest_pharmacy)
                                     orderItemsContainer.background = ContextCompat.getDrawable(requireActivity(), R.drawable.order_process_pharmacy_header)
                                     btnOrderDetails.background = ContextCompat.getDrawable(requireActivity(), R.drawable.cornered_pharmacy)
                                     setStepsColors(R.color.mountain_meadow)
                                 }


                             }
                         }
                     }
                     status = it.response.order.orderStatus
                     if (status <= 2) {
                         finishOrder()
                         mListener?.onOrderProcessFragmentInteract()
                         return@Observer
                     }

                     orderId = it.response.order.id
                     if (orderId == null) {
                         orderId = FastSave.getInstance().getString(ORDER_ID, "")
                     }

                     orderPrice = ORDER_PRICE
                     deliveryFee = DELIVERY_FEE
                     if (it.response.order.extraFee != 0.0)
                         extraFee = it.response.order.extraFee
                     orderPrice = it.response.order.price.toString()
                     deliveryFee = it.response.order.deliveryFee.toString()


                     if (response.order.orderNumber != null) {
                         orderNumber = response.order.orderNumber
                         (activity as MainActivity).setToolbarTitle(getString(R.string.app_name) + "#" + response.order.orderNumber)
                     }

                     if (orderPrice != ORDER_PRICE) {
                         totalPrice = orderPrice.toDouble() + deliveryFee.toDouble() + extraFee + extraStoreFee
                     } else {
                         totalPrice = deliveryFee.toDouble() + extraFee + extraStoreFee
                     }

                     //there is a discount
                     if (it.response.order.deliveryFeeAfterDiscount != it.response.order.deliveryFee) {
                         isThereDiscount = true
                         deliveryFeeAfterDiscount = it.response.order.deliveryFeeAfterDiscount
                         tv_order_cost_driver_process.text = (it.response.order.deliveryFee).toString().plus(" ").plus(getString(R.string.sar))
                     } else {
                         tv_order_cost_driver_process.text = totalPrice.toString().plus(" ").plus(getString(R.string.sar))
                         isThereDiscount = false
                     }

                     updateOrderStatusModel.orderId = it.response.order.id
                     FastSave.getInstance().saveString(ORDER_ID, it.response.order.id)
                     step = status - 2
                     updateOrderStatusModel.status = status
                     Log.d(TAG, "Status " + updateOrderStatusModel.status)
                     Log.d(TAG, "orderId " + updateOrderStatusModel.orderId)

                     if (orderType != SPECIAL_ORDER) {
                         if (step < 4)
                             step_view_order_process.go(step, true)
                         else
                             step_view_order_process.done(true)
                     }

                     orderStatus.postValue(step)
                     orderStep.postValue(step)
                     observeOrderDetails.postValue(response)

 //                if (response.order.isPaid && step == 3) {
 //                    ClientWalletInfoDialog(requireContext()).showDialog()
 //                }

                     if (isDeliveredToCustomer) {
                         includeOrderPayWalletStatus.visibility = View.GONE
                         tvClientConfirmOrder.visibility = View.VISIBLE
                         cv_info_process_order.visibility = View.GONE
                     } else if (isPaid) {
                         when (orderPaymentType) {
                             PaymentType.NWallet -> includeOrderPayWalletStatus.tvPaymentType.text = getString(R.string.client_pay_online_with_wallet)
                             else -> includeOrderPayWalletStatus.tvPaymentType.text = getString(R.string.client_pay_online_with_bank)
                         }

                         includeOrderPayWalletStatus.visibility = View.VISIBLE
                         cv_info_process_order.visibility = View.GONE

                     }
                 }

             }

         })*/
    }


    private val TAG = OrderProcessFragment::class.java.simpleName

    private var job: Job? = null
    private var map: GoogleMap? = null

    //    val model by viewModel<OrderDetailsViewModel>()
//    private lateinit var sharedViewModel: SharedViewModel
//    private lateinit var mainActivityViewModel: MainActivityViewModel
    lateinit var easyWayLocation: EasyWayLocation
    private var lati: Double? = null
    private var longi: Double? = null
    var orderId: String? = null
    var step = 1
    private var orderStep = MutableLiveData<Int>()
    var status = 0
    private var orderStatus = MutableLiveData<Int>()
    private var mListener: OnOrderProcessFragmentInteract? = null
    var isDirectionDrawn = false
    var oldLocationLat: Double? = null
    var oldLocationLong: Double? = null
    var clientPhoneNumber: String? = null
    var updateOrderStatusModel = UpdateOrderStatusModel()
    var tvOrderPrice: TextView? = null
    var pickupItemLocation: LatLng? = null
    var dropOffItemLocation: LatLng? = null
    private var mapMarker: Marker? = null
    private var observeOrderDetails = MutableLiveData<Response>()
    private var response = Response()
    var clientName: String? = null
    var orderPrice: String = ORDER_PRICE
    var deliveryFee: String = DELIVERY_FEE
    var userData: Response? = null
    var args: Bundle? = null
    lateinit var rootView: View
    val imageBaseUrl = NetworkConstants.getBaseUrl() + "identity/"
    var locationName = ""
    var orderItems: ArrayList<Item> = ArrayList()
    var extraStoresItems: ArrayList<Item> = ArrayList()

    private var numberOfMessages = 0
    val orderProcessViewModel by viewModel<OrderProcessViewModel>()
    private var orderNumber: String? = null
    private var userId: String = ""
    private var userName: String = ""
    private var extraStoreFee: Double = 0.0

    var orderPaymentType = -1
    var isCash = true

    var isPaid = false
    var isDeliveredToCustomer = false
    private var extraFee = 0.0
    private var orderType = NORMAL_ORDER
    private var isExpanded: Boolean = false
    private var deliveryFeeAfterDiscount = 0.0
    private var isThereDiscount: Boolean = false
    private var currentLatLng: LatLng? = null
    private var orderDetailsAdapter: OrderDetailsAdapter? = null
    private var extraStoreOrderDetailsAdapter: OrderDetailsAdapter? = null
    private var userImage = ""
    var totalPrice = 0.0


    override val layoutRes: Int
        get() = R.layout.fragment_order_process


    override fun initUI(savedInstanceState: Bundle?) {

        //Ger Order ID
        arguments ?: showOrderNotFoundError()

        val orderId = arguments?.getString(OrderContants.EXTRA_ORDER_ID)

        if (orderId != null) {
            orderProcessViewModel.initializeOrder(orderId)
        } else {
            showOrderNotFoundError()
            activity?.onBackPressed()
        }

    }

    private fun showIssueInvoiceBtn(orderModel: OrderModel?) {

        when (orderModel?.orderType) {
            OrderType.NORMAL.type, OrderType.GROCERY.type, OrderType.PHARMACY.type -> {
                ivIssueInvoice.visibility = View.VISIBLE
                binding.btnCancelOrderOrderProcess.setOnClickListener(null)
                binding.tvCancelOrder.text = getString(R.string.issuing_an_invoice)
            }
        }
    }

    private fun navigateToOrderPanel() {
        val activity = activity

        if (activity is MainActivity) {
//            activity.navigateToOrderPanel()
            activity.mainFragmentModel.refresh()
            activity.mainFragmentModel.setSelectedTab(0)
        }
    }


    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)

//        sharedViewModel = ViewModelProviders.of(requireActivity()).get(SharedViewModel::class.java)
//        mainActivityViewModel = ViewModelProviders.of(this).get(MainActivityViewModel::class.java)

//        model.listenSocketMethods()

//        if (NetworkingUtils.isNetworkConnected)
//            mainActivityViewModel.getDriverStates(FastSave.getInstance().getString(ORDER_ID, ""))
//        else
//            Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()

        observeMethods()


        if (activity != null) {
            try {
                observeIssueInvoiceUpdate()
                observeDriverCurrentLocationUpdate()
            } catch (e: KotlinNullPointerException) {

            }
        }

        /* model.isOrderCanceled.observe(viewLifecycleOwner, Observer {
             if (it != null) {
                 finishOrder()
                 mListener?.onOrderProcessFragmentInteract()
             }
         })

         model.isStoreCanceled.observe(viewLifecycleOwner, Observer {
             if (it != null) {
                 finishOrder()
                 doToast(requireContext(), getString(R.string.order_canceled_from_store))
                 mListener?.onOrderProcessFragmentInteract()
             }
         })

         observeOrderDetails.observe(viewLifecycleOwner, Observer {
             if (it != null) {
                 setUiData()
             }
         })*/
    }

    interface OnOrderProcessFragmentInteract {
        fun onOrderProcessFragmentInteract()
        fun onOrderProcessFragmentInteract(userData: Response)
        fun onOrderProcessFragmentInteract(orderNumber: String, orderId: String, orderType: Int)
        fun onOrderProcessFragmentInteractRate(orderId: String, userId: String, userName: String, userProfileImage: String)
    }

    override fun onOrderDetailsItemClick(pos: Int) {

    }

    override fun onInfoWindowClick(marker: Marker?) {
        when (marker?.tag) {
            PICKUP_LOCATION_MARKER -> {
                loadNavigationView(
                        "" + currentLatLng?.latitude, "" + currentLatLng?.longitude,
                        "" + pickupItemLocation?.latitude, "" + pickupItemLocation?.longitude, requireActivity())
            }

            DROP_OFF_LOCATION_MARKER -> {
                loadNavigationView("" + oldLocationLat, "" + oldLocationLong,
                        "" + dropOffItemLocation!!.latitude, "" + dropOffItemLocation!!.longitude, requireActivity())
            }
        }
    }


    override val coroutineContext: CoroutineContext
        get() = Dispatchers.Main + job!!

    override fun changeStatus(id: Int) {
        try {
            if (id == 1) {
                Log.d(TAG, "step " + step)

                when (orderType) {
                    NORMAL_ORDER, OrderType.GROCERY.toString(), OrderType.PHARMACY.toString(), ORDER_PACKAGE -> updateOrderState(true, false)
                    else -> updateOrderState(false, false)
                }

            }

        } catch (e: java.lang.Exception) {

        } catch (e: IllegalStateException) {

        }

    }

    override fun onUpdateOrderCanceled() {
        step--
    }

    private fun finishOrder() {
        /* try {
             mainActivityViewModel.mLDDriverStateResponse.removeObservers(this)
             if (activity != null)
                 (activity as MainActivity).setFloatingButtonVisibility(false)
             MainActivity.isOrderFinished = true
             btnChangeStatus.isEnabled = false
             FastSave.getInstance().deleteValue(ORDER_ID)
             FastSave.getInstance().deleteValue(CLIENT_DATA)
             FastSave.getInstance().deleteValue(DELIVERY_FEE)
             FastSave.getInstance().deleteValue(IS_ISSUE_INVOICED)
             if (multipleInvoices.containsKey(FastSave.getInstance().getString(ORDER_ID, "")))
                 multipleInvoices.remove(FastSave.getInstance().getString(ORDER_ID, ""))
             FastSave.getInstance().deleteValue(ORDER_NUMBER)
         } catch (e: TypeCastException) {
             e.printStackTrace()
         }*/

    }

    override fun locationCancelled() {

    }

    override fun locationOn() {
        if (isAdded) {
            if (hasLocationPermissions(requireActivity())) {
                ActivityCompat.requestPermissions(requireActivity(), arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), 1001)
            } else {
                try {
                    easyWayLocation.beginUpdates()
                    oldLocationLat = easyWayLocation.latitude
                    oldLocationLong = easyWayLocation.longitude
                } catch (e: SecurityException) {

                }
            }
        }
    }

    override fun onPositionChanged() {
        oldLocationLat = easyWayLocation.latitude
        oldLocationLong = easyWayLocation.longitude
    }

    private fun observeMethods() {
        observeDriverStateLiveData()
        observeSocketError()
        observeOrderStatusLiveData()
        observeSocketOrderClosedBySystem()
        observeFCMOrderCancelledBySystem()
        observeSocketUpdateOrderStatus()
        observeUserOrderDeliveredConfirmation()
        observeUserOrderPaidConfirmation()
        observeUserPaymentMethod()
    }

    private fun observeUserOrderPaidConfirmation() {
        /*model.userOrderPaidConfirmation.observe(viewLifecycleOwner, Observer {
            Log.d(TAG, "Socket: userOrderPaidConfirmation")
            if (it)
                isPaid = true

            ClientWalletInfoDialog(requireContext()).showDialog()

//            includeOrderPayWalletStatus.visibility = View.VISIBLE
            // load data again from server
            mainActivityViewModel.getDriverStates(FastSave.getInstance().getString(ORDER_ID, ""))
        })*/
    }

    private fun observeUserPaymentMethod() {
        /* model.userOrderPaymentTypeUpdated.observe(viewLifecycleOwner, Observer {
             if (it == null) return@Observer
             try {
                 if (Parser.getOrderId(it) == FastSave.getInstance().getString(ORDER_ID, "")) {
                     orderPaymentType = Parser.getPaymentType(it)
                     isCash = when (orderPaymentType) {
                         PaymentType.Cash -> true
                         else -> false
                     }
                 }
             } catch (e: Exception) {

             }

         })*/
    }

    private fun observeUserOrderDeliveredConfirmation() {
        /* model.userOrderDeliveredConfirmation.observe(viewLifecycleOwner, Observer {
             Log.d(TAG, "Socket: userOrderDeliveredConfirmation")
 //            includeOrderPayWalletStatus.visibility = View.GONE
 //            tvClientConfirmOrder.visibility = View.GONE
             // load data again from server
             isDeliveredToCustomer = true
             mainActivityViewModel.getDriverStates(FastSave.getInstance().getString(ORDER_ID, ""))
         })*/
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val mapFragment = childFragmentManager.findFragmentById(R.id.fragment_map_order_process) as? SupportMapFragment
        mapFragment!!.getMapAsync(this)
        job = Job()

        tvOrderPrice = view.findViewById(R.id.tv_order_cost_driver_process)

        if (arguments?.getSerializable(LOCATION) != null) {
            response = arguments?.getSerializable(LOCATION) as Response
            observeOrderDetails.postValue(response)
        }

        easyWayLocation = EasyWayLocation(activity)
        easyWayLocation.setListener(this)

        /*requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            (activity as MainActivity).navController!!.popBackStack()
            (activity as MainActivity).navController!!.navigate(R.id.mainFragment, Bundle().apply {
                putInt(ARG_SPECIFIC_MAIN_TAB, HomeTabs.RUNNING_ORDER)
            })
        })*/

        FastSave.getInstance().saveObject(CLIENT_DATA, response)
        if (orderType != SPECIAL_ORDER)
            step_view_order_process.go(step, true)


        btnChangeStatus.text = requireContext().resources.getStringArray(R.array.btn_arr_order_steps)[0].toString()


        orderProcessViewModel.receiveMessageResponse.observe(viewLifecycleOwner, Observer {
            if (orderId.isNullOrEmpty() || it.isNullOrEmpty()) return@Observer
            if (orderId!! == it) {
                tv_number_of_messages_chat_order_process.visibility = View.VISIBLE
                val numberOfMessages = tv_number_of_messages_chat_order_process.text.toString().toInt() + 1
                tv_number_of_messages_chat_order_process.text = numberOfMessages.toString()
            }
        })


        ib_call_driver_order_process.setOnClickListener(this)
        btnOrderDetails.setOnClickListener(this)
        ibIssueInvoice.setOnClickListener(this)
        ib_chat_driver_order_process.setOnClickListener(this)
        cancelOrderContainer.setOnClickListener(this)
        tvGoogleMap.setOnClickListener(this)
        btnChangeStatus.setOnClickListener(this)
        iv_search_driver_loading.setOnClickListener(this)
        btn_detect_location.setOnClickListener(this)
        tvLocationName.setOnClickListener(this)
        ivFloatingButton.setOnClickListener(this)
        btn_cancel_order_order_process.setOnClickListener(this)
        linearStoreGoogleMap.setOnClickListener(this)
        linearClientGoogleMap.setOnClickListener(this)
        tvCancelOrder.setOnClickListener(this)
        ivIssueInvoice.setOnClickListener(this)
        tvComplain.setOnClickListener(this)
        btn_complain.setOnClickListener(this)
        ivInfo.setOnClickListener(this)

    }


    override fun onClick(v: View?) {
        when (v) {
            ib_call_driver_order_process -> {
                if (clientPhoneNumber != null)
                    makeCall(this.requireActivity(), "" + clientPhoneNumber)
            }

            btnOrderDetails -> {
                if (isAdded)
                    if (isExpanded) {
                        rvDetails.visibility = View.GONE
                        if (extraStoreFee != NO_EXTRA_PRODUCT_ON_ROAD.toDouble()) {
                            setOrderDetailsVisibility(false)
                        }
                        isExpanded = false
                    } else {
                        rvDetails.visibility = View.VISIBLE
                        if (extraStoreFee != NO_EXTRA_PRODUCT_ON_ROAD.toDouble()) {
                            setOrderDetailsVisibility(true)
                        }
                        isExpanded = true
                    }
            }

            tvLocationName -> {
                if (isExpanded) {
                    rvDetails.visibility = View.GONE
                    if (extraStoreFee != NO_EXTRA_PRODUCT_ON_ROAD.toDouble()) {
                        setOrderDetailsVisibility(false)
                    }
                    isExpanded = false
                } else {
                    rvDetails.visibility = View.VISIBLE
                    if (extraStoreFee != NO_EXTRA_PRODUCT_ON_ROAD.toDouble()) {
                        setOrderDetailsVisibility(true)
                    }
                    isExpanded = true
                }
            }

            ibIssueInvoice -> {
                if (NetworkingUtils.isNetworkConnected) {
                    setIssueInvoice()
                } else {
                    Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
                }
            }


            ib_chat_driver_order_process -> {
                if (NetworkingUtils.isNetworkConnected) {
                    /* if (SocketService.instance == null) {
                         val customServiceIntent = Intent(activity, SocketService::class.java)
                         ContextCompat.startForegroundService(requireActivity().baseContext, customServiceIntent)
                         activity?.bindService(customServiceIntent, SocketService.mConnection, Context.BIND_AUTO_CREATE)
                     }*/
                    userData?.stepNumber = step
                    args?.putSerializable(ARG_COURIER, userData)
                    Navigation.findNavController(rootView).navigate(R.id.chatFragment, args)
                } else {
                    Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
                }
            }

            ivIssueInvoice -> {
                setIssueInvoice()
            }
            tvComplain -> {
                if (orderNumber != null && orderId != null)
                    mListener?.onOrderProcessFragmentInteract(orderNumber!!, orderId!!, orderType.toInt())
            }
            btn_complain -> {
                try {
                    mListener?.onOrderProcessFragmentInteract(orderNumber!!, orderId!!, orderType.toInt())
                } catch (e: KotlinNullPointerException) {

                }
            }

            tvCancelOrder -> {
                if (ivIssueInvoice.visibility == View.GONE) {
                    cancelOrder()
                } else {
                    setIssueInvoice()
                }
            }

            btn_cancel_order_order_process -> {
                if (ivIssueInvoice.visibility == View.GONE) {
                    cancelOrder()
                }
            }

            linearClientGoogleMap -> {
                if (!NetworkingUtils.isNetworkConnected) {
                    Toast.makeText(activity, requireActivity().getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
                    return
                }


                try {
                    if (response.order != null)
                        loadNavigationView("" + response.order.pickupLocation.latitude,
                                "" + response.order.pickupLocation.longitude,
                                "" + response.order.dropOffLocation.latitude,
                                "" + response.order.dropOffLocation.longitude
                                , requireActivity())
                } catch (e: Exception) {
                    Sentry.captureException(e)
                }


            }

            linearStoreGoogleMap -> {
                if (!NetworkingUtils.isNetworkConnected) {
                    Toast.makeText(activity, requireActivity().getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
                    return
                }

                try {
                    if (response.order != null)
                        loadNavigationView("" + oldLocationLat,
                                "" + oldLocationLong,
                                "" + response.order.pickupLocation.latitude,
                                "" + response.order.pickupLocation.longitude
                                , requireActivity())
                } catch (e: Exception) {
                    Sentry.captureException(e)
                }


            }


            tvGoogleMap -> {
                if (NetworkingUtils.isNetworkConnected) {
                    when {
                        step < 2 -> {

                            if (response.order != null)
                                loadNavigationView("" + oldLocationLat,
                                        "" + oldLocationLong,
                                        "" + response.order.pickupLocation.latitude,
                                        "" + response.order.pickupLocation.longitude
                                        , requireActivity())
                        }
                        else -> {
                            if (response.order != null)
                                loadNavigationView("" + response.order.pickupLocation.latitude,
                                        "" + response.order.pickupLocation.longitude,
                                        "" + response.order.dropOffLocation.latitude,
                                        "" + response.order.dropOffLocation.longitude
                                        , requireActivity())
                        }
                    }
                } else {
                    Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
                }
            }


            btn_detect_location -> {
                if (NetworkingUtils.isNetworkConnected)
                    detectLocation()
                else
                    Toast.makeText(activity, requireActivity().getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
            }


            btnChangeStatus -> {

                onChangeBtnClick()

                /* if (NetworkingUtils.isNetworkConnected) {
                     step++
                     val changeDriverStatusCustomDialog = ChangeDriverStatusCustomDialog()
                     changeDriverStatusCustomDialog.showDialog(requireActivity(), this)
 //                    model.subscribeSocketError()
                 } else {
                     Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
                 }*/
            }


            iv_search_driver_loading -> {
                if (response.user != null && response.order != null)
                    showDialogCall(response.user)
                else
                    showDialogCall(response.order.buyerInfo)

            }

            ivFloatingButton -> {
                when {
                    cancelOrderContainer.visibility == View.GONE -> slideViewDownWithAlpha(cancelOrderContainer)
                    else -> slideViewUpWithAlpha(cancelOrderContainer)
                }
            }

            ivInfo -> {
                ClientWalletInfoDialog(requireContext()).showDialog()
            }
        }
    }

    private fun onChangeBtnClick() {
        checkInternetConnection {
            changeStatusBtnBahavoir?.onClick()
        }
    }

    private fun showDialogCall(user: User) {
        val callDialog = InfoDialog(this)
        callDialog.user = user
        callDialog.showDialog(requireContext(), object : InfoDialog.UserDialogListener {
            override fun onDialogDismissed() {
            }

            override fun onDialogConfirmed(phoneNumber: String) {
                makeCall(requireActivity(), phoneNumber)
            }
        })
    }


    private fun setOrderDetailsVisibility(isVisible: Boolean) {
        rvDetails.background = ContextCompat.getDrawable(requireActivity(), R.drawable.solid_white_bg)
        if (isVisible) {
            extraStoreContainer.visibility = View.VISIBLE
            rvExtraStoreItems.visibility = View.VISIBLE
            tvProductsDummy.visibility = View.VISIBLE
        } else {
            extraStoreContainer.visibility = View.GONE
            rvExtraStoreItems.visibility = View.GONE
            tvProductsDummy.visibility = View.GONE
        }
    }

    private fun setIssueInvoice() {
        if (orderType == OrderType.MERCHANT.toString())
            return
        when {
            /*FastSave.getInstance().getInt(IS_ISSUE_INVOICED, 0) != TRUE*/
            !getInvoiceOfCurrentOrder() && (step == 2 || step == 3) -> (activity as MainActivity).addFragment(PutPriceFragment.newInstance())

            /*FastSave.getInstance().getInt(IS_ISSUE_INVOICED, 0) == TRUE*/
            getInvoiceOfCurrentOrder() ->
                startActivity(Intent(activity, OrderDetailsActivity::class.java)
                        .putExtra(ORDER_ID, orderId))

            else -> Toast.makeText(activity, getString(R.string.cant_issue_invoice), Toast.LENGTH_SHORT).show()
        }
    }

    private fun cancelOrder() {
        if (NetworkingUtils.isNetworkConnected) {
            val cancelOrderDialog = CancelOrderDialog()
            cancelOrderDialog.showDialog(requireActivity(), object : CancelOrderDialog.ConfirmOrderCanclationListener {

                override fun onConfirm(reason: OrderCancelReason, extra: String?) {

                    if (isAdded) {
                        val cancelOrder = CancelOrderModel()
                        if (orderId != null)
                            cancelOrder.orderId = orderId
                        else
                            cancelOrder.orderId = FastSave.getInstance().getString(ORDER_ID, "")
                        if (!extra.isNullOrEmpty()) {
                            cancelOrder.CancellationReasonDesc = extra
                        }
                        cancelOrder.cancellationReasonId = "" + reason.id

//                        model.sendCancelReason(cancelOrder)
                        finishOrder()
                        mListener?.onOrderProcessFragmentInteract()
                    }
                }
            }, orderType.toInt(), status)
        } else {
            Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
        }
    }


    private fun setStepsColors(@ColorRes colorId: Int) {
        step_view_order_process.state
                .selectedStepNumberColor(ContextCompat.getColor(requireActivity(), R.color.white))
                .selectedCircleColor(ContextCompat.getColor(requireActivity(), colorId))
                .selectedTextColor(ContextCompat.getColor(requireActivity(), R.color.white))
                .nextStepLineColor(ContextCompat.getColor(requireActivity(), colorId))
                .nextTextColor(ContextCompat.getColor(requireActivity(), R.color.darkgray))
                .doneStepLineColor(ContextCompat.getColor(requireActivity(), colorId))
                .doneCircleColor(ContextCompat.getColor(requireActivity(), colorId))
                .commit()
    }

    private fun setSpecialOrderStepsColors(@ColorRes colorId: Int) {
        step_view_order_process.state
                .stepsNumber(2)
                .selectedStepNumberColor(ContextCompat.getColor(requireActivity(), R.color.white))
                .selectedCircleColor(ContextCompat.getColor(requireActivity(), colorId))
                .selectedTextColor(ContextCompat.getColor(requireActivity(), R.color.white))
                .nextStepLineColor(ContextCompat.getColor(requireActivity(), colorId))
                .nextTextColor(ContextCompat.getColor(requireActivity(), R.color.darkgray))
                .doneStepLineColor(ContextCompat.getColor(requireActivity(), colorId))
                .doneCircleColor(ContextCompat.getColor(requireActivity(), colorId))
                .commit()
    }

    private fun observeOrderStatusLiveData() {
        orderStatus.observe(viewLifecycleOwner, Observer {
            if (it != null) {


                if (orderType != SPECIAL_ORDER) {
                    if (it >= 2) {
                        showIssuseInvoiceBtn()
                    }
                    if (it == 4) {
                        if (NetworkingUtils.isNetworkConnected) {
                            if (orderId.isNullOrEmpty())
                                mListener?.onOrderProcessFragmentInteractRate(FastSave.getInstance().getString(ORDER_ID, ""), userId, userName, userImage)
                            else
                                mListener?.onOrderProcessFragmentInteractRate(orderId!!, userId, userName, userImage)

                            finishOrder()
                            mListener?.onOrderProcessFragmentInteract()

                        } else
                            Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
                    }
                    try {
                        if (orderType != EXTRA_FEES) {
                            tv_on_way_to_client.text = requireContext().resources.getStringArray(R.array.arr_order_steps)[it - 1].toString()
                            btnChangeStatus.text = requireContext().resources.getStringArray(R.array.btn_arr_order_steps)[it - 1].toString()

                        } else {
                            tv_on_way_to_client.text = requireContext().resources.getStringArray(R.array.arr_order_service_steps)[it - 1].toString()
                            btnChangeStatus.text = requireContext().resources.getStringArray(R.array.btn_arr_order_service_steps)[it - 1].toString()
                        }
                    } catch (e: ArrayIndexOutOfBoundsException) {

                    }

                } else {
                    if (it == COMPLETE_ORDER) {
                        if (NetworkingUtils.isNetworkConnected) {
                            if (orderId.isNullOrEmpty())
                                mListener?.onOrderProcessFragmentInteractRate(FastSave.getInstance().getString(ORDER_ID, ""), userId, userName, userImage)
                            else
                                mListener?.onOrderProcessFragmentInteractRate(orderId!!, userId, userName, userImage)

                            finishOrder()
                            mListener?.onOrderProcessFragmentInteract()

                        } else
                            Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
                    }
                    try {
                        tv_on_way_to_client.text = requireContext().resources.getStringArray(R.array.special_order_arr_order_steps)[it - 1].toString()
                        btnChangeStatus.text = requireContext().resources.getStringArray(R.array.special_btn_arr_order_steps)[it - 1].toString()
                    } catch (e: ArrayIndexOutOfBoundsException) {

                    }


                }
            }
        })
    }

    private fun showIssuseInvoiceBtn() {
        ivIssueInvoice.visibility = View.VISIBLE
        btn_cancel_order_order_process.setOnClickListener(null)
        tvCancelOrder.text = getString(R.string.issuing_an_invoice)
    }

    private fun updateOrderState(isWithRestrictions: Boolean, isFromDashBoard: Boolean) {
//        val isIssuedInvoiced = FastSave.getInstance().getInt(IS_ISSUE_INVOICED, 0)
        val isIssuedInvoiced = getInvoiceOfCurrentOrder()

        if (isWithRestrictions && step == 3) {
            if (!isIssuedInvoiced && orderPrice == ORDER_PRICE) {
                step--
                (activity as MainActivity).addFragmentWithMargin(PutPriceFragment.newInstance())
                return
            }
        }


        if (isWithRestrictions && step == 4) {
            if (!isDeliveredToCustomer) {
                if (!isCash || isPaid) {
                    step--
                    OrderAlertConfirmOrderDialog(requireContext()).showDialog()
                    return;
                }

            }

            val isDriverInLocationRange = isDriverInRange(currentLatLng!!.latitude,
                    currentLatLng!!.longitude, dropOffItemLocation?.latitude, dropOffItemLocation?.longitude)

            if (!isDriverInLocationRange) {
                step--
                Log.d(TAG, "Step: " + step)
                Toast.makeText(activity, getString(R.string.change_status_customer), Toast.LENGTH_SHORT).show()
                return;
            }

            if (!isIssuedInvoiced && orderPrice == ORDER_PRICE) {
                step--
                (activity as MainActivity).addFragmentWithMargin(PutPriceFragment.newInstance())
                return
            }
        }

        if (!isDirectionDrawn && step > 2) {
            if (isAdded && !isRemoving) {
                try {
                    map?.clear()
                    mapMarker = placeCustomMarkerOnMap(currentLatLng!!, 1, map!!, requireActivity(), R.drawable.ic_shgardi_current_location, CURRENT_LOCATION_MARKER)
                    mapMarker = placeCustomMarkerOnMap(dropOffItemLocation!!, 1, map!!, requireActivity(), R.drawable.bitmap_user, DROP_OFF_LOCATION_MARKER)
                } catch (e: KotlinNullPointerException) {
                    e.printStackTrace()
                }

            }
        }


        if (orderType == EXTRA_FEES) {
            if (step == 2) {
                step++
//                moveToNextStep(step)
            }
        }

        if (!isFromDashBoard && orderType != SPECIAL_ORDER) {
            updateOrderStatusModel.status = step + 2
            updateOrderStatusModel.orderId = response?.order?.id
            Log.d(TAG, "Status " + updateOrderStatusModel.status)
            Log.d(TAG, "orderId " + updateOrderStatusModel.orderId)
//            model.sendMessage("UpdateOrderStatus", updateOrderStatusModel)
        }

        if (orderType == SPECIAL_ORDER && !isWithRestrictions && !isFromDashBoard) {

            updateOrderStatusModel.status = COMPLETE_ORDER
            updateOrderStatusModel.orderId = response?.order?.id
            Log.d(TAG, "Status " + updateOrderStatusModel.status)
            Log.d(TAG, "orderId " + updateOrderStatusModel.orderId)
//            model.sendMessage("UpdateOrderStatus", updateOrderStatusModel)
        }

        updateOrderStatusOnUI()
    }

    private fun updateOrderStatusOnUI() {
//        updateDriverLocation()
//        when {
//            orderType == EXTRA_FEES -> {
//                if (step == 3) {
//                    moveToNextStep(step)
//                } else {
//                    step_view_order_process.done(true)
//                    step = FINISH
//                }
//            }
//            orderType != SPECIAL_ORDER -> moveToNextStep(step)
//
//            else -> {
//                step_view_order_process.done(true)
//                step = COMPLETE_ORDER
//            }
//        }
//
//
//        if (ivIssueInvoice != null) {
//            showIssuseInvoiceBtn()
//        }
//        userData?.isDisableCancelOrder = true
//        orderStatus.postValue(step)
    }

    private fun observeSocketUpdateOrderStatus() {

        /*   model.orderStatusResponse.observe(viewLifecycleOwner, Observer {
               return@Observer
               Log.d(TAG, "Socket: Order updated")
               step++
               updateOrderState(false, true)
           })*/
    }

    private fun observeSocketOrderClosedBySystem() {
        /*  model.closeOrderBySystemResponse.observe(viewLifecycleOwner, Observer {
              if (it) {
                  sharedViewModel.orderCancelledBySystemLiveData.value = false
                  doToast(requireContext(), getString(R.string.order_canceled_by_support))
                  finishOrder()
                  mListener?.onOrderProcessFragmentInteract()
              }
          })*/
    }

    private fun observeSocketError() {
        /* model.socketErrorType.observe(viewLifecycleOwner, Observer {
             if (it != null && it == DISALLOWED_OPERATION) {
                 Toast.makeText(activity, getString(R.string.operation_not_allowed), Toast.LENGTH_SHORT).show()
                 finishOrder()
                 mListener?.onOrderProcessFragmentInteract()
             }
         })*/
    }

    private fun observeDriverCurrentLocationUpdate() {
        /*sharedViewModel.updatedLocationLiveData.observe(requireActivity(), Observer {
            if (isAdded && it != null) {
                currentLatLng = LatLng(it.latitude, it.longitude)
                map?.clear()

                when {
                    step > 2 -> if (isAdded && !isRemoving && currentLatLng != null && dropOffItemLocation != null && map != null) {
                        mapMarker = placeCustomMarkerOnMap(currentLatLng!!, 1, map!!, requireActivity(), R.drawable.ic_shgardi_current_location, CURRENT_LOCATION_MARKER)
                        mapMarker = placeCustomMarkerOnMap(dropOffItemLocation!!, 1, map!!, requireActivity(), R.drawable.bitmap_user, DROP_OFF_LOCATION_MARKER)

                        Log.d(TAG, "Current location is updated,Lat: "
                                + currentLatLng!!.latitude
                                + " Lng: "
                                + currentLatLng!!.longitude
                                + ","
                                + " Step: " + step)

                    }
                    else -> if (isAdded && !isRemoving && currentLatLng != null && pickupItemLocation != null && map != null) {
                        mapMarker = placeCustomMarkerOnMap(currentLatLng!!, 1, map!!, requireActivity(), R.drawable.ic_shgardi_current_location, CURRENT_LOCATION_MARKER)
                        mapMarker = placeCustomMarkerOnMap(pickupItemLocation!!, 1, map!!, requireActivity(), R.drawable.bitmap_store_new, DROP_OFF_LOCATION_MARKER)

                        Log.d(TAG, "Current location is updated,Lat: "
                                + currentLatLng!!.latitude
                                + " Lng: "
                                + currentLatLng!!.longitude
                                + ","
                                + " Step: " + step)
                    }
                }
            }
        })*/
    }

    private fun observeIssueInvoiceUpdate() {
        /* sharedViewModel.issueInvoicePriceLiveData.observe(requireActivity(), Observer {
             if (isAdded && it != null) {
                 try {
                     tvOrderPrice!!.text = (it.toDouble() + totalPrice - deliveryFeeAfterDiscount).toString().plus(" ").plus(getString(R.string.sar))
                 } catch (e: Exception) {

                 }
             }
         })*/
    }

    private fun observeFCMOrderCancelledBySystem() {
        /*sharedViewModel.orderCancelledBySystemLiveData.value = false
        sharedViewModel.orderCancelledBySystemLiveData.observe(requireActivity(), Observer {
            if (isAdded && !isRemoving && it != null && it) {
                Log.d(TAG, "FCM order cancelled by system")
                doToast(requireContext(), getString(R.string.order_canceled_by_support))
                sharedViewModel.orderCancelledBySystemLiveData.removeObservers(requireActivity())
                finishOrder()
                mListener?.onOrderProcessFragmentInteract()
            }
        })*/
    }

    private fun initOrderDetailsList(orderItems: ArrayList<OrderItemModel>, orderType: Int) {
        rvDetails?.layoutManager = LinearLayoutManager(context)
        val orderDetailsAdapter = OrderDetailsAdapter(orderItems, requireActivity(), this,
                orderType = orderType)
        rvDetails?.adapter = orderDetailsAdapter
    }

    private fun initExtraStoreOrderDetailsList(orderItems: ArrayList<OrderItemModel>) {
        rvExtraStoreItems?.layoutManager = LinearLayoutManager(context)
        rvExtraStoreItems?.setHasFixedSize(false)
        val extraStoreOrderDetailsAdapter = OrderDetailsAdapter(orderItems, requireContext(), this)
        rvExtraStoreItems?.adapter = extraStoreOrderDetailsAdapter
    }

    override fun onStop() {
        super.onStop()
        isDirectionDrawn = false
    }

    fun resetChatBadgeMessages() {
        numberOfMessages = 0
        tv_number_of_messages_chat_order_process.visibility = View.GONE
        tv_number_of_messages_chat_order_process.text = "0"
    }


    fun setUi() {
        tvLocationName.text = locationName
        val orderNumber = tv_order_number_order_process.text.toString() + " " + orderId
        tv_order_number_order_process.text = orderNumber
        if (clientName != null)
            tv_driver_name_process_order.text = clientName

    }

    override fun onAttach(activity: Context) {
        super.onAttach(activity)
        try {
            mListener = activity as OnOrderProcessFragmentInteract?
        } catch (e: ClassCastException) {
//            throw ClassCastException(activity.toString() + " must implement OnOrderProcessFragmentInteract")
        }
    }


    private fun moveToNextStep(abstractOrderStep: AbstractOrderStep?) {

        abstractOrderStep ?: return

        try {
            val orderStaus = abstractOrderStep.getOrderStateEnum() ?: OrderStateEnum.DriverAssigned
            val orderType = abstractOrderStep.orderType ?: OrderType.NORMAL

            step_view_order_process.go(orderStaus.status, true)

            when {
                orderType != OrderType.SEARCH && orderType != OrderType.SERVE -> if (orderStaus.status < OrderStateEnum.DELIVERING.status) {
                    tv_on_way_to_client.text = requireContext().resources.getStringArray(R.array.arr_order_steps)[orderStaus.status - 1].toString()
                    btnChangeStatus.text = requireContext().resources.getStringArray(R.array.btn_arr_order_steps)[orderStaus.status - 1].toString()
                }

                orderType == OrderType.SERVE -> {
                    if (orderStaus.status < OrderStateEnum.DELIVERING.status) {
                        tv_on_way_to_client.text = requireContext().resources.getStringArray(R.array.arr_order_service_steps)[orderStaus.status].toString()
                        btnChangeStatus.text = requireContext().resources.getStringArray(R.array.btn_arr_order_service_steps)[orderStaus.status].toString()
                    }
                }
                else -> if (status < 5) {
                    tv_on_way_to_client.text = requireContext().resources.getStringArray(R.array.special_order_arr_order_steps)[orderStaus.status - 1].toString()
                    btnChangeStatus.text = requireContext().resources.getStringArray(R.array.special_btn_arr_order_steps)[orderStaus.status - 1].toString()
                }

            }

        } catch (e: NullPointerException) {
            e.printStackTrace()
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap
        setMapStyle(map!!, requireActivity(), TAG)

        addMapMarker()
        Log.d(TAG, "Order Process update driver location")
        updateDriverLocation()
        map?.setInfoWindowAdapter(MapCustomInfoWindowAdapter(activity))
        map?.setOnInfoWindowClickListener(this)


        // map.mapType = GoogleMap.MAP_TYPE_NORMAL

        oldLocationLat = easyWayLocation.latitude
        oldLocationLong = easyWayLocation.longitude


        orderStep.observe(viewLifecycleOwner, Observer {
            if (it != null) {
                try {
                    when {
                        step >= 3 ->
                            if (NetworkingUtils.isNetworkConnected && isAdded) {
                                try {
                                    map?.clear()
                                    addMapMarker()
                                    //   getDirections(pickupItemLocation!!, dropOffItemLocation!!,requireActivity(), map)
                                    mapMarker = placeCustomMarkerOnMap(dropOffItemLocation!!, 1, map!!, requireActivity(), R.drawable.bitmap_user, DROP_OFF_LOCATION_MARKER)
                                } catch (e: KotlinNullPointerException) {
                                    e.printStackTrace()
                                }
                            }

                        else -> {
                            if (NetworkingUtils.isNetworkConnected && isAdded && pickupItemLocation != null) {
                                map?.clear()
                                addMapMarker()
                                //  getDirections(currentLocation, pickupItemLocation!!,requireActivity(), map)
                                mapMarker = placeCustomMarkerOnMap(pickupItemLocation!!, 1, map!!, requireActivity(), R.drawable.bitmap_store_new, PICKUP_LOCATION_MARKER)
                            }
                        }
                    }
                } catch (e: NullPointerException) {
                    e.printStackTrace()
                }
            }
        })
    }


    private fun addMapMarker() {
        //add marker
        currentLatLng = LatLng(easyWayLocation.latitude, easyWayLocation.longitude)
        mapMarker = placeCustomMarkerOnMap(currentLatLng!!, 1, map!!, requireActivity(), R.drawable.ic_shgardi_current_location, CURRENT_LOCATION_MARKER)
        map?.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f))
    }

    private fun updateDriverLocation() {
        SignalRService.getInstance()?.sendMessage(UPDATE_DRIVER_LOCATION,
                SendDriverLocationModel().apply {
                    location = Location().apply {
                        latitude = easyWayLocation.latitude
                        longitude = easyWayLocation.longitude
                    }
                    orderId = FastSave.getInstance().getString(ORDER_ID, "")
                })
    }


    private fun setUiData() {
        if (response.order != null) {
            updateOrderStatusModel.orderId = response.order.id

            if (response.order.pickupLocationDetails != null)
                locationName = response.order.pickupLocationDetails

            orderPrice = if (response.price == null) response.order.price.toString() else response.price.toString()
            if (response.order.deliveryFee != null)
                deliveryFee = response.order.deliveryFee.toString()

            pickupItemLocation = LatLng(response.order.pickupLocation.latitude, response.order.pickupLocation.longitude)
            dropOffItemLocation = LatLng(response.order.dropOffLocation.latitude, response.order.dropOffLocation.longitude)


        }

        if (response.order.buyerInfo != null) {
            clientName = response.order.buyerInfo.fullName
            clientPhoneNumber = response.order.buyerInfo.phoneNumber
            Log.d(TAG, clientPhoneNumber)

            if (response.order.buyerInfo != null && response.order.buyerInfo.profilePictureUrl != null && response.order.buyerInfo.profilePictureUrl.isNotEmpty()) {

//                val options = RequestOptions()
//                        .override(100, 100)
//                        .placeholder(R.drawable.profile_default_image)

                setImage(imageBaseUrl + response.order.buyerInfo.profilePictureUrl, iv_search_driver_loading, requireContext())
//                Glide
//                        .with(requireActivity())
//                        .load(imageBaseUrl + response.order.buyerInfo.profilePictureUrl)
//                        .apply(options)
//                        .into(iv_search_driver_loading)
            }
        }

        setUi()
    }

    override fun onResume() {
        super.onResume()

        (activity as MainActivity).setFloatingButtonVisibility(false)
        (activity as MainActivity).showOrHideNotificationButton(true)

        /* if (orderNumber != null) {
             (activity as MainActivity).setToolbarTitle(getString(R.string.app_name) + "#" + response.order.orderNumber)
         } else {
             (activity as MainActivity).setToolbarTitle(getString(R.string.app_name))
         }
         if (!hasLocationPermissions(requireActivity())) {
             ActivityCompat.requestPermissions(requireActivity(), arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), 1001)
         } else
             easyWayLocation.beginUpdates()

         if (step >= 2) {
             showIssuseInvoiceBtn()
         }*/


    }

    override fun onPause() {
        // stop location updates (saves battery)
        easyWayLocation.endUpdates()
        resetChatBadgeMessages()
        super.onPause()

    }


    override fun onDestroy() {
        super.onDestroy()
    }


    /* override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
         super.onRequestPermissionsResult(requestCode, permissions, grantResults)

         when (requestCode) {
             1001 ->
                 // If request is cancelled, the result arrays are empty.
                 if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                     easyWayLocation.beginUpdates()
                     lati = easyWayLocation.latitude
                     longi = easyWayLocation.longitude
                 }
         }
     }*/

    @SuppressLint("MissingPermission")
    private fun detectLocation() {
        if (activity != null) {
            if (step >= 3) {
                if (isAdded) {
                    try {
                        map?.clear()
                        addMapMarker()
                        mapMarker = placeCustomMarkerOnMap(dropOffItemLocation!!, 1, map!!, requireActivity(), R.drawable.bitmap_user, DROP_OFF_LOCATION_MARKER)
                    } catch (e: KotlinNullPointerException) {
                        e.printStackTrace()
                    }
                }
            } else {
                if (NetworkingUtils.isNetworkConnected && isAdded && pickupItemLocation != null) {
                    map?.clear()
                    addMapMarker()
                    mapMarker = placeCustomMarkerOnMap(pickupItemLocation!!, 1, map!!, requireActivity(), R.drawable.bitmap_store_new, PICKUP_LOCATION_MARKER)
                }
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        when (requestCode) {
            LOCATION_SETTING_REQUEST_CODE ->
                easyWayLocation.onActivityResult(resultCode);
        }
    }

    fun getInvoiceOfCurrentOrder(): Boolean {
        if (multipleInvoices.containsKey(FastSave.getInstance().getString(ORDER_ID, ""))) {
            return multipleInvoices.getValue(FastSave.getInstance().getString(ORDER_ID, ""))
        }
        return false
    }


}
