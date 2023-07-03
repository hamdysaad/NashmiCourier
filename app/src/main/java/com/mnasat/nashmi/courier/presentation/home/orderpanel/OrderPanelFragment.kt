package com.mnasat.nashmi.courier.presentation.home.orderpanel


import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import androidx.activity.addCallback
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentOrderPanelBinding
import com.mnasat.nashmi.courier.domain.usecases.orders.RunningOrders
import com.mnasat.nashmi.courier.presentation.base.CourierLocationBaseFragment
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity
import com.mnasat.nashmi.courier.presentation.home.main.MainFragmentViewModel
import com.mnasat.nashmi.courier.presentation.home.progress.ProgressContainerFragment
import com.mnasat.nashmi.courier.presentation.orders.OrderItemUiState
import com.mnasat.nashmi.courier.presentation.orders.orderpanel.OrderPanelItemUiState
import com.mnasat.nashmi.courier.presentation.utiles.ClickUtills
import com.mnasat.nashmi.courier.presentation.utiles.OrdersFilter.HIGHEST_PRICE
import com.mnasat.nashmi.courier.presentation.utiles.OrdersFilter.NEARBY
import com.mnasat.nashmi.courier.presentation.utiles.UpdateDriverLocationSingle
import com.mnasat.nashmi.courier.ui.multiple.other.setActiveAndDimmedViewBackgroundDrawable
import com.shgardi.authentication.presentation.suspention.TempSuspendedActivity
import com.shgardi.network.Status
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
class OrderPanelFragment : CourierLocationBaseFragment<FragmentOrderPanelBinding>(),
    OrderPanelListener {

    private var orderPanelAdapter: OrderPanelAdapter? = null
    private val orderPanelVM by activityViewModels<OrderPanelViewModel>()
    private val mainFragmentViewModel by activityViewModels<MainFragmentViewModel>()
    private var filterType = NEARBY

    @Inject
    lateinit var updateDriverLocationSingle: UpdateDriverLocationSingle

    @Inject
    lateinit var runningOrders: RunningOrders


    override val layoutRes: Int
        get() = R.layout.fragment_order_panel

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        addListeners()
        bindUI()
        //addProgressBarContainerFragment()
        initUiState()
        initSwipeToRefresh()
        initOrdersListRecyclarView()
        initOfflineToggle()
        initDriverStatusState()
        observeManualAssign()
    }

    private fun initDriverStatusState() {
        lifecycleScope.launchWhenResumed {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                orderPanelVM.driverStatusStatus.collectLatest {
                    Timber.e("driverStatusStatus $it")
                    when (it.status) {
                        Status.LOADING -> onDriverStatusLoading()
                        Status.SUCCESS -> {
                            hideDriverStatusLoading()
                            onDriverStatusChanged(it.data)
                        }
                        else -> {
                            hideDriverStatusLoading()
                            toast(it.getErrorMessage(requireContext()))
                        }
                    }
                }
            }
        }
    }

    private fun hideDriverStatusLoading() {
        hideSwipeToRefresh()
    }

    private fun initUiState() {
        lifecycleScope.launchWhenResumed {
            orderPanelVM.orderPanelState.collectLatest {
                Timber.e("orderPanelVM.orderPanelState.collectLatest $it")
                when (it) {
                    is OrderPanelUiState.LocationLoading -> onLocationLoading()
                    is OrderPanelUiState.LocationError -> onLocationError()
                    is OrderPanelUiState.OrderQueueLoading -> orderQueueLoading()
                    is OrderPanelUiState.OrderQueueSuccess -> {
                        hideSwipeToRefresh()
                        setOrderQueueItems(it.ordersList)
                    }
                }
            }
        }
    }

    private fun setDriverStatusLoading() {
        showDialogLoading()
    }

    private fun onDriverStatusChanged(driverStatus: DriverStatusUiState.DriverStatus?) {
        driverStatus ?: return
        val isOn = driverStatus.isOn
        enableOfflineToggle(driverStatus.enabled)
        setOfflineToggle(isOn)
        updateNotConnectedText(isOn, driverStatus.enabled)
        stopTimer()
        if (driverStatus.isTempSuspended) prepareTimer(driverStatus.suspensionTime)
    }

    private fun setOfflineToggle(isOn: Boolean) {
        binding.toggleSwitch.run {
            this.isOn = isOn
            colorDisabled = if (isOn) colorOn else colorOff
        }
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
        orderPanelVM.refresh()
    }

    private fun initOrdersListRecyclarView() {
        orderPanelAdapter = OrderPanelAdapter(this)
        binding.rvListQueue.adapter = orderPanelAdapter
    }

    private fun onDriverStatusLoading() {
        showSwipeToRefresh()
    }


    private fun onLocationLoading() {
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
        binding.toggleSwitch.setOnToggledListener { _, b ->
            onOfflineToggled(b)
        }
    }

    private fun onOfflineToggled(b: Boolean) {
        lifecycleScope.launchWhenResumed {
            orderPanelVM.changeDriverStatus(b).collectLatest {
                when (it.status) {
                    Status.LOADING -> {
                        showDialogLoading()
                    }
                    Status.SUCCESS -> {
                        hideDialogLoading()
                    }
                    else -> {
                        hideDialogLoading()
                        showErrorMsgDialog(it.getErrorMessage(requireContext()))
                    }
                }
            }
        }
    }

    private fun onLocationError() {
        hideSwipeToRefresh()
        showLocationError()
    }

   /* private fun addProgressBarContainerFragment() {
        ProgressContainerFragment.startFragment(
            childFragmentManager, R.id.order_panel_progress_container, javaClass.simpleName
        )
    }
*/
    private fun bindUI() {
        binding.fragment = this
    }

    private fun prepareTimer(time: Long) {
        binding.tvTimer.isVisible = true
        if (time > 0) startTimer(time)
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

                if (days < 10) str.append("0")
                str.append(days.toString()).append(getString(R.string.day)).append(":")

                if (hours < 10) str.append("0")
                str.append(hours.toString()).append(getString(R.string.hour)).append(":")

                if (minutes < 10) str.append("0")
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
    private fun updateNotConnectedText(isOnline: Boolean, enabled: Boolean) {
        val textRes = when {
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

        setFilterType(filterType)

        binding.tvNearby.setOnClickListener {
            setFilterType(NEARBY)
        }

        binding.tvHighestPrice.setOnClickListener {
            setFilterType(HIGHEST_PRICE)
        }


    }

    private fun observeManualAssign() {
        lifecycleScope.launch {
            runningOrders.currentOrdersState.collectLatest {
                if(it.data?.isEmpty() == true) return@collectLatest
                mainFragmentViewModel.openRunningOrders()
            }
        }
    }

    private fun setFilterType(newFilterType: Int) {
        if (filterType != newFilterType) {
            filterType = newFilterType
            onFilterClick(filterType)
        }
        updateFiltersBackGround()
    }

    private fun updateFiltersBackGround() {
        if (filterType == NEARBY) setActiveAndDimmedViewBackgroundDrawable(
            binding.tvNearby, binding.tvHighestPrice, NEARBY, requireActivity()
        )
        else setActiveAndDimmedViewBackgroundDrawable(
            binding.tvHighestPrice, binding.tvNearby, NEARBY, requireActivity()
        )
    }

    private fun onFilterClick(filterType: Int) {
        orderPanelVM.onFilterChange(filterType)
    }

    private fun navigateToMapOrderDetails(orderId: String, integrationDeliveryFee: Double?) {
        if (activity is MainActivity) {
            (activity as MainActivity).navigateToMapOrderDetailsFragment(
                orderId, integrationDeliveryFee
            )
        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is MainActivity) context.orderPanelFragment = this
    }

    override fun initUI(savedInstanceState: Bundle?) {

    }

    override fun onOrderItemClick(item: OrderPanelItemUiState) {

        val orderId = item.getModel().id
        val deliveryFee = item.getModel().deliveryFee

        if (orderId.isNullOrEmpty()) {
            toast(getString(R.string.orderNotFound))
            return
        }
        navigateToMapOrderDetails(orderId, deliveryFee)
    }

    override fun onInformationHintClick() {
        ClickUtills.canClick {
            val dialog = HintDialogFragment(requireActivity())
            dialog.show(childFragmentManager, dialog.tag)
        }

    }
}
