package com.mnasat.nashmi.courier.ui.multiple.runningOrders

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import com.appizona.yehiahd.fastsave.FastSave
import com.mlsdev.animatedrv.AnimatedRecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.runningOrders.Response
import com.mnasat.nashmi.courier.ui.SocketViewModel
import com.mnasat.nashmi.courier.ui.activity.base.BaseFragment
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.order_details.OrderDetailsActivity
import com.mnasat.nashmi.courier.ui.multiple.main.MainFragmentViewModel
import com.mnasat.nashmi.courier.ui.multiple.other.FragmentLifecycle
import com.mnasat.nashmi.courier.utilis.ARG_COURIER
import com.mnasat.nashmi.courier.utilis.ORDER_ID
//import io.sentry.core.Sentry
import kotlinx.android.synthetic.main.fragment_running_orders.*


class RunningOrdersFragment : BaseFragment(), FragmentLifecycle, RunningOrdersAdapter.OnOrderClickListener {
    private var orders = mutableListOf<Response>()
    private val mainFragmentModel by viewModels<MainFragmentViewModel>()
    private val socketViewModel by activityViewModels<SocketViewModel>()
    private lateinit var adapter: RunningOrdersAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_running_orders, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initAdapter()

        listenSocketMethods()

        addObservers()

        initSwipeToRefresh()

    }

    private fun initSwipeToRefresh() {
        swipeRefreshLayout.setOnRefreshListener {

            refresh()

        }
    }

    private fun refresh() {
        getRunningOrders()
    }

    private fun addObservers() {

        socketViewModel.orderStatusResponse.observe(viewLifecycleOwner, Observer {
            getRunningOrders()
        })

        socketViewModel.isOrderCanceled.observe(viewLifecycleOwner, Observer {
            getRunningOrders()
        })

        socketViewModel.closeOrderBySystemResponse.observe(viewLifecycleOwner, Observer {
            getRunningOrders()
        })


        mainFragmentModel.runningOrdersLiveData.observe(viewLifecycleOwner, Observer {
            orders.clear()

            swipeRefreshLayout.isRefreshing = false

            if (it.response.isEmpty()) {
                displayNoRunningOrders()
                MainActivity.instance?.runningOrders = 0
                return@Observer
            }

            MainActivity.instance?.runningOrders = it.response.size

            layoutNoRunningOrders.visibility = View.GONE
            rvRunningOrders.visibility = View.VISIBLE
            orders.addAll(it.response.toMutableList())
            adapter.notifyDataSetChanged()
        })

    }

    private fun listenSocketMethods() {
        socketViewModel.listenSocketMethods()
    }

    private fun getRunningOrders() {
        mainFragmentModel.getRunningOrders()
    }

    private fun displayNoRunningOrders() {
        layoutNoRunningOrders.visibility = View.VISIBLE
        rvRunningOrders.visibility = View.GONE
        FastSave.getInstance().saveString(ORDER_ID, "")
    }

    private fun initAdapter() {
        try {
            adapter = RunningOrdersAdapter(orders, requireContext(), this)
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
        getRunningOrders()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        try {
            removeObservers()
        } catch (e: Exception) {

        }
    }

    override fun onClick(pos: Int) {
        try {
            if (orders.isNotEmpty()) {
                FastSave.getInstance().saveString(ORDER_ID, orders[pos].id)
                (activity as MainActivity).navController!!.popBackStack()
                (activity as MainActivity).navController!!.navigate(R.id.orderDetails, Bundle().apply {
                    putString(ORDER_ID, orders[pos].id)
                })
            }
        } catch (ex: IndexOutOfBoundsException) {
//            Sentry.captureException(ex)
        }
    }

    override fun onClickCall(pos: Int) {
//        val phone = orders[pos].user?.phoneNumber
//
//        if (phone.isNullOrEmpty())
//            return
//
//        makeCall(activity!!, phone)
    }

    override fun onClickBill(pos: Int) {
        FastSave.getInstance().saveString(ORDER_ID, orders[pos].id)
        startActivity(Intent(activity, OrderDetailsActivity::class.java)
                .putExtra(ORDER_ID, orders[pos].id))

    }

    override fun onClickChat(pos: Int) {
        FastSave.getInstance().saveString(ORDER_ID, orders[pos].id)
        (activity as MainActivity).navController!!.popBackStack()
        (activity as MainActivity).navController!!.navigate(R.id.chatFragment, Bundle().apply {
            putSerializable(ARG_COURIER, orders[pos])
        })
    }

    private fun removeObservers() {

        socketViewModel.orderStatusResponse.removeObservers(viewLifecycleOwner)
        socketViewModel.isOrderCanceled.removeObservers(viewLifecycleOwner)
        socketViewModel.closeOrderBySystemResponse.removeObservers(viewLifecycleOwner)
    }
}
