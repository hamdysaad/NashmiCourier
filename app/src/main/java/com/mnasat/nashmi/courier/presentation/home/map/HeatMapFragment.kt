package com.mnasat.nashmi.courier.presentation.home.map

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import base.shgardi.basestructure.data_layer.Status.*
import base.shgardi.basestructure.huawei.map_handler.*
import base.shgardi.basestructure.utils.ClickUtils
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentHeatMapBinding
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.presentation.home.progress.ProgressContainerFragment
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.Polygon
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle
import com.mnasat.nashmi.courier.presentation.utiles.UpdateDriverLocationSingle
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import com.mnasat.nashmi.courier.presentation.utiles.toShgardiLatLng
import kotlinx.android.synthetic.main.fragment_heat_map.*
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import timber.log.Timber


open class HeatMapFragment : CourierAppBaseAFragment<FragmentHeatMapBinding>() {

    private var ordersPoints = mutableMapOf<String, ShgardiLatLng>()
    private var map: IShgardiMap? = null
    private var polygon: Any? = null
    private val vm by sharedViewModel<MapOrderDetailsViewModel>()
    private val updateDriverLocationSingle by inject<UpdateDriverLocationSingle>()
    private var currentLatLng: ShgardiLatLng? = null

    override val layoutRes: Int
        get() = R.layout.fragment_heat_map

    override fun initUI(savedInstanceState: Bundle?) {}


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initMap()
        addListeners()
        addObservers()
        addProgressBarContainerFragment()
        initDetectCurrentLocation()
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

        val inPolygon = PolygonFactory.getPolygonInstance(context)
            .containsLocation(currentLatLng ?: return, polygon.getPoints(), false)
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
            }
        })
    }

    private fun animateCameraToMyLocation(location: ShgardiLatLng?) {
        try {
            location ?: return
            map?.animateCamera(
                ShgardiLatLng(
                    location?.latitude,
                    location?.longitude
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
    private fun drawHeatMap(ordersPoints: MutableMap<String, ShgardiLatLng>) {
        if (ordersPoints.isEmpty())
            return
        try {
            map?.drawHitmap(
                this.ordersPoints.values.toList() as? ArrayList<ShgardiLatLng> ?: return
            )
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
            when(it.status){
                LOADING -> {}
                SUCCESS -> {
                    currentLatLng = it.data
                    onDetectCurrentLocation(it.data)
                }
                else -> showLocationError()
            }
        }
    }

    private fun addObservers() {
        RunningShiftSingle.polygonLD.observe(this) {
            drawPremiumZone(it ?: return@observe)
        }

        updateDriverLocationSingle.lastLocationLD.observe(viewLifecycleOwner) {
            it ?: return@observe
            if (currentLatLng == null || isHitMapEmpty()) {
                currentLatLng = it.data?.toShgardiLatLng()
                onDetectCurrentLocation(it.data?.toShgardiLatLng())
            }
        }

        RunningShiftSingle.runningShiftLD.observe(this) { runningShift ->
            if (runningShift == null)
                clearPremiumZone()

        }

        vm.getHeatMapLiveData.observe(viewLifecycleOwner) { nearestHeatPoints ->
            when (nearestHeatPoints.status) {
                LOADING -> {
                }
                //showDialogLoading()
                SUCCESS -> {
                    hideDialogLoading()
                    ordersPoints = nearestHeatPoints.data!!
                    addMarker(
                        currentLatLng,
                        getText(R.string.you).toString(),
                        R.drawable.ic_shgardi_delivery
                    )
                    drawHeatMap(ordersPoints)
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
                EMPTY -> TODO()
            }
        }

        vm.addedToHeatMapLiveData.observe(viewLifecycleOwner) { heatMapPoint ->
            addPointToHeatMap(heatMapPoint)
        }

    }

    private fun isHitMapEmpty(): Boolean = vm.addedToHeatMapLiveData.value?.isEmpty() == true

    private fun addPointToHeatMap(heatMapPoint: Map<String?, ShgardiLatLng>?) {
        heatMapPoint?.map {
            it.key?.let { it1 -> ordersPoints.put(it1, it.value) }
        }
        drawHeatMap(ordersPoints)
    }


    private fun updateMap() {
        try {
            // map?.clear()
            base.shgardi.basestructure.utils.PolygonUtils.drawPolygonsGeometryMap(
                requireContext(),
                map ?: return,
                base.shgardi.basestructure.utils.PolygonUtils.geometries
            )
            drawHeatMap(ordersPoints)
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    private fun onDetectCurrentLocation(location: ShgardiLatLng?) {
        location?: return
        vm.getHeatPoint(location.latitude, location.longitude)
        updateMap()
        addMarker(
            location,
            getText(R.string.you).toString(),
            R.drawable.ic_shgardi_delivery
        )
        animateCameraToMyLocation(location)
    }
}
