package com.mnasat.nashmi.courier.presentation.premiumProgram.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.content.res.AppCompatResources
import androidx.lifecycle.MutableLiveData
import androidx.recyclerview.widget.LinearLayoutManager
import base.coreresource.BaseColors
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityAllShiftsPremiumBinding
import com.mnasat.nashmi.courier.presentation.premiumProgram.adapter.AllShiftsPremiumAdapter
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.PremiumShiftUIState
import com.mnasat.nashmi.courier.presentation.premiumProgram.dialog.DialogPremiumTerms
import com.mnasat.nashmi.courier.presentation.premiumProgram.dialog.DialogShiftInfo
import com.mnasat.nashmi.courier.presentation.premiumProgram.dialog.ShiftsFilterDialog
import com.mnasat.nashmi.courier.presentation.utiles.ClickUtills
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AllShiftsPremiumActivity : BasePremiumProgramActivity<ActivityAllShiftsPremiumBinding>() {
    private var shiftsPremiumAdapter: AllShiftsPremiumAdapter? = null
    var emptyFilterShowing = MutableLiveData(false)
    var selectedFilter: Int? = null
    override val layoutRes: Int
        get() = R.layout.activity_all_shifts_premium

    override fun initUI(savedInstanceState: Bundle?) {
        super.initUI(savedInstanceState)
        updateUI()

        callApi()

    }

    private fun callApi() {
        showDialogLoading()
        vm.getPremiumShifts {
            if (it.isEmpty()) {
                VerifyGuaranteedActivity.start(this)
                finish()
                return@getPremiumShifts
            }

            hideDialogLoading()
            initAdapter(vm.getAllShifts())
            updateUI()
        }

        vm.emptyShiftsLD.observe(this) {
            VerifyGuaranteedActivity.start(this)
        }
    }

    private fun updateUI() {
        binding?.activity = this
        binding?.header?.activity = this
        binding?.vm = vm
        binding?.lifecycleOwner = this

        if (vm.isEnableAddBtn()) binding?.btnAdd?.backgroundTintList =
            AppCompatResources.getColorStateList(
                this,
                BaseColors.outrageous_orange
            ) else binding?.btnAdd?.backgroundTintList =
            AppCompatResources.getColorStateList(
                this,
                R.color.dimmed_gray
            )

    }

    private fun initAdapter(items: List<PremiumShiftUIState>?) {

        shiftsPremiumAdapter = AllShiftsPremiumAdapter(this, items) {
            DialogShiftInfo().showDialog(
                this,
                it
            )

        }
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        binding?.rv.apply {
            this?.layoutManager = layoutManager
            this?.adapter = shiftsPremiumAdapter
        }

    }

    fun onAddShift() {
        ClickUtills.canClick {
            VerifyGuaranteedActivity.start(this)
        }

    }

    fun onClickFilter() {

        ClickUtills.canClick {
            ShiftsFilterDialog(this, selectedFilter).showDialog {
                selectedFilter = it
                shiftsPremiumAdapter?.filter(vm.filterAllShifts(selectedFilter))
                emptyFilterShowing.value = vm.filterAllShifts(selectedFilter)?.isEmpty()!!
            }
        }
    }


    companion object {

        fun start(context: Context) {
            context.startActivity(Intent(context, AllShiftsPremiumActivity::class.java))
        }
    }
}