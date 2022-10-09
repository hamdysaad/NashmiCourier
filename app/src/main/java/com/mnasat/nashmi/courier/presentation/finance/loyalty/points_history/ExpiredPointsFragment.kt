package com.mnasat.nashmi.courier.presentation.finance.loyalty.points_history

import android.os.Bundle
import android.view.*
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.lifecycleScope
import androidx.paging.LoadState
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentPointsAvailableBinding
import com.mnasat.nashmi.courier.databinding.FragmentPointsExpiredBinding
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.presentation.finance.loyalty.view_models.MyPointsViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class ExpiredPointsFragment : CourierAppBaseAFragment<FragmentPointsExpiredBinding>() {

//    private var pointsHistoryAdapter = PointsHistoryAdapter()
    private val pointsViewModel by viewModel<MyPointsViewModel>()

    private fun setUpObserver() {
//        pointsHistoryAdapter.addLoadStateListener { loadState ->
//            if (loadState.refresh is LoadState.Loading && !isDetached) {
//                pointsBinding.contentLoading.shimmerFrameLayout.visibility = View.VISIBLE
//            } else {
//                pointsBinding.contentLoading.shimmerFrameLayout.visibility = View.GONE
//                updateUi()
//            }
//            if (loadState.source.refresh is LoadState.NotLoading &&
//                loadState.append.endOfPaginationReached && (pointsHistoryAdapter.itemCount
//                    ?: 0) < 1
//            ) {
//                // getting the error
//                val error = when {
//                    loadState.prepend is LoadState.Error -> loadState.prepend as LoadState.Error
//                    loadState.append is LoadState.Error -> loadState.append as LoadState.Error
//                    loadState.refresh is LoadState.Error -> loadState.refresh as LoadState.Error
//                    else -> null
//                }
//
//                error?.let {
//                    if (it.error.message != null)
//                        if (it.error.message?.isNotEmpty() == true)
//                            Toast.makeText(requireContext(), it.error.message, Toast.LENGTH_LONG)
//                                .show()
//                }
//            }
//        }
//
//        lifecycleScope.launchWhenStarted {
//            pointsViewModel.pointsHistoryResponse.collect {
//                pointsHistoryAdapter.submitData(it)
//            }
//        }

    }
    private fun updateUi() {
//        if (pointsHistoryAdapter.itemCount > 0) {
//            pointsBinding.rcHistory.adapter = pointsHistoryAdapter
//            if (pointsHistoryAdapter.snapshot().items[0].getId().isNotEmpty())
//                pointsBinding.tvExpiredPoints.text =
//                    pointsHistoryAdapter.snapshot().items[0].getTotalPoints()
//        } else
//            pointsBinding.tvExpiredPoints.text = "0"
    }

    override val layoutRes: Int
        get() = R.layout.fragment_points_expired

    override fun initUI(savedInstanceState: Bundle?) {
//        pointsViewModel.getExpiredPoints()
        setUpObserver()
    }

}