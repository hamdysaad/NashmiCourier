package com.mnasat.nashmi.courier.presentation.home.map

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.commit
import androidx.fragment.app.replace
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import base.shgardi.basestructure.gms_hms.ShgardiLatLng
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentHeatMapBinding
import com.mnasat.nashmi.courier.gone
import com.mnasat.nashmi.courier.presentation.base.CourierLocationBaseFragment
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.Polygon
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle
import com.mnasat.nashmi.courier.presentation.updatelocation.UpdateDriverLocationSingle
import com.mnasat.nashmi.courier.visible
import com.shgardi.basecore.presentation.utils.ClickUtils
import com.shgardi.courier.talqa.data.models.TalqaRunningShiftResponse
import com.shgardi.courier.talqa.domain.TalqaRunningShiftHandler
import com.shgardi.courier.talqa.presentation.runningshift.TalqaRunningShiftFragment
import com.shgardi.network.Status.*
import com.shgardi.polygons.PolygonsLatLng
import com.shgardi.polygons.usecases.CheckLocationOutSidePolygonUseCase
import com.shgardi.shgardimap.*
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
open class HeatMapFragment : CourierLocationBaseFragment<FragmentHeatMapBinding>() {

    private var map: IShgardiMap? = null
    private val vm by activityViewModels<MapOrderDetailsViewModel>()

    @Inject
    lateinit var updateDriverLocationSingle: UpdateDriverLocationSingle

    @Inject
    lateinit var checkLocationOutSidePolygonUseCase: CheckLocationOutSidePolygonUseCase

    private val mapMarkersModel = MapMarkersModel()


    //TODO (Refactor shift handler) We should replace RunningShiftSingle and TalqaRunningShiftHandler by ProgramShiftAdapter
    @Inject
    lateinit var runningShiftSingle: RunningShiftSingle

    @Inject
    lateinit var talqaHandler: TalqaRunningShiftHandler

    override val layoutRes: Int
        get() = R.layout.fragment_heat_map

    override fun initUI(savedInstanceState: Bundle?) {
        initMap()
    }

    private fun initTalqaContainer() {
        viewLifecycleOwner.lifecycleScope.launch {
            talqaHandler.talqaRunningShiftState.collectLatest {
                if (it?.response != null) {
                    binding.talqaContainer.isVisible = true
                    childFragmentManager.commit(allowStateLoss = true) {
                        setReorderingAllowed(true)
                        replace<TalqaRunningShiftFragment>(
                            R.id.talqaContainer,
                            tag = TalqaRunningShiftFragment.TAG
                        )
                    }
                    updateTalqaPolygon(it.response!!)
                } else {
                    childFragmentManager.commit(allowStateLoss = true) {
                        setReorderingAllowed(true)
                        childFragmentManager.findFragmentByTag(TalqaRunningShiftFragment.TAG)
                            ?.let { fragment ->
                                remove(fragment)
                            }
                    }
                    binding.talqaContainer.isVisible = false
                }
            }
        }
    }

    private fun initMap() {
        val mapFragment =
            childFragmentManager.findFragmentById(R.id.fragmentMapHomeFragment) as? ShgardiMapFragment
        mapFragment?.getMapAsync(object : ShgardiOnMapReadyCallback {
            override fun onMapReady(iMyMap: IShgardiMap) {
                initOnMapReady(iMyMap)
            }
        })
    }

    private fun initOnMapReady(iMyMap: IShgardiMap) {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED){
                try {
                    map = iMyMap
                    map?.uiSettingsIsRotateGesturesEnabled = false
                    map?.uiSettingsIsCompassEnabled(false)
                    initDetectCurrentLocation(iMyMap)
                    initHeadMap(iMyMap)
                    initPolygons(iMyMap)
                    initProgramPolygons(iMyMap)
                }catch (ex : Exception){
                    ex.printStackTrace()
                }
            }
        }
    }

    private fun initProgramPolygons(iMyMap: IShgardiMap) {
        viewLifecycleOwner.lifecycleScope.launch {
            if (talqaHandler.isTalqa()) {
                initTalqaContainer()
            } else {
                //draw for premium zone for running shift
                initRunningShift(iMyMap)
            }
        }
    }

    private fun updateTalqaPolygon(response: TalqaRunningShiftResponse.Shift) {
        map ?: return
        clearPremiumZone(map!!)
        val polygon = Polygon.createForTalqa(response.polygonReversed)
        mapMarkersModel.mPolygon = polygon
        val currentLocation = mapMarkersModel.courierLocation
        currentLocation ?: return
        val isInPolygon = checkLocationOutSidePolygonUseCase.isLocationInArea(
            currentLocation.latitude,
            currentLocation.longitude,
            polygon.getPoints().map { PolygonsLatLng(it.latitude, it.longitude) }
        )
        mapMarkersModel.isInPolygon = isInPolygon

        drawPremiumZone(
            map!!,
            polygon,
            isInPolygon
        )
    }

    private fun initRunningShift(iMyMap: IShgardiMap) {
        runningShiftSingle.runningShiftLD.observe(viewLifecycleOwner) { runningShift ->
            if (runningShift == null) clearPremiumZone(iMyMap)
        }
        runningShiftSingle.polygonLD.observe(viewLifecycleOwner) {
            it ?: return@observe
            mapMarkersModel.mPolygon = it
            val currentLocation = mapMarkersModel.courierLocation
            currentLocation ?: return@observe
            val isInPolygon = checkLocationOutSidePolygonUseCase.isLocationInArea(
                currentLocation.latitude,
                currentLocation.longitude,
                it.getPoints().map { PolygonsLatLng(it.latitude, it.longitude) }
            )
            mapMarkersModel.isInPolygon = isInPolygon
            drawPremiumZone(
                iMyMap,
                it,
                isInPolygon
            )
        }
    }

    private fun drawPremiumZone(iMyMap: IShgardiMap, polygon: Polygon, isInPolygon: Boolean) {
        if (!isAdded) return
        iMyMap.addPolygon(
            polygon.getPoints(),
            polygon.getStrokeColor(isInPolygon, requireContext()),
            polygon.getFillColor(isInPolygon, requireContext()),
            2f
        )
    }

    private fun clearPremiumZone(iMyMap: IShgardiMap) {
        mapMarkersModel.mPolygon = null
        updateMap(iMyMap)
    }

    private fun initPolygons(iMyMap: IShgardiMap) {
        lifecycleScope.launchWhenResumed {
            vm.polygonsState.collectLatest {
                when (it.status) {
                    LOADING -> {}
                    SUCCESS -> {
                        mapMarkersModel.polygons = it.data
                        updateMap(iMyMap)
                    }

                    else -> {}
                }
            }
        }

    }

    private fun initHeadMap(iMyMap: IShgardiMap) {
        vm.getHeatMapLiveData.observe(viewLifecycleOwner) { nearestHeatPoints ->
            when (nearestHeatPoints.status) {
                LOADING -> {}
                SUCCESS -> {
                    mapMarkersModel.heatMaps = nearestHeatPoints.data
                    updateMap(iMyMap)
                }

                ERROR -> {}
                EMPTY -> {}
            }
        }

        vm.addedToHeatMapLiveData.observe(viewLifecycleOwner) { heatMapPoint ->
            heatMapPoint ?: return@observe
            val mutableMap = mapMarkersModel.heatMaps?.toMutableMap() ?: mutableMapOf()
            mutableMap.putAll(heatMapPoint)
            mapMarkersModel.heatMaps = mutableMap
            updateMap(iMyMap)
        }
    }

    private fun initDetectCurrentLocation(map: IShgardiMap) {

        getCurrentLocation {
            Timber.e("initDetectCurrentLocation $it ")
            when (it.status) {
                LOADING -> showLoading()
                SUCCESS -> {
                    hideLoading()
                    val shgardiLatLng = it.data ?: return@getCurrentLocation
                    mapMarkersModel.courierLocation = shgardiLatLng
                    getHeatPoint(ShgardiMapLatLng(shgardiLatLng.latitude, shgardiLatLng.longitude))
                    updateMap(map)
                }

                else -> {
                    hideLoading()
                    showLocationError()
                }
            }
        }

        binding.btnDetectLocation.setOnClickListener {
            ClickUtils.canClick {
                initDetectCurrentLocation(map)
            }
        }
    }

    private fun showLoading() {
        binding.progressLoading.visible()
    }

    private fun hideLoading() {
        binding.progressLoading.gone()
    }

    private fun getHeatPoint(shgardiMapLatLng: ShgardiMapLatLng) {
        vm.getHeatPoint(shgardiMapLatLng.latitude, shgardiMapLatLng.longitude)
    }


    private fun animateCameraToMyLocation(map: IShgardiMap, location: ShgardiMapLatLng?) {
        try {
            location ?: return
            map.animateCamera(
                ShgardiMapLatLng(
                    location.latitude, location.longitude
                ), 13f
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun addMarker(
        map: IShgardiMap,
        location: ShgardiMapLatLng?,
        title: String,
        icon: Int
    ): IShgardiMarker? {
        location ?: return null
        val marker = ShgardiMarketOption().position(
            ShgardiMapLatLng(location.latitude, location.longitude)
        )
        marker.title(title)
        marker.icon(icon)
        try {
            return map.addMarker(marker)
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    @SuppressLint("TimberArgCount")
    private fun drawHeatMap(iMyMap: IShgardiMap, heatMaps: Map<String?, ShgardiMapLatLng>?) {
        val ordersPoints = heatMaps ?: return
        if (ordersPoints.isEmpty()) return
        try {
            val list = ArrayList(ordersPoints.values.toList())
            iMyMap.drawHitmap(list)
        } catch (e: Exception) {
            Timber.d("xc", e.toString())
        }
    }


    private fun drawPolygons(map: IShgardiMap, polygons: Map<String, List<PolygonsLatLng>>?) {
        polygons ?: return
        polygons.forEach {
            map.addPolyline(
                it.value.map { ShgardiMapLatLng(it.latitude, it.longitude) },
                requireContext()
            )
        }
    }

    private fun updateMap(iMyMap: IShgardiMap) {
        try {
            map?.clear()
            drawCourierMarker(iMyMap, mapMarkersModel.courierLocation)
            drawPolygons(iMyMap, mapMarkersModel.polygons)
            drawHeatMap(iMyMap, mapMarkersModel.heatMaps)
            val isInZone = mapMarkersModel.isInPolygon ?: false
            mapMarkersModel.mPolygon?.let {
                drawPremiumZone(
                    iMyMap,
                    it,
                    isInZone
                )
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    private fun drawCourierMarker(map: IShgardiMap, location: ShgardiLatLng?) {
        if (location == null) {
            return
        }
        val shgardiMapLatLng = ShgardiMapLatLng(location.latitude, location.longitude)
        addMarker(
            map,
            shgardiMapLatLng,
            getText(R.string.you).toString(),
            R.drawable.ic_driver_yellow
        )
        animateCameraToMyLocation(map, shgardiMapLatLng)
    }

}
