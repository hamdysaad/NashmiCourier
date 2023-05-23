package com.mnasat.nashmi.courier.presentation.finance.loyalty.redeem

import android.os.Bundle
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.shgardi.basecore.presentation.bases.BaseFragment
import com.shgardi.network.Status
import com.shgardi.basecore.presentation.extensions.navigateSafe
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentRedeemPointOptionsBinding
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.redeempoint.LoyaltySegmentsModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.redeempoint.RedeemOptionsType
import com.mnasat.nashmi.courier.presentation.finance.loyalty.redeem.adapters.RedeemOptionsAdapter
import com.mnasat.nashmi.courier.presentation.finance.loyalty.redeem.listeners.RedeemOptionsListeners
import com.mnasat.nashmi.courier.presentation.finance.loyalty.view_models.LoyaltyPointRedeemViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class RedeemPointOptionsFragment : BaseFragment<FragmentRedeemPointOptionsBinding>(),
    RedeemOptionsListeners {
    private val viewModel: LoyaltyPointRedeemViewModel by viewModels()

    private val args: RedeemPointOptionsFragmentArgs by navArgs()
    private val redeemOptionsAdapter = RedeemOptionsAdapter(this)
    override val layoutRes: Int
        get() = R.layout.fragment_redeem_point_options

    override fun initUI(savedInstanceState: Bundle?) {
        binding.points = args.points.plus(" ${getString(R.string.points)}")
        if (redeemOptionsAdapter.differ.currentList.isEmpty()) {
            viewModel.getPointsSegments(args.points)
        }
        setupObserver()
    }

    private fun setupObserver() {
        lifecycleScope.launchWhenStarted {
            viewModel.pointsSegmentsFlowState.collect {
                when (it.status) {
                    Status.LOADING -> showDialogLoading()
                    Status.SUCCESS -> {
                        hideDialogLoading()
                        redeemOptionsAdapter.differ.submitList(it.data)
                        binding.rcRedeemOptions.adapter = redeemOptionsAdapter
                    }
                    Status.ERROR -> {
                        hideDialogLoading()
                        showErrorMsgDialog(it.message)
                    }
                    else -> {}
                }
            }
        }
    }

    override fun openRedeemSegments(loyaltySegmentsModel: LoyaltySegmentsModel, redeemType: Int) {
        navigateSafe(
            RedeemPointOptionsFragmentDirections.actionRedeemOptionsToRedeemPointsFragment(
                loyaltySegmentsModel,
                redeemType,
                if (redeemType == RedeemOptionsType.CASH) getString(R.string.cash) else getString(R.string.cash_back)
            )
        )
    }


}