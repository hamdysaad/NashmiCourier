package com.mnasat.nashmi.courier.presentation.premiumProgram.fragment


import android.graphics.Point
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.core.view.isVisible
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentPremiumProgressBinding
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle
import com.mnasat.nashmi.courier.presentation.premiumProgram.toPremiumProgressUiState
import com.mnasat.nashmi.courier.presentation.premiumProgram.vm.PremiumProgramVM
import com.mnasat.nashmi.courier.presentation.utiles.getAppLanguage
import org.koin.androidx.viewmodel.ext.android.viewModel

class PremiumProgressFragment : CourierAppBaseAFragment<FragmentPremiumProgressBinding>() {
    private val vm: PremiumProgramVM by viewModel()
    var premiumProgramContainerVisibility = true
    override val layoutRes: Int
        get() = R.layout.fragment_premium_progress

    override fun initUI(savedInstanceState: Bundle?) {
        bindingUI()
        addObserver()
    }

    private fun bindingUI() {
        binding.viewModel = vm
        binding.lifecycleOwner = this
        vm.premiumProgressVisible.observe(this) {
            binding.premiumProgramContainer.isVisible = true
        }
    }

    private fun addObserver() {
        showDialogLoading()
        RunningShiftSingle.runningShiftLD.observe(this) {
            hideDialogLoading()
            it ?: return@observe
            val uiState = it.toPremiumProgressUiState()
            vm.premiumProgressVisible.postValue(true)
            binding.premiumProgress = uiState
            setPositionProgressValue(uiState.calcPercentage())
            if (vm.isFirstShowTimer.value == true) {
                vm.calcShiftProgressTimer(uiState.getTimeTo24Format())
                vm.isFirstShowTimer.value = false
            }
        }
    }

    private fun setPositionProgressValue(progress: Int?) {
        val maxSizePoint = Point()
        requireActivity().windowManager.defaultDisplay.getSize(maxSizePoint)
        val maxX = maxSizePoint.x
        Handler(Looper.getMainLooper()).post {
            val position: Int =
                (progress?.times((binding.premiumProgressbar.width - 2))
                    ?: 0) / binding.premiumProgressbar.max
            val textViewX: Int = position - binding.tvPercentage.width / 2
            var finalX =
                if (binding.tvPercentage.width + textViewX > maxX) maxX - binding.tvPercentage.width else textViewX - binding.tvPercentage.width
            if (getAppLanguage() == "ar" || getAppLanguage() == "ar-SA")
                finalX = -finalX

            binding.tvPercentage.translationX = finalX.toFloat()

        }
    }

}