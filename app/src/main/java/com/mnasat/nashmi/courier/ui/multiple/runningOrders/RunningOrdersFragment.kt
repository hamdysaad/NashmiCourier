package com.mnasat.nashmi.courier.ui.multiple.runningOrders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.Observer
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import base.shgardi.basestructure.data_layer.Status
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.mlsdev.animatedrv.AnimatedRecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.newRunningOrders.Response
import com.mnasat.nashmi.courier.revamp.order.OrderType
import com.mnasat.nashmi.courier.ui.activity.base.BaseFragment
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.fragment.chat.ChatUnreadMessagesEventSingle
import com.mnasat.nashmi.courier.ui.multiple.other.FragmentLifecycle
import com.mnasat.nashmi.courier.utilis.NotificationType
import com.mnasat.nashmi.courier.utilis.doToast
import com.mnasat.nashmi.courier.utilis.goToWhatsappIfNotInContacts
import com.mnasat.nashmi.courier.utilis.makeCall
import kotlinx.android.synthetic.main.fragment_running_orders.*
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import timber.log.Timber


class RunningOrdersFragment : BaseFragment(), FragmentLifecycle,
    RunningOrdersAdapter.OnOrderClickListener {


    val chatUnreadMessagesEventSingle by inject<ChatUnreadMessagesEventSingle>()

    private var startForResult: ActivityResultLauncher<Intent>? = null

    private var orders = mutableListOf<Response>()

    private val runningOrderVM by sharedViewModel<RunningOrderVM>()

    private lateinit var adapter: RunningOrdersAdapter


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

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

        displayNoRunningOrders()

    }

    private fun initSwipeToRefresh() {
        swipeRefreshLayout.setOnRefreshListener { refresh() }
    }

    fun refresh() {
        MainActivity.sendRefreshCurrentOrdersBoradCast(context)
    }

    private fun addObservers() {


        runningOrderVM.closeOrderBySystemResponse.observe(viewLifecycleOwner, Observer {
            getRunningOrders()
        })

        runningOrderVM.dropOffUpdated.observe(viewLifecycleOwner, Observer {
            getRunningOrders()
        })

        runningOrderVM.orderCanceled.observe(viewLifecycleOwner, Observer {
            doToast(requireContext(), getString(R.string.order_cancelled))
            getRunningOrders()
        })
        runningOrderVM.driverChanged.observe(viewLifecycleOwner, Observer {
            doToast(requireContext(), getString(R.string.driver_changed))
            getRunningOrders()
        })

        runningOrderVM.errorMessage.observe(viewLifecycleOwner, Observer {
            swipeRefreshLayout.isRefreshing = false
        })


        runningOrderVM.newRunningOrdersLiveData.observe(viewLifecycleOwner, Observer {

            when (it.status) {

                Status.LOADING -> swipeRefreshLayout.isRefreshing = false

                Status.SUCCESS -> {
                    if (it.data?.response?.isEmpty() == true) {
                        displayNoRunningOrders()
                        return@Observer
                    }

                    orders.clear()

                    layoutNoRunningOrders.visibility = View.GONE
                    rvRunningOrders.visibility = View.VISIBLE
                    orders.addAll(it.data?.response?.toMutableList()!!)
                    adapter.notifyDataSetChanged()
                }

                else -> {


                }
            }

        })

    }

    private fun getRunningOrders() {
        MainActivity.sendRefreshCurrentOrdersBoradCast(context)
    }

    private fun displayNoRunningOrders() {
        layoutNoRunningOrders.visibility = View.VISIBLE
        rvRunningOrders.visibility = View.GONE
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
            adapter.notifyDataSetChanged()
            rvRecent.scheduleLayoutAnimation()
        } catch (e: Exception) {

        }
    }

    override fun onPauseFragment() {
    }

    override fun onResumeFragment() {
        if (!isAdded)
            return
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
                runningOrderVM.clearMessageChat()
                navigateToOrderProcess(orders.get(pos).id ?: "")
            }
        } catch (ex: IndexOutOfBoundsException) {
            ex.printStackTrace()
        }
    }

    private fun navigateToOrderProcess(id: String) {
        val activity = activity

        if (activity is MainActivity) {
            activity.navigateToOrderProcessFragment(id)
        }
    }

    override fun onClickCall(pos: Int) {
        val phone = orders.get(pos).phoneNumber

        if (phone.isNullOrEmpty())
            return

        makeCall(requireActivity(), phone)
    }

    override fun onClickBill(pos: Int) {
        if (orders[pos].orderType == OrderType.FOOD.type) {
            (activity as MainActivity).navigateToOrderDetailsActivity(orders[pos].id ?: "", true)
            return
        }

        navigateToPutPriceFragment(orders.get(pos).id ?: "")

    }

    override fun onClickChat(pos: Int) {
        (activity as MainActivity).navigateToChat(orders.get(pos).id ?: "")
    }

    override fun onClickWhatsApp(pos: Int) {

        goToWhatsappIfNotInContacts(requireContext(), orders.get(pos).phoneNumber)

    }


    val messageRecieveBroadcast = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            Timber.e("${intent?.getStringExtra("argChatMessage")}")
            intent?.getStringExtra("argChatMessage")?.let {
                runningOrderVM.onRecieveMessage(Gson().fromJson(it, JsonObject::class.java))
            }
        }
    }

    private fun registerMessageBroadcastReceiver(b: Boolean = true) {

        if (!b) {
            LocalBroadcastManager.getInstance(requireContext())
                .unregisterReceiver(messageRecieveBroadcast)
            return
        }


        LocalBroadcastManager.getInstance(requireContext())
            .registerReceiver(messageRecieveBroadcast, IntentFilter(NotificationType.CHAT_MESSAGE))


    }

    private fun navigateToPutPriceFragment(id: String) {

        val activity = activity
        if (activity is MainActivity)
            activity.navigateToPutPriceFragment(id, startForResult)
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)

        if (context is MainActivity)
            context.runningOrderFragment = this
    }

}
