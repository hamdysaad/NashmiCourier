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
import com.mnasat.nashmi.courier.adapters.BalanceAdapter
import com.mnasat.nashmi.courier.model.orders_per_year.Response
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.utilis.getCurrentYear
import kotlinx.android.synthetic.main.fragment_blance.*
import java.util.ArrayList

private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

class BalanceFragment : Fragment(), BalanceAdapter.OnItemClickListener {

    private var param1: String? = null
    private var param2: String? = null

    private var layoutManager: RecyclerView.LayoutManager? = null
    private var balanceList = ArrayList<Response>()
    private var myBalanceAdapter: BalanceAdapter? = null
    private lateinit var viewModel: BalanceViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_blance, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initMyBalanceList()
    }

    private fun initMyBalanceList() {
        layoutManager = LinearLayoutManager(activity)
        myBalanceAdapter = BalanceAdapter(activity!!,balanceList,this)
        rvBalance?.layoutManager = layoutManager
        rvBalance?.setHasFixedSize(true)
        rvBalance?.adapter = myBalanceAdapter
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        viewModel = ViewModelProviders.of(activity!!).get(BalanceViewModel::class.java)
        viewModel.getOrderStatus(getCurrentYear().toString())

        viewModel.orderPerYearResponseLiveData.observe(activity!!, Observer {
            if (it != null) {
                balanceList.clear()
                balanceList.addAll(it.response)
                rvBalance?.adapter?.notifyDataSetChanged()
            }
        })
    }


    override fun onItemClick(view: View, adapterPosition: Int) {

    }

    override fun onResume() {
        super.onResume()
        (activity as MainActivity).setToolbarTitle(getString(R.string.my_balance))
    }


    companion object {
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
                BalanceFragment().apply {
                    arguments = Bundle().apply {
                        putString(ARG_PARAM1, param1)
                        putString(ARG_PARAM2, param2)
                    }
                }
    }
}
