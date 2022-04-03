package com.mnasat.nashmi.courier.presentation.home.map

import android.annotation.SuppressLint
import android.location.Location
import android.os.Bundle
import android.view.View
import base.shgardi.basestructure.data_layer.Status.*
import base.shgardi.basestructure.huawei.map_handler.*
import com.google.android.gms.maps.model.LatLng
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentHeatMapBinding
import com.mnasat.nashmi.courier.presentation.assigning.AssigningLog
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.presentation.home.progress.ProgressContainerFragment
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.ZoneDetail
import com.mnasat.nashmi.courier.presentation.premiumProgram.vm.PremiumProgramVM
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import kotlinx.android.synthetic.main.fragment_heat_map.*
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel
import timber.log.Timber


open class HeatMapFragment : CourierAppBaseAFragment<FragmentHeatMapBinding>() {

    private var ordersPoints = mutableMapOf<String, ShgardiLatLng>()
    private var map: IShgardiMap? = null
    private var currentLatLng: ShgardiLatLng? = null
    private var zoneDetails: List<ZoneDetail>? = null
    private val premiumProgramVM: PremiumProgramVM by viewModel()

    val orderDetailsViewModel by sharedViewModel<MapOrderDetailsViewModel>()

    override val layoutRes: Int
        get() = R.layout.fragment_heat_map

    override fun initUI(savedInstanceState: Bundle?) {}


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initMap()
        addListeners()
        addObservers()
        getPremiumZone()
        addProgressBarContainerFragment()
    }

    private fun addProgressBarContainerFragment() {
        childFragmentManager
            .beginTransaction()
            .replace(R.id.heat_map_progress_container , ProgressContainerFragment() , javaClass.simpleName)
            .commitNow()
    }

    private fun getPremiumZone() {
        premiumProgramVM.getZoneDetails {
            zoneDetails = it
            drawPremiumZone()
        }
    }

    private fun drawPremiumZone() {
        if (!isAdded) return
        currentLatLng ?: return
        try {
            zoneDetails?.mapNotNull { it.polygon }?.forEach { polygon ->
                PolygonFactory.getPolygonInstance(requireContext())
                    .drawPolygon(
                        map ?: return,
                        polygon.getPoints(),
                        polygon.getStrokeColor(currentLatLng, requireContext()),
                        polygon.getFillColor(currentLatLng, requireContext()),
                        2f
                    )
            }
        } catch (e: java.lang.Exception) {
        }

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
                getLocationBuilder()?.addOnLoading {
//                    showDialogLoading()
                }?.addOnDismissLoading {
//                    hideDialogLoading()
                }?.addOnSuccess {
                    currentLatLng = it?.latitude?.let { it1 -> ShgardiLatLng(it1, it.longitude) }
                    animateCameraToMyLocation()
                    addMarker(
                        currentLatLng,
                        getText(R.string.you).toString(),
                        R.drawable.ic_shgardi_delivery
                    )
                    it?.let { it1 -> getHeatMapAPI(it1) }
                }?.getLocation()
            }
        })
    }

    private fun animateCameraToMyLocation() {
        try {
            map?.animateCamera(
                ShgardiLatLng(
                    currentLatLng?.latitude!!,
                    currentLatLng?.longitude!!
                ), 13f
            )
        } catch (e: Exception) {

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
            detectCurrentLocation()
            getPremiumZone()
        }
    }

    private fun addObservers() {
        orderDetailsViewModel.getHeatMapLiveData.observe(viewLifecycleOwner) { nearestHeatPoints ->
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

        orderDetailsViewModel.addedToHeatMapLiveData.observe(viewLifecycleOwner) { heatMapPoint ->
            addPointToHeatMap(heatMapPoint)
        }

    }

    private fun addPointToHeatMap(heatMapPoint: MutableMap<String, LatLng>?) {
        heatMapPoint?.map {
            ordersPoints.put(it.key, ShgardiLatLng(it.value.latitude, it.value.longitude))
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

    private fun detectCurrentLocation() {
        getLocationBuilder()?.addOnLoading {
//            showDialogLoading()
        }?.addOnDismissLoading {
//            hideDialogLoading()
        }?.addOnSuccess { location ->
            location?.let {
                currentLatLng = ShgardiLatLng(it.latitude, it.longitude)
                updateMap()
                addMarker(
                    currentLatLng,
                    getText(R.string.you).toString(),
                    R.drawable.ic_shgardi_delivery
                )
                getHeatMapAPI(location)
                animateCameraToMyLocation()
            }
        }?.getLocation()
    }

    private fun getHeatMapAPI(location: Location) {
        Timber.e("getHeatMapAPI , loction = $location")
        orderDetailsViewModel.getHeatPoint(location.latitude, location.longitude)
    }


}
