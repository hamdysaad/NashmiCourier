package com.mnasat.nashmi.courier.presentation.home.map

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import base.shgardi.basestructure.gms_hms.ShgardiLatLng
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentHeatMapBinding
import com.mnasat.nashmi.courier.presentation.base.CourierLocationBaseFragment
import com.mnasat.nashmi.courier.presentation.home.progress.ProgressContainerFragment
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.Polygon
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle
import com.mnasat.nashmi.courier.presentation.utiles.UpdateDriverLocationSingle
import com.mnasat.nashmi.courier.presentation.utiles.toShgardiLatLng
import com.shgardi.basecore.presentation.utils.ClickUtils
import com.shgardi.network.Status.*
import com.shgardi.polygons.PolygonsLatLng
import com.shgardi.polygons.usecases.CheckIsInPolygonAreaUseCase
import com.shgardi.polygons.usecases.CheckLocationOutSidePolygonUseCase
import com.shgardi.polygons.usecases.GetPolygonsMapAreaUseCase
import com.shgardi.polygons.usecases.GetPolygonsUseCase
import com.shgardi.shgardimap.*
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
open class HeatMapFragment : CourierLocationBaseFragment<FragmentHeatMapBinding>() {

    private var map: IShgardiMap? = null
    private val vm by activityViewModels<MapOrderDetailsViewModel>()

    @Inject
    lateinit var updateDriverLocationSingle: UpdateDriverLocationSingle

    @Inject
    lateinit var checkIsInPolygonAreaUseCase: CheckIsInPolygonAreaUseCase

    @Inject
    lateinit var getPolygonsMapAreaUseCase: GetPolygonsMapAreaUseCase

    @Inject
    lateinit var getPolygonsUseCase: GetPolygonsUseCase


    @Inject
    lateinit var checkLocationOutSidePolygonUseCase: CheckLocationOutSidePolygonUseCase

    @Inject
    lateinit var runningShiftSingle: RunningShiftSingle
    private var currentLatLng: ShgardiMapLatLng? = null
    private val mapMarkersModel = MapMarkersModel()

    override val layoutRes: Int
        get() = R.layout.fragment_heat_map

    override fun initUI(savedInstanceState: Bundle?) {}


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
//        initMap()
        addProgressBarContainerFragment()
    }


    private fun addProgressBarContainerFragment() {
        ProgressContainerFragment.startFragment(
            childFragmentManager, R.id.heat_map_progress_container, javaClass.simpleName
        )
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
        if (isAdded.not()) return
        map = iMyMap
        map?.uiSettingsIsRotateGesturesEnabled = false
        map?.uiSettingsIsCompassEnabled(false)
        initDetectCurrentLocation(iMyMap)
        initHeadMap(iMyMap)
        initPolygons(iMyMap)
        initRunningShift(iMyMap)
    }

    private fun initRunningShift(iMyMap: IShgardiMap) {
        runningShiftSingle.runningShiftLD.observe(viewLifecycleOwner) { runningShift ->
            if (runningShift == null) clearPremiumZone(iMyMap)
        }
        runningShiftSingle.polygonLD.observe(viewLifecycleOwner) {
            mapMarkersModel.mPolygon = it
            val currentLocation = mapMarkersModel.courierLocation
            currentLocation ?: return@observe
            val isInPolygon = checkLocationOutSidePolygonUseCase.isLocationInArea(
                currentLocation.latitude,
                currentLocation.longitude,
                it.getPoints().map { PolygonsLatLng(it.latitude, it.longitude) }
            )
            mapMarkersModel.isInPolygon = isInPolygon
            drawPremiumZone(iMyMap, it, isInPolygon)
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
        updateDriverLocationSingle.refreshGetCurrentLocation()
        updateDriverLocationSingle.lastLocationLD.observe(viewLifecycleOwner) {
            when (it.status) {
                LOADING -> showLoading()
                SUCCESS -> {
                    val shgardiLatLng = it.data?.toShgardiLatLng() ?: return@observe
                    mapMarkersModel.courierLocation = shgardiLatLng
                    getHeatPoint(ShgardiMapLatLng(shgardiLatLng.latitude , shgardiLatLng.longitude))
                    updateMap(map)
                }
                else -> showLocationError()
            }
        }

        binding.btnDetectLocation.setOnClickListener {
            ClickUtils.canClick {
                updateDriverLocationSingle.refreshGetCurrentLocation()
            }
        }
    }

    private fun showLoading() {
//        TODO("Not yet implemented")
    }

    private fun hideLoading() {
//        TODO("Not yet implemented")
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
            mapMarkersModel.mPolygon?.let {
                drawPremiumZone(iMyMap, it, mapMarkersModel.isInPolygon ?: false)
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    private fun drawCourierMarker(map: IShgardiMap, location: ShgardiLatLng?) {
        if (location == null) {
            showLocationError()
            return
        }
        val shgardiMapLatLng = ShgardiMapLatLng(location.latitude, location.longitude)
        addMarker(
            map,
            shgardiMapLatLng,
            getText(R.string.you).toString(),
            R.drawable.ic_shgardi_delivery
        )
        animateCameraToMyLocation(map, shgardiMapLatLng)
    }

}
