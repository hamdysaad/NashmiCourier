package com.mnasat.nashmi.courier.ui.fragment.myorders


import android.arch.lifecycle.Observer
import android.arch.lifecycle.ViewModelProviders
import android.content.Context
import android.os.Bundle
import android.support.v4.app.Fragment
import android.support.v4.content.ContextCompat
import android.support.v7.widget.LinearLayoutManager
import android.support.v7.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.adapters.MyOrdersRecyclerAdapter
import com.mnasat.nashmi.courier.model.my_orders.Response
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.utilis.DRIVER_DOESNT_HAVE_ORDER
import com.mnasat.nashmi.courier.utilis.DRIVER_HAS_ORDER_ASSIGNED
import kotlinx.android.synthetic.main.fragment_my_orders.*
import kotlinx.android.synthetic.main.fragment_my_wallet.*

const val ORDER_ASSIGNED = 2
const val ORDER_ACCEPTED = 3
const val ORDER_ON_PICKING_UP = 4
const val ORDER_ON_THE_WAY = 5

class MyOrdersFragment : Fragment(), MyOrdersRecyclerAdapter.OnItemClickListener, View.OnClickListener {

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
            val orderStatus = myOrdersList[position].orderStatus.toInt()
            if (orderStatus == ORDER_ASSIGNED ||
                    orderStatus == ORDER_ACCEPTED ||
                    orderStatus == ORDER_ON_PICKING_UP ||
                    orderStatus == ORDER_ON_THE_WAY) {

                mListener?.onMyOrdersFragmentInteraction(DRIVER_HAS_ORDER_ASSIGNED,"")
            }else{
                mListener?.onMyOrdersFragmentInteraction(DRIVER_DOESNT_HAVE_ORDER,myOrdersList[position].id)
            }
        }
    }

    private var layoutManager: RecyclerView.LayoutManager? = null
    private var myOrdersAdapter: MyOrdersRecyclerAdapter? = null
    private lateinit var viewModel: MyOrdersViewModel
    var myOrdersList = ArrayList<Response>()
    private var mListener: OnMyOrdersFragmentInteractionListener? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        myOrdersList.clear()
        return inflater.inflate(R.layout.fragment_my_orders, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvCurrentOrder.setOnClickListener(this)
        tvPrevOrders.setOnClickListener(this)

        initOrdersList()
    }


    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        viewModel = ViewModelProviders.of(this).get(MyOrdersViewModel::class.java)
        viewModel.getMyOrders()

        viewModel.observedMyordersResponse.observe(this, Observer {
            if (it == null || it.response == null) return@Observer
            when {
                it.response.size > 0 -> {
                    myOrdersList.addAll(it.response)
                    myOrdersAdapter?.notifyDataSetChanged()
                }
                else -> {
                    if (isAdded) {
                        noData?.visibility = View.VISIBLE
                        rvMyOrders.visibility = View.GONE
                    }
                }
            }
        })

        viewModel.observeResponseMessage.observe(this, Observer {
            if (it != null)
                Toast.makeText(activity, it, Toast.LENGTH_SHORT).show()
        })

        viewModel.suggestStatusCode.observe(this, Observer {
            if (it != null && (it == 400 || it == 500))
                Toast.makeText(activity, getString(R.string.something_went_wrong), Toast.LENGTH_SHORT).show()
        })
    }

    private fun initOrdersList() {
        layoutManager = LinearLayoutManager(activity)
        myOrdersAdapter = MyOrdersRecyclerAdapter(myOrdersList, activity!!, this)
        rvMyOrders.layoutManager = layoutManager
        rvMyOrders.setHasFixedSize(true)
        rvMyOrders.adapter = myOrdersAdapter
    }

    private fun activeAndDimmedBackground(activeView: TextView, dimmedView: TextView) {
        activeView.background = ContextCompat.getDrawable(activity!!, R.drawable.curved_yellow_bg)
        activeView.setTextColor(ContextCompat.getColor(activity!!, R.color.white))
        dimmedView.background = ContextCompat.getDrawable(activity!!, R.drawable.curved_white_bg)
        dimmedView.setTextColor(ContextCompat.getColor(activity!!, R.color.outer_space))
    }

    override fun onResume() {
        super.onResume()
        (activity as MainActivity).setToolbarTitle(getString(R.string.my_orders))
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
        fun onMyOrdersFragmentInteraction(type: String,orderId: String)
    }
}
