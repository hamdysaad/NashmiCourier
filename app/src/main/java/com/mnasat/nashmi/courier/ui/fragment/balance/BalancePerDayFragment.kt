package com.mnasat.nashmi.courier.ui.fragment.balance

import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.adapters.BalancePerDayAdapter
import com.mnasat.nashmi.courier.model.orders_per_day.Response
import com.mnasat.nashmi.courier.utilis.NetworkingUtils
import com.mnasat.nashmi.courier.utilis.ORDER_DATE
import com.mnasat.nashmi.courier.utilis.ORDER_PER_WEEK_DATE_FROM
import kotlinx.android.synthetic.main.fragment_my_wallet.*
import java.util.ArrayList


class BalancePerDayFragment : androidx.fragment.app.Fragment(), BalancePerDayAdapter.OnItemClickListener {

    override fun onClick(pos: Int) {

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            orderDate = it.getString(ORDER_DATE)!!
        }
    }

    private var mListener: OnBalancePerDayInteractionListener? = null
    private var layoutManager: androidx.recyclerview.widget.RecyclerView.LayoutManager? = null
    private var balancePerDayAdapter: BalancePerDayAdapter? = null
    private lateinit var viewModel: BalanceViewModel
    private var balanceList = ArrayList<Response>()
    private var orderDate = ""


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_my_wallet, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        layoutManager = LinearLayoutManager(activity)
        balancePerDayAdapter = BalancePerDayAdapter(balanceList, activity!!, this)
        rvMyWallet.layoutManager = layoutManager
        rvMyWallet.setHasFixedSize(true)
        rvMyWallet.adapter = balancePerDayAdapter
    }


    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        viewModel = ViewModelProviders.of(this).get(BalanceViewModel::class.java)

        if (NetworkingUtils.isNetworkConnected)
            viewModel.getOrdersPerDay(orderDate)
        else
            Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
        viewModel.orderPerDayResponseLiveData.observe(viewLifecycleOwner, Observer {
            if (it != null) {
                balanceList.clear()
                balanceList.addAll(it.response)
                balancePerDayAdapter?.notifyDataSetChanged()
                when {
                    it.response.isEmpty() -> {
                        noDataContainer?.visibility = View.VISIBLE
                        container?.visibility = View.GONE
                    }
                    else -> {
                        noDataContainer?.visibility = View.GONE
                        container?.visibility = View.VISIBLE
                    }
                }
            }
        })
    }


    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is OnBalancePerDayInteractionListener) {
            mListener = context
        } else {
            throw RuntimeException(context.toString() + " must implement OnFragmentInteractionListener")
        }
    }

    override fun onDetach() {
        super.onDetach()
        mListener = null
    }


    interface OnBalancePerDayInteractionListener {
        fun onBalancePerDayFragmentInteraction()
    }


}
