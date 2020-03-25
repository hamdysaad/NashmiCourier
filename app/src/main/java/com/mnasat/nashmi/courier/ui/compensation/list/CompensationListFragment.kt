package com.mnasat.nashmi.courier.ui.compensation.list


import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.addCallback
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.compensation.activity.CompensationActivity
import com.mnasat.nashmi.courier.ui.compensation.add.AddCompensationViewModel
import com.mnasat.nashmi.courier.ui.compensation.bean.CompensationItem
import com.mnasat.nashmi.courier.ui.compensation.bean.CompensationStatus
import com.mnasat.nashmi.courier.ui.compensation.successDialog.CantCompensateDialog
import com.mnasat.nashmi.courier.ui.compensation.successDialog.CompensationSentDialog
import com.mnasat.nashmi.courier.ui.fragment.BaseFragment
import com.mnasat.nashmi.courier.utilis.ARG_COMPENSATION_ID
import com.mnasat.nashmi.courier.utilis.checkInternet
import com.mnasat.nashmi.courier.utilis.doToast
import kotlinx.android.synthetic.main.fragment_compensation_list.*
import kotlinx.android.synthetic.main.fragment_my_orders.*
import kotlinx.android.synthetic.main.layout_header_compensation.*
import kotlinx.android.synthetic.main.layout_no_compensation.*
import java.util.*


class CompensationListFragment : BaseFragment(), CompensationListAdapter.OnItemClickListener {

    private var layoutManager: LinearLayoutManager? = null
    private var compensationAdapter: CompensationListAdapter? = null
    private var compensationList = ArrayList<CompensationItem>()
    private var pageIndex: Int = 1
    private var hasNextPage: Boolean = true
    private var isLoading: Boolean = false
    val model by viewModels<CompensationListViewModel>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_compensation_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        if (Locale.getDefault().language == "ar")
            ivBackCompensation.rotationY = -180f

        ivNewCompensation.setOnClickListener {
            navigateToAddCompensation()
        }

        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            activity!!.finish()
        })

        btnAddCompensation.setOnClickListener {
            navigateToAddCompensation()
        }

        ivBackCompensation.setOnClickListener {
            activity!!.finish()
        }

        initCompensationList()

        addOnScrollListener()

        getCompensationList()


    }

    private fun addOnScrollListener() {
        rvCompensationList.addOnScrollListener(object : RecyclerView.OnScrollListener() {

            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (isLoading)
                    return

                //scroll direction is up
                if (dy < 0)
                    return

                val visibleItemCount = layoutManager!!.childCount
                val totalItemCount = layoutManager!!.itemCount
                val pastVisiblesItems = layoutManager!!.findFirstVisibleItemPosition()

                if ((visibleItemCount + pastVisiblesItems) >= totalItemCount) {
                    if (hasNextPage) {
                        model.getCompensationList(PageIndex = ++pageIndex)
                        isLoading = true
                    }
                }

            }

        })

    }


    private fun navigateToAddCompensation() {
        if (!checkInternet(context!!))
            return

        val model = AddCompensationViewModel()
        model.getMyOrdersToday()
        model.ordersLiveData.observe(this, androidx.lifecycle.Observer {
            if (it.isEmpty()) {
                CantCompensateDialog().showDialog(activity!!)
                return@Observer
            }

            (activity as CompensationActivity).navController!!.navigate(R.id.addCompensationFragment)
        })


    }

    private fun getCompensationList() {

        model.getCompensationList(PageIndex = pageIndex)
        isLoading = true
        model.listLiveData.observe(this, androidx.lifecycle.Observer {
            if (it.isEmpty()) {
                rvCompensationList.visibility = View.GONE
                include_no_compensation.visibility = View.VISIBLE
                return@Observer
            }

            isLoading = false
            compensationList.addAll(it)
            compensationAdapter!!.notifyDataSetChanged()
        })

        model.errorSingleLiveEvent.observe(this, androidx.lifecycle.Observer {
            isLoading = false
            doToast(context!!, getString(it))

        })

        model.hasNextPageLiveData.observe(this, androidx.lifecycle.Observer {
            hasNextPage = it

        })
    }

    private fun initCompensationList() {
        compensationList.clear()
        layoutManager = LinearLayoutManager(activity)
        compensationAdapter = CompensationListAdapter(compensationList, activity!!, this)
        rvCompensationList.layoutManager = layoutManager
        rvCompensationList.setHasFixedSize(true)
        rvCompensationList.adapter = compensationAdapter
    }

    override fun onItemClick(pos: Int) {
        if (!checkInternet(context!!))
            return

        val bundle = Bundle()
        bundle.putString(ARG_COMPENSATION_ID, compensationList[pos].id)
        (activity as CompensationActivity).navController!!.navigate(R.id.compensationDetailsFragment, bundle)

    }

}
