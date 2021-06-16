package com.mnasat.nashmi.courier.presentation.balance.balanveperweek

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.OrdersPerYearResponse
import com.mnasat.nashmi.courier.presentation.balance.BalanceViewModel
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils.extractDate
import com.mnasat.nashmi.courier.presentation.utiles.NetworkingUtils
import com.mnasat.nashmi.courier.presentation.utiles.ORDER_PER_WEEK_DATE_FROM
import com.mnasat.nashmi.courier.presentation.utiles.ORDER_PER_WEEK_DATE_TO
import kotlinx.android.synthetic.main.fragment_balance_per_week.*
import kotlinx.android.synthetic.main.fragment_blance.container
import kotlinx.android.synthetic.main.fragment_blance.noDataContainer
import kotlinx.android.synthetic.main.fragment_blance.rvBalance
import java.util.*


class BalancePerWeekFragment : androidx.fragment.app.Fragment(),
    BalancePerWeekAdapter.OnItemClickListener {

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
    private var balanceList = ArrayList<OrdersPerYearResponse>()
    private var myBalanceAdapter: BalancePerWeekAdapter? = null
    private lateinit var viewModel: BalanceViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_balance_per_week, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        tvFromDate.text = extractDate(dateFrom!!)
        tvToDate.text = extractDate(dateTo!!)
        initMyBalanceList()
    }

    private fun initMyBalanceList() {
        layoutManager = androidx.recyclerview.widget.LinearLayoutManager(activity)
        myBalanceAdapter = BalancePerWeekAdapter(requireActivity(), balanceList, this)
        rvBalance?.layoutManager = layoutManager
        rvBalance?.setHasFixedSize(true)
        rvBalance?.adapter = myBalanceAdapter
    }

    @SuppressLint("SetTextI18n")
    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        viewModel = ViewModelProviders.of(requireActivity()).get(BalanceViewModel::class.java)

        if (NetworkingUtils.isNetworkConnected)
            viewModel.getOrdersPerWeek(extractDate(dateFrom!!), extractDate(dateTo!!))
        else
            Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT)
                .show()

        viewModel.orderPerWeekResponseLiveData.observe(viewLifecycleOwner, Observer {
            if (it != null) {
                balanceList.clear()
                balanceList.addAll(it.response!!)
                myBalanceAdapter?.notifyDataSetChanged()
                when {
                    it.response?.isEmpty() == true -> {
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

        viewModel.totalProfit.observe(viewLifecycleOwner, Observer {
            if (it != null) {
                tvTotalProfit.text = it + " " + getString(R.string.sar)
            }
        })
    }

    override fun onItemClick(orderDate: String) {
        listener?.onBalancePerWeekFragmentInteraction(extractDate(orderDate))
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
