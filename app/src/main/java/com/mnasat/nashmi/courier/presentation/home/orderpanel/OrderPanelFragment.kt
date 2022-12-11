package com.mnasat.nashmi.courier.presentation.home.orderpanel


import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.location.Location
import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import androidx.activity.addCallback
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import base.shgardi.basestructure.presentation.authentication.suspention.TempSuspendedActivity
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentOrderPanelBinding
import com.mnasat.nashmi.courier.domain.models.requests.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.presentation.base.CourierLocationBaseFragment
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity
import com.mnasat.nashmi.courier.presentation.home.progress.ProgressContainerFragment
import com.mnasat.nashmi.courier.presentation.home.runningorders.RunningOrderViewModel
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.orders.OrderItemUiState
import com.mnasat.nashmi.courier.presentation.orders.orderpanel.OrderPanelItemUiState
import com.mnasat.nashmi.courier.presentation.utiles.ListItemsUtils
import com.mnasat.nashmi.courier.presentation.utiles.OrdersFilter.HIGHEST_PRICE
import com.mnasat.nashmi.courier.presentation.utiles.OrdersFilter.NEARBY
import com.mnasat.nashmi.courier.presentation.utiles.Suspend
import com.mnasat.nashmi.courier.presentation.utiles.UpdateDriverLocationSingle
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import com.mnasat.nashmi.courier.ui.multiple.other.setActiveAndDimmedViewBackgroundDrawable
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
class OrderPanelFragment : CourierLocationBaseFragment<FragmentOrderPanelBinding>(),
    OrderPanelListener {

    private var orderPanelAdapter: OrderPanelAdapter? = null
    private var currentLatLng: Location? = null
    private val runningOrderVM by activityViewModels<RunningOrderViewModel>()
    private val orderPanelVM by activityViewModels<OrderPanelViewModel>()
    private var queueUtils: ListItemsUtils? = null
    private lateinit var mAdapter: OrderPanelAdapter
    private var filterType = NEARBY

    @Inject
    lateinit var updateDriverLocationSingle: UpdateDriverLocationSingle

    override val layoutRes: Int
        get() = R.layout.fragment_order_panel

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        addListeners()
        addObservers()
        bindUI()
        addProgressBarContainerFragment()
        initUiState()
        initSwipeToRefresh()
        initOrdersListRecyclarView()
        initGetLocation()
        initOfflineToggle()
    }

    private fun initGetLocation() {
        getCurrentLocation { orderPanelVM.initOrderPanel(it) }
    }

    private fun initUiState() {
        lifecycleScope.launchWhenResumed {
            orderPanelVM.orderPanelState.collectLatest {
                Timber.e("orderPanelVM.orderPanelState.collectLatest $it")
                when (it) {
                    is OrderPanelUiState.GetDriverStatusLoading -> onDriverStatusLoading()
                    is OrderPanelUiState.LocationLoading -> onLocationLoading()
                    is OrderPanelUiState.LocationError -> onLocationError()
                    is OrderPanelUiState.OrderQueueLoading -> orderQueueLoading()
                    is OrderPanelUiState.OrderQueueSuccess -> {
                        hideSwipeToRefresh()
                        val driverStatus = it.driverStatus
                        onDriverStatusChanged(driverStatus)
                        setOrderQueueItems(it.ordersList)
                    }
                }
            }
        }
    }

    private fun onDriverStatusChanged(driverStatus: DriverStatusUiState.DriverStatus?) {
        driverStatus ?: return
        val isOn = driverStatus.isOn
        setOfflineToggle(isOn)
        enableOfflineToggle(driverStatus.enabled)
        updateNotConnectedText(isOn , driverStatus.enabled)
        stopTimer()
    }

    private fun setOfflineToggle(isOn: Boolean) {
        binding.toggleSwitch.isOn = isOn
    }

    private fun enableOfflineToggle(enabled: Boolean) {
        binding.toggleSwitch.isEnabled = enabled
    }


    private fun initSwipeToRefresh() {
        binding.swiperefreshOrderPanel.setOnRefreshListener {
            onRefresh()
        }
    }

    private fun onRefresh() {
        getCurrentLocation {
            orderPanelVM.refresh(it)
        }
    }

    private fun initOrdersListRecyclarView() {
        orderPanelAdapter = OrderPanelAdapter(this)
        binding.rvListQueue.adapter = orderPanelAdapter
    }

    private fun onDriverStatusLoading() {
        enableOfflineToggle(false)
        showSwipeToRefresh()
    }


    private fun onLocationLoading() {
        enableOfflineToggle(false)
        showSwipeToRefresh()
    }

    private fun orderQueueLoading() {
        showSwipeToRefresh()
    }


    private fun setOrderQueueItems(items: List<OrderItemUiState<OrderPanelListener>>) {
        lifecycleScope.launchWhenResumed {
            orderPanelAdapter?.submitList(items)
        }
    }

    private fun initOfflineToggle() {
        binding.toggleSwitch.setOnToggledListener {  _ , b->
            orderPanelVM.onOfflineStatusChanged(b)
        }
    }

    private fun onLocationError() {
        hideSwipeToRefresh()
        showLocationError()
    }

    private fun addProgressBarContainerFragment() {
        ProgressContainerFragment.startFragment(
            childFragmentManager,
            R.id.order_panel_progress_container,
            javaClass.simpleName
        )
    }

    private fun bindUI() {
        binding.fragment = this
    }


    private fun changeDriverConnectionStatus() {
        orderPanelVM.changeDriverStatus(
            ChangeDriverStatusModel(
                orderPanelVM.driverStatus.value.driverStatus?.isOn?.not() ?: false,
                currentLatLng?.latitude,
                currentLatLng?.longitude
            )
        )
    }

    private fun observeDriverConnectionStatus() {
//        binding.toggleSwitch.setOnToggledListener { _, _ ->
//            val savedOnState = orderPanelVM.driverStatus.value.driverStatus?.isOn ?: false
//            if (binding.toggleSwitch.isOn != savedOnState)
//                changeDriverConnectionStatus()
//        }
//
//        //observeLoading state
//        viewLifecycleOwner.lifecycleScope.launch {
//            repeatOnLifecycle(Lifecycle.State.RESUMED) {
//                orderPanelVM.driverStatus.map { it.isLoading }
//                    .distinctUntilChanged()
//                    .collectLatest {
//                        if (it)
//                            showSwipeToRefresh()
//                        else {
//                            hideSwipeToRefresh()
//                            hideDialogLoading()
//                        }
//                    }
//            }
//        }
//
//        viewLifecycleOwner.lifecycleScope.launch {
//            repeatOnLifecycle(Lifecycle.State.RESUMED) {
//                orderPanelVM.driverStatus.mapNotNull { it.driverStatus?.isOn }.collectLatest {
//                    binding.toggleSwitch.isOn = it
//                    onToggleSwitchChanged(it)
//                }
//            }
//        }


        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.CREATED) {
                orderPanelVM.driverStatus.filter { it.isLoading.not() }
                    .mapNotNull { it.driverStatus }.collectLatest { driverStatus ->
                        stopTimer()
                        if (driverStatus.isActive.not()) {
                            requireContext().sendBroadcast(Intent(MainActivity.SHOW_WAITING_FOR_REVIEW_DIALOG_FILTER))
                        } else if (driverStatus.isTempSuspended) {
                            prepareTimer(driverStatus.suspensionTime)
                            requireContext().sendBroadcast(Intent(MainActivity.SHOW_TEMP_SUSPENDED_DIALOG).apply {
                                putExtra(
                                    MainActivity.TEMP_SUSPENSION_OBJECT, Suspend(
                                        isTempSuspenden = true,
                                        reason = driverStatus.reason,
                                        suspendedTill = driverStatus.suspensionTime
                                    )
                                )
                            })
                        }
                    }
            }
        }
    }

    private fun prepareTimer(time: Long) {
        binding.tvTimer.isVisible = true
        if (time > 0)
            startTimer(time)
    }

    private fun stopTimer() {
        hideTimerView()
        timer?.cancel()
    }

    private fun hideTimerView() {
        binding.tvTimer.isVisible = false
    }


    private var timer: CountDownTimer? = null

    @Synchronized
    private fun startTimer(suspensionTime: Long) {
        timer?.cancel()
        timer = object : CountDownTimer(suspensionTime, 1000 * 60L) {
            @SuppressLint("SetTextI18n")
            override fun onTick(p0: Long) {
                var time = p0

                val days = (time / TempSuspendedActivity.DAYS_FACTOR)
                time -= (days * TempSuspendedActivity.DAYS_FACTOR)
                val hours = time / TempSuspendedActivity.HOURS_FACTOR
                time -= (hours * TempSuspendedActivity.HOURS_FACTOR)
                val minutes = time / TempSuspendedActivity.MINUTES_FACTOR

                val str = StringBuilder()

                if (days < 10)
                    str.append("0")
                str.append(days.toString()).append(getString(R.string.day)).append(":")

                if (hours < 10)
                    str.append("0")
                str.append(hours.toString()).append(getString(R.string.hour)).append(":")

                if (minutes < 10)
                    str.append("0")
                str.append(minutes.toString()).append(getString(R.string.minute))

                binding.tvTimer.text = str.toString()
            }

            override fun onFinish() {
                hideTimerView()
                onTimerFinished()
            }

        }.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
    }

    private fun onTimerFinished() {
        requireContext().sendBroadcast(Intent(MainActivity.ON_SUSPENSION_TIME_FINISHED))
    }


    @Synchronized
    private fun updateNotConnectedText(isOnline : Boolean , enabled: Boolean) {
        val textRes = when{
            isOnline && enabled.not() -> R.string.you_cant_do_that
            isOnline -> R.string.ready_for_receive_orders
            else -> R.string.you_cant_receive_orders
        }
        updateConnectionStatusText(getString(textRes))
    }

    @Synchronized
    private fun updateConnectionStatusText(text: String) {
        binding.tvNotConnected.text = text
    }

//    @Synchronized
//    private fun onToggleSwitchChanged(isOn: Boolean) {
//        updateDriverLocationSingle.enableUpdateLocation(isOn)
//        updateNotConnectedText()
//        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.Main) {
//            handleConnectedLayout(isOn)
//        }
//    }
//
//    private fun initQueueAdapter() {
//        queueUtils = ListItemsUtils(context, binding.rvListQueue, binding.swiperefreshOrderPanel)
//        mAdapter = OrderPanelAdapter(
//            mContext = requireContext(),
//            currentLatLng = getCurrentLocation(),
//            refresh = { refresh() }) { onOrderItemClick(it) }
//        binding.rvListQueue.apply {
//            layoutManager = LinearLayoutManager(activity)
//        }
//        queueUtils?.listAdapter = mAdapter
//        queueUtils?.refresh = { refresh() }
//    }


    private fun onOrderItemClick(it: OrderModel?) {
        if (it == null) {
            doToast(requireContext(), getString(R.string.orderNotFound))
            return
        }

        it.id?.let { it1 -> navigateToMapOrderDetails(it1, it.deliveryFee) }
    }

    private fun refresh() {
        MainActivity.sendRefreshOrderPanelBoradCast(context, filterType)
    }

    private fun addObservers() {
//        runningOrderVM.runningOrdersLiveData.observe(viewLifecycleOwner) {
//            val runningOrdersCount = it.data?.size
//            binding.toggleSwitch.isEnabled = ((runningOrdersCount ?: 0) > 0).not()
//            updateNotConnectedText()
//        }
//
//        orderPanelVM.addOrderToQueueFromSocket.observe(viewLifecycleOwner, Observer {
//            Timber.e("$it")
//            it ?: return@Observer
//            mAdapter.setLastLocation(it.first)
//            queueUtils?.updateData(NetworkResource.success(it.second))
//        })
//
//        orderPanelVM.removeOrderFromListQueueSocket.observe(viewLifecycleOwner, Observer {
//            Timber.e("$it")
//            it ?: return@Observer
//            mAdapter.setLastLocation(it.first)
//            queueUtils?.updateData(NetworkResource.success(it.second))
//        })
//
//        orderPanelVM.orderedCanceledSocket.observe(viewLifecycleOwner) {
//            orderPanelVM.refresh()
//        }
//
//        orderPanelVM.orderedUpdatedSocket.observe(viewLifecycleOwner) {
//            orderPanelVM.refresh()
//        }
    }

    private fun hideSwipeToRefresh() {
        binding.swiperefreshOrderPanel.isRefreshing = false
    }

    private fun showSwipeToRefresh() {
        binding.swiperefreshOrderPanel.isRefreshing = true
    }


    private fun addListeners() {
        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            requireActivity().moveTaskToBack(true)
        })


        binding.tvNearby.setOnClickListener {
            if (filterType != NEARBY) {
                filterType = NEARBY
                setActiveAndDimmedViewBackgroundDrawable(
                    binding.tvNearby,
                    binding.tvHighestPrice,
                    NEARBY,
                    requireActivity()
                )
                refresh()
            }
        }

        binding.tvHighestPrice.setOnClickListener {
            if (filterType != HIGHEST_PRICE) {
                filterType = HIGHEST_PRICE
                setActiveAndDimmedViewBackgroundDrawable(
                    binding.tvHighestPrice,
                    binding.tvNearby,
                    NEARBY,
                    requireActivity()
                )
                refresh()
            }
        }
    }

    private fun navigateToMapOrderDetails(orderId: String, integrationDeliveryFee: Double?) {
        if (activity is MainActivity) {
            (activity as MainActivity).navigateToMapOrderDetailsFragment(
                orderId,
                integrationDeliveryFee
            )
        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is MainActivity)
            context.orderPanelFragment = this
    }

    override fun initUI(savedInstanceState: Bundle?) {

    }

    override fun onOrderItemClick(item: OrderPanelItemUiState) {
        TODO("Not yet implemented")
    }

}
