package com.mnasat.nashmi.courier.presentation.finance.loyalty.redeem

import android.os.Bundle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.utils.navigateSafe
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentRedeemPointOptionsBinding
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.redeempoint.LoyaltySegmentsModel
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.presentation.finance.loyalty.redeem.adapters.RedeemOptionsAdapter
import com.mnasat.nashmi.courier.presentation.finance.loyalty.redeem.listeners.RedeemOptionsListeners
import com.mnasat.nashmi.courier.presentation.finance.loyalty.view_models.LoyaltyPointRedeemViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class RedeemPointOptionsFragment : CourierAppBaseAFragment<FragmentRedeemPointOptionsBinding>(),
    RedeemOptionsListeners {

    private val viewModel by viewModel<LoyaltyPointRedeemViewModel>()
    private val args: RedeemPointOptionsFragmentArgs by navArgs()
    private lateinit var redeemOptionsAdapter: RedeemOptionsAdapter
    override val layoutRes: Int
        get() = R.layout.fragment_redeem_point_options

    override fun initUI(savedInstanceState: Bundle?) {
        redeemOptionsAdapter = RedeemOptionsAdapter(this)
        viewModel.getPointsSegments(args.points)
        setupObserver()
    }

    private fun setupObserver() {
        lifecycleScope.launchWhenResumed {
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
                }
            }
        }
    }

    override fun openRedeemSegments(loyaltySegmentsModel: LoyaltySegmentsModel, redeemType: Int) {
        navigateSafe(
            RedeemPointOptionsFragmentDirections.actionRedeemOptionsToRedeemPointsFragment(
                loyaltySegmentsModel, redeemType
            )
        )
    }


}