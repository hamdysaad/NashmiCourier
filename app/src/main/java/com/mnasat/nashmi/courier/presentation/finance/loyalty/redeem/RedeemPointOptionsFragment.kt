package com.mnasat.nashmi.courier.presentation.finance.loyalty.redeem

import android.os.Bundle
import base.shgardi.basestructure.utils.navigateSafe
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentRedeemPointOptionsBinding
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.presentation.finance.loyalty.view_models.LoyaltyPointRedeemViewModel

class RedeemPointOptionsFragment : CourierAppBaseAFragment<FragmentRedeemPointOptionsBinding>() {

    companion object {
        fun newInstance() = RedeemPointOptionsFragment()
    }

    private lateinit var viewModel: LoyaltyPointRedeemViewModel


    override val layoutRes: Int
        get() = R.layout.fragment_redeem_point_options

    override fun initUI(savedInstanceState: Bundle?) {

        binding.cashBackContainer.setOnClickListener {
            navigateSafe(RedeemPointOptionsFragmentDirections.actionRedeemPointsFragmentToVoucher())
        }

        binding.cashBackContainer.setOnClickListener {
        }

    }


}