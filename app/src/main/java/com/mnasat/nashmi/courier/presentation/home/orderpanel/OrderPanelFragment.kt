package com.mnasat.nashmi.courier.presentation.home.orderpanel


import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.location.Location
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.activity.addCallback
import androidx.core.view.isVisible
import androidx.lifecycle.*
import androidx.recyclerview.widget.LinearLayoutManager
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.presentation.authentication.suspention.TempSuspendedActivity
import base.shgardi.basestructure.utils.setSafeClickListener
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentOrderPanelBinding
import com.mnasat.nashmi.courier.domain.models.requests.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity
import com.mnasat.nashmi.courier.presentation.home.progress.ProgressContainerFragment
import com.mnasat.nashmi.courier.presentation.home.runningorders.RunningOrderViewModel
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.utiles.ListItemsUtils
import com.mnasat.nashmi.courier.presentation.utiles.OrdersFilter.HIGHEST_PRICE
import com.mnasat.nashmi.courier.presentation.utiles.OrdersFilter.NEARBY
import com.mnasat.nashmi.courier.presentation.utiles.Suspend
import com.mnasat.nashmi.courier.presentation.utiles.UpdateDriverLocationSingle
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import com.mnasat.nashmi.courier.ui.multiple.other.setActiveAndDimmedViewBackgroundDrawable
import kotlinx.android.synthetic.main.fragment_order_panel.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import timber.log.Timber


class OrderPanelFragment : CourierAppBaseAFragment<FragmentOrderPanelBinding>() {

    private var switchToOnlineJob: Job? = null
    private val profilePref by inject<ProfilePref>()
    private var currentLatLng: Location? = null
    private val runningOrderVM by sharedViewModel<RunningOrderViewModel>()
    private val orderPanelVM by sharedViewModel<OrderPanelViewModel>()
    private var queueUtils: ListItemsUtils? = null
    private lateinit var mAdapter: OrderPanelAdapter
    private var filterType = NEARBY
    val updateDriverLocationSingle by inject<UpdateDriverLocationSingle>()

    override val layoutRes: Int
        get() = R.layout.fragment_order_panel

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeDriverConnectionStatus()
        addListeners()
        addObservers()
        initQueueAdapter()
        bindUI()
        addProgressBarContainerFragment()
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
                orderPanelVM.driverStatus.value.isOn.not(),
                currentLatLng?.latitude,
                currentLatLng?.longitude
            )
        ) {
            if (it.isActive.not()) {
                requireContext().sendBroadcast(Intent(MainActivity.SHOW_WAITING_FOR_REVIEW_DIALOG_FILTER))
            } else if (it.isTempSuspended) {
                requireContext().sendBroadcast(Intent(MainActivity.SHOW_TEMP_SUSPENDED_DIALOG).apply {
                    putExtra(
                        MainActivity.TEMP_SUSPENSION_OBJECT, Suspend(
                            isTempSuspenden = true,
                            reason = it.reason,
                            suspendedTill = it.suspensionTime
                        )
                    )
                })
            }
        }
    }

    private fun observeDriverConnectionStatus() {

        binding.toggleSwitch.isEnabled = true

        binding.toggleSwitch.setSafeClickListener {
            changeDriverConnectionStatus()
        }

        binding.toggleSwitch.setOnToggledListener { _, _ ->
            Handler(Looper.getMainLooper()).postDelayed({
                val savedOnState = orderPanelVM.driverStatus.value.isOn
                binding.toggleSwitch.isOn = savedOnState
            }, 2000)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                orderPanelVM.driverStatus.map { it.isOn }.collectLatest {
                    binding.toggleSwitch.isOn = it
                    onToggleSwitchChanged(it)
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                orderPanelVM.driverStatus.map { (it.isTempSuspended to it.suspensionTime) }
                    .distinctUntilChangedBy { it.first }.collectLatest {
                        if (it.first && it.second > 0) {
                            binding.tvTimer.isVisible = true
                            startTimer(it.second)
                        } else {
                            binding.tvTimer.isVisible = false
                            timer?.cancel()
                        }
                    }
            }
        }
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
                str.append(days.toString()).append("d:")

                if (hours < 10)
                    str.append("0")
                str.append(hours.toString()).append("h:")

                if (minutes < 10)
                    str.append("0")
                str.append(minutes.toString()).append("m")

                binding.tvTimer.text = str.toString()
            }

            override fun onFinish() {
                binding.tvTimer.isVisible = false
                onTimerFinished()
            }

        }.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
    }

    private fun onTimerFinished() {
        changeDriverConnectionStatus()
    }


    private fun updateNotConnectedText(
        isOnline: Boolean = true,
        isActivated: Boolean? = profilePref.getUserInfo().isActivated
    ) {
        if (!isOnline || isActivated == false) {
            binding.tvNotConnected.text = getString(R.string.you_cant_receive_orders)
            return
        }

        binding.tvNotConnected.text = if (binding.toggleSwitch.isEnabled)
            getString(R.string.ready_for_receive_orders) else
            getString(R.string.you_cant_do_that)
    }

    private fun onToggleSwitchChanged(isOn: Boolean) {
        updateDriverLocationSingle.enableUpdateLocation(isOn)
        updateNotConnectedText(isOn)
        when (isOn) {
            false -> {
                showNotConnectedLayout()
            }

            else -> {
                visibleOrderList()
            }
        }
    }

    private fun initQueueAdapter() {
        queueUtils = ListItemsUtils(context, binding.rvListQueue, binding.swiperefreshOrderPanel)
        mAdapter = OrderPanelAdapter(
            mContext = requireContext(),
            currentLatLng = getCurrentLocation(),
            refresh = { refresh() }) { onOrderItemClick(it) }
        binding.rvListQueue.apply {
            layoutManager = LinearLayoutManager(activity)
        }
        queueUtils?.listAdapter = mAdapter
        queueUtils?.refresh = { refresh() }
    }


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

        orderPanelVM.orderQueueRes.observe(viewLifecycleOwner, Observer {
            hideSwipeToRefresh()
            when (it.status) {
                Status.LOADING -> showSwipeToRefresh()
                Status.EMPTY, Status.SUCCESS -> {
                    lifecycleScope.launch {
                        if (it.data != null) {
                            mAdapter.setLastLocation(it.data?.first)
                            queueUtils?.updateData(it.map { it.second })
                        }
                    }
                }
                else -> {
                }
            }

            it ?: return@Observer
        })

        runningOrderVM.runningOrdersLiveData.observe(viewLifecycleOwner) {
            val runningOrdersCount = it.data?.size
            val canChangeState = !(runningOrdersCount == null || runningOrdersCount > 0)
            //if (canChangeState)
            //  binding.toggleSwitch.isOn = canChangeState
            updateNotConnectedText()
        }

        orderPanelVM.addOrderToQueueFromSocket.observe(viewLifecycleOwner, Observer {
            Timber.e("$it")
            it ?: return@Observer
            mAdapter.setLastLocation(it.first)
            queueUtils?.updateData(Resource.success(it.second))
        })

        orderPanelVM.removeOrderFromListQueueSocket.observe(viewLifecycleOwner, Observer {
            Timber.e("$it")
            it ?: return@Observer
            mAdapter.setLastLocation(it.first)
            queueUtils?.updateData(Resource.success(it.second))
        })

        orderPanelVM.orderedCanceledSocket.observe(viewLifecycleOwner) {
            orderPanelVM.refresh()
        }

        orderPanelVM.orderedUpdatedSocket.observe(viewLifecycleOwner) {
            orderPanelVM.refresh()
        }
    }

    private fun hideSwipeToRefresh() {
        binding.swiperefreshOrderPanel.isRefreshing = false
    }

    private fun showSwipeToRefresh() {
        binding.swiperefreshOrderPanel.isRefreshing = true
    }

    private fun visibleOrderList() {
        if (switchToOnlineJob?.isActive == true)
            return

        if (!isResumed)
            return

        switchToOnlineJob = lifecycleScope.launch {
            binding.orderPanelCotainer.let {
                it.removeAllViews()
                it.addView(inflateLayout(R.layout.layout_online_to_offline))
            }

            if (switchToOnlineJob != null)
                delay(1300)

            binding.orderPanelCotainer.let {
                it.removeAllViews()
                it.addView(binding.orderPanelContent)
            }
        }
    }

    private fun showNotConnectedLayout() {
        binding.orderPanelCotainer.let {
            it.removeAllViews()
            it.addView(inflateLayout(R.layout.layout_not_connected))
        }
    }

    private fun addListeners() {
        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            requireActivity().moveTaskToBack(true)
        })


        binding.tvNearby.setOnClickListener {
            if (filterType != NEARBY) {
                filterType = NEARBY
                setActiveAndDimmedViewBackgroundDrawable(
                    tvNearby,
                    tvHighestPrice,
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
                    tvHighestPrice,
                    tvNearby,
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

}
