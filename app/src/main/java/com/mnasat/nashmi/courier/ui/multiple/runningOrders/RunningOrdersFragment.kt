package com.mnasat.nashmi.courier.ui.multiple.runningOrders

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import com.mlsdev.animatedrv.AnimatedRecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.OrderStatus
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import com.mnasat.nashmi.courier.service.SignalRService
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivityViewModel
import com.mnasat.nashmi.courier.ui.activity.order_details.OrderDetailsActivity
import com.mnasat.nashmi.courier.ui.fragment.BaseFragment
import com.mnasat.nashmi.courier.ui.multiple.main.MainFragmentViewModel
import com.mnasat.nashmi.courier.ui.multiple.other.FragmentLifecycle
import com.mnasat.nashmi.courier.utilis.ARG_COURIER
import com.mnasat.nashmi.courier.utilis.ORDER_ID
import com.mnasat.nashmi.courier.utilis.makeCall
import kotlinx.android.synthetic.main.fragment_running_orders.*


class RunningOrdersFragment : BaseFragment(), FragmentLifecycle, RunningOrdersAdapter.OnOrderClickListener {
    private var orders = mutableListOf<Response>()
    private val mainFragmentModel by viewModels<MainFragmentViewModel>()
    private val mainActivityModel by viewModels<MainActivityViewModel>()
    private lateinit var adapter: RunningOrdersAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_running_orders, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initAdapter()

        getRunningOrders()

        listenSocketMethods()

        addObservers()

    }

    private fun addObservers() {

        mainFragmentModel.orderStatusResponse.observe(this, Observer {
            getRunningOrders()
        })

        mainFragmentModel.isOrderCanceled.observe(this, Observer {
            getRunningOrders()
        })

        mainFragmentModel.closeOrderBySystemResponse.observe(this, Observer {
            getRunningOrders()
        })

        mainActivityModel.mLDDriverStateResponse.observe(this, Observer {

            orders.clear()

            if (it.response == null) {
                displayNoRunningOrders()
                return@Observer
            }

            if (it.response.order.orderStatus == OrderStatus.ASSIGNING_DRIVER) {
                displayNoRunningOrders()
                return@Observer
            }


            layoutNoRunningOrders.visibility = View.GONE
            rvRunningOrders.visibility = View.VISIBLE
            orders.add(it.response)
            adapter.notifyDataSetChanged()
        })
    }

    private fun listenSocketMethods() {
        SignalRService.connected.observe(this, androidx.lifecycle.Observer { connected ->
            if (connected) {
                mainFragmentModel.listenSocketMethods()
            }
        })
    }

    private fun getRunningOrders() {
        mainActivityModel.getDriverStates()
    }

    private fun displayNoRunningOrders() {
        layoutNoRunningOrders.visibility = View.VISIBLE
        rvRunningOrders.visibility = View.GONE
    }

    private fun initAdapter() {
        adapter = RunningOrdersAdapter(orders, context!!, this)
        val rvRecent = rvRunningOrders as AnimatedRecyclerView
        rvRecent.adapter = adapter
        adapter.notifyDataSetChanged()
        rvRecent.scheduleLayoutAnimation()
    }

    override fun onPauseFragment() {
    }

    override fun onResumeFragment() {
    }

    override fun onClick(pos: Int) {
        (activity as MainActivity).navController!!.popBackStack()
        (activity as MainActivity).navController!!.navigate(R.id.orderProcessFragment)
    }

    override fun onClickCall(pos: Int) {
        makeCall(activity!!, orders[pos].user.phoneNumber)
    }

    override fun onClickBill(pos: Int) {
        startActivity(Intent(activity, OrderDetailsActivity::class.java)
                .putExtra(ORDER_ID, orders[pos].order.id))

    }

    override fun onClickChat(pos: Int) {
        (activity as MainActivity).navController!!.popBackStack()
        (activity as MainActivity).navController!!.navigate(R.id.chatFragment, Bundle().apply {
            putSerializable(ARG_COURIER, orders[pos])
        })
    }


}
