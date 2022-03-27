package com.mnasat.nashmi.courier.presentation.home.runningorders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.asLiveData
import androidx.lifecycle.lifecycleScope
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.recyclerview.widget.LinearLayoutManager
import base.shgardi.basestructure.data_layer.Status
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentRunningOrdersBinding
import com.mnasat.nashmi.courier.domain.models.responses.RunningOrdersResponse
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.presentation.finance.MainRewardFragment
import com.mnasat.nashmi.courier.presentation.home.adapters.ProgressAdapter
import com.mnasat.nashmi.courier.presentation.home.main.MainFragment
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.RunningShift
import com.mnasat.nashmi.courier.presentation.premiumProgram.fragment.PremiumProgressFragment
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle
import com.mnasat.nashmi.courier.presentation.premiumProgram.vm.PremiumProgramVM
import com.mnasat.nashmi.courier.presentation.reward.RewardViewModel
import com.mnasat.nashmi.courier.presentation.utiles.NotificationType
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import com.mnasat.nashmi.courier.presentation.utiles.goToWhatsappIfNotInContacts
import com.mnasat.nashmi.courier.presentation.utiles.makeCall
import kotlinx.android.synthetic.main.fragment_running_orders.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import timber.log.Timber

class RunningOrdersFragment : CourierAppBaseAFragment<FragmentRunningOrdersBinding>(),
    RunningOrderClickListener {


    private val runningOrderViewModel by sharedViewModel<RunningOrderViewModel>()
    private val rewardViewModel by sharedViewModel<RewardViewModel>()
    private val premiumViewModel by sharedViewModel<PremiumProgramVM>()

    private lateinit var adapter: RunningOrdersAdapter

    override val layoutRes: Int
        get() = R.layout.fragment_running_orders


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initAdapter()
        addObservers()
        initSwipeToRefresh()
        initProgressAdapter()
    }

    private fun initProgressAdapter() {
        val fragments = mutableListOf<Fragment>()
        val adapter = ProgressAdapter(this, fragments)
        childFragmentManager
        val layoutManager =
            LinearLayoutManager(requireActivity(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvProgress.apply {
            this.layoutManager = layoutManager
            this.adapter = adapter
        }

        fragments.add(PremiumProgressFragment())
        adapter.setItems(fragments)
        fragments.add(MainRewardFragment())
        adapter.setItems(fragments)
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
                runningOrderViewModel.onReceiveMessage(
                    Gson().fromJson(
                        it,
                        JsonObject::class.java
                    )
                )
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
