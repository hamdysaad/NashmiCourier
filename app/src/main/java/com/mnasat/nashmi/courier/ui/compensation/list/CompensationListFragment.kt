package com.mnasat.nashmi.courier.ui.compensation.list


import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.compensation.activity.CompensationActivity
import com.mnasat.nashmi.courier.ui.compensation.model.CompensationItem
import com.mnasat.nashmi.courier.ui.compensation.model.CompensationStatus
import com.mnasat.nashmi.courier.ui.fragment.BaseFragment
import kotlinx.android.synthetic.main.fragment_compensation_list.*
import kotlinx.android.synthetic.main.fragment_my_orders.*
import kotlinx.android.synthetic.main.fragment_support_chat_sessions.*
import kotlinx.android.synthetic.main.layout_header_compensation.*
import kotlinx.android.synthetic.main.layout_no_compensation.*
import java.util.*


class CompensationListFragment : BaseFragment(), CompensationListAdapter.OnItemClickListener {

    private var layoutManager: LinearLayoutManager? = null
    private var compensationAdapter: CompensationListAdapter? = null
    private var compensationList = ArrayList<CompensationItem>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_compensation_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        if (Locale.getDefault().language == "ar")
            ivBackCompensation.rotationY = 180f

        ivNewCompensation.setOnClickListener {
            (activity as CompensationActivity).navController!!.navigate(R.id.addCompensationFragment)
        }

        btnAddCompensation.setOnClickListener {
            (activity as CompensationActivity).navController!!.navigate(R.id.addCompensationFragment)
        }

        ivBackCompensation.setOnClickListener {
            activity!!.finish()
        }

        initCompensationList()


    }

    private fun initCompensationList() {
        compensationList.clear()
        compensationList.add(CompensationItem(
                orderNumber="Compensation No. 27823773278", date="21/1/2020 ,12;30", status=CompensationStatus.ACCEPTED
        ))
        compensationList.add(CompensationItem(
                orderNumber="Compensation No. 27823773278", date="21/1/2020 ,12;30", status=CompensationStatus.REJECTED
        ))
        compensationList.add(CompensationItem(
                orderNumber="Compensation No. 27823773278", date="21/1/2020 ,12;30", status=CompensationStatus.PENDING
        ))
        layoutManager = LinearLayoutManager(activity)
        compensationAdapter = CompensationListAdapter(compensationList, activity!!, this)
        rvCompensationList.layoutManager = layoutManager
        rvCompensationList.setHasFixedSize(true)
        rvCompensationList.adapter = compensationAdapter
    }

    override fun onItemClick(pos: Int) {
        (activity as CompensationActivity).navController!!.navigate(R.id.compensationDetailsFragment)

    }

}
