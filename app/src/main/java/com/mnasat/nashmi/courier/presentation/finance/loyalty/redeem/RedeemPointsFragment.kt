package com.mnasat.nashmi.courier.presentation.finance.loyalty.redeem


import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.fragment.app.setFragmentResultListener
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import base.shgardi.basestructure.app_base.BUNDLE
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.utils.navigateSafe
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentRedeemPointsBinding
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.redeempoint.LoyaltySegmentModel
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.presentation.finance.loyalty.redeem.adapters.ActivePointsSegmentsAdapter
import com.mnasat.nashmi.courier.presentation.finance.loyalty.redeem.adapters.LockedPointsSegmentsAdapter
import com.mnasat.nashmi.courier.presentation.finance.loyalty.redeem.listeners.RedeemPointsListeners
import com.mnasat.nashmi.courier.presentation.finance.loyalty.view_models.LoyaltyPointRedeemViewModel
import com.mnasat.nashmi.courier.presentation.finance.loyalty.view_models.MyPointsViewModel
import com.mnasat.nashmi.courier.presentation.utiles.REDEEM_DIALOG_FAILURE
import com.mnasat.nashmi.courier.presentation.utiles.REDEEM_DIALOG_SUCCESS
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class RedeemPointsFragment : CourierAppBaseAFragment<FragmentRedeemPointsBinding>(),
    RedeemPointsListeners {
    private val viewModel by viewModel<LoyaltyPointRedeemViewModel>()
    private val myPointsViewModel by sharedViewModel<MyPointsViewModel>()
    private val args: RedeemPointsFragmentArgs by navArgs()
    private val activePointsSegmentsAdapter = ActivePointsSegmentsAdapter(this)
    private val lockedPointsSegmentsAdapter = LockedPointsSegmentsAdapter()

    override fun initUI(savedInstanceState: Bundle?) {
        binding.eventListener = this
        viewModel.getPointsSegments(args.pointsCount)
        setupObserver()
        setFragmentResultListener(BUNDLE) { _: String, _: Bundle ->
            activePointsSegmentsAdapter.selectedPosition = -1 // for reset selection
            viewModel.getPointsSegments(args.pointsCount)
        }
    }

    private fun setupObserver() {
        lifecycleScope.launchWhenResumed {
            viewModel.pointsSegmentsFlowState.collect {
                when (it.status) {
                    Status.LOADING -> binding.rcAvailableSegments.showShimmer()
                    Status.SUCCESS -> {
                        binding.rcAvailableSegments.hideShimmer()
                        updateActiveSegmentPoints(it.data?.get(0)?.courierRedeemOptionSegments?.activeSegments)
                        updateLockedSegmentPoints(it.data?.get(0)?.courierRedeemOptionSegments?.notActiveSegments)
                        myPointsViewModel.needToRefreshPoint = true
                    }
                    Status.ERROR -> {
                        binding.rcAvailableSegments.hideShimmer()
                        showErrorMsgDialog(it.message)
                    }
                }
            }
        }
//
        lifecycleScope.launchWhenResumed {
            viewModel.redeemFlowState.collect {
                when (it.status) {
                    Status.LOADING -> showDialogLoading()
                    Status.SUCCESS -> {
                        hideDialogLoading()
                        openRedeemSuccessDialog()
                    }
                    Status.ERROR -> {
                        hideDialogLoading()
                        openRedeemFailureDialog()
                    }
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

    override fun redeemNow() {
        viewModel.redeemPoints(activePointsSegmentsAdapter.differ.currentList[activePointsSegmentsAdapter.selectedPosition].id)
    }

    override fun openRedeemSuccessDialog() {
//        navigateSafe(
//            RedeemPointsFragmentDirections.actionRedeemPointsFragmentToRedeemDialog(
//                REDEEM_DIALOG_SUCCESS
//            )
//        )
    }

    override fun openRedeemFailureDialog() {
//        navigateSafe(
//            RedeemPointsFragmentDirections.actionRedeemPointsFragmentToRedeemDialog(
//                REDEEM_DIALOG_FAILURE
//            )
//        )
    }

}
