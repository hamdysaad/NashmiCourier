package com.mnasat.nashmi.courier.presentation.premiumProgram

import android.content.Context
import android.content.Intent
import android.os.Bundle
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityPremiumProgramApplyBinding
import com.mnasat.nashmi.courier.presentation.premiumProgram.dialog.DialogPremiumRegionSelection
import com.mnasat.nashmi.courier.presentation.premiumProgram.model.BaseRegion
import com.mnasat.nashmi.courier.presentation.premiumProgram.model.PremiumProgramState

class PremiumProgramApplyActivity :
    BasePremiumProgramActivity<ActivityPremiumProgramApplyBinding>(), ApplyActivityListener {

    val uiState = PremiumProgramState()

    override val layoutRes: Int
        get() = R.layout.activity_premium_program_apply

    override fun initUI(savedInstanceState: Bundle?) {

        updateUI()

    }

    private fun updateUI() {
        binding?.uiState = uiState
        binding?.activity = this
        binding?.listener = this
    }

    companion object {

        fun start(context: Context) {
            context.startActivity(Intent(context, PremiumProgramApplyActivity::class.java))
        }
    }

    override fun onClickGovernment() {
        vm.getGovernment {
            when (it.status) {
                Status.SUCCESS -> {
                    DialogPremiumRegionSelection().showDialog(this, it.data?.response) {
                        uiState.government = it
                        updateUI()
                    }
                }
                Status.ERROR -> {
                }
                else -> {
                }
            }
        }
    }

    override fun onClickCities() {
        vm.getCities(uiState.government?.id ?: return) {
            when (it.status) {
                Status.SUCCESS -> {
                    DialogPremiumRegionSelection().showDialog(this, it.data?.response) {
                        uiState.city = it
                        updateUI()
                    }
                }
                Status.ERROR -> {
                }
                else -> {
                }
            }
        }
    }
}