package com.mnasat.nashmi.courier.revamp.home.order_panel


import android.content.Context
import android.location.Location
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.activity.addCallback
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.gms.maps.model.LatLng
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentOrderPanelBinding
import com.mnasat.nashmi.courier.model.drivier_status.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.model.queue.QueueItem
import com.mnasat.nashmi.courier.revamp.base_integration.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.revamp.base_integration.ListItemsUtils
import com.mnasat.nashmi.courier.revamp.home.main.MainFragmentViewModel
import com.mnasat.nashmi.courier.revamp.order.OrderModel
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.multiple.bean.OrdersFilter.HIGHEST_PRICE
import com.mnasat.nashmi.courier.ui.multiple.bean.OrdersFilter.NEARBY
import com.mnasat.nashmi.courier.ui.multiple.other.ListQueueAdapter
import com.mnasat.nashmi.courier.ui.multiple.other.setTapsBackground
import com.mnasat.nashmi.courier.ui.multiple.runningOrders.RunningOrderVM
import com.mnasat.nashmi.courier.utilis.VibrationUtils
import com.mnasat.nashmi.courier.utilis.checkInternet
import com.mnasat.nashmi.courier.utilis.doToast
import kotlinx.android.synthetic.main.fragment_order_panel.*
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel
import timber.log.Timber


class OrderPanelFragment : CourierAppBaseAFragment<FragmentOrderPanelBinding>(), ListQueueAdapter.OnListQueueOrdersItemClickListener {

    private var currentLatLng: LatLng? = null

    val runningOrderVM by viewModel<RunningOrderVM>()

    private val orderPanelVM by viewModel<OrderPanelViewModel>()

    private var orderQueuelistItemsUtils: ListItemsUtils? = null

    override val layoutRes: Int
        get() = R.layout.fragment_order_panel


    private lateinit var mAdapter: OrderPanelAdapterV1
    private var queue = ArrayList<QueueItem>()
    private var filterType = NEARBY

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        getCurrentLocation {
            it ?: return@getCurrentLocation
            currentLatLng = LatLng(it.latitude, it.longitude)
        }

        initSwitchBtn()

        addListeners()

        addObservers()

        initQueueAdapter()

    }

    override fun initUI(savedInstanceState: Bundle?) {

        if (savedInstanceState == null)
            fetchListQueue()
    }

    private fun initSwitchBtn() {

        Timber.e("initSwitchBtn")

        orderPanelVM.changeDriverStatusLiveData.value = null
        orderPanelVM.getDriverStatusLiveData.value = null
        runningOrderVM.runningOrdersLiveData.value = null

        orderPanelVM.getDriverStatusLiveData.observe(viewLifecycleOwner, Observer {
            if (it?.response == null)
                return@Observer
            orderPanelVM.statusLiveDate.value = it?.response?.isOnline
        })

        orderPanelVM.changeDriverStatusLiveData.observe(viewLifecycleOwner, Observer {
            it ?: return@Observer
            orderPanelVM.statusLiveDate.value = it.response.isOnline
        })


        orderPanelVM.statusLiveDate.observe(viewLifecycleOwner, Observer {
            it ?: return@Observer
            VibrationUtils.playVibrationTick(requireContext(), 75)
            updateViewBasedConnected(it)
        })

        runningOrderVM.runningOrdersLiveData.observe(viewLifecycleOwner, Observer {
            hideDialogLoading()
            it ?: return@Observer
            switchConnect(!it.response.isNullOrEmpty())
        })

        toggleSwitch?.setOnToggledListener { _, isOn ->
            activity?.runOnUiThread {
                checkInternetConnection {
                    getCurrentLocation {
                        it ?: return@getCurrentLocation
                        currentLatLng = LatLng(it.latitude, it.longitude)
                        if (isOn) {
                            changeDriverState(isOn)
                        } else {
                            showDialogLoading()
                            runningOrderVM.getRunningOrders()
                        }
                    }
                }
            }
        }
    }

    private fun updateViewBasedConnected(isOnline: Boolean) {
        Timber.e("isOnline $isOnline")
        checkOnlineStatus(isOnline)

        if(toggleSwitch?.isOn != isOnline)
            toggleSwitch?.isOn = isOnline
    }

    private fun checkOnlineStatus(isOnline: Boolean) {
        when(isOnline) {
            false -> showNotConnected()
            else -> visibleOrderList()
        }

    }

    private fun changeDriverState(isOn: Boolean) {
        orderPanelVM.changeDriverStatus(ChangeDriverStatusModel().apply {
            isOnline = isOn
            latitude = currentLatLng?.latitude
            longitude = currentLatLng?.longitude
        })
    }

    private fun switchConnect(hasOrder: Boolean) {

        if (hasOrder) {
            doToast(requireContext(), getString(R.string.you_have_running_order))
            Handler(Looper.getMainLooper()).postDelayed({ toggleSwitch?.isOn = true }, 400)
            if (currentLatLng == null) {
                doToast(requireContext(), getString(R.string.open_gps))
                return
            }

        } else {
            changeDriverState(false)
        }
    }


    private fun fetchListQueue() {

        checkInternetConnection {

            getCurrentLocation {

                if (it == null) {
                    binding.swiperefreshOrderPanel.isRefreshing = false
                    return@getCurrentLocation
                }

                // todo replace after testing
                val location = Location("")
                location.latitude = 29.965050619011372
                location.longitude = 31.248923242092129
                orderPanelVM.currentLocaton = location

                val latLng = it.let { LatLng(29.965050619011372,31.248923242092129) }
                orderPanelVM.getOrderQueue(latLng, filterType)
            }
        }
    }


//    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
//        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
//        fusedLocationModel?.onRequestPermissionsResult(requestCode, permissions, grantResults)
//
//    }

    private fun initQueueAdapter() {

        orderQueuelistItemsUtils = ListItemsUtils(context, binding.rvListQueue, binding.swiperefreshOrderPanel)

        mAdapter = OrderPanelAdapterV1(
                mContext = requireContext(),
                currentLatLng = orderPanelVM.currentLocaton,
                refresh = { refresh() }) { onOrderItemClick(it) }


        binding.rvListQueue.apply {
            layoutManager = LinearLayoutManager(activity)
        }

        orderQueuelistItemsUtils?.listAdapter = mAdapter

        orderQueuelistItemsUtils?.refresh = { refresh() }

    }

    private fun onOrderItemClick(it: OrderModel?) {
        Timber.e("order id ${it?.id}")


        if (it == null) {
            doToast(requireContext(), getString(R.string.orderNotFound))
            return
        }

        it.id?.let { it1 -> navigateToHome(it1) }
    }

    private fun refresh() {
        fetchListQueue()
    }

    private fun addObservers() {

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


        checkInternetConnection {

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

        if (activity is MainActivity) {
            (activity as MainActivity).navigateToMapOrderDetailsFragment(orderId)
        }
    }

   /* override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        fusedLocationModel?.onRequestPermissionsResult(requestCode, permissions, grantResults)
    }*/


    override fun onAttach(context: Context) {
        super.onAttach(context)
        Timber.e("onAttach")

        if(context is MainActivity)
            context.orderPanelFragment = this
    }

    fun getDriverState(): LiveData<Boolean?>? {
        return orderPanelVM.statusLiveDate
    }

}
