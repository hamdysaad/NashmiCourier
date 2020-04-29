package com.mnasat.nashmi.courier.ui.multiple.orderPanel

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.addCallback
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.OrderStatus
import com.mnasat.nashmi.courier.model.queue.QueueItem
import com.mnasat.nashmi.courier.service.SignalRService
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivityViewModel
import com.mnasat.nashmi.courier.ui.fragment.BaseFragment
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
import com.mnasat.nashmi.courier.utilis.showErrorToast
import com.xwray.groupie.GroupAdapter
import com.xwray.groupie.ViewHolder
import kotlinx.android.synthetic.main.fragment_order_panel.*


class OrderPanelFragment : BaseFragment(), ListQueueAdapter.OnListQueueOrdersItemClickListener, FragmentLifecycle {
    private var listQueueAdapter = GroupAdapter<ViewHolder>()
    private var listQueueData = ArrayList<QueueItem>()
    private var filterType = NEARBY
    private val mainModel by viewModels<MainFragmentViewModel>()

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

        initAdapter()

    }


    private fun listenSocketMethods() {
        SignalRService.connected.observe(this, androidx.lifecycle.Observer { connected ->
            if (connected) {
                mainModel.listenSocketMethods()
            }
        })
    }

    private fun initUI() {
        if (!MainActivity.instance!!.isConnected) {
            rvListQueue.visibility = View.GONE
            emptyViewContainer.visibility = View.VISIBLE
            return
        }
    }

    private fun fetchListQueue() {
        if (!NetworkingUtils.isNetworkConnected)
            return

        if (!MainActivity.instance?.isConnected!!)
            return

        val latLng = MainFragment.instance?.currentLatLng

        mainModel.getOrderQueue(latLng?.latitude, latLng?.longitude, filterType)
    }

    private fun initAdapter() {
        listQueueData.clear()
        listQueueAdapter.clear()
        rvListQueue.apply {
            layoutManager = LinearLayoutManager(activity)
            adapter = listQueueAdapter
        }
    }

    private fun addObservers() {

        MainActivity.instance?.statusLiveDate?.observe(this, Observer { isOnline ->
            checkOnlineStatus(isOnline)
        })

        mainModel.addToOrderQueueLiveData.observe(this, Observer { addedItem ->
            val list = ArrayList<QueueItem>()
            list.add(addedItem)
            displayQueueOrders(list)
        })

        mainModel.removedFromQueueLiveData.observe(this, Observer { orderId ->
            removeItemFromQueue(orderId)
        })

        mainModel.orderQueueLiveData.observe(this, Observer {
            displayQueueOrders(it)
        })

        MainFragment.instance?.model?.orderQueueLiveData?.observe(this, Observer { queueList ->
            displayQueueOrders(queueList)
        })

    }

    private fun displayQueueOrders(queueList: List<QueueItem>?) {
        if (queueList == null)
            return

        if (queueList.isEmpty()) {
            hideOrdersList()
            return
        }

        visibleOrderList()

        setListQueueData(queueList)

    }

    private fun checkOnlineStatus(isOnline: Boolean? = MainActivity.instance?.isConnected) {
        if (isOnline!! && listQueueData.isNotEmpty())
            visibleOrderList()
        else
            hideOrdersList()
    }

    private fun visibleOrderList() {
        rvListQueue?.visibility = View.VISIBLE
        emptyViewContainer?.visibility = View.GONE
    }

    private fun hideOrdersList() {
        rvListQueue?.visibility = View.GONE
        emptyViewContainer?.visibility = View.VISIBLE
    }


    private fun setListQueueData(listQueueOrders: List<QueueItem>) {
        listQueueData.clear()
        listQueueAdapter.clear()
        listQueueData.addAll(listQueueOrders)
        listQueueData.map {
            listQueueAdapter.add(ListQueueAdapter(listQueueData, activity!!, null, this))
        }
    }

    private fun addItemToQueue(item: QueueItem) {
        listQueueData.clear()
        listQueueAdapter.clear()
        listQueueData.add(item)
        listQueueData.map {
            listQueueAdapter.add(ListQueueAdapter(listQueueData, activity!!, null, this))
        }
    }

    private fun removeItemFromQueue(orderId: String) {
        listQueueData.forEach {
            if (it.id == orderId) {
                listQueueData.remove(it)
                return@forEach
            }
        }

        displayQueueOrders(listQueueData)
    }

    private fun addListeners() {
        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            activity!!.moveTaskToBack(true)
        })

        tvNearby.setOnClickListener {
            if (filterType != NEARBY) {
                filterType = NEARBY
                setTapsBackground(tvNearby, tvHighestPrice, NEARBY, activity!!)
                fetchListQueue()
            }
        }

        tvHighestPrice.setOnClickListener {
            if (filterType != HIGHEST_PRICE) {
                filterType = HIGHEST_PRICE
                setTapsBackground(tvHighestPrice, tvNearby, HIGHEST_PRICE, activity!!)
                fetchListQueue()
            }
        }
    }

    override fun onListQueueOrdersItemClick(position: Int) {
        if (!checkInternet(context!!)) {
            return
        }

        val model = MainActivityViewModel()
        model.getDriverStates()
        model.mLDDriverStateResponse.observe(this, Observer {
            if (listQueueData.isEmpty())
                return@Observer

            if (it.response == null) {
                navigateToHome(listQueueData[position].id)
                return@Observer
            }

            if (it.response.order.orderStatus == OrderStatus.ASSIGNING_DRIVER) {
                navigateToHome(listQueueData[position].id)
                return@Observer
            }


            showErrorToast(activity!!, getString(R.string.you_have_running_order))
        })


    }

    private fun navigateToHome(orderId: String) {
        (activity as MainActivity).navController!!.popBackStack()
        (activity as MainActivity).navController!!.navigate(R.id.homeFragment, Bundle().apply {
            putString(ORDER_ID_LIST_QUEUE, orderId)
        })
    }

    override fun onPauseFragment() {

    }

    override fun onResumeFragment() {
        if (!isAdded)
            return

        fetchListQueue()
        checkOnlineStatus()
    }

}
