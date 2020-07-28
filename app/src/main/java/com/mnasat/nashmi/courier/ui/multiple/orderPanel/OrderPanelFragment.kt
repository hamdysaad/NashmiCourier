package com.mnasat.nashmi.courier.ui.multiple.orderPanel

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.addCallback
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.queue.PickupLocation
import com.mnasat.nashmi.courier.model.queue.QueueItem
import com.mnasat.nashmi.courier.ui.SocketViewModel
import com.mnasat.nashmi.courier.ui.activity.base.BaseFragment
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.main.SharedViewModel
import com.mnasat.nashmi.courier.ui.activity.order_details.OrderDetailsViewModel
import com.mnasat.nashmi.courier.ui.multiple.bean.OrdersFilter.HIGHEST_PRICE
import com.mnasat.nashmi.courier.ui.multiple.bean.OrdersFilter.NEARBY
import com.mnasat.nashmi.courier.ui.multiple.main.MainFragment
import com.mnasat.nashmi.courier.ui.multiple.main.MainFragmentViewModel
import com.mnasat.nashmi.courier.ui.multiple.other.FragmentLifecycle
import com.mnasat.nashmi.courier.ui.multiple.other.ListQueueAdapter
import com.mnasat.nashmi.courier.ui.multiple.other.setTapsBackground
import com.mnasat.nashmi.courier.utilis.NetworkingUtils
import com.mnasat.nashmi.courier.utilis.ORDER_ID_LIST_QUEUE
import com.mnasat.nashmi.courier.utilis.checkInternet
import kotlinx.android.synthetic.main.fragment_order_panel.*


class OrderPanelFragment : BaseFragment(), ListQueueAdapter.OnListQueueOrdersItemClickListener, FragmentLifecycle {
    private lateinit var mAdapter: OrderPanelAdapter
    private var queue = ArrayList<QueueItem>()
    private var filterType = NEARBY
    private val mainModel by viewModels<MainFragmentViewModel>()
    private val socketViewModel by activityViewModels<SocketViewModel>()
    private val sharedViewModel by activityViewModels<SharedViewModel>()
    private val orderDetailsViewModel by viewModels<OrderDetailsViewModel>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_order_panel, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initUI()

        listenSocketMethods()

        addListeners()

        addObservers()

        initQueueAdapter()

    }


    private fun listenSocketMethods() {
        socketViewModel.listenSocketMethods()
    }

    private fun initUI() {
        checkOnlineStatus(MainActivity.instance!!.isConnected)
    }

    private fun fetchListQueue() {
        if (!NetworkingUtils.isNetworkConnected)
            return


        val latLng = MainActivity.instance?.currentLatLng

        mainModel.getOrderQueue(latLng?.latitude, latLng?.longitude, filterType)
    }


    private fun initQueueAdapter() {
        mAdapter = OrderPanelAdapter(queue, requireContext(), this)
        rvListQueue.apply {
            layoutManager = LinearLayoutManager(activity)
            adapter = mAdapter
        }
    }

    private fun addObservers() {

        orderDetailsViewModel.oldOrderDetailsLiveData.observe(viewLifecycleOwner, Observer { orderDetails ->
            if (orderDetails == null) return@Observer
            val filter = mAdapter.listQueueOrders.filter { it.id == orderDetails.response.order.id }
            if (filter.isEmpty()) {
                queue.add(convertOrderDetailsToOrderQueue(orderDetails.response.order))
                mAdapter.notifyItemInserted(queue.size - 1)
                visibleOrderList()
            }

        })
        sharedViewModel.fcmNewOrder.observe(viewLifecycleOwner, Observer {
            if (it == null) return@Observer
            Log.d("TestingNewOrder ", "fcmNewOrder liveData id" + it)
            orderDetailsViewModel.getOldOrdersDetails(it)


        })
        MainActivity.instance?.statusLiveDate?.observe(viewLifecycleOwner, Observer { isOnline ->
            checkOnlineStatus(isOnline)
        })

        socketViewModel.addToOrderQueueLiveData.observe(viewLifecycleOwner, Observer { addedItem ->
            if (queue.contains(addedItem))
                return@Observer

            // to make filter to check if item is in adapter or not
            val filter = mAdapter.listQueueOrders.filter { it.id == addedItem.id }
            if (filter.isEmpty()) {
                queue.add(addedItem)
                mAdapter.notifyItemInserted(queue.size - 1)
                mAdapter.notifyDataSetChanged()
                visibleOrderList()
            }
        })

        socketViewModel.removedFromQueueLiveData.observe(viewLifecycleOwner, Observer { orderId ->

            val removedIndex = queue.indexOfFirst { it.id == orderId }

            if (removedIndex == -1)
                return@Observer

            queue.removeAt(removedIndex)
            mAdapter.notifyItemRemoved(removedIndex)
            mAdapter.notifyDataSetChanged()

            if (queue.isEmpty())
                hideOrdersList()
        })

        mainModel.orderQueueLiveData.observe(viewLifecycleOwner, Observer { queueList ->
            displayQueueOrders(queueList)
            // Hide swipe to refresh icon animation
//            swipeRefresh.isRefreshing = false
        })

        MainFragment.instance?.model?.orderQueueLiveData?.observe(viewLifecycleOwner, Observer { queueList ->
            displayQueueOrders(queueList)
            // Hide swipe to refresh icon animation
//            swipeRefresh.isRefreshing = false
        })

    }

    private fun displayQueueOrders(queueList: List<QueueItem>?) {
        if (!MainActivity.instance?.isConnected!!) {
            showNotConnected()
            return
        }

        if (queueList == null)
            return

        if (queueList.isEmpty()) {
            queue.clear()
            hideOrdersList()
            return
        }

        visibleOrderList()

        queue.clear()
        queue.addAll(queueList)
        mAdapter.notifyDataSetChanged()
    }

    private fun checkOnlineStatus(isOnline: Boolean? = MainActivity.instance?.isConnected) {

        when {
            !isOnline!! -> showNotConnected()
            queue.isNotEmpty() -> visibleOrderList()
            else -> hideOrdersList()
        }

    }

    private fun visibleOrderList() {
        try {
            rvListQueue?.visibility = View.VISIBLE
            swiperefreshOrderPanel?.visibility = View.VISIBLE
            emptyViewContainer?.visibility = View.GONE
            clNotConnect.visibility = View.GONE
        } catch (e: Exception) {

        }
    }

    private fun hideOrdersList() {
        try {
            swiperefreshOrderPanel?.visibility = View.VISIBLE
            emptyViewContainer?.visibility = View.VISIBLE
            rvListQueue?.visibility = View.GONE
            clNotConnect.visibility = View.GONE
        } catch (e: Exception) {

        }
    }

    private fun showNotConnected() {
        try {
            swiperefreshOrderPanel.visibility = View.GONE
            clNotConnect.visibility = View.VISIBLE
        } catch (e: Exception) {

        }
    }


    private fun addListeners() {
        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            requireActivity().moveTaskToBack(true)
        })

        try {
            swiperefreshOrderPanel.setOnRefreshListener {
                fetchListQueue()
                swiperefreshOrderPanel.isRefreshing = false
            }
        } catch (e: Exception) {

        }

        tvNearby.setOnClickListener {
            if (filterType != NEARBY) {
                filterType = NEARBY
                setTapsBackground(tvNearby, tvHighestPrice, NEARBY, requireActivity())
                fetchListQueue()
            }
        }

        tvHighestPrice.setOnClickListener {
            if (filterType != HIGHEST_PRICE) {
                filterType = HIGHEST_PRICE
                setTapsBackground(tvHighestPrice, tvNearby, HIGHEST_PRICE, requireActivity())
                fetchListQueue()
            }
        }

//        swipeRefresh.setOnRefreshListener { fetchListQueue() }
    }

    override fun onListQueueOrdersItemClick(position: Int) {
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
        (activity as MainActivity).navController!!.popBackStack()
        (activity as MainActivity).navController!!.navigate(R.id.homeFragment, Bundle().apply {
            putString(ORDER_ID_LIST_QUEUE, orderId)
        })
    }

    override fun onPauseFragment() {
        if (!isAdded)
            return
    }

    override fun onResumeFragment() {
        if (!isAdded)
            return

        fetchListQueue()
        checkOnlineStatus()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        try {
            removeObservers()
        }catch (e:Exception){

        }
    }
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

    private fun removeObservers() {
        socketViewModel.socketErrorLiveData.removeObservers(viewLifecycleOwner)
        socketViewModel.driverAcceptedOrderLiveData.removeObservers(viewLifecycleOwner)
        socketViewModel.removedFromQueueLiveData.removeObservers(viewLifecycleOwner)
        socketViewModel.addedToHeatMapLiveData.removeObservers(viewLifecycleOwner)
        mainModel.getHeatMapLiveData.removeObservers(viewLifecycleOwner)
        MainActivity.instance?.statusLiveDate?.removeObservers(viewLifecycleOwner)
        socketViewModel.orderReceivedLiveData.removeObservers(viewLifecycleOwner)
        socketViewModel.orderDeclinedLiveData.removeObservers(viewLifecycleOwner)
        socketViewModel.isOrderCanceled.removeObservers(viewLifecycleOwner)
        socketViewModel.isStoreCanceled.removeObservers(viewLifecycleOwner)
        socketViewModel.orderDismissLiveData.removeObservers(viewLifecycleOwner)
    }

}
