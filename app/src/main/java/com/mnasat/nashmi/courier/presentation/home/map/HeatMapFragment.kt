package com.mnasat.nashmi.courier.presentation.home.map

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import base.shgardi.basestructure.gms_hms.ShgardiLatLng
import com.shgardi.network.Status.*
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentHeatMapBinding
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.presentation.home.progress.ProgressContainerFragment
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.Polygon
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle
import com.mnasat.nashmi.courier.presentation.utiles.UpdateDriverLocationSingle
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import com.mnasat.nashmi.courier.presentation.utiles.toShgardiLatLng
import com.shgardi.polygons.usecases.CheckIsInPolygonAreaUseCase
import com.shgardi.shgardimap.IShgardiMap
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.android.synthetic.main.fragment_heat_map.*
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
open class HeatMapFragment : CourierAppBaseAFragment<FragmentHeatMapBinding>() {

    private var map: IShgardiMap? = null
    private var polygon: Any? = null
    private var mPolygon: Polygon? = null
    private val vm by activityViewModels<MapOrderDetailsViewModel>()

    @Inject
    lateinit var updateDriverLocationSingle: UpdateDriverLocationSingle

    @Inject
    lateinit var checkIsInPolygonAreaUseCase: CheckIsInPolygonAreaUseCase

    @Inject
    lateinit var runningShiftSingle: RunningShiftSingle
    private var currentLatLng: ShgardiLatLng? = null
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
            childFragmentManager,
            R.id.heat_map_progress_container,
            javaClass.simpleName
        )
    }

    private fun drawPremiumZone(polygon: Polygon) {
        if (!isAdded) return




        val inPolygon = PolygonFactory.getPolygonInstance(context).containsLocation(currentLatLng ?: return, polygon.getPoints(), false)
        try {

            this.polygon = PolygonFactory.getPolygonInstance(requireContext())
                .drawPolygon(
                    map ?: return,
                    polygon.getPoints(),
                    polygon.getStrokeColor(inPolygon, requireContext()),
                    polygon.getFillColor(inPolygon, requireContext()),
                    2f
                )

        } catch (e: java.lang.Exception) {
        }

    }

    private fun clearPremiumZone() {
        PolygonFactory.getPolygonInstance(requireContext()).clearPolygon(polygon)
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

    private fun animateCameraToMyLocation(location: ShgardiLatLng?) {
        try {
            location ?: return
            map?.animateCamera(
                ShgardiLatLng(
                    location.latitude,
                    location.longitude
                ), 13f
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun addMarker(location: ShgardiLatLng?, title: String, icon: Int) {
        location ?: return
        val marker = ShgardiMarketOption().position(
            ShgardiLatLng(location.latitude, location.longitude)
        )
        marker.title(title)
        marker.icon(icon, requireActivity())
        try {
            //   map?.clear()
            map?.addMarker(marker)
        } catch (e: Exception) {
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
        btn_detect_location.setOnClickListener {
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
            if (runningShift == null)
                clearPremiumZone()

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
                            requireContext(),
                            it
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

    private fun addPointToHeatMap(heatMapPoint: Map<String?, ShgardiLatLng>?) {
        heatMapPoint ?: return
        val mutableMap = mapMarkersModel.heatMaps?.toMutableMap() ?: mutableMapOf()
        mutableMap.putAll(heatMapPoint)
        mapMarkersModel.heatMaps = mutableMap
        updateMap()
    }


    private fun updateMap() {
        try {
            map?.clear()
            drawCourierMarker()
            drawPolygonsGeometryMap(
                requireContext(),
                map ?: return,
                PolygonUtils.geometries
            )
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
            location,
            getText(R.string.you).toString(),
            R.drawable.ic_shgardi_delivery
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
