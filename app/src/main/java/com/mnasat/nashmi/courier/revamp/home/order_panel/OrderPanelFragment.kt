package com.mnasat.nashmi.courier.revamp.home.order_panel


import android.os.Bundle
import android.view.View
import androidx.activity.addCallback
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.gms.maps.model.LatLng
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentOrderPanelBinding
import com.mnasat.nashmi.courier.model.queue.QueueItem
import com.mnasat.nashmi.courier.revamp.base_integration.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.revamp.base_integration.ListItemsUtils
import com.mnasat.nashmi.courier.revamp.order.OrderModel
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.multiple.bean.OrdersFilter.HIGHEST_PRICE
import com.mnasat.nashmi.courier.ui.multiple.bean.OrdersFilter.NEARBY
import com.mnasat.nashmi.courier.ui.multiple.other.ListQueueAdapter
import com.mnasat.nashmi.courier.ui.multiple.other.setTapsBackground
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

                if(it == null){
                    binding.swiperefreshOrderPanel.isRefreshing = false
                    return@getCurrentLocation
                }

                orderPanelVM.currentLocaton = it

                val latLng = it.let { LatLng(it.latitude , it.longitude) }
                orderPanelVM.getOrderQueue(latLng , filterType)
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

        MainActivity.instance?.statusLiveDate?.observe(viewLifecycleOwner, Observer { isOnline ->
            checkOnlineStatus(isOnline)
        })


        orderPanelVM.orderQueueRes.observe(viewLifecycleOwner, Observer {
            orderQueuelistItemsUtils?.updateData(it)
        })

        orderPanelVM.addOrderToQueueFromSocket.observe(viewLifecycleOwner, Observer {
            orderPanelVM.refresh()
        })

        orderPanelVM.removeOrderFromListQueueSocket.observe(viewLifecycleOwner, Observer {
            orderPanelVM.refresh()
        })

        orderPanelVM.orderedCanceledSocket.observe(viewLifecycleOwner, Observer {
            orderPanelVM.refresh()
        })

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

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        fusedLocationModel?.onRequestPermissionsResult(requestCode, permissions, grantResults)

    }

}
