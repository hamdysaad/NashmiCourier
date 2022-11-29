package com.mnasat.nashmi.courier.presentation.home.map

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentHeatMapBinding
import com.mnasat.nashmi.courier.presentation.base.CourierLocationBaseFragment
import com.mnasat.nashmi.courier.presentation.home.progress.ProgressContainerFragment
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.Polygon
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle
import com.mnasat.nashmi.courier.presentation.utiles.UpdateDriverLocationSingle
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import com.mnasat.nashmi.courier.presentation.utiles.toShgardiLatLng
import com.shgardi.basecore.presentation.utils.ClickUtils
import com.shgardi.network.Status.*
import com.shgardi.polygons.usecases.CheckIsInPolygonAreaUseCase
import com.shgardi.polygons.usecases.GetPolygonsMapAreaUseCase
import com.shgardi.polygons.usecases.GetPolygonsUseCase
import com.shgardi.shgardimap.*
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
open class HeatMapFragment : CourierLocationBaseFragment<FragmentHeatMapBinding>() {

    private var map: IShgardiMap? = null
    private var mPolygon: Polygon? = null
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
    lateinit var runningShiftSingle: RunningShiftSingle
    private var currentLatLng: ShgardiMapLatLng? = null
    private val mapMarkersModel = MapMarkersModel()

    override val layoutRes: Int
        get() = R.layout.fragment_heat_map

    override fun initUI(savedInstanceState: Bundle?) {}


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initMap()
        addListeners()
        addObservers()
        addProgressBarContainerFragment()
    }

    private fun initDetectCurrentLocation() {
        if (currentLatLng == null || isHitMapEmpty()) {
            detectCurrentLocation()
        }
    }

    private fun addProgressBarContainerFragment() {
        ProgressContainerFragment.startFragment(
            childFragmentManager, R.id.heat_map_progress_container, javaClass.simpleName
        )
    }

    private fun drawPremiumZone(polygon: Polygon) {
        if (!isAdded) return

        viewLifecycleOwner.lifecycleScope.launch {
            val inPolygon = checkIsInPolygonAreaUseCase.invoke(
                currentLatLng?.latitude ?: return@launch, currentLatLng?.longitude ?: return@launch
            )
            try {
                drawPolygons(map ?: return@launch)
            } catch (e: java.lang.Exception) {
                e.printStackTrace()
            }
        }

    }

    private fun clearPremiumZone() {
        map?.clear()
        drawCourierMarker()
        drawHeatMap()
    }

    private fun initMap() {
        val mapFragment =
            childFragmentManager.findFragmentById(R.id.fragmentMapHomeFragment) as? ShgardiMapFragment
        mapFragment?.getMapAsync(object : ShgardiOnMapReadyCallback {
            override fun onMapReady(iMyMap: IShgardiMap) {
                if (isAdded.not()) return
                map = iMyMap
                map?.uiSettingsIsRotateGesturesEnabled = false
                map?.uiSettingsIsCompassEnabled(false)
                initDetectCurrentLocation()
            }
        })
    }

    private fun animateCameraToMyLocation(location: ShgardiMapLatLng?) {
        try {
            location ?: return
            map?.animateCamera(
                ShgardiMapLatLng(
                    location.latitude, location.longitude
                ), 13f
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun addMarker(location: ShgardiMapLatLng?, title: String, icon: Int) {
        location ?: return
        val marker = ShgardiMarketOption().position(
            ShgardiMapLatLng(location.latitude, location.longitude)
        )
        marker.title(title)
        marker.icon(icon)
        try {
            //   map?.clear()
            map?.addMarker(marker)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    @SuppressLint("TimberArgCount")
    private fun drawHeatMap() {
        val ordersPoints = mapMarkersModel.heatMaps ?: return
        if (ordersPoints.isEmpty()) return
        try {
            val list = ArrayList(ordersPoints.values.toList())
            map?.drawHitmap(list)
        } catch (e: Exception) {
            Timber.d("xc", e.toString())
        }
    }


    @SuppressLint("ClickableViewAccessibility")
    private fun addListeners() {
        binding.btnDetectLocation.setOnClickListener {
            ClickUtils.canClick {
                detectCurrentLocation()
            }
        }
    }

    private fun detectCurrentLocation() {
        getCurrentLocation {
            when (it.status) {
                LOADING -> {
                }
                SUCCESS -> {
                    currentLatLng = it.data
                    mapMarkersModel.courierLocation = it.data
                    onDetectCurrentLocation()
                }
                else -> showLocationError()
            }
        }
    }

    private fun addObservers() {
        runningShiftSingle.polygonLD.observe(viewLifecycleOwner) {
            mPolygon = it
            drawPremiumZone(it ?: return@observe)
        }

        updateDriverLocationSingle.lastLocationLD.observe(viewLifecycleOwner) {
            it ?: return@observe
            if (currentLatLng == null || isHitMapEmpty()) {
                currentLatLng = it.data?.toShgardiLatLng()
                mapMarkersModel.courierLocation = currentLatLng
//                onDetectCurrentLocation()
            }
        }

        runningShiftSingle.runningShiftLD.observe(viewLifecycleOwner) { runningShift ->
            if (runningShift == null) clearPremiumZone()

        }

        vm.getHeatMapLiveData.observe(viewLifecycleOwner) { nearestHeatPoints ->
            when (nearestHeatPoints.status) {
                LOADING -> {
                }

                SUCCESS -> {
                    hideDialogLoading()
                    mapMarkersModel.heatMaps = nearestHeatPoints.data?.toMap()
                    updateMap()
                }

                ERROR -> {
                    hideDialogLoading()
                    nearestHeatPoints.dataLayerError?.getMessage(context)?.let {
                        doToast(
                            requireContext(), it
                        )
                    }
                }
                EMPTY -> {
                }
            }
        }

        vm.addedToHeatMapLiveData.observe(viewLifecycleOwner) { heatMapPoint ->
            addPointToHeatMap(heatMapPoint)
        }

    }

    private fun isHitMapEmpty(): Boolean = vm.addedToHeatMapLiveData.value.isNullOrEmpty()

    private fun addPointToHeatMap(heatMapPoint: Map<String?, ShgardiMapLatLng>?) {
        heatMapPoint ?: return
        val mutableMap = mapMarkersModel.heatMaps?.toMutableMap() ?: mutableMapOf()
        mutableMap.putAll(heatMapPoint)
        mapMarkersModel.heatMaps = mutableMap
        updateMap()
    }


    private fun drawPolygons(map: IShgardiMap) {
        lifecycleScope.launchWhenResumed {
            getPolygonsUseCase.loadPolygons()
            getPolygonsUseCase.polygonsFlowState.collect {
                map.clear()
                getPolygonsMapAreaUseCase.invoke(it?.data).forEach {
                    map.addPolyline(
                        it.value.map { ShgardiMapLatLng(it.latitude, it.longitude) },
                        requireContext()
                    )
                }
            }
        }
    }

    private fun updateMap() {
        try {
            map?.clear()
            drawCourierMarker()
            drawPolygons(map ?: return)
            drawHeatMap()
            mPolygon?.let { drawPremiumZone(it) }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    private fun drawCourierMarker() {
        val location = mapMarkersModel.courierLocation
        location ?: return
        addMarker(
            location, getText(R.string.you).toString(), R.drawable.ic_shgardi_delivery
        )
        animateCameraToMyLocation(location)
    }

    private fun onDetectCurrentLocation() {
        val location = mapMarkersModel.courierLocation
        location ?: return
        vm.getHeatPoint(location.latitude, location.longitude)
        updateMap()
    }
}
