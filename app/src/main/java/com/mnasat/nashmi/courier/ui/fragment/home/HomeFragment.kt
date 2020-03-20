package com.mnasat.nashmi.courier.ui.fragment.home

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.TileOverlay
import com.google.android.gms.maps.model.TileOverlayOptions
import com.google.maps.android.heatmaps.Gradient
import com.google.maps.android.heatmaps.HeatmapTileProvider
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.fragment.BaseFragment
import com.mnasat.nashmi.courier.utilis.PolygonUtils
import com.mnasat.nashmi.courier.utilis.setMapStyle
import kotlinx.android.synthetic.main.activity_pick_up_location.*
import kotlinx.android.synthetic.main.driver_new_order_cell.*


class HomeFragment : BaseFragment(), OnMapReadyCallback {


    private lateinit var rootView: View
    private var ordersPoints = mutableMapOf<String, LatLng>()
    private lateinit var mProvider: HeatmapTileProvider
    private lateinit var mOverlay: TileOverlay
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var map: GoogleMap
    private lateinit var currentLatLng: LatLng
    private val model by viewModels<HomeViewModel>()


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        rootView = inflater.inflate(R.layout.fragment_home, container, false)
        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initUI()

        initMap()

        addListeners()

        addObservers()


    }

    private fun initMap() {
        val mapFragment = childFragmentManager
                .findFragmentById(R.id.fragmentMapHomeFragment) as? SupportMapFragment
        mapFragment?.getMapAsync(this)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(activity!!)
    }


    private fun drawHeatMap() {
        if (ordersPoints.isEmpty())
            return

        val redHeat: IntArray = intArrayOf(Color.rgb(255, 0, 0))
        val startPoints: FloatArray = floatArrayOf(1f)
        val gradientGreen = Gradient(redHeat, startPoints)


        mProvider = HeatmapTileProvider.Builder()
                .data(ordersPoints.values)
                .radius(50)
                .gradient(gradientGreen)
                .build()

        try {
            mOverlay = map.addTileOverlay(TileOverlayOptions().tileProvider(mProvider))
        } catch (e: Exception) {
        }

    }

    private fun updateHeatMap() {
        if (!::mProvider.isInitialized)
            return

        map.clear()

        drawHeatMap()
    }

    private fun initUI() {


    }

    private fun addListeners() {
        btn_detect_location.setOnClickListener {
            map.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f))
        }

        btnAccept.setOnClickListener {

        }

        btnReject.setOnClickListener {

        }

        toggleSwitch.setOnToggledListener { _, isOn ->

        }
        orderPanelContainer.setOnClickListener {

        }
    }

    private fun addObservers() {
        model.getDriverStatusLiveData.observe(this, Observer {

        })

        model.changeDriverStatusLiveData.observe(this, Observer {

        })

        model.getDirectionLiveData.observe(this, Observer {

        })

        model.getHeatMapLiveData.observe(this, Observer { nearstHeatPoints ->
            ordersPoints = nearstHeatPoints
            drawHeatMap()
        })

        model.getPolygonsLiveData.observe(this, Observer { it ->
            PolygonUtils.drawPolygonsGeometryMap(map, it.response.geometries)
        })

        model.addedToQueueLiveData.observe(this, Observer { newHeatPoint ->
            ordersPoints.putAll(newHeatPoint)
            updateHeatMap()
        })

        model.removedFromQueueLiveData.observe(this, Observer { removedOrderId ->
            ordersPoints.remove(removedOrderId)
            updateHeatMap()
        })

        model.manualAssignLiveData.observe(this, Observer {

        })

        model.orderDeclinedLiveData.observe(this, Observer {

        })

        model.orderDismissLiveData.observe(this, Observer {

        })

        model.errorMessage.observe(this, Observer {

        })
    }


    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap
        setMapStyle(map, activity!!)
        detectLocation()
        model.getPolygonsGeometry()

    }

    private fun detectLocation() {
        fusedLocationClient.lastLocation.addOnSuccessListener(activity!!) { location ->
            currentLatLng = LatLng(location.latitude, location.longitude)
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f))
            model.getHeatPoint(location!!.latitude, location.longitude)

        }
    }


}
