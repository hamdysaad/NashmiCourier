package com.mnasat.nashmi.courier.ui.fragment.home

import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
import android.widget.Toast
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
import com.mnasat.nashmi.courier.model.accept_order.AcceptOrderModel
import com.mnasat.nashmi.courier.model.drivier_status.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.service.SocketService
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import com.mnasat.nashmi.courier.socket.ACCEPT_ORDER
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivityViewModel
import com.mnasat.nashmi.courier.ui.activity.splash.SplashActivity
import com.mnasat.nashmi.courier.ui.fragment.BaseFragment
import com.mnasat.nashmi.courier.utilis.*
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
    private lateinit var orderState: Response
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

        getDriverState()

        listenSocketMethods()

    }

    private fun listenSocketMethods() {
        Handler().postDelayed({
            model.listenSocketMethods()
            Log.v("testSocket","listenSocketMethods")
        }, 1000)
    }

    private fun getDriverState() {
        val model = MainActivityViewModel()
        model.getDriverStates()
        model.mLDDriverStateResponse.observe(this, Observer {
            if (it.response == null) return@Observer
            orderState = it.response
            displayReceivedOrder()
        })
    }

    private fun displayReceivedOrder() {
        orderPanelContainer?.visibility = View.GONE
        disableBackButton(rootView, true, activity!!)
        header?.slideDown()
        showViewWithSlideUp(driver_new_order_footer)
        showViewWithSlideUp(orderItemsContainer)
        if (orderItemsContainer != null)
            showViewWithSlideUp(orderItemsContainer)
        driverOnOrOffContainer?.visibility = View.GONE
        btn_detect_location?.visibility = View.GONE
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

        model.getDriverStatus()

    }

    private fun addListeners() {

        btn_detect_location.setOnClickListener {
            map.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f))
        }

        btnAccept.setOnClickListener {
            acceptOrder()
        }

        btnReject.setOnClickListener {
        }

        toggleSwitch.setOnToggledListener { _, isOn ->
            if (!checkInternet(context!!)) {
                return@setOnToggledListener
            }

            model.changeDriverStatus(ChangeDriverStatusModel().apply {
                isOnline = isOn
                latitude = currentLatLng.latitude
                longitude = currentLatLng.longitude
            })

        }

        orderPanelContainer.setOnClickListener {

        }
    }

    private fun acceptOrder() {
        if (!checkInternet(context!!))
            return

        SocketService.instance?.sendMessage(ACCEPT_ORDER, AcceptOrderModel().apply {
            orderId = orderId
        })


    }

    private fun addObservers() {
        model.getDriverStatusLiveData.observe(this, Observer {
            toggleSwitch.isOn = it.response.isOnline
        })

        model.changeDriverStatusLiveData.observe(this, Observer {
            VibrationUtils.playVibrationTick(context!!, 75)
        })

        model.getDirectionLiveData.observe(this, Observer {

        })

        model.orderReceivedLiveData.observe(this, Observer {
            orderState = it
            displayReceivedOrder()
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
