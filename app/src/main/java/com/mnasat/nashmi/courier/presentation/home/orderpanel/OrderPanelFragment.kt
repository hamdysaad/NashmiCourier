package com.mnasat.nashmi.courier.presentation.home.orderpanel


import android.content.Context
import android.location.Location
import android.os.Bundle
import android.view.View
import androidx.activity.addCallback
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentOrderPanelBinding
import com.mnasat.nashmi.courier.domain.models.requests.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.presentation.home.adapters.SegmentRewardAdapter
import com.mnasat.nashmi.courier.presentation.home.runningorders.RunningOrderViewModel
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.models.rewards.CourierRewardItemUiState
import com.mnasat.nashmi.courier.presentation.reward.RewardCompleteDialog
import com.mnasat.nashmi.courier.presentation.reward.RewardFoundDialog
import com.mnasat.nashmi.courier.presentation.reward.RewardViewModel
import com.mnasat.nashmi.courier.presentation.utiles.ListItemsUtils
import com.mnasat.nashmi.courier.presentation.utiles.OrdersFilter.HIGHEST_PRICE
import com.mnasat.nashmi.courier.presentation.utiles.OrdersFilter.NEARBY
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import com.mnasat.nashmi.courier.presentation.waitforreview.WaitingForReviewDialog
import com.mnasat.nashmi.courier.ui.multiple.other.setActiveAndDimmedViewBackgroundDrawable
import kotlinx.android.synthetic.main.fragment_order_panel.*
import kotlinx.android.synthetic.main.main_reward_item.*
import kotlinx.android.synthetic.main.main_reward_item.view.*
import kotlinx.android.synthetic.main.reward_item.view.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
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
    private val rewardViewModel by sharedViewModel<RewardViewModel>()
    private var queueUtils: ListItemsUtils? = null
    private lateinit var mAdapter: OrderPanelAdapter
    private var filterType = NEARBY

    override val layoutRes: Int
        get() = R.layout.fragment_order_panel


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initCurrentLocationObserve()

        initSwitchBtn()

        addListeners()

        addObservers()

        initQueueAdapter()

        bindUI()
        rewardViewModel.getRewardProgress()

    }

    private fun bindUI() {
        binding.fragment = this
    }

    private fun initCurrentLocationObserve() {
        orderPanelVM.currentLocation.observe(viewLifecycleOwner) { location ->
            currentLatLng = location
        }
    }


    private fun initSwitchBtn() {

        orderPanelVM.statusLiveDate.observe(viewLifecycleOwner, Observer {

            it ?: return@Observer

            when (it.status) {

                Status.SUCCESS -> {
                    onToggleSwitchChanged(it.data ?: false)
                    hideDialogLoading()
                }

                else -> {
                    hideDialogLoading()
                }
            }
        })

        orderPanelVM.statusLiveDate.observe(viewLifecycleOwner) {
            it.data?.let { binding.toggleSwitch.isOn = it }
        }


        profilePref.profileDataLD.observe(viewLifecycleOwner) {
            if (it.isActivated == false) {
                binding.toggleSwitch.isOn = false
                changeDriverStatus(false)
            }
        }

        binding.toggleSwitch.setOnToggledListener { _, isOn ->
            if (profilePref.getUserInfo().isActivated == false) {
                WaitingForReviewDialog.showDialog(requireActivity())
                lifecycleScope.launch {
                    delay(1000)
                    binding.toggleSwitch.isOn = false
                }
                return@setOnToggledListener
            }

            changeDriverStatus(isOn)
        }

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

    private fun changeDriverStatus(isOn: Boolean) {
        showDialogLoading()
        orderPanelVM.changeDriverStatus(ChangeDriverStatusModel().apply {
            isOnline = isOn
            latitude = currentLatLng?.latitude
            longitude = currentLatLng?.longitude
        })
    }

    private fun initQueueAdapter() {

        queueUtils =
            ListItemsUtils(context, binding.rvListQueue, binding.swiperefreshOrderPanel)

        mAdapter = OrderPanelAdapter(
            mContext = requireContext(),
            currentLatLng = orderPanelVM.currentLocaton,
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

                    if (it.data != null) {
                        mAdapter.currentLatLng = orderPanelVM.currentLocaton
                        queueUtils?.updateData(it)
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
            binding.toggleSwitch.isEnabled = canChangeState
            if (canChangeState)
                binding.toggleSwitch.isOn = canChangeState
            updateNotConnectedText()
        }

        orderPanelVM.addOrderToQueueFromSocket.observe(viewLifecycleOwner, Observer {
            Timber.e("$it")
            it ?: return@Observer
            queueUtils?.updateData(Resource.success(it))
        })

        orderPanelVM.removeOrderFromListQueueSocket.observe(viewLifecycleOwner, Observer {
            Timber.e("$it")
            it ?: return@Observer
            queueUtils?.updateData(Resource.success(it))
        })

        orderPanelVM.orderedCanceledSocket.observe(viewLifecycleOwner) {
            orderPanelVM.refresh()
        }

        orderPanelVM.orderedUpdatedSocket.observe(viewLifecycleOwner) {
            orderPanelVM.refresh()
        }

        lifecycleScope.launchWhenStarted {
            rewardViewModel.rewardProgressFlowState.collect {
                if (it.data != null) {
                    bindRewardProgress(it.data)
                    binding.rewardItem.mainContainer.visibility = View.VISIBLE
                }
            }
        }
    }

    private fun bindRewardProgress(progress: CourierRewardItem?) {
        binding.rewardItem.rewardCompletedOrders.text = String.format(context?.getString(R.string.completed_reward_order_progress)!!,progress?.achievedOrderCount,progress?.orderCountPerDay)
        binding.rewardItem.rewardPrice.text = progress?.amount.toString().plus(" ").plus(requireContext().getString(R.string.sar))
        binding.rewardItem.rewardTime.text = DateUtils.getReminderTime(progress?.rewardsDate,requireContext(),progress?.policyTypeId)
        binding.rewardItem.tvTitle.text =  getString(progress?.rewardTitleText ?: R.string.welcome_reward)
        val anime = ObjectAnimator.ofInt(binding.rewardItem.rewardProgress, "progress", progress?.rewardProgressValue?:0)
        anime.duration = 800
        anime.interpolator = DecelerateInterpolator()
        anime.start()


    private fun bindRewardProgress(courierRewardItemUiState: CourierRewardItemUiState?) {
        binding.rewardItem.rewardUiState = courierRewardItemUiState
        binding.rewardItem.tvTitle.text = getString(courierRewardItemUiState?.rewardTitleText!!)
        val segmentRewardAdapter = SegmentRewardAdapter()
        segmentRewardAdapter.differ.submitList(courierRewardItemUiState.driverRewardSegments)
        val layoutManager = GridLayoutManager(
            requireActivity(),
            courierRewardItemUiState.driverRewardSegments!!.size
        )
        binding.rewardItem.mainContainer.rc_segment.layoutManager = layoutManager
        binding.rewardItem.mainContainer.rc_segment.adapter = segmentRewardAdapter
//        // check popup
        if (courierRewardItemUiState.showAchievedRewardPopup == true) {
            RewardCompleteDialog.showDialog(requireContext(), courierRewardItemUiState)
            courierRewardItemUiState.showAchievedRewardPopup = false
        }
        if (courierRewardItemUiState.showNewRewardPopup == true) {
            RewardFoundDialog.showDialog(requireContext(), courierRewardItemUiState)
            courierRewardItemUiState.showNewRewardPopup = false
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

        more_info.setOnClickListener {
            findNavController().navigate(R.id.courierRewards)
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

    fun getDriverState(): LiveData<Resource<Boolean?>> {
        return orderPanelVM.statusLiveDate
    }

    override fun initUI(savedInstanceState: Bundle?) {
        binding.toggleSwitch.isEnabled = false
    }

    override fun onResume() {
        super.onResume()
        context?.registerReceiver(orderFinishBroadCastReceiver, IntentFilter(ORDER_FINISHED))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        LocalBroadcastManager.getInstance(requireContext()).unregisterReceiver(orderFinishBroadCastReceiver)
    }

    private val orderFinishBroadCastReceiver =  object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            rewardViewModel.getRewardProgress()
            refresh()

        }
    }
}
