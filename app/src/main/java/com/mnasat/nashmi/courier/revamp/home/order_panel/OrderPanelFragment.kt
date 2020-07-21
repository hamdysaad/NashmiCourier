package com.mnasat.nashmi.courier.revamp.home.order_panel

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.addCallback
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.gms.maps.model.LatLng
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentOrderPanelBinding
import com.mnasat.nashmi.courier.model.queue.PickupLocation
import com.mnasat.nashmi.courier.model.queue.QueueItem
import com.mnasat.nashmi.courier.revamp.base_integration.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.revamp.base_integration.ListItemsUtils
import com.mnasat.nashmi.courier.revamp.order.OrderModel
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.main.SharedViewModel
import com.mnasat.nashmi.courier.ui.activity.order_details.OrderDetailsViewModel
import com.mnasat.nashmi.courier.ui.multiple.bean.OrdersFilter.HIGHEST_PRICE
import com.mnasat.nashmi.courier.ui.multiple.bean.OrdersFilter.NEARBY
import com.mnasat.nashmi.courier.ui.multiple.other.ListQueueAdapter
import com.mnasat.nashmi.courier.ui.multiple.other.setTapsBackground
import com.mnasat.nashmi.courier.utilis.NetworkingUtils
import com.mnasat.nashmi.courier.utilis.NotificationType
import com.mnasat.nashmi.courier.utilis.checkInternet
import com.mnasat.nashmi.courier.utilis.doToast
import kotlinx.android.synthetic.main.fragment_order_panel.*
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import timber.log.Timber


class OrderPanelFragment : CourierAppBaseAFragment<FragmentOrderPanelBinding>(), ListQueueAdapter.OnListQueueOrdersItemClickListener {


    private var orderQueuelistItemsUtils: ListItemsUtils? = null
    override val layoutRes: Int
        get() = R.layout.fragment_order_panel

    override fun initUI(savedInstanceState: Bundle?) {

        if(savedInstanceState == null)
            fetchListQueue()
    }


    private lateinit var mAdapter: OrderPanelAdapterV1
    private var queue = ArrayList<QueueItem>()
    private var filterType = NEARBY


    private val orderPanelVM by sharedViewModel<OrderPanelViewModel>()


    private val sharedViewModel by activityViewModels<SharedViewModel>()


    private val orderDetailsViewModel by viewModels<OrderDetailsViewModel>()


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initUI()

        listenSocketMethods()

        addListeners()

        addObservers()

        initQueueAdapter()

    }


    private fun listenSocketMethods() {
//        mainModel.listenSocketMethods()
    }

    private fun initUI() {
        checkOnlineStatus(MainActivity.instance!!.isConnected)
    }

    private fun fetchListQueue() {


        checkInternetConnection{

            getCurrentLocation{

                it?: return@getCurrentLocation

                orderPanelVM.currentLocaton = it

                val latLng = it.let { LatLng(it.latitude , it.longitude) }
                orderPanelVM.getOrderQueue(latLng , filterType)

//            mainModel.getOrderQueue(latLng?.latitude, latLng?.longitude, filterType)

            }

        }



    }


    private fun initQueueAdapter() {

         orderQueuelistItemsUtils = ListItemsUtils(context , binding.rvListQueue , binding.swiperefreshOrderPanel)

        mAdapter = OrderPanelAdapterV1(
                mContext = requireContext(),
                currentLatLng = orderPanelVM.currentLocaton,
                refresh = {refresh()}){ onOrderItemClick(it) }


        binding.rvListQueue.apply {
            layoutManager = LinearLayoutManager(activity)
        }

        orderQueuelistItemsUtils?.listAdapter = mAdapter

        orderQueuelistItemsUtils?.refresh = {refresh()}

    }

    private fun onOrderItemClick(it: OrderModel?) {
        Timber.e("order id ${it?.id}")


        if(it == null) {
            doToast(requireContext() , getString(R.string.orderNotFound))
            return
        }

        it.id?.let { it1 -> navigateToHome(it1) }
    }

    private fun refresh() {
        fetchListQueue()
    }

    private fun addObservers() {

        /*orderDetailsViewModel.oldOrderDetailsLiveData.observe(viewLifecycleOwner, Observer { orderDetails ->
            if (orderDetails == null) return@Observer
            val filter = mAdapter.listQueueOrders.filter { it.id == orderDetails.response.order.id }
            if (filter.isEmpty()) {
                queue.add(convertOrderDetailsToOrderQueue(orderDetails.response.order))
                mAdapter.notifyItemInserted(queue.size - 1)
                visibleOrderList()
            }

        })*/

        /*sharedViewModel.fcmNewOrder.observe(viewLifecycleOwner, Observer {
            if (it == null) return@Observer
            Log.d("TestingNewOrder ", "fcmNewOrder liveData id" + it)
            orderDetailsViewModel.getOldOrdersDetails(it)

        })
*/

        MainActivity.instance?.statusLiveDate?.observe(viewLifecycleOwner, Observer { isOnline ->
            checkOnlineStatus(isOnline)
        })


        /*mainModel.orderQueueLiveData.observe(viewLifecycleOwner, Observer { queueList ->
            if (queueList.isNullOrEmpty())
                return@Observer
            displayQueueOrders(queueList)
            // Hide swipe to refresh icon animation
//            swipeRefresh.isRefreshing = false
        })*/

        orderPanelVM.orderQueueRes.observe(viewLifecycleOwner, Observer {
            orderQueuelistItemsUtils?.updateData(it)
        })

        orderPanelVM.addOrderToQueueFromSocket.observe(viewLifecycleOwner, Observer {
//            mAdapter.addItem(it)
            orderPanelVM.refresh()
        })

        orderPanelVM.removeOrderFromListQueueSocket.observe(viewLifecycleOwner, Observer {
//            mAdapter.removeItem(it)
            orderPanelVM.refresh()
        })

        orderPanelVM.orderedCanceledSocket.observe(viewLifecycleOwner, Observer {
//            mAdapter.removeItem(it)
            orderPanelVM.refresh()
        })

    }

    private fun displayQueueOrders(queueList: List<QueueItem>?) {
        /*if (!MainActivity.instance?.isConnected!!) {
            showNotConnected()
            return
        }

        if (queueList == null)
            return

        if (queueList.isEmpty()) {
            hideOrdersList()
            return
        }

        visibleOrderList()

        queue.clear()
        queue.addAll(queueList)
        mAdapter.notifyDataSetChanged()*/
    }

    private fun checkOnlineStatus(isOnline: Boolean? = MainActivity.instance?.isConnected) {

        when {
            !isOnline!! -> showNotConnected()
            queue.isNotEmpty() -> visibleOrderList()
            else -> visibleOrderList()
        }

    }

    private fun visibleOrderList() {
        try {

            binding.orderPanelCotainer.let {
                it.removeAllViews()
                it.addView(binding.orderPanelContent)
            }
        } catch (e: Exception) {

        }
    }

    private fun showNotConnected() {
        try {

            binding.orderPanelCotainer.let {
                it.removeAllViews()
                it.addView(inflateLayout(R.layout.layout_not_connected))
            }
        } catch (e: Exception) {

        }
    }


    private fun addListeners() {
        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            requireActivity().moveTaskToBack(true)
        })


        binding.tvNearby.setOnClickListener {
            if (filterType != NEARBY) {
                filterType = NEARBY
                setTapsBackground(tvNearby, tvHighestPrice, NEARBY, requireActivity())
                fetchListQueue()
            }
        }

        binding.tvHighestPrice.setOnClickListener {
            if (filterType != HIGHEST_PRICE) {
                filterType = HIGHEST_PRICE
                setTapsBackground(tvHighestPrice, tvNearby, HIGHEST_PRICE, requireActivity())
                fetchListQueue()
            }
        }

    }

    override fun onListQueueOrdersItemClick(position: Int) {


        checkInternetConnection{

        }

        if (!checkInternet(requireContext())) {
            return
        }

        // to accept one order only
//        if (FastSave.getInstance().getString(ORDER_ID, "").isNotEmpty()) {
//            showErrorToast(activity!!, getString(R.string.you_have_running_order))
//            return
//        }

        if (queue.isEmpty())
            return

        if (position >= queue.size)
            return

        navigateToHome(queue[position].id)


    }

    private fun navigateToHome(orderId: String) {

        if(activity is MainActivity){
            (activity as MainActivity).navigateToMapOrderDetailsFragment(orderId )
        }
    }

//    override fun onPauseFragment() {
//
//    }
//
//    override fun onResumeFragment() {
//        if (!isAdded)
//            return
//
////        fetchListQueue()
////        checkOnlineStatus()
//    }

    fun convertOrderDetailsToOrderQueue(item: com.mnasat.nashmi.courier.model.old_order_details.Order): QueueItem {

        val queueItem = QueueItem()
        val pickupLocation = PickupLocation()
        queueItem.deliveryFee = item.deliveryFee
        queueItem.distance = item.distance
        queueItem.extraFee = item.extraFee
        queueItem.extraStoreFee = item.extraStoreFee
        queueItem.id = item.id
        queueItem.orderType = item.orderType
        queueItem.pickupLocationDetails = item.pickupLocationDetails
        pickupLocation.latitude = item.pickupLocation.latitude
        pickupLocation.longitude = item.pickupLocation.longitude
        queueItem.pickupLocation = pickupLocation

        return queueItem
    }


    override fun onResume() {
        super.onResume()
        registerFCMNewOrder(true)
        registerFCMCancelOrder(true)
    }

    override fun onPause() {
        super.onPause()
        registerFCMNewOrder(false)
        registerFCMCancelOrder(false)
    }

    fun registerFCMNewOrder(register : Boolean){


        try {
            if(register){
                LocalBroadcastManager.getInstance(requireContext()).registerReceiver(
                        mfcmNewOrder, IntentFilter(NotificationType.NEW_ORDER))
            }else
                LocalBroadcastManager.getInstance(requireContext()).unregisterReceiver(mfcmNewOrder)

        }catch (ex : Exception){
            ex.printStackTrace()
        }


    }

    fun registerFCMCancelOrder(register : Boolean){


        try {
            if(register) {
                LocalBroadcastManager.getInstance(requireContext()).registerReceiver(
                        mFCMOrderCancelledBySystem, IntentFilter(NotificationType.ORDER_CANCELED_BY_SYSTEM))
            }else
                LocalBroadcastManager.getInstance(requireContext()).unregisterReceiver(mFCMOrderCancelledBySystem)
        }catch (ex : Exception){
            ex.printStackTrace()
        }


    }



    private val mfcmNewOrder = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            checkInternetConnection{
                Timber.e( "NewOrder id %s", intent.extras?.getString("fcmOrderId"))

                orderPanelVM.onNewOrderFromFCM(viewLifecycleOwner , intent.extras?.getString("fcmOrderId"))

            }
        }
    }

    private val mFCMOrderCancelledBySystem = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (NetworkingUtils.isNetworkConnected) {
                Timber.e("Order Cancelled by system")
                orderPanelVM.onCancelOrderFromFCM(intent.extras?.getString("fcmOrderId"))
            }
        }
    }


    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        fusedLocationModel?.onRequestPermissionsResult(requestCode, permissions, grantResults)

    }

}
