package com.mnasat.nashmi.courier.ui.compensation.list


import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.compensation.activity.CompensationActivity
import com.mnasat.nashmi.courier.ui.compensation.add.AddCompensationViewModel
import com.mnasat.nashmi.courier.ui.compensation.bean.CompensationItem
import com.mnasat.nashmi.courier.ui.compensation.bean.CompensationStatus
import com.mnasat.nashmi.courier.ui.fragment.BaseFragment
import com.mnasat.nashmi.courier.utilis.ARG_COMPENSATION_ID
import com.mnasat.nashmi.courier.utilis.doToast
import kotlinx.android.synthetic.main.fragment_compensation_list.*
import kotlinx.android.synthetic.main.layout_header_compensation.*
import kotlinx.android.synthetic.main.layout_no_compensation.*
import java.util.*


class CompensationListFragment : BaseFragment(), CompensationListAdapter.OnItemClickListener {

    private var layoutManager: LinearLayoutManager? = null
    private var compensationAdapter: CompensationListAdapter? = null
    private var compensationList = ArrayList<CompensationItem>()
    val model by viewModels<CompensationListViewModel>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_compensation_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        if (Locale.getDefault().language == "ar")
            ivBackCompensation.rotationY = 180f

        ivNewCompensation.setOnClickListener {
            navigateToAddCompensation()
        }

        btnAddCompensation.setOnClickListener {
            navigateToAddCompensation()
        }

        ivBackCompensation.setOnClickListener {
            activity!!.finish()
        }

        initCompensationList()

        getCompensationList()


    }

    private fun navigateToAddCompensation() {
        val model = AddCompensationViewModel()
        model.getMyOrdersToday()
        model.ordersLiveData.observe(this, androidx.lifecycle.Observer {
            if (it.isEmpty()) {
                doToast(context!!, getString(R.string.no_orders_to_request_compensations))
                return@Observer
            }

            (activity as CompensationActivity).navController!!.navigate(R.id.addCompensationFragment)
        })


    }

    private fun getCompensationList() {
        model.getCompensationList()
        model.listLiveData.observe(this, androidx.lifecycle.Observer {
            compensationList.addAll(it)
            compensationAdapter!!.notifyDataSetChanged()
        })
    }

    private fun initCompensationList() {
        compensationList.clear()
        compensationList.add(CompensationItem(
                orderNumber = "Compensation No. 27823773278", date = "21/1/2020 ,12;30", status = CompensationStatus.ACCEPTED
        ))
        compensationList.add(CompensationItem(
                orderNumber = "Compensation No. 27823773278", date = "21/1/2020 ,12;30", status = CompensationStatus.REJECTED
        ))
        compensationList.add(CompensationItem(
                orderNumber = "Compensation No. 27823773278", date = "21/1/2020 ,12;30", status = CompensationStatus.PENDING
        ))
        layoutManager = LinearLayoutManager(activity)
        compensationAdapter = CompensationListAdapter(compensationList, activity!!, this)
        rvCompensationList.layoutManager = layoutManager
        rvCompensationList.setHasFixedSize(true)
        rvCompensationList.adapter = compensationAdapter
    }

    override fun onItemClick(pos: Int) {
        val bundle = Bundle()
        //bundle.putString(ARG_COMPENSATION_ID, compensationList[pos].id)
        bundle.putString(ARG_COMPENSATION_ID, "614d26e7-96d4-4600-8acb-2ee08d1f285c")
        (activity as CompensationActivity).navController!!.navigate(R.id.compensationDetailsFragment, bundle)

    }

}
