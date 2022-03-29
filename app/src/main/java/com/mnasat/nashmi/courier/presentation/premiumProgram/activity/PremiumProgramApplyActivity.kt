package com.mnasat.nashmi.courier.presentation.premiumProgram.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import base.shgardi.basestructure.base.authentication.loginWithPassword.AbstractLoginWithPasswordActivity
import base.shgardi.basestructure.utils.ToastUtils
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityPremiumProgramApplyBinding
import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.update_profile.NewestCourierUpdateProfileActivity
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.City
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.Government
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.PremiumProgramState
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.Zone
import com.mnasat.nashmi.courier.presentation.premiumProgram.dialog.DialogPremiumDone
import com.mnasat.nashmi.courier.presentation.premiumProgram.dialog.DialogPremiumRegionSelection
import com.mnasat.nashmi.courier.presentation.premiumProgram.dialog.DialogShiftsSelection
import com.mnasat.nashmi.courier.presentation.premiumProgram.interfaces.ApplyActivityListener
import com.mnasat.nashmi.courier.presentation.premiumProgram.toApplyBody
import com.mnasat.nashmi.courier.presentation.premiumProgram.toCalculateBody
import com.mnasat.nashmi.courier.presentation.utiles.ARG_ORDER_ID
import com.mnasat.nashmi.courier.presentation.utiles.doToast

class PremiumProgramApplyActivity :
    BasePremiumProgramActivity<ActivityPremiumProgramApplyBinding>(), ApplyActivityListener {

    val uiState = PremiumProgramState()

    override val layoutRes: Int
        get() = R.layout.activity_premium_program_apply

    override fun initUI(savedInstanceState: Bundle?) {
        super.initUI(savedInstanceState)
        updateUI()
        getPassedArgs()
    }

    private fun getPassedArgs() {
        intent.getStringExtra(numberOfDaysArg)?.let {
            uiState.numberOfDays=it
            doToast(this,it)
        }
    }


    private fun updateUI() {
        binding?.uiState = uiState
        binding?.activity = this
        binding?.header?.activity = this
        binding?.listener = this
    }

    companion object {
        const val numberOfDaysArg = "numberOfDays"
        fun start(context: Context, numberOfDays: String?) {
            context.startActivity(Intent(context, PremiumProgramApplyActivity::class.java).apply {
                putExtra(numberOfDaysArg, numberOfDays)

            })
        }
    }

    override fun onClickGovernment() {
        showDialogLoading()
        vm.getGovernment { governments ->
            hideDialogLoading()
            DialogPremiumRegionSelection(this).showDialog(governments) {
                (it as? Government)?.let { it1 -> onGovernmentSelected(it1) }
            }
        }
    }

    override fun onClickCities() {
        if (uiState.government == null) {
            YoYo.with(Techniques.Shake).duration(500).playOn(binding?.Government?.root)
            return
        }

        showDialogLoading()
        vm.getCities(uiState.government?.id ?: return) { cities ->
            hideDialogLoading()

            if (cities.isEmpty()) {
                doToast(this, getString(R.string.no_result_found))
                return@getCities
            }

            DialogPremiumRegionSelection(this).showDialog(cities) {
                onCitySelected(it as City)
            }
        }
    }

    override fun onClickZones() {
        if (uiState.city == null) {
            YoYo.with(Techniques.Shake).duration(500).playOn(binding?.city?.root)
            return
        }

        showDialogLoading()
        vm.getZones(uiState.city?.id ?: return) { zones ->
            hideDialogLoading()
            if (zones.isEmpty()) {
                doToast(this, getString(R.string.no_result_found))
                return@getZones
            }
            DialogPremiumRegionSelection(this).showDialog(zones) {
                (it as? Zone)?.let { it1 -> onZoneSelected(it1) }
            }
        }
    }


    override fun onGovernmentSelected(government: Government) {
        uiState.apply {
            this.government = government
            clearCity()
        }
        updateUI()
    }

    override fun onCitySelected(city: City) {
        uiState.city = city
        uiState.clearZone()
        updateUI()
    }

    override fun onZoneSelected(zone: Zone) {
        uiState.zone = zone
        uiState.clearShiftFrom()
        updateUI()
        vm.getGetGuaranteeShifts(zone.id) {
            uiState.guaranteeShifts = it
        }
    }

    override fun onClickFrom() {
        if (uiState.zone == null) {
            YoYo.with(Techniques.Shake).duration(500).playOn(binding?.zone?.root)
            return
        }

        DialogShiftsSelection(this).showDialog(uiState.getAvailableStarts()) {
            onFromSelected(it)
        }
    }

    override fun onClickTo() {
        if (uiState.fromShift == null) {
            YoYo.with(Techniques.Shake).duration(500).playOn(binding?.shifts?.from?.root)
            return
        }

        DialogShiftsSelection(this).showDialog(uiState.getAvailableEnds()) {
            onToSelected(it)
        }
    }

    override fun onFromSelected(shiftStr: String) {
        uiState.fromShift = uiState.guaranteeShifts.first { it.timeFrom == shiftStr }
        uiState.clearShiftTo()
        updateUI()
    }

    override fun onToSelected(shiftStr: String) {
        uiState.toShift = uiState.guaranteeShifts.first { it.timeTo == shiftStr }
        updateUI()
        callCalculationAPI()
    }

    private fun callCalculationAPI() {
        showDialogLoading()
        vm.calculateShiftPrice(uiState.toCalculateBody()) {
            uiState.amount = it
            hideDialogLoading()
            updateUI()
        }
    }

    override fun onApply() {
        showDialogLoading()
        vm.applyGuaranteeShifts(uiState.toApplyBody()) {
            hideDialogLoading()
            DialogPremiumDone().showDialog(this) {
                MainActivity.start(this)
            }
        }
    }
}