package com.mnasat.nashmi.courier.ui.fragment.myorders


import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.addCallback
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.adapters.MyOrdersRecyclerAdapter
import com.mnasat.nashmi.courier.data.Order
import com.mnasat.nashmi.courier.model.my_orders.Item
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.utilis.*
import kotlinx.android.synthetic.main.fragment_my_orders.*


class MyOrdersFragment : androidx.fragment.app.Fragment(),
    MyOrdersRecyclerAdapter.OnItemClickListener, View.OnClickListener {

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.tvCurrentOrder -> {
                activeAndDimmedBackground(tvCurrentOrder, tvPrevOrders)
            }
            R.id.tvPrevOrders -> {
                activeAndDimmedBackground(tvPrevOrders, tvCurrentOrder)
            }
        }
    }

    override fun onMyOrderItemClick(position: Int) {
        if (myOrdersList[position].orderStatus != null) {
            when {
                myOrdersList[position].id == FastSave.getInstance()
                    .getString(ORDER_ID, "Driver_has_Order") ->
                    mListener?.onMyOrdersFragmentInteraction(
                        DRIVER_HAS_ORDER_ASSIGNED,
                        myOrdersList[position].id
                    )
                else ->
                    mListener?.onMyOrdersFragmentInteraction(
                        DRIVER_DOESNT_HAVE_ORDER,
                        myOrdersList[position].id
                    )
            }
        }
    }

    private var layoutManager: LinearLayoutManager? = null
    private var myOrdersAdapter: MyOrdersRecyclerAdapter? = null
    private lateinit var viewModel: MyOrdersViewModel
    var myOrdersList = ArrayList<Item>()
    private var mListener: OnMyOrdersFragmentInteractionListener? = null
    private var scrollListener: EndlessRecyclerViewScrollListener? = null
    private var isHasNextPage = false
    private var pageIndex = 1
    private var pageSize = 10

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        myOrdersList.clear()
        return inflater.inflate(R.layout.fragment_my_orders, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            (activity as MainActivity).navController!!.popBackStack()
            (activity as MainActivity).navController!!.navigate(R.id.mainFragment)
        })

        tvCurrentOrder.setOnClickListener(this)
        tvPrevOrders.setOnClickListener(this)
        initOrdersList()
    }


    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        viewModel = ViewModelProviders.of(this).get(MyOrdersViewModel::class.java)

        if (NetworkingUtils.isNetworkConnected) {
            viewModel.getMyOrders(pageIndex, pageSize)
        } else
            Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT)
                .show()

        viewModel.observedMyordersResponse.observe(viewLifecycleOwner, Observer {
            if (it == null || it.response == null) return@Observer
            progressBar.visibility = View.GONE
            when {
                it.response.items.size > 0 -> {
                    val oldOrders =
                        it.response.items.filterNot { it.orderStatus in Order.ASSIGNING_DRIVER..Order.Delivering }
                    myOrdersList.addAll(oldOrders)
                    myOrdersAdapter?.notifyDataSetChanged()
                    if (it.response.hasNextPage) {
                        isHasNextPage = true
                        pageIndex++
                    } else {
                        isHasNextPage = false
                    }
                }
                else -> {
                    if (isAdded && it.response == null) {
                        noData?.visibility = View.VISIBLE
                        rvMyOrders.visibility = View.GONE
                    }
                }
            }
        })

        viewModel.observeResponseMessage.observe(viewLifecycleOwner, Observer {
            if (it != null)
                Toast.makeText(activity, it, Toast.LENGTH_SHORT).show()
        })

        viewModel.suggestStatusCode.observe(viewLifecycleOwner, Observer {
            if (it != null && (it == 400 || it == 500))
                Toast.makeText(
                    activity,
                    getString(R.string.something_went_wrong),
                    Toast.LENGTH_SHORT
                ).show()
        })
    }

    private fun initOrdersList() {
        layoutManager = LinearLayoutManager(activity)
        myOrdersAdapter = activity?.let { MyOrdersRecyclerAdapter(myOrdersList, it, this) }
        rvMyOrders.layoutManager = layoutManager
        rvMyOrders.setHasFixedSize(true)
        rvMyOrders.adapter = myOrdersAdapter


        scrollListener = object : EndlessRecyclerViewScrollListener(layoutManager!!) {
            override fun onLoadMore(page: Int, totalItemsCount: Int, view: RecyclerView) {
                try {
                    if (NetworkingUtils.isNetworkConnected && isHasNextPage) {
                        progressBar?.visibility = View.VISIBLE
                        viewModel.getMyOrders(pageIndex, pageSize)
                    }
                } catch (exc: IllegalStateException) {
                    exc.printStackTrace()
                }
            }
        }
        rvMyOrders.addOnScrollListener(scrollListener!!)
    }


    override fun onResume() {
        super.onResume()
        (activity as MainActivity).setToolbarTitle(getString(R.string.my_orders))
    }

    private fun activeAndDimmedBackground(activeView: TextView, dimmedView: TextView) {
        activeView.background =
            activity?.let { ContextCompat.getDrawable(it, R.drawable.curved_yellow_bg) }
        activity?.let { ContextCompat.getColor(it, R.color.white) }
            ?.let { activeView.setTextColor(it) }
        dimmedView.background =
            activity?.let { ContextCompat.getDrawable(it, R.drawable.curved_white_bg) }
        activity?.let { ContextCompat.getColor(it, R.color.outer_space) }
            ?.let { dimmedView.setTextColor(it) }
    }


    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is OnMyOrdersFragmentInteractionListener) {
            mListener = context
        } else {
            throw RuntimeException(context.toString() + " must implement OnFragmentInteractionListener")
        }
    }

    override fun onDetach() {
        super.onDetach()
        mListener = null
    }


    interface OnMyOrdersFragmentInteractionListener {
        fun onMyOrdersFragmentInteraction(type: String, orderId: String)
    }
}
