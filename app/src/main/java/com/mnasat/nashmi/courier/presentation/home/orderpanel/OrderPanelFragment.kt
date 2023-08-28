package com.mnasat.nashmi.courier.presentation.home.orderpanel


import android.content.Context
import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import androidx.activity.addCallback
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
import com.mnasat.nashmi.courier.presentation.orders.OrderItemUiState
import com.mnasat.nashmi.courier.presentation.orders.orderpanel.OrderPanelItemUiState
import com.mnasat.nashmi.courier.presentation.utiles.ClickUtills
import com.mnasat.nashmi.courier.presentation.utiles.OrdersFilter.HIGHEST_PRICE
import com.mnasat.nashmi.courier.presentation.utiles.OrdersFilter.NEARBY
import com.mnasat.nashmi.courier.presentation.updatelocation.UpdateDriverLocationSingle
import com.mnasat.nashmi.courier.ui.multiple.other.setActiveAndDimmedViewBackgroundDrawable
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
        initUiState()
        initSwipeToRefresh()
        initOrdersListRecyclarView()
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

    private fun onLocationError() {
        hideSwipeToRefresh()
        showLocationError()
    }


    private fun bindUI() {
        binding.fragment = this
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
