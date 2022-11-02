package com.mnasat.nashmi.courier.presentation.finance.loyalty.redeem


import android.os.Bundle
import android.view.View
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.utils.navigateSafe
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentRedeemPointsBinding
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.redeempoint.LoyaltySegmentModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.redeempoint.RedeemOptionsType
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.presentation.finance.loyalty.redeem.adapters.ActivePointsSegmentsAdapter
import com.mnasat.nashmi.courier.presentation.finance.loyalty.redeem.adapters.LockedPointsSegmentsAdapter
import com.mnasat.nashmi.courier.presentation.finance.loyalty.redeem.listeners.RedeemPointsListeners
import com.mnasat.nashmi.courier.presentation.finance.loyalty.view_models.LoyaltyPointRedeemViewModel
import com.mnasat.nashmi.courier.presentation.finance.loyalty.view_models.MyPointsViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class RedeemPointsFragment : CourierAppBaseAFragment<FragmentRedeemPointsBinding>(),
    RedeemPointsListeners {
    private val viewModel: LoyaltyPointRedeemViewModel by viewModels()
    private val myPointsViewModel: MyPointsViewModel by activityViewModels()

    private val args: RedeemPointsFragmentArgs by navArgs()
    private val activePointsSegmentsAdapter = ActivePointsSegmentsAdapter(this)
    private val lockedPointsSegmentsAdapter = LockedPointsSegmentsAdapter()

    override fun initUI(savedInstanceState: Bundle?) {
        binding.eventListener = this
        updateSegmentsAdapter()
        setupObserver()
    }

    private fun updateSegmentsAdapter() {
        updateActiveSegmentPoints(args.segments.activeSegments)
        updateLockedSegmentPoints(args.segments.notActiveSegments)
    }

    private fun setupObserver() {
        lifecycleScope.launchWhenResumed {
            viewModel.redeemFlowState.collect {
                when (it.status) {
                    Status.LOADING -> binding.contentLoading.shimmerFrameLayout.visibility = View.VISIBLE
                    Status.SUCCESS -> {
                        binding.contentLoading.shimmerFrameLayout.visibility = View.GONE
                        myPointsViewModel.needToRefreshPoint = true
                        openRedeemSuccessDialog()
                    }
                    Status.ERROR -> {
                        onSelectSegment(activePointsSegmentsAdapter.differ.currentList[activePointsSegmentsAdapter.selectedPosition].id)
                        binding.contentLoading.shimmerFrameLayout.visibility = View.GONE
                        openRedeemFailureDialog(
                            it.message ?: getString(R.string.redeemed_point_failure)
                        )
                    }
                    else -> {}
                }
            }
        }

    }

    private fun updateLockedSegmentPoints(activeSegmentList: List<LoyaltySegmentModel>?) {
        lockedPointsSegmentsAdapter.differ.submitList(activeSegmentList)
        binding.rcEarnToLock.adapter = lockedPointsSegmentsAdapter
        // Show or Visible
        binding.tvEarnToLock.visibility =
            if (activeSegmentList == null || activeSegmentList.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun updateActiveSegmentPoints(activeSegmentList: List<LoyaltySegmentModel>?) {
        activePointsSegmentsAdapter.differ.submitList(activeSegmentList)
        binding.rcAvailableSegments.adapter = activePointsSegmentsAdapter
        // Show or Visible
        binding.tvAvailableExchange.visibility =
            if (activeSegmentList == null || activeSegmentList.isEmpty()) View.GONE else View.VISIBLE

    }

    override val layoutRes: Int
        get() = R.layout.fragment_redeem_points


    override fun onSelectSegment(segmentId: String) {
        binding.btnRedeemNow.isEnabled = segmentId.isNotEmpty()
    }

    override fun checkRedeemType() {
        if (args.redeemType == RedeemOptionsType.CASH) {
            onSelectSegment("")
            redeemNow()
        } else
            openPhoneDialog()

    }

    override fun openRedeemSuccessDialog() {
        navigateSafe(
            RedeemPointsFragmentDirections.actionRedeemPointsFragmentToRedeemDialog(
                type = Status.SUCCESS.ordinal,
                icon = R.drawable.ic_success_redeem,
                title = getString(R.string.successfully),
                body = getString(R.string.redeemed_point_success),
                titleColor = R.color.green
            )
        )
    }

    override fun openRedeemFailureDialog(msg: String) {
        navigateSafe(
            RedeemPointsFragmentDirections.actionRedeemPointsFragmentToRedeemDialog(
                type = Status.ERROR.ordinal,
                icon = R.drawable.ic_error_redeem,
                title = getString(R.string.error),
                body = msg,
                titleColor = R.color.red
            )
        )
    }

    private fun redeemNow() {
        viewModel.redeemPoints(activePointsSegmentsAdapter.differ.currentList[activePointsSegmentsAdapter.selectedPosition].id)
    }

    private fun openPhoneDialog() {
        navigateSafe(
            RedeemPointsFragmentDirections.actionRedeemPointsFragmentToRedeemWithPhoneDialog(
                activePointsSegmentsAdapter.differ.currentList[activePointsSegmentsAdapter.selectedPosition].id
            )
        )
    }
}
