package com.mnasat.nashmi.courier.presentation.home.map

import android.annotation.SuppressLint
import android.graphics.Color
import android.location.Location
import android.os.Bundle
import android.util.Log
import android.view.View
import base.shgardi.basestructure.huawei.map_handler.*
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.TileOverlayOptions
import com.google.maps.android.heatmaps.Gradient
import com.google.maps.android.heatmaps.HeatmapTileProvider
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentHeatMapBinding
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.presentation.utiles.UpdateDriverLocationSingle
import kotlinx.android.synthetic.main.fragment_heat_map.*
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import java.util.*


open class HeatMapFragment : CourierAppBaseAFragment<FragmentHeatMapBinding>() {

    val updateDriverLocationSingle by inject<UpdateDriverLocationSingle>()

    private var ordersPoints = mutableMapOf<String, ShgardiLatLng>()
    private var map: IShgardiMap? = null
    private var currentLatLng: ShgardiLatLng? = null

    val model by sharedViewModel<MapOrderDetailsViewModel>()

    override val layoutRes: Int
        get() = R.layout.fragment_heat_map

    override fun initUI(savedInstanceState: Bundle?) {}


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initMap()
        addListeners()
        addObservers()
    }

    private fun initMap() {
        val mapFragment =
            childFragmentManager.findFragmentById(R.id.fragmentMapHomeFragment) as? ShgardiMapFragment
        mapFragment?.getMapAsync(object : ShgardiOnMapReadyCallback {
            override fun onMapReady(iMyMap: IShgardiMap) {
                map = iMyMap
                map?.uiSettingsIsRotateGesturesEnabled = false
                map?.uiSettingsIsCompassEnabled(false)
                getCurrentLocation {
                    currentLatLng = it?.latitude?.let { it1 -> ShgardiLatLng(it1, it.longitude) }
                    map?.animateCamera(
                        ShgardiLatLng(
                            currentLatLng?.latitude!!,
                            currentLatLng?.longitude!!
                        ), 20f
                    )
                    addMarker(
                        currentLatLng,
                        getText(R.string.you).toString(),
                        R.drawable.ic_shgardi_current_location
                    )
                    it?.let { it1 -> getHeatMapAPI(it1) }
                }
            }
        })
    }

    private fun addMarker(location: ShgardiLatLng?, title: String, icon: Int) {
        location ?: return
        val marker = ShgardiMarketOption().position(
            ShgardiLatLng(location.latitude, location.longitude)
        )
        marker.title(title)
        marker.icon(icon, requireActivity())
        try {
            map?.addMarker(marker)
        } catch (e: Exception) {
        }
    }

    private fun drawHeatMap() {
        if (ordersPoints.isEmpty())
            return
        try {
               map?.drawHitmap(ordersPoints.values.toList()  as? ArrayList<ShgardiLatLng>?: return)
        } catch (e: Exception) {
            Log.d("xc",e.toString())
        }
    }


    @SuppressLint("ClickableViewAccessibility")
    private fun addListeners() {
        btn_detect_location.setOnClickListener { detectCurrentLocation() }
    }


    private fun addObservers() {
        model.getHeatMapLiveData.observe(viewLifecycleOwner, { nearestHeatPoints ->
            ordersPoints = nearestHeatPoints
            drawHeatMap()
        })
    }


    private fun updateMap() {
        try {
            currentLatLng?.let { currentLatLng ->
                map?.clear()
                base.shgardi.basestructure.utils.PolygonUtils.drawPolygonsGeometryMap(
                    requireContext(),
                    map ?: return,
                    base.shgardi.basestructure.utils.PolygonUtils.geometries
                )
                drawHeatMap()
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    private fun detectCurrentLocation() {
        getCurrentLocation { location ->
            location?.let {
                currentLatLng = ShgardiLatLng(it.latitude, it.longitude)
                updateMap()
                getHeatMapAPI(location)
            }
        }
    }

    private fun getHeatMapAPI(location: Location) {
        model.getHeatPoint(location.latitude, location.longitude)
    }


}
