package com.mnasat.nashmi.courier.presentation.premiumProgram

import android.content.Context
import android.content.Intent
import android.os.Bundle
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.data_layer.Status.*
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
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
        showDialogLoading()
        vm.getGovernment {
            hideDialogLoading()
            when (it.status) {
                SUCCESS -> {
                    DialogPremiumRegionSelection().showDialog(this, it.data?.response) {
                        onGovernmentSelected(it)
                    }
                }
                ERROR, LOADING, EMPTY -> {
                }
            }
        }
    }

    override fun onClickCities() {
        if (uiState.government == null) {
            YoYo.with(Techniques.Shake).duration(500).playOn(binding?.Government?.root)
            return
        }

        showDialogLoading()
        vm.getCities(uiState.government?.id ?: return) {
            hideDialogLoading()
            when (it.status) {
                SUCCESS -> {
                    DialogPremiumRegionSelection().showDialog(this, it.data?.response) {
                        onCitySelected(it)
                    }
                }
                ERROR, LOADING, EMPTY -> {
                }
            }
        }
    }

    override fun onGovernmentSelected(government: BaseRegion) {
        uiState.government = government
        updateUI()
    }

    override fun onCitySelected(city: BaseRegion) {
        uiState.city = city
        updateUI()
    }
}