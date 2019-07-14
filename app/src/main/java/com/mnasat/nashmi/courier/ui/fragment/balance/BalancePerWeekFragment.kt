package com.mnasat.nashmi.courier.ui.fragment.balance

import android.arch.lifecycle.Observer
import android.arch.lifecycle.ViewModelProviders
import android.content.Context
import android.os.Bundle
import android.support.v4.app.Fragment
import android.support.v7.widget.LinearLayoutManager
import android.support.v7.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.adapters.BalancePerWeekAdapter
import com.mnasat.nashmi.courier.model.orders_per_year.Response
import com.mnasat.nashmi.courier.utilis.ORDER_PER_WEEK_DATE_FROM
import com.mnasat.nashmi.courier.utilis.ORDER_PER_WEEK_DATE_TO
import kotlinx.android.synthetic.main.fragment_blance.*
import java.util.ArrayList


class BalancePerWeekFragment : Fragment(), BalancePerWeekAdapter.OnItemClickListener {

    private var dateFrom: String? = null
    private var dateTo: String? = null
    private var listener: OnBalancePerWeekInteractionListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            dateFrom = it.getString(ORDER_PER_WEEK_DATE_FROM)
            dateTo = it.getString(ORDER_PER_WEEK_DATE_TO)
        }
    }

    private var layoutManager: RecyclerView.LayoutManager? = null
    private var balanceList = ArrayList<Response>()
    private var myBalanceAdapter: BalancePerWeekAdapter? = null
    private lateinit var viewModel: BalanceViewModel

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_blance, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        constraintLayout.visibility = View.GONE
        initMyBalanceList()
    }

    private fun initMyBalanceList() {
        layoutManager = LinearLayoutManager(activity)
        myBalanceAdapter = BalancePerWeekAdapter(activity!!, balanceList, this)
        rvBalance?.layoutManager = layoutManager
        rvBalance?.setHasFixedSize(true)
        rvBalance?.adapter = myBalanceAdapter
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        viewModel = ViewModelProviders.of(this).get(BalanceViewModel::class.java)

        viewModel.getOrdersPerWeek(extractDate(dateFrom!!), extractDate(dateTo!!))

        viewModel.orderPerYearResponseLiveData.observe(activity!!, Observer {
            if (it != null) {
                balanceList.clear()
                balanceList.addAll(it.response)
                rvBalance?.adapter?.notifyDataSetChanged()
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

    override fun onItemClick(orderDate : String) {
        listener?.onBalancePerWeekFragmentInteraction(orderDate)
    }

    private fun extractDate(date: String) : String {
        val separated = date.split("T")
        return separated[0]
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is OnBalancePerWeekInteractionListener) {
            listener = context
        } else {
            throw RuntimeException(context.toString() + " must implement OnFragmentInteractionListener")
        }
    }

    override fun onDetach() {
        super.onDetach()
        listener = null
    }


    interface OnBalancePerWeekInteractionListener {
        fun onBalancePerWeekFragmentInteraction(orderDate: String)
    }

}
