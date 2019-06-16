package com.mnasat.nashmi.courier.ui.fragment.balance


import android.os.Bundle
import android.support.v4.app.Fragment
import android.support.v7.widget.LinearLayoutManager
import android.support.v7.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.adapters.BalanceAdapter
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import kotlinx.android.synthetic.main.fragment_blance.*
import java.util.ArrayList

private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

class BalanceFragment : Fragment() {
    private var param1: String? = null
    private var param2: String? = null

    private var layoutManager: RecyclerView.LayoutManager? = null
    private var balanceList = ArrayList<String>()
    private var myBalanceAdapter: BalanceAdapter? = null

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
        myBalanceAdapter = BalanceAdapter(activity!!,balanceList)
        rvBalance?.layoutManager = layoutManager
        rvBalance?.setHasFixedSize(true)
        rvBalance?.adapter = myBalanceAdapter
    }



    override fun onResume() {
        super.onResume()
        (activity as MainActivity).setMarginBetweenToolbarAndFrag()
        (activity as MainActivity).setToolbarTitle(getString(R.string.my_balance))
    }

    override fun onStop() {
        super.onStop()
        (activity as MainActivity).removeMarginBetweenToolbarAndFrag()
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
