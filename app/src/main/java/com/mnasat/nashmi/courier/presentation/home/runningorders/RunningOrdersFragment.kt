package com.mnasat.nashmi.courier.presentation.home.runningorders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.lifecycle.Observer
import androidx.lifecycle.asLiveData
import androidx.lifecycle.lifecycleScope
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import base.shgardi.basestructure.data_layer.Status
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentOrderPanelBinding
import com.mnasat.nashmi.courier.databinding.FragmentRunningOrdersBinding
import com.mnasat.nashmi.courier.domain.models.responses.RunningOrdersResponse
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.base.BaseFragment
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.presentation.home.adapters.SegmentRewardAdapter
import com.mnasat.nashmi.courier.presentation.models.rewards.CourierRewardItemUiState
import com.mnasat.nashmi.courier.presentation.reward.RewardViewModel
import com.mnasat.nashmi.courier.presentation.utiles.*
import kotlinx.android.synthetic.main.fragment_running_orders.*
import kotlinx.android.synthetic.main.layout_no_running_orders.*
import kotlinx.android.synthetic.main.main_reward_item.*
import kotlinx.android.synthetic.main.main_reward_item.view.*
import kotlinx.coroutines.flow.collect
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import timber.log.Timber


class RunningOrdersFragment : CourierAppBaseAFragment<FragmentRunningOrdersBinding>(),
    RunningOrderClickListener {


    private val runningOrderViewModel by sharedViewModel<RunningOrderViewModel>()
    private val rewardViewModel by sharedViewModel<RewardViewModel>()

    private lateinit var adapter: RunningOrdersAdapter

    override val layoutRes: Int
        get() = R.layout.fragment_running_orders


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initAdapter()
        addObservers()
        initSwipeToRefresh()
        initClickListener()
    }


    private fun bindRewardProgress(courierRewardItemUiState: CourierRewardItemUiState) {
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


//        reward_completed_orders.text = String.format(context?.getString(R.string.completed_reward_order_progress)!!,progress?.achievedOrderCount,progress?.orderCountPerDay)
//        reward_price.text = progress?.amount.toString().plus(" ").plus(requireContext().getString(R.string.sar))
//        reward_time.text = DateUtils.getReminderTime(
//            progress?.rewardsDate,
//            requireContext(),
//            progress?.policyTypeId
//        )
//        tv_title.text =  getString(progress?.rewardTitleText ?: R.string.welcome_reward)
//        val anime = ObjectAnimator.ofInt(reward_progress, "progress", progress?.rewardProgressValue?:0)
//        anime.duration = 800
//        anime.interpolator = DecelerateInterpolator()
//        anime.start()

    }


    private fun initClickListener() {
        more_info.setOnClickListener {
            findNavController().navigate(R.id.courierRewards)
        }
    }

    private fun initSwipeToRefresh() {
        swipeRefreshLayout.setOnRefreshListener { refresh() }
    }

    fun refresh() {
        getRunningOrders(true)
    }

    private fun addObservers() {

        runningOrderViewModel.courierSignalRService.closeOrderBySystem.asLiveData()
            .observe(viewLifecycleOwner, Observer {
                getRunningOrders()
            })

        runningOrderViewModel.courierSignalRService.orderDropOffUpdated.asLiveData()
            .observe(viewLifecycleOwner, Observer {
                getRunningOrders()
            })

        runningOrderViewModel.courierSignalRService.userOrderPaidConfirmation.asLiveData()
            .observe(viewLifecycleOwner, Observer {
                getRunningOrders()
            })
        runningOrderViewModel.courierSignalRService.orderStatusUpdated.asLiveData()
            .observe(viewLifecycleOwner, Observer {
                getRunningOrders()
            })

        runningOrderViewModel.courierSignalRService.orderedCanceled.asLiveData()
            .observe(viewLifecycleOwner, Observer {
                doToast(requireContext(), getString(R.string.order_cancelled))
                getRunningOrders()

            })

        runningOrderViewModel.courierSignalRService.driverChanged.asLiveData()
            .observe(viewLifecycleOwner, Observer {
                doToast(requireContext(), getString(R.string.driver_changed))
                getRunningOrders()
            })

        runningOrderViewModel.errorMessage.observe(viewLifecycleOwner, Observer {
            swipeRefreshLayout.isRefreshing = false
        })


        runningOrderViewModel.runningOrdersLiveData.observe(viewLifecycleOwner, Observer {
            when (it.status) {
                Status.LOADING -> swipeRefreshLayout.isRefreshing = true
                Status.SUCCESS -> {
                    swipeRefreshLayout.isRefreshing = false
                    setupOrderItems(it.data)
                }
                else -> {
                    swipeRefreshLayout.isRefreshing = false
                }
            }
        })

        lifecycleScope.launchWhenStarted {
            rewardViewModel.rewardProgressFlowState.collect {
                if (it.data != null) {
                    reward_item.isVisible = true
                    bindRewardProgress(it.data!!)
                }
            }
        }

    }


    private fun setupOrderItems(currentOrders: List<RunningOrdersResponse>?) {
        if (currentOrders?.isEmpty() == true) {
            displayNoRunningOrders(true)
            return
        }
        displayNoRunningOrders(false)
        adapter.submitList(currentOrders)
    }

    private fun getRunningOrders(refreshChatCount: Boolean = false) {
        runningOrderViewModel.getRunningOrders(refreshChatCount)
    }

    private fun displayNoRunningOrders(isNoOrders: Boolean) {
        layoutNoRunningOrders?.isVisible = isNoOrders
        orders_containers?.isVisible = !isNoOrders
    }

    private fun initAdapter() {
        try {
            adapter = RunningOrdersAdapter(
                requireContext(),
                this
            )
            val rvRecent = rvRunningOrders
            rvRecent.adapter = adapter
        } catch (e: Exception) {

        }
    }

    override fun onResume() {
        super.onResume()
        registerMessageBroadcastReceiver(true)
    }

    override fun onPause() {
        super.onPause()
        registerMessageBroadcastReceiver(false)
    }

    override fun onClick(pos: Int) {
        try {
            if (adapter.itemCount > 0) {
                runningOrderViewModel.clearMessageChat()
                navigateToOrderProcess(adapter.currentList[pos].id ?: "")
            }
        } catch (ex: IndexOutOfBoundsException) {
            ex.printStackTrace()
        }
    }

    private fun navigateToOrderProcess(id: String) {

        val activity = activity
        if (activity is MainActivity) {
            activity.navigateToOrderProcess(id)
        }
    }

    override fun onClickCall(pos: Int) {
        val phone = adapter.currentList[pos].phoneNumber
        if (phone.isNullOrEmpty())
            return
        makeCall(requireActivity(), phone)
    }

    override fun onClickChat(pos: Int) {
        (activity as MainActivity).navigateToChat(adapter.currentList[pos])
    }

    override fun onClickWhatsApp(pos: Int) {
        goToWhatsappIfNotInContacts(requireContext(), adapter.currentList[pos].phoneNumber)
    }


    val messageRecieveBroadcast = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            Timber.e("${intent?.getStringExtra("argChatMessage")}")
            intent?.getStringExtra("argChatMessage")?.let {
                runningOrderViewModel.onReceiveMessage(Gson().fromJson(it, JsonObject::class.java))
            }
        }
    }

    private fun registerMessageBroadcastReceiver(b: Boolean = true) {

        if (!b) {
            LocalBroadcastManager.getInstance(requireContext())
                .unregisterReceiver(messageRecieveBroadcast)
            return
        }

        LocalBroadcastManager.getInstance(requireContext()).registerReceiver(
            messageRecieveBroadcast, IntentFilter(
                NotificationType.CHAT_MESSAGE
            )
        )
    }

    override fun initUI(savedInstanceState: Bundle?) {

    }


}
