package com.mnasat.nashmi.courier.presentation.premiumProgram.fragment


import android.graphics.Point
import android.location.Location
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import base.shgardi.basestructure.app_base.AppBaseActivity
import base.shgardi.basestructure.huawei.map_handler.PolygonFactory
import base.shgardi.basestructure.huawei.map_handler.ShgardiLatLng
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentPremiumProgressBinding
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseActivity
import com.mnasat.nashmi.courier.presentation.home.main.HomeViewModel
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.Polygon
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.PremiumProgressUiState
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle
import com.mnasat.nashmi.courier.presentation.premiumProgram.toPremiumProgressUiState
import com.mnasat.nashmi.courier.presentation.premiumProgram.vm.PremiumProgramVM
import com.mnasat.nashmi.courier.presentation.utiles.getAppLanguage
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class PremiumProgressFragment : CourierAppBaseAFragment<FragmentPremiumProgressBinding>() {
    private val homeViewModel by activityViewModels<HomeViewModel>()
    private val vm: PremiumProgramVM by activityViewModels()
    private var uiState: PremiumProgressUiState = PremiumProgressUiState()
    override val layoutRes: Int
        get() = R.layout.fragment_premium_progress

    @Inject
    lateinit var runningShiftSingle: RunningShiftSingle

    override fun initUI(savedInstanceState: Bundle?) {
        bindingUI()
        addObserver()
        checkCurrentLocation()
    }

    private fun checkCurrentLocation() {
        runningShiftSingle.polygonLD.observe(this) { polygon ->
            val activity = activity as? CourierAppBaseActivity<*>
            lifecycleScope.launch {
                while (true) {
                    activity?.getCurrentLocation {
                        it.data?.let {
                            updateInZoneState(it, polygon)
                        }
                    }
                    delay(20 * 1000L)
                }
            }
        }
    }

    private fun updateInZoneState(it: ShgardiLatLng?, polygon: Polygon?) {
        polygon?: return
        it?.let {
            val currentLocation = it
            uiState.inZone =
                PolygonFactory.getPolygonInstance(context)
                    .containsLocation(
                        currentLocation,
                        polygon.getPoints(),
                        false
                    )
            binding.premiumProgress = uiState
        }
    }

    fun navigateToMap() {
        homeViewModel.navigateToMapLiveData.postValue("done")
    }

    private fun bindingUI() {
        binding.viewModel = vm
        binding.fragment = this
        binding.lifecycleOwner = this
        vm.premiumProgressVisible.observe(this) {
            binding.premiumProgramContainer.isVisible = true
        }
    }

    private fun addObserver() {
        showDialogLoading()
        runningShiftSingle.runningShiftLD.observe(this) {
            hideDialogLoading()
            it ?: return@observe
            uiState = it.toPremiumProgressUiState()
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