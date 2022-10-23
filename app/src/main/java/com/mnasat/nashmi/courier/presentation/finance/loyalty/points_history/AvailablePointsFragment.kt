package com.mnasat.nashmi.courier.presentation.finance.loyalty.points_history

import android.os.Bundle
import android.view.View
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.paging.LoadState
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentPointsAvailableBinding
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.presentation.finance.loyalty.points_history.adapters.PointsHistoryAdapter
import com.mnasat.nashmi.courier.presentation.finance.loyalty.view_models.MyPointsViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AvailablePointsFragment : CourierAppBaseAFragment<FragmentPointsAvailableBinding>() {

    private var pointsHistoryAdapter = PointsHistoryAdapter()
    private val pointsViewModel: MyPointsViewModel by activityViewModels()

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
            pointsViewModel.pointsHistoryResponse.collect {
                pointsHistoryAdapter.submitData(it)
            }
        }

    }

    private fun updateUi() {
        if (pointsHistoryAdapter.itemCount > 0) {
            binding.rcHistory.adapter = pointsHistoryAdapter
        }
    }

    override val layoutRes: Int
        get() = R.layout.fragment_points_available

    override fun initUI(savedInstanceState: Bundle?) {
        // update available points
        pointsViewModel.getMyAvailablePoints(lifecycleScope)
        setUpObserver()

    }

}