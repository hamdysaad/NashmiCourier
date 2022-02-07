package com.mnasat.nashmi.courier.presentation.home.runningorders

import android.animation.ObjectAnimator
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.lifecycle.Observer
import androidx.lifecycle.asLiveData
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.navigation.fragment.findNavController
import base.shgardi.basestructure.data_layer.Status
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.mlsdev.animatedrv.AnimatedRecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.CourierRewardItem
import com.mnasat.nashmi.courier.domain.models.responses.RunningOrdersResponse
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.base.BaseFragment
import com.mnasat.nashmi.courier.presentation.models.ChatUnreadMessagesEventSingle
import com.mnasat.nashmi.courier.presentation.reward.RewardViewModel
import com.mnasat.nashmi.courier.presentation.utiles.NotificationType
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import com.mnasat.nashmi.courier.presentation.utiles.goToWhatsappIfNotInContacts
import com.mnasat.nashmi.courier.presentation.utiles.makeCall
import kotlinx.android.synthetic.main.fragment_running_orders.*
import kotlinx.android.synthetic.main.main_reward_item.*
import kotlinx.android.synthetic.main.main_reward_item.view.*
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import timber.log.Timber


class RunningOrdersFragment : BaseFragment(), RunningOrderClickListener {


    val chatUnreadMessagesEventSingle by inject<ChatUnreadMessagesEventSingle>()

    private var startForResult: ActivityResultLauncher<Intent>? = null

    private var orders = mutableListOf<RunningOrdersResponse>()

    private val runningOrderViewModel by sharedViewModel<RunningOrderViewModel>()
    private val rewardViewModel by sharedViewModel<RewardViewModel>()

    private lateinit var adapter: RunningOrdersAdapter


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        runningOrderViewModel.getRunningOrders()
        startForResult =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                getRunningOrders()
            }
        return inflater.inflate(R.layout.fragment_running_orders, container, false)
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initAdapter()
        addObservers()
        initSwipeToRefresh()
        initClickListener()
    }


    private fun bindRewardProgress(progress: CourierRewardItem?) {
        reward_completed_orders.text = String.format(context?.getString(R.string.completed_reward_order_progress)!!,progress?.achievedOrderCount,progress?.orderCountPerDay)
        reward_price.text = progress?.amount.toString().plus(" ").plus(requireContext().getString(R.string.sar))
        reward_time.text =  progress?.rewardsTime
        tv_title.text =  getString(progress?.rewardTitleText ?: R.string.welcome_reward)
        val anime = ObjectAnimator.ofInt(reward_progress, "progress", progress?.rewardProgressValue?:0)
        anime.duration = 800
        anime.interpolator = DecelerateInterpolator()
        anime.start()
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
        getRunningOrders()
    }

    private fun addObservers() {

        runningOrderViewModel.courierSignalRService.closeOrderBySystem.asLiveData().observe(viewLifecycleOwner, Observer {
            getRunningOrders()
        })

        runningOrderViewModel.courierSignalRService.orderDropOffUpdated.asLiveData().observe(viewLifecycleOwner, Observer {
            getRunningOrders()
        })

        runningOrderViewModel.courierSignalRService.userOrderPaidConfirmation.asLiveData().observe(viewLifecycleOwner, Observer {
            getRunningOrders()
        })
        runningOrderViewModel.courierSignalRService.orderStatusUpdated.asLiveData().observe(viewLifecycleOwner, Observer {
            runningOrderViewModel.getRunningOrders()
        })

        runningOrderViewModel.courierSignalRService.orderedCanceled.asLiveData().observe(viewLifecycleOwner, Observer {
            doToast(requireContext(), getString(R.string.order_cancelled))
            getRunningOrders()

        })

        runningOrderViewModel.courierSignalRService.driverChanged.asLiveData().observe(viewLifecycleOwner, Observer {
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

        rewardViewModel.rewardProgressLiveData.observe(viewLifecycleOwner, {
            it?: return@observe
            reward_item.isVisible = true
            bindRewardProgress(it)
        })
    }


    private fun setupOrderItems(currentOrders: List<RunningOrdersResponse>?) {
        if (currentOrders?.isEmpty() == true) {
            displayNoRunningOrders(true)
            return
        }
        orders.clear()
        displayNoRunningOrders(false)
        orders.addAll(currentOrders?.toMutableList() ?: emptyList())
        initAdapter()
    }

    private fun getRunningOrders() {
        runningOrderViewModel.getRunningOrders()
    }

    private fun displayNoRunningOrders(isNoOrders: Boolean) {
        layoutNoRunningOrders?.isVisible = isNoOrders
        orders_containers?.isVisible = !isNoOrders
    }

    private fun initAdapter() {
        try {
            adapter = RunningOrdersAdapter(
                orders,
                requireContext(),
                chatUnreadMessagesEventSingle,
                viewLifecycleOwner,
                this
            )
            val rvRecent = rvRunningOrders as AnimatedRecyclerView
            rvRecent.adapter = adapter
            rvRecent.scheduleLayoutAnimation()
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
            if (orders.isNotEmpty()) {
                runningOrderViewModel.clearMessageChat()
                navigateToOrderProcess(orders.get(pos).id ?: "")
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
        val phone = orders[pos].phoneNumber
        if (phone.isNullOrEmpty())
            return
        makeCall(requireActivity(), phone)
    }

    override fun onClickChat(pos: Int) {
        (activity as MainActivity).navigateToChat(orders[pos])
    }

    override fun onClickWhatsApp(pos: Int) {
        goToWhatsappIfNotInContacts(requireContext(), orders.get(pos).phoneNumber)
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


}
