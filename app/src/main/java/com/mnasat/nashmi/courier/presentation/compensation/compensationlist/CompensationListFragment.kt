package com.mnasat.nashmi.courier.presentation.compensation.compensationlist


import android.os.Bundle
import android.view.View
import androidx.activity.addCallback
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentCompensationListBinding
import com.mnasat.nashmi.courier.presentation.compensation.CantCompensateDialog
import com.mnasat.nashmi.courier.presentation.compensation.CompensationActivity
import com.mnasat.nashmi.courier.presentation.compensation.addCompensation.AddCompensationViewModel
import com.mnasat.nashmi.courier.presentation.models.CompensationItem
import com.mnasat.nashmi.courier.presentation.utiles.ARG_COMPENSATION_ID
import com.mnasat.nashmi.courier.presentation.utiles.checkInternet
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import com.shgardi.basecore.presentation.bases.BaseFragment
import com.shgardi.basecore.utils.setSafeOnClickListener
import dagger.hilt.android.AndroidEntryPoint
import java.util.*

@AndroidEntryPoint
class CompensationListFragment : BaseFragment<FragmentCompensationListBinding>(),
    CompensationListAdapter.OnItemClickListener {

    private var layoutManager: LinearLayoutManager? = null
    private var compensationAdapter: CompensationListAdapter? = null
    private var compensationList = ArrayList<CompensationItem>()
    private var pageIndex: Int = 1
    private var hasNextPage: Boolean = true
    private var isLoading: Boolean = false
    val model by viewModels<CompensationListViewModel>()
    val addCompensationViewModel by viewModels<AddCompensationViewModel>()

    override val layoutRes: Int
        get() = R.layout.fragment_compensation_list

    override fun initUI(savedInstanceState: Bundle?) {
        if (Locale.getDefault().language == "ar") binding.includeHeaderCompensationList.ivBackCompensation.rotationY =
            -180f

        binding.includeHeaderCompensationList.ivNewCompensation.setSafeOnClickListener {
            navigateToAddCompensation()
        }

        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            requireActivity().finish()
        })

        binding.includeNoCompensation.btnAddCompensation.setSafeOnClickListener {
            navigateToAddCompensation()
        }

        binding.includeHeaderCompensationList.ivBackCompensation.setOnClickListener {
            requireActivity().finish()
        }

        initCompensationList()

        addOnScrollListener()

        getCompensationList()

    }

    private fun addOnScrollListener() {
        binding.rvCompensationList.addOnScrollListener(object : RecyclerView.OnScrollListener() {

            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (isLoading) return

                //scroll direction is up
                if (dy < 0) return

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
        if (!checkInternet(requireContext())) return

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
                binding.rvCompensationList.visibility = View.GONE
                binding.includeNoCompensation.root.visibility = View.VISIBLE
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
        compensationAdapter = CompensationListAdapter(compensationList, requireActivity(), this)
        binding.rvCompensationList.layoutManager = layoutManager
        binding.rvCompensationList.setHasFixedSize(true)
        binding.rvCompensationList.adapter = compensationAdapter
    }

    override fun onItemClick(pos: Int) {
        if (!checkInternet(requireContext())) return

        val bundle = Bundle()
        bundle.putString(ARG_COMPENSATION_ID, compensationList[pos].id)
        (activity as CompensationActivity).navController!!.navigate(
            R.id.compensationDetailsFragment, bundle
        )

    }


}
