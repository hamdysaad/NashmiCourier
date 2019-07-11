package com.mnasat.nashmi.courier.ui.fragment.balance


import android.arch.lifecycle.Observer
import android.arch.lifecycle.ViewModelProviders
import android.os.Bundle
import android.support.v4.app.Fragment
import android.support.v7.widget.LinearLayoutManager
import android.support.v7.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.adapters.BalancePerDayAdapter
import com.mnasat.nashmi.courier.model.orders_per_day.Response
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import kotlinx.android.synthetic.main.fragment_my_wallet.*
import java.util.ArrayList


class BalancePerDayFragment : Fragment(), BalancePerDayAdapter.OnItemClickListener {

    override fun onClick(pos: Int) {

    }

    private var layoutManager: RecyclerView.LayoutManager? = null
    private var myWalletAdapter: BalancePerDayAdapter? = null
    private lateinit var viewModel: BalanceViewModel
    private var balanceList = ArrayList<Response>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_my_wallet, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        layoutManager = LinearLayoutManager(activity)
//        myWalletAdapter = BalancePerDayAdapter(activity!!,this)
        rvMyWallet.layoutManager = layoutManager
        rvMyWallet.setHasFixedSize(true)
        rvMyWallet.adapter = myWalletAdapter
    }


    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        viewModel = ViewModelProviders.of(activity!!).get(BalanceViewModel::class.java)

//        viewModel.getOrdersPerDay()

        viewModel.orderPerDayResponseLiveData.observe(activity!!, Observer {
            if (it != null) {
                balanceList.clear()
                balanceList.addAll(it.response)
                rvMyWallet?.adapter?.notifyDataSetChanged()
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

    override fun onResume() {
        super.onResume()
        (activity as MainActivity).setToolbarTitle(getString(R.string.my_wallet))
    }
}
