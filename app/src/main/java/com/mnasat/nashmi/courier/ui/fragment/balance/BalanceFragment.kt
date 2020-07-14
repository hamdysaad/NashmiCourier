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
import androidx.activity.addCallback
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.adapters.BalanceAdapter
import com.mnasat.nashmi.courier.model.orders_per_year.Response
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.utilis.DateUtils.getCurrentYear
import com.mnasat.nashmi.courier.utilis.NetworkingUtils
import kotlinx.android.synthetic.main.fragment_blance.*
import java.util.ArrayList

private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

class BalanceFragment : androidx.fragment.app.Fragment(), BalanceAdapter.OnItemClickListener {

    private var param1: String? = null
    private var param2: String? = null

    private var layoutManager: androidx.recyclerview.widget.RecyclerView.LayoutManager? = null
    private var balanceList = ArrayList<Response>()
    private var myBalanceAdapter: BalanceAdapter? = null
    private lateinit var viewModel: BalanceViewModel
    private var mListener: OnBalanceInteractionListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {

        return inflater.inflate(R.layout.fragment_blance, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            (activity as MainActivity).navController!!.popBackStack()
            (activity as MainActivity).navController!!.navigate(R.id.mainFragment)
        })

        initMyBalanceList()
    }

    private fun initMyBalanceList() {
        layoutManager = androidx.recyclerview.widget.LinearLayoutManager(activity)
        myBalanceAdapter = BalanceAdapter(activity!!, balanceList, this)
        rvBalance?.layoutManager = layoutManager
        rvBalance?.setHasFixedSize(true)
        rvBalance?.adapter = myBalanceAdapter
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        viewModel = ViewModelProviders.of(activity!!).get(BalanceViewModel::class.java)
        if (NetworkingUtils.isNetworkConnected)
            viewModel.getOrdersPerYear(getCurrentYear().toString())
        else
            Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()

        viewModel.orderPerYearResponseLiveData.observe(viewLifecycleOwner, Observer {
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


    override fun onItemClick(orderPerWeek: Response) {
        mListener?.onBalanceFragmentInteraction(orderPerWeek.dateFrom, orderPerWeek.dateTo)
    }


    override fun onResume() {
        super.onResume()
        (activity as MainActivity).setToolbarTitle(getString(R.string.my_balance))
    }


    interface OnBalanceInteractionListener {
        fun onBalanceFragmentInteraction(dateFrom: String, dateTo: String)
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


    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is OnBalanceInteractionListener) {
            mListener = context
        } else {
            throw RuntimeException(context.toString() + " must implement OnFragmentInteractionListener")
        }
    }

    override fun onDetach() {
        super.onDetach()
        mListener = null
    }
}
