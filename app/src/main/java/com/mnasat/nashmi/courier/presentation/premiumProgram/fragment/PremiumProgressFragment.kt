package com.mnasat.nashmi.courier.presentation.premiumProgram.fragment


import android.graphics.Point
import android.location.Location
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import base.shgardi.basestructure.gms_hms.ShgardiLatLng
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentPremiumProgressBinding
import com.mnasat.nashmi.courier.presentation.base.CourierLocationBaseFragment
import com.mnasat.nashmi.courier.presentation.home.main.HomeViewModel
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.Polygon
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.PremiumProgressUiState
import com.mnasat.nashmi.courier.presentation.premiumProgram.repo.toPremiumProgressUiState
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle
import com.mnasat.nashmi.courier.presentation.premiumProgram.vm.PremiumProgramVM
import com.mnasat.nashmi.courier.presentation.utiles.UpdateDriverLocationSingle
import com.mnasat.nashmi.courier.presentation.utiles.getAppLanguage
import com.shgardi.polygons.PolygonsLatLng
import com.shgardi.polygons.usecases.CheckIsInPolygonAreaUseCase
import com.shgardi.polygons.usecases.CheckLocationOutSidePolygonUseCase
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
class PremiumProgressFragment : CourierLocationBaseFragment<FragmentPremiumProgressBinding>() {
    private var updateLocationJopCollect: Job? = null
    private val homeViewModel by activityViewModels<HomeViewModel>()
    private val vm: PremiumProgramVM by activityViewModels()
    private var uiState: PremiumProgressUiState = PremiumProgressUiState()
    override val layoutRes: Int
        get() = R.layout.fragment_premium_progress

    @Inject
    lateinit var runningShiftSingle: RunningShiftSingle

    @Inject
    lateinit var updateDriverLocationSingle: UpdateDriverLocationSingle

    @Inject
    lateinit var checkLocationOutSidePolygonUseCase: CheckLocationOutSidePolygonUseCase

    override fun initUI(savedInstanceState: Bundle?) {
        Timber.e("initUI")
        bindingUI()
        addObserver()
        checkCurrentLocation()
    }

    private fun checkCurrentLocation() {
        runningShiftSingle.polygonLD.observe(viewLifecycleOwner) { polygon ->
            updateLocationJopCollect?.cancel()
            updateLocationJopCollect = lifecycleScope.launchWhenResumed {
                updateDriverLocationSingle.lastLocationLD.observe(viewLifecycleOwner) {
                    Timber.e("checkCurrentLocation locationResource $it")
                    it.data?.let {
                        updateInZoneState(it, polygon)
                    }
                }
            }
        }
    }

    private fun updateInZoneState(currentLocation: Location?, polygon: Polygon?) {
        polygon ?: return
        currentLocation?.let {
            uiState.inZone = checkLocationOutSidePolygonUseCase.isLocationInArea(
                currentLocation.latitude,
                currentLocation.longitude,
                polygon.getPoints().map { PolygonsLatLng(it.latitude, it.longitude) }
            )
            Timber.e("updateInZoneState uiState.inZone ${uiState.inZone} currentLocation $currentLocation  polygon  $polygon")
        }
        binding.premiumProgress = uiState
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
            updateInZoneState(
                updateDriverLocationSingle.lastLocationLD.value?.data,
                runningShiftSingle.polygonLD.value
            )
            setPositionProgressValue(uiState.calcPercentage())
            vm.calcShiftProgressTimer(uiState.timeDateTo)
        }
    }

    private fun setPositionProgressValue(progress: Int?) {
        val maxSizePoint = Point()
        requireActivity().windowManager.defaultDisplay.getSize(maxSizePoint)
        val maxX = maxSizePoint.x
        Handler(Looper.getMainLooper()).post {
            val position: Int = (progress?.times((binding.premiumProgressbar.width - 2))
                ?: 0) / binding.premiumProgressbar.max
            val textViewX: Int = position - binding.tvPercentage.width / 2
            var finalX =
                if (binding.tvPercentage.width + textViewX > maxX) maxX - binding.tvPercentage.width else textViewX - binding.tvPercentage.width
            if (getAppLanguage() == "ar" || getAppLanguage() == "ar-SA") finalX = -finalX

            binding.tvPercentage.translationX = finalX.toFloat()

        }
    }

}