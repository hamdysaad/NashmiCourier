package com.mnasat.nashmi.courier.presentation.compensation.compensationlist


import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.addCallback
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.base.BaseFragment
import com.mnasat.nashmi.courier.presentation.compensation.CantCompensateDialog
import com.mnasat.nashmi.courier.presentation.compensation.CompensationActivity
import com.mnasat.nashmi.courier.presentation.compensation.addCompensation.AddCompensationViewModel
import com.mnasat.nashmi.courier.presentation.models.CompensationItem
import com.mnasat.nashmi.courier.presentation.utiles.ARG_COMPENSATION_ID
import com.mnasat.nashmi.courier.presentation.utiles.checkInternet
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.android.synthetic.main.fragment_compensation_list.*
import kotlinx.android.synthetic.main.layout_header_compensation.*
import kotlinx.android.synthetic.main.layout_no_compensation.*
import java.util.*

@AndroidEntryPoint
class CompensationListFragment : BaseFragment(), CompensationListAdapter.OnItemClickListener {

    private var layoutManager: LinearLayoutManager? = null
    private var compensationAdapter: CompensationListAdapter? = null
    private var compensationList = ArrayList<CompensationItem>()
    private var pageIndex: Int = 1
    private var hasNextPage: Boolean = true
    private var isLoading: Boolean = false
    val model by viewModels<CompensationListViewModel>()
    val addCompensationViewModel by viewModels<AddCompensationViewModel>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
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
        if (!checkInternet(requireContext()))
            return

        addCompensationViewModel.getMyOrdersToday()
        addCompensationViewModel.ordersLiveData.observe(
            viewLifecycleOwner,
            androidx.lifecycle.Observer {
                if (it.isEmpty()) {
                    CantCompensateDialog().showDialog(requireActivity())
                    return@Observer
                }

                (activity as CompensationActivity).navController!!.navigate(R.id.addCompensationFragment)
            })


    }

    private fun getCompensationList() {

        model.getCompensationList(PageIndex = pageIndex)
        isLoading = true
        model.listLiveData.observe(viewLifecycleOwner, androidx.lifecycle.Observer {
            if (it.isEmpty()) {
                rvCompensationList.visibility = View.GONE
                include_no_compensation.visibility = View.VISIBLE
                return@Observer
            }

            isLoading = false
            compensationList.addAll(it)
            compensationAdapter!!.notifyDataSetChanged()
        })

        model.errorSingleLiveEvent.observe(viewLifecycleOwner) {
            isLoading = false
            doToast(requireContext(), getString(it))

        }

        model.hasNextPageLiveData.observe(viewLifecycleOwner) {
            hasNextPage = it

        }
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
        (activity as CompensationActivity).navController!!.navigate(
            R.id.compensationDetailsFragment,
            bundle
        )

    }

}
