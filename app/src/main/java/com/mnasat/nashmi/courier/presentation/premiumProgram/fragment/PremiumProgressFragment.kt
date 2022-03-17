package com.mnasat.nashmi.courier.presentation.premiumProgram.fragment


import android.os.Bundle
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentPremiumProgressBinding
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.Name
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.PremiumProgressUiState

class PremiumProgressFragment : CourierAppBaseAFragment<FragmentPremiumProgressBinding>() {
    override val layoutRes: Int
        get() = R.layout.fragment_premium_progress

    override fun initUI(savedInstanceState: Bundle?) {
        bindingUI()
    }

    private fun bindingUI() {
        val premiumProgress = PremiumProgressUiState()
        val city = Name("Sharkia, Dammam")
        premiumProgress.city = city
        binding.premiumProgress = premiumProgress
    }
}