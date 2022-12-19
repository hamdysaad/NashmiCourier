package com.mnasat.nashmi.courier.presentation.finance.loyalty.points_history

import android.os.Bundle
import android.view.View
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.paging.LoadState
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentPointsExpiredBinding
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.presentation.finance.loyalty.points_history.adapters.PointsHistoryAdapter
import com.mnasat.nashmi.courier.presentation.finance.loyalty.view_models.MyPointsViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ExpiredPointsFragment : CourierAppBaseAFragment<FragmentPointsExpiredBinding>() {

    private var pointsHistoryAdapter = PointsHistoryAdapter()
    private val pointsViewModel: MyPointsViewModel by activityViewModels()
    private var isLoaded = false
    private fun setUpObserver() {
        pointsHistoryAdapter.addLoadStateListener { loadState ->
            if (loadState.refresh is LoadState.Loading && !isDetached) {
                binding.contentLoading.shimmerFrameLayout.visibility = View.VISIBLE
            } else {
                binding.contentLoading.shimmerFrameLayout.visibility = View.GONE
                updateUi()
            }
        }
        lifecycleScope.launchWhenStarted {
            pointsViewModel.pointsExpiredHistoryResponse.collect {
                pointsHistoryAdapter.submitData(it)
            }
        }

    }

    private fun updateUi() {
//        if (pointsHistoryAdapter.itemCount > 0) {
        binding.rcHistory.adapter = pointsHistoryAdapter
//            if (pointsHistoryAdapter.snapshot().items[0].getId().isNotEmpty())
//                pointsBinding.tvExpiredPoints.text =
//                    pointsHistoryAdapter.snapshot().items[0].getTotalPoints()
//        } else
//            pointsBinding.tvExpiredPoints.text = "0"
    }

    override val layoutRes: Int
        get() = R.layout.fragment_points_expired

    override fun initUI(savedInstanceState: Bundle?) {
        setUpObserver()
    }

    override fun onResume() {
        super.onResume()
        if (!isLoaded){
            isLoaded= true
            pointsViewModel.getExpiredPoints(lifecycleScope)
        }
    }
}