package com.mnasat.nashmi.courier.ui.fragment.myorders


import android.os.Bundle
import android.support.v4.app.Fragment
import android.support.v7.widget.LinearLayoutManager
import android.support.v7.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.adapters.MyOrdersRecyclerAdapter
import com.mnasat.nashmi.courier.adapters.MyWalletRecyclerAdapter
import kotlinx.android.synthetic.main.fragment_my_orders.*
import kotlinx.android.synthetic.main.fragment_my_wallet.*


class MyOrdersFragment : Fragment(), MyOrdersRecyclerAdapter.OnItemClickListener {

    override fun onClick(pos: Int) {

    }

    private var layoutManager: RecyclerView.LayoutManager? = null
    private var myOrdersAdapter: MyOrdersRecyclerAdapter? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_my_orders, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        layoutManager = LinearLayoutManager(activity)
        myOrdersAdapter = MyOrdersRecyclerAdapter(activity!!,this)
        rvMyOrders.layoutManager = layoutManager
        rvMyOrders.setHasFixedSize(true)
        rvMyOrders.adapter = myOrdersAdapter
    }


}
